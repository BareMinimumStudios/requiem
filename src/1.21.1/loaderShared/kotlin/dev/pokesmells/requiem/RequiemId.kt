package dev.pokesmells.requiem

import net.minecraft.resources.ResourceLocation

fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
