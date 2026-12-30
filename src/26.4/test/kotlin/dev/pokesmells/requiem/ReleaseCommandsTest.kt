package dev.pokesmells.requiem

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import net.minecraft.commands.arguments.SerializableArgument
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ReleaseCommandsTest {
    @Test
    fun releaseLifeCountsArePositiveAndSerializableForCommandSuggestions() {
        val lives = releaseLivesArgument()
        SerializableArgument.castOrThrow(lives)
        assertEquals(1, lives.parse(StringReader("1")))
        assertFailsWith<CommandSyntaxException> { lives.parse(StringReader("0")) }
    }
}
