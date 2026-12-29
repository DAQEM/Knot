package com.daqem.knot.test.event;

import com.daqem.knot.Knot;
import com.daqem.knot.api.data.PlayerAttachment;
import com.daqem.knot.api.data.WorldData;
import com.daqem.knot.test.Test;
import com.mojang.serialization.Codec;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public final class DataProbe {
    private static final WorldData<UUID> OWNER = new WorldData<>(Test.API.getId("owner"), UUIDUtil.CODEC, UUID::randomUUID);
    private static final PlayerAttachment<Integer> SCORE = new PlayerAttachment<>(Test.API.getId("score"), Codec.INT, () -> 0);

    public static void register() {
        Knot.Events.Server.LIFECYCLE_STOPPING.register(server -> {
            var id = OWNER.get(server);
            if (SCORE.find(server, id).isPresent()) SCORE.update(server, id, score -> score + 1);
        });
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("knot_data")
                        .then(Commands.literal("init").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                            var server = ctx.getSource().getServer();
                            var player = EntityArgument.getPlayer(ctx, "player");
                            OWNER.set(server, player.getUUID());
                            SCORE.set(server, player.getUUID(), 10);
                            return OWNER.isDirty(server) ? SCORE.get(player) : -1;
                        })))
                        .then(Commands.literal("offline").executes(ctx -> {
                            var server = ctx.getSource().getServer();
                            var id = OWNER.get(server);
                            if (server.getPlayerList().getPlayer(id) != null) return -1;
                            return SCORE.update(server, id, score -> score + 7);
                        }))
                        .then(Commands.literal("read").executes(ctx -> {
                            var server = ctx.getSource().getServer();
                            return SCORE.find(server, OWNER.get(server)).orElse(-1);
                        }))));
    }
}
