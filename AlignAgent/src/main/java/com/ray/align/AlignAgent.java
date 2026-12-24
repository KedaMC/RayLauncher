package com.ray.align;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.ProtectionDomain;
import java.util.regex.Pattern;

/**
 * Rounds Minecraft's vertex attribute offsets up to 4 bytes; Mali drivers misread the unaligned line format.
 * Idea from <a href="https://github.com/artdeell/Aligner">Aligner</a> (MIT), as a mapping independent agent:
 * VertexFormat.Builder is found by shape, its add method is renamed and wrapped. No branches, no stack maps.
 */
public final class AlignAgent implements ClassFileTransformer {
    private static final String INT_LIST = "it/unimi/dsi/fastutil/ints/IntList";

    private final Instrumentation instrumentation;
    private byte[] data;
    private int[] pool;
    private int codeName;

    private AlignAgent(Instrumentation instrumentation) {
        this.instrumentation = instrumentation;
    }

    public static void premain(String args, Instrumentation instrumentation) {
        instrumentation.addTransformer(new AlignAgent(instrumentation));
    }

    @Override
    public synchronized byte[] transform(ClassLoader loader, String name, Class<?> redefined,
                                         ProtectionDomain domain, byte[] classfile) {
        // The builder is a nested class in every mapping, so most classes are rejected without being read
        if (loader == null || name == null || name.indexOf('$') < 0) return null;
        try {
            data = classfile;
            byte[] patched = mentions(INT_LIST) ? patch() : null;
            if (patched != null) {
                instrumentation.removeTransformer(this); // only one class to patch, no overhead afterwards
                System.out.println("[RayAlign] Aligned vertex attributes in " + name);
            }
            return patched;
        } catch (Throwable t) {
            System.out.println("[RayAlign] Failed to patch " + name + ": " + t);
            return null;
        }
    }

    private byte[] patch() throws IOException {
        ByteBuffer in = ByteBuffer.wrap(data);
        in.position(8);
        int poolCount = u2(in);
        pool = new int[poolCount];
        for (int i = 1; i < poolCount; i++) {
            pool[i] = in.position();
            int tag = in.get();
            if (tag == 1) skip(in, u2(in));
            else if (tag == 5 || tag == 6) { skip(in, 8); i++; }
            else if (tag == 15) skip(in, 3);
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) skip(in, 2);
            else skip(in, 4);
        }
        int poolEnd = in.position();

        skip(in, 2); // access flags
        int thisClass = u2(in);
        skip(in, 2); // super class
        skip(in, u2(in) * 2); // interfaces
        for (int i = u2(in); i > 0; i--) {
            skip(in, 6);
            skipAttributes(in);
        }

        String signature = "\\(Ljava/lang/String;L[^;]+;\\)L" + Pattern.quote(utf(at(pool[thisClass] + 1))) + ";";
        int methodsAt = in.position();
        int methodCount = u2(in);
        for (int i = 0; i < methodCount; i++) {
            int start = in.position();
            int access = u2(in), name = u2(in), descriptor = u2(in);
            skipAttributes(in);
            if ((access & 0x0008) != 0 || !utf(descriptor).matches(signature)) continue; // not static
            int field = offsetField(start, thisClass);
            if (field == 0) continue;
            int end = in.position();

            ByteArrayOutputStream bytes = new ByteArrayOutputStream(data.length + 128);
            DataOutputStream out = new DataOutputStream(bytes);
            // Three new constants: the original method's new name, its NameAndType and Methodref
            out.write(data, 0, 8);
            out.writeShort(poolCount + 3);
            out.write(data, 10, poolEnd - 10);
            out.writeByte(1);
            out.writeUTF(utf(name) + "$rayUnaligned");
            out.writeByte(12);
            out.writeShort(poolCount);
            out.writeShort(descriptor);
            out.writeByte(10);
            out.writeShort(thisClass);
            out.writeShort(poolCount + 1);

            out.write(data, poolEnd, methodsAt - poolEnd);
            out.writeShort(methodCount + 1);
            // The original method, now private, synthetic and renamed
            out.write(data, methodsAt + 2, start - methodsAt - 2);
            out.writeShort((access & ~0x0005) | 0x1002);
            out.writeShort(poolCount);
            out.write(data, start + 4, end - start - 4);

            // The wrapper under the original name: offset = (offset + 3) & -4, then call the original
            byte[] code = {
                    0x2A, 0x59, (byte) 0xB4, (byte) (field >> 8), (byte) field,
                    0x06, 0x60, 0x10, -4, 0x7E, (byte) 0xB5, (byte) (field >> 8), (byte) field,
                    0x2A, 0x2B, 0x2C, (byte) 0xB7, (byte) ((poolCount + 2) >> 8), (byte) (poolCount + 2), (byte) 0xB0
            };
            out.writeShort(access);
            out.writeShort(name);
            out.writeShort(descriptor);
            out.writeShort(1); // one attribute: Code
            out.writeShort(codeName);
            out.writeInt(12 + code.length);
            out.writeInt(0x00030003); // max stack, max locals
            out.writeInt(code.length);
            out.write(code);
            out.writeInt(0); // no exception table, no attributes

            out.write(data, end, data.length - end);
            return bytes.toByteArray();
        }
        return null;
    }

    /** @return the Fieldref of the int offset field if the method also calls IntList.add(int), otherwise 0 */
    private int offsetField(int method, int thisClass) {
        ByteBuffer in = ByteBuffer.wrap(data);
        in.position(method + 6);
        int field = 0;
        boolean adds = false;
        for (int i = u2(in); i > 0; i--) {
            int name = u2(in);
            int length = in.getInt();
            int next = in.position() + length;
            if ("Code".equals(utf(name))) {
                codeName = name;
                // skip max stack, max locals and code length
                for (int pc = in.position() + 8; pc < next - 2; pc++) {
                    int opcode = data[pc] & 0xFF;
                    if (opcode != 0xB4 && opcode != 0xB9) continue; // getfield, invokeinterface
                    int ref = at(pc + 1);
                    if (opcode == 0xB4 && isRef(ref, 9, "I") && at(pool[ref] + 1) == thisClass) field = ref;
                    if (opcode == 0xB9 && isRef(ref, 11, "(I)Z")
                            && INT_LIST.equals(utf(at(pool[at(pool[ref] + 1)] + 1)))) adds = true;
                }
            }
            in.position(next);
        }
        return adds ? field : 0;
    }

    private boolean isRef(int index, int tag, String descriptor) {
        if (index <= 0 || index >= pool.length || pool[index] == 0 || data[pool[index]] != tag) return false;
        return descriptor.equals(utf(at(pool[at(pool[index] + 3)] + 3)));
    }

    private String utf(int index) {
        return new String(data, pool[index] + 3, at(pool[index] + 1), StandardCharsets.UTF_8);
    }

    private int at(int offset) {
        return ((data[offset] & 0xFF) << 8) | (data[offset + 1] & 0xFF);
    }

    private boolean mentions(String text) {
        byte[] needle = text.getBytes(StandardCharsets.US_ASCII);
        outer:
        for (int i = 0; i <= data.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (data[i + j] != needle[j]) continue outer;
            }
            return true;
        }
        return false;
    }

    private static int u2(ByteBuffer in) {
        return in.getShort() & 0xFFFF;
    }

    private static void skip(ByteBuffer in, int bytes) {
        in.position(in.position() + bytes);
    }

    private static void skipAttributes(ByteBuffer in) {
        for (int i = u2(in); i > 0; i--) {
            skip(in, 2);
            skip(in, in.getInt());
        }
    }
}
