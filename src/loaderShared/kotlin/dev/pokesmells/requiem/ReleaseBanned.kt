package dev.pokesmells.requiem

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.UuidArgument
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import java.util.function.Predicate

internal fun releaseBannedCommand(
    lives: ArgumentType<Int>,
    admin: Predicate<CommandSourceStack>,
    save: (MinecraftServer) -> Unit,
) =
    Commands.literal("release-banned").requires(admin)
        .then(Commands.argument("uuid", UuidArgument.uuid())
            .then(Commands.argument("lives", lives).executes { context ->
                val server = context.source.server
                val id = UuidArgument.getUuid(context, "uuid")
                val data = RequiemData.get(server)
                if (!server.isDedicatedServer || server.playerList.getPlayer(id) != null ||
                    data.record(id).finalPolicy != FinalPolicy.BAN
                ) {
                    context.source.sendFailure(Component.translatable("requiem_cinematics.no_offline_ban"))
                    return@executes 0
                }
                data.update(id, data.record(id).release(IntegerArgumentType.getInteger(context, "lives")))
                save(server)
                context.source.sendSuccess({ Component.translatable("requiem_cinematics.ban_cleared", id.toString()) }, true)
                1
            }))
