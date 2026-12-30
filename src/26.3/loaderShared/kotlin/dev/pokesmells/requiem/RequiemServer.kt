package dev.pokesmells.requiem

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.NameAndId
import net.minecraft.server.players.UserBanListEntry
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.GameType
import java.util.Locale
import java.util.UUID

internal fun releaseLivesArgument() = IntegerArgumentType.integer(1)

object RequiemServer {
    private data class Delivery(val id: UUID, val due: Int)
    private val deliveries = mutableMapOf<UUID, Delivery>()
    private val limboJoins = mutableSetOf<UUID>()
    lateinit var send: (ServerPlayer, DeathView) -> Unit

    fun onDeath(player: ServerPlayer, source: DamageSource, lifetime: Int) {
        val server = player.level().server
        val data = RequiemData.get(server)
        val config = RequiemSettings.config
        val attacker = source.entity ?: if (config.creditRecentAttacker) player.killCredit else null
        val cause = when (attacker) {
            is Player -> DeathCause.PLAYER
            is Mob -> DeathCause.MOB
            else -> DeathCause.ENVIRONMENT
        }
        val current = data.record(player.uuid)
        val updated = config.rules().begin(
            player.uuid, player.gameProfile.name, cause, current,
            echo = DeathEcho.of(source.msgId, cause),
            previousGameMode = player.gameMode.gameModeForPlayer.name.lowercase(Locale.ROOT),
        )
        if (updated == current) return
        val remembered = if (config.rememberVisits) {
            updated.rememberDeath(lifetime, config.quickReturnSeconds.coerceIn(0, 86400) * 20,
                config.longLifeDays.coerceIn(1, 3650) * 24000)
        } else updated.copy(memory = VisitMemory())
        data.update(player.uuid, remembered)
        server.overworld().dataStorage.saveAndJoin()
    }

    fun allowVanillaRespawn(player: ServerPlayer): Boolean {
        val data = RequiemData.get(player.level().server)
        val record = data.record(player.uuid)
        val pending = record.pending ?: return true
        if (pending.respawnMode != RespawnMode.VANILLA || !pending.canReturn) return false
        data.update(player.uuid, record.decide(pending.id, Decision.RETURN))
        return true
    }

    fun isConfined(player: ServerPlayer): Boolean {
        val record = RequiemData.get(player.level().server).record(player.uuid)
        return record.finalPolicy == FinalPolicy.LIMBO || record.pending != null && player.isAlive
    }

    fun onJoin(player: ServerPlayer) {
        deliveries.remove(player.uuid)
        val data = RequiemData.get(player.level().server)
        val record = data.record(player.uuid)
        if (record.finalPolicy != null) {
            enforce(player, record.finalPolicy)
            if (record.finalPolicy == FinalPolicy.LIMBO) limboJoins.add(player.uuid)
        } else if (record.pending == null && !record.introSeen) {
            data.update(player.uuid, record.copy(introSeen = true))
            if (RequiemSettings.config.firstJoinCinematic) {
                send(player, DeathView(UUID.randomUUID(), -1, DeathCause.ENVIRONMENT, false, false, DeathPresentation.TRANSITION))
            }
        }
    }

    fun onDisconnect(player: ServerPlayer) {
        deliveries.remove(player.uuid)
        limboJoins.remove(player.uuid)
    }

    fun tick(player: ServerPlayer) {
        val data = RequiemData.get(player.level().server)
        val record = data.record(player.uuid)
        val policy = record.finalPolicy
        if (policy != null) {
            val active = if (player.isSpectator) player else enforce(player, policy)
            // The client play listener must be ready before receiving its restored screen.
            if (policy == FinalPolicy.LIMBO && active != null && active.tickCount >= 2 &&
                limboJoins.remove(player.uuid)
            ) {
                sendLimbo(active, active.uuid, DeathPresentation.LIMBO)
            }
            return
        }
        val pending = record.pending ?: return
        if (pending.respawnMode == RespawnMode.VANILLA && pending.canReturn && player.isDeadOrDying) return
        val time = player.level().server.tickCount
        val delivery = deliveries[player.uuid]
        if (delivery?.id != pending.id) {
            if (player.isAlive) player.setGameMode(GameType.SPECTATOR)
            val delay = when (pending.respawnMode) {
                RespawnMode.AUTOMATIC -> pending.automaticDelaySeconds * 20
                RespawnMode.INSTANT, RespawnMode.VANILLA -> 0
                RespawnMode.MANUAL -> -1
            }
            deliveries[player.uuid] = Delivery(pending.id, if (delay >= 0 && pending.canReturn) time + delay else -1)
            send(player, DeathView(pending.id, pending.lives ?: -1, pending.cause, pending.canFinalize, pending.deferredDecision,
                encounter = record.memory.encounter, echo = pending.echo,
                variation = if (record.memory.visits == 0) Math.floorMod(pending.id.hashCode(), 12)
                    else record.memory.variation))
            return
        }
        if (delivery.due >= 0 && time >= delivery.due) decide(player, DeathChoice(pending.id, Decision.RETURN))
    }

    fun decide(player: ServerPlayer, choice: DeathChoice) {
        val server = player.level().server
        val data = RequiemData.get(server)
        val record = data.record(player.uuid)
        val pending = record.pending ?: return
        if (pending.id != choice.transaction) return
        if (choice.decision == Decision.DEFER) {
            if (pending.deferredDecision) {
                server.overworld().dataStorage.saveAndJoin()
                player.connection.disconnect(Component.translatable("requiem_cinematics.deferred"))
            }
            return
        }
        val updated = record.decide(choice.transaction, choice.decision)
        if (updated == record) return
        data.update(player.uuid, updated)
        server.overworld().dataStorage.saveAndJoin()
        deliveries.remove(player.uuid)
        val policy = updated.finalPolicy
        if (policy != null) {
            enforce(player, policy)?.let {
                if (policy == FinalPolicy.LIMBO) sendLimbo(it, pending.id, DeathPresentation.LIMBO)
                else closeDecision(it, pending)
            }
            return
        }
        val active = respawnIfDead(player) ?: return
        if (active.isSpectator && !server.isHardcore) {
            val previousMode = pending.previousGameMode?.let(GameType::byName)
            active.setGameMode(previousMode ?: server.defaultGameType)
        }
        if (pending.respawnMode != RespawnMode.VANILLA) {
            send(active, DeathView(pending.id, -1, pending.cause, false, false, DeathPresentation.TRANSITION))
        }
    }

    private fun sendLimbo(player: ServerPlayer, transaction: UUID, presentation: DeathPresentation) {
        send(player, DeathView(transaction, -1, DeathCause.ENVIRONMENT, false, false, presentation))
    }

    private fun closeDecision(player: ServerPlayer, pending: PendingDeath) {
        send(player, DeathView(pending.id, -1, pending.cause, false, false, DeathPresentation.CLOSE))
    }

    private fun enforce(player: ServerPlayer, policy: FinalPolicy): ServerPlayer? {
        if (policy == FinalPolicy.BAN && player.level().server.isDedicatedServer) {
            val reason = "Final death in Requiem"
            player.level().server.playerList.bans.add(UserBanListEntry(NameAndId(player.gameProfile), null, "Requiem", null, reason))
            player.connection.disconnect(Component.literal(reason))
            return null
        }
        return respawnIfDead(player)?.also { it.setGameMode(GameType.SPECTATOR) }
    }

    private fun respawnIfDead(player: ServerPlayer): ServerPlayer? {
        if (player.isDeadOrDying) {
            player.connection.handleClientCommand(
                ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN),
            )
        }
        return player.level().server.playerList.getPlayer(player.uuid)
    }

    internal fun finishRelease(player: ServerPlayer, record: PlayerRecord, spectate: Boolean) {
        val server = player.level().server
        deliveries.remove(player.uuid)
        limboJoins.remove(player.uuid)
        server.overworld().dataStorage.saveAndJoin()
        val active = respawnIfDead(player) ?: return
        active.setGameMode(if (spectate) GameType.SPECTATOR else server.defaultGameType)
        record.pending?.let { closeDecision(active, it) }
        if (record.finalPolicy == FinalPolicy.LIMBO) {
            sendLimbo(active, active.uuid, DeathPresentation.LIMBO_EXIT)
        }
    }

    fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
        val lives = releaseLivesArgument()
        dispatcher.register(Commands.literal("requiem")
            .then(releaseBannedCommand(lives, Commands.hasPermission(Commands.LEVEL_ADMINS)) { it.overworld().dataStorage.saveAndJoin() })
            .then(Commands.literal("release").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("player", EntityArgument.player())
                    .then(Commands.argument("lives", lives).executes { context ->
                        val player = EntityArgument.getPlayer(context, "player")
                        val data = RequiemData.get(player.level().server)
                        val record = data.record(player.uuid)
                        data.update(player.uuid, record.release(IntegerArgumentType.getInteger(context, "lives")))
                        finishRelease(player, record, false)
                        1
                    }))))
    }
}
