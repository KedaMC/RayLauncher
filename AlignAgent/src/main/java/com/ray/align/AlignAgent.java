package com.ray.align;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;

/**
 * Aligns Minecraft's vertex attributes to 4 bytes. Since 1.21.11 the line format has an unaligned
 * attribute, which some native GLES drivers misread (lines stretched into the sky).
 * Idea from <a href="https://github.com/artdeell/Aligner">Aligner</a> (MIT), done as a Java agent so
 * it does not depend on a mod loader or on the obfuscation mappings.
 */
public final class AlignAgent implements ClassFileTransformer {
    public static void premain(String args, Instrumentation instrumentation) {
        instrumentation.addTransformer(new AlignAgent());
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        try {
            byte[] patched = VertexBuilderPatcher.patch(classfileBuffer);
            if (patched != null) System.out.println("[RayAlign] Aligned vertex attributes in " + className);
            return patched;
        } catch (Throwable t) {
            System.out.println("[RayAlign] Failed to patch " + className + ": " + t);
            return null;
        }
    }
}
