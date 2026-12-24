package com.ray.align;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Empty on purpose: it only makes Mixin hand the builder to {@link AlignPlugin}. */
@Pseudo
@Mixin(targets = "com.mojang.blaze3d.vertex.VertexFormat$Builder", remap = false)
abstract class VertexFormatBuilderMixin {
}
