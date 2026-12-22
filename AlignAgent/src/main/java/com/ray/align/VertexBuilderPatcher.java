package com.ray.align;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Finds VertexFormat.Builder by shape, since its names differ between mappings: a method
 * {@code (String, element) -> this class} that calls {@code IntList.add(int)} and reads an int field of
 * its own class (the current offset). That method is renamed and replaced by a wrapper which rounds
 * the offset up to 4 before calling it. The wrapper has no branches, so it needs no stack map frames.
 */
final class VertexBuilderPatcher {
    private static final String INT_LIST = "it/unimi/dsi/fastutil/ints/IntList";
    private static final byte[] INT_LIST_BYTES = INT_LIST.getBytes(StandardCharsets.US_ASCII);
    private static final String RENAMED_SUFFIX = "$rayUnaligned";

    private final byte[] data;
    private int position;
    /** Constant pool: entry start offsets, indexed by constant pool index */
    private int[] pool;

    private VertexBuilderPatcher(byte[] data) {
        this.data = data;
    }

    /** @return the patched class, or null if this class is not the vertex format builder */
    static byte[] patch(byte[] data) throws IOException {
        if (!contains(data, INT_LIST_BYTES)) return null;
        return new VertexBuilderPatcher(data).run();
    }

    private byte[] run() throws IOException {
        position = 8;
        int poolCount = u2();
        pool = new int[poolCount];
        for (int i = 1; i < poolCount; i++) {
            pool[i] = position;
            int tag = u1();
            switch (tag) {
                case 1: int length = u2(); position += length; break;
                case 7: case 8: case 16: case 19: case 20: position += 2; break;
                case 15: position += 3; break;
                case 3: case 4: case 9: case 10: case 11: case 12: case 17: case 18: position += 4; break;
                case 5: case 6: position += 8; i++; break;
                default: throw new IOException("Unknown constant pool tag " + tag);
            }
        }
        int poolEnd = position;

        position += 2; // access flags
        int thisClass = u2();
        String thisName = className(thisClass);
        position += 2; // super class
        int interfaces = u2();
        position += interfaces * 2;
        for (int i = u2(); i > 0; i--) skipMember();

        int methodsCountAt = position;
        int methodCount = u2();
        for (int i = 0; i < methodCount; i++) {
            int methodAt = position;
            int access = u2();
            int nameIndex = u2();
            int descriptorIndex = u2();
            position = methodAt;
            skipMember();

            String descriptor = utf(descriptorIndex);
            if ((access & 0x0008) != 0 // static
                    || !descriptor.startsWith("(Ljava/lang/String;L")
                    || !descriptor.endsWith(";)L" + thisName + ";")
                    || descriptor.indexOf(';', "(Ljava/lang/String;".length()) != descriptor.lastIndexOf(";)")) {
                continue;
            }
            int offsetField = findOffsetField(methodAt, thisClass);
            if (offsetField == 0) continue;

            int end = position;
            position = methodsCountAt;
            return rewrite(poolCount, poolEnd, thisClass, methodsCountAt, methodCount,
                    methodAt, end, access, nameIndex, descriptorIndex, offsetField);
        }
        return null;
    }

    /** @return the Fieldref of the offset field if the method also calls IntList.add(int), otherwise 0 */
    private int findOffsetField(int methodAt, int thisClass) throws IOException {
        int resume = position;
        position = methodAt + 6;
        int field = 0;
        boolean addsToIntList = false;
        for (int attributes = u2(); attributes > 0; attributes--) {
            String name = utf(u2());
            int length = u4();
            int next = position + length;
            if ("Code".equals(name)) {
                position += 4; // max stack, max locals
                int codeLength = u4();
                for (int i = position; i < position + codeLength - 2; i++) {
                    int opcode = data[i] & 0xFF;
                    int index = u2At(i + 1);
                    if (opcode == 0xB4 && isOwnIntField(index, thisClass)) field = index;
                    if (opcode == 0xB9 && isIntListAdd(index)) addsToIntList = true;
                }
            }
            position = next;
        }
        position = resume;
        return addsToIntList ? field : 0;
    }

    private byte[] rewrite(int poolCount, int poolEnd, int thisClass, int methodsCountAt, int methodCount,
                           int methodAt, int methodEnd, int access, int nameIndex, int descriptorIndex,
                           int offsetField) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(data.length + 128);
        DataOutputStream out = new DataOutputStream(bytes);

        // Three new constants: the new name of the original method, its NameAndType and Methodref
        out.write(data, 0, 8);
        out.writeShort(poolCount + 3);
        out.write(data, 10, poolEnd - 10);
        out.writeByte(1);
        out.writeUTF(utf(nameIndex) + RENAMED_SUFFIX);
        out.writeByte(12);
        out.writeShort(poolCount);
        out.writeShort(descriptorIndex);
        out.writeByte(10);
        out.writeShort(thisClass);
        out.writeShort(poolCount + 1);

        out.write(data, poolEnd, methodsCountAt - poolEnd);
        out.writeShort(methodCount + 1);

        // The original method, now private and renamed
        out.write(data, methodsCountAt + 2, methodAt - methodsCountAt - 2);
        out.writeShort((access & ~0x0005) | 0x0002 | 0x1000);
        out.writeShort(poolCount);
        out.write(data, methodAt + 4, methodEnd - methodAt - 4);

        // The wrapper under the original name
        byte[] code = {
                0x2A, 0x59,                                             // aload_0, dup
                (byte) 0xB4, (byte) (offsetField >> 8), (byte) offsetField, // getfield offset
                0x06, 0x60,                                             // iconst_3, iadd
                0x10, -4, 0x7E,                                         // bipush -4, iand
                (byte) 0xB5, (byte) (offsetField >> 8), (byte) offsetField, // putfield offset
                0x2A, 0x2B, 0x2C,                                       // aload_0, aload_1, aload_2
                (byte) 0xB7, (byte) ((poolCount + 2) >> 8), (byte) (poolCount + 2), // invokespecial
                (byte) 0xB0                                             // areturn
        };
        out.writeShort(access);
        out.writeShort(nameIndex);
        out.writeShort(descriptorIndex);
        out.writeShort(1);
        out.writeShort(codeAttributeName());
        out.writeInt(12 + code.length);
        out.writeShort(3); // max stack
        out.writeShort(3); // max locals
        out.writeInt(code.length);
        out.write(code);
        out.writeShort(0); // exception table
        out.writeShort(0); // attributes

        out.write(data, methodEnd, data.length - methodEnd);
        return bytes.toByteArray();
    }

    private int codeAttributeName() throws IOException {
        for (int i = 1; i < pool.length; i++) {
            if (pool[i] != 0 && data[pool[i]] == 1 && "Code".equals(utf(i))) return i;
        }
        throw new IOException("No Code constant");
    }

    private boolean isOwnIntField(int index, int thisClass) throws IOException {
        if (!hasTag(index, 9)) return false;
        return className(u2At(pool[index] + 1)).equals(className(thisClass))
                && "I".equals(utf(u2At(pool[u2At(pool[index] + 3)] + 3)));
    }

    private boolean isIntListAdd(int index) throws IOException {
        if (!hasTag(index, 11)) return false;
        int nameAndType = pool[u2At(pool[index] + 3)];
        return INT_LIST.equals(className(u2At(pool[index] + 1)))
                && "add".equals(utf(u2At(nameAndType + 1)))
                && "(I)Z".equals(utf(u2At(nameAndType + 3)));
    }

    private boolean hasTag(int index, int tag) {
        return index > 0 && index < pool.length && pool[index] != 0 && data[pool[index]] == tag;
    }

    private String className(int index) throws IOException {
        return utf(u2At(pool[index] + 1));
    }

    private String utf(int index) throws IOException {
        int start = pool[index] + 1;
        return new DataInputStream(new ByteArrayInputStream(data, start, data.length - start)).readUTF();
    }

    private void skipMember() {
        position += 6;
        for (int attributes = u2(); attributes > 0; attributes--) {
            position += 2;
            int length = u4();
            position += length;
        }
    }

    private int u1() {
        return data[position++] & 0xFF;
    }

    private int u2() {
        int value = u2At(position);
        position += 2;
        return value;
    }

    private int u4() {
        return (u2() << 16) | u2();
    }

    private int u2At(int at) {
        return ((data[at] & 0xFF) << 8) | (data[at + 1] & 0xFF);
    }

    private static boolean contains(byte[] data, byte[] needle) {
        outer:
        for (int i = 0; i <= data.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (data[i + j] != needle[j]) continue outer;
            }
            return true;
        }
        return false;
    }
}
