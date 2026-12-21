package dev.pokesmells.requiem

import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.UuidArgument
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import java.util.function.Predicate

internal fun releaseBannedCommand(admin: Predicate<CommandSourceStack>, save: (MinecraftServer) -> Unit) =
    Commands.literal("release-banned").requires(admin)
        .then(Commands.argument("uuid", UuidArgument.uuid())
            .then(Commands.argument("lives", IntegerArgumentType.integer(1)).executes { context ->
                val server = context.source.server
                val id = UuidArgument.getUuid(context, "uuid")
                val data = RequiemData.get(server)
                if (!server.isDedicatedServer || server.playerList.getPlayer(id) != null ||
                    data.record(id).finalPolicy != FinalPolicy.BAN
                ) {
                    context.source.sendFailure(Component.translatable("requiem_cinematics.no_offline_ban"))
                    return@executes 0
                }
                data.update(id, PlayerRecord(IntegerArgumentType.getInteger(context, "lives"), introSeen = true))
                save(server)
                context.source.sendSuccess({ Component.translatable("requiem_cinematics.ban_cleared", id.toString()) }, true)
                1
            }))
