package com.ray.align;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Rounds vertex attribute offsets up to 4 bytes before VertexFormat.Builder records them.
 * The method and field are found by shape, their names are not the same in every mapping.
 */
public final class AlignPlugin implements IMixinConfigPlugin {
    @Override
    public void preApply(String targetClassName, ClassNode target, String mixinClassName, IMixinInfo mixinInfo) {
        for (MethodNode method : target.methods) {
            if ((method.access & Opcodes.ACC_STATIC) != 0
                    || !method.desc.startsWith("(Ljava/lang/String;")
                    || !method.desc.endsWith(")L" + target.name + ";")) continue;
            String offset = null;
            boolean records = false;
            for (AbstractInsnNode insn : method.instructions) {
                if (insn.getOpcode() == Opcodes.GETFIELD && insn instanceof FieldInsnNode field
                        && field.owner.equals(target.name) && field.desc.equals("I")) {
                    offset = field.name;
                }
                if (insn instanceof MethodInsnNode call && call.name.equals("add") && call.desc.equals("(I)Z")
                        && call.owner.equals("it/unimi/dsi/fastutil/ints/IntList")) {
                    records = true;
                }
            }
            if (offset == null || !records) continue;

            // this.offset = (this.offset + 3) & -4
            InsnList align = new InsnList();
            align.add(new VarInsnNode(Opcodes.ALOAD, 0));
            align.add(new InsnNode(Opcodes.DUP));
            align.add(new FieldInsnNode(Opcodes.GETFIELD, target.name, offset, "I"));
            align.add(new InsnNode(Opcodes.ICONST_3));
            align.add(new InsnNode(Opcodes.IADD));
            align.add(new IntInsnNode(Opcodes.BIPUSH, -4));
            align.add(new InsnNode(Opcodes.IAND));
            align.add(new FieldInsnNode(Opcodes.PUTFIELD, target.name, offset, "I"));
            method.instructions.insert(align);
            method.maxStack = Math.max(method.maxStack, 3);
            System.out.println("[RayAlign] Aligned vertex attributes");
            return;
        }
        System.out.println("[RayAlign] Vertex format builder has an unknown layout, nothing changed");
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void postApply(String targetClassName, ClassNode target, String mixinClassName, IMixinInfo mixinInfo) {}
}
