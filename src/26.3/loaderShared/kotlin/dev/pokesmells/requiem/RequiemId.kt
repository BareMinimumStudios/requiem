package dev.pokesmells.requiem

import net.minecraft.resources.Identifier

fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
