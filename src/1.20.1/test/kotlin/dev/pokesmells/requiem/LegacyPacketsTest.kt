package dev.pokesmells.requiem

import io.netty.buffer.Unpooled
import net.minecraft.network.FriendlyByteBuf
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class LegacyPacketsTest {
    private val transaction = UUID.fromString("ad57b419-792b-4186-bc96-f59aba92188c")

    @Test
    fun bothLoadersPreserveThePresentationAndLifeBalance() {
        for (presentation in DeathPresentation.entries) {
            for (lives in listOf(-1, 0, 3, 256)) {
                val view = DeathView(
                    transaction, lives, DeathCause.PLAYER, canFinalize = true, canDefer = false,
                    presentation, Encounter.LIMBO, 512, DeathEcho.FALL,
                )
                roundTrip(view, DeathView::write, DeathView::read)
            }
        }
    }

    @Test
    fun everyDecisionRetainsItsTransaction() {
        for (decision in Decision.entries) {
            roundTrip(DeathChoice(transaction, decision), DeathChoice::write, DeathChoice::read)
        }
    }

    private fun <T> roundTrip(value: T, write: (T, FriendlyByteBuf) -> Unit, read: (FriendlyByteBuf) -> T) {
        val buf = FriendlyByteBuf(Unpooled.buffer())
        try {
            write(value, buf)
            assertEquals(value, read(buf))
            assertEquals(0, buf.readableBytes())
        } finally {
            buf.release()
        }
    }
}
