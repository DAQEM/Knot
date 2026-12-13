package com.daqem.knot.test.command;

import com.daqem.knot.Knot;
import com.daqem.knot.test.Test;
import com.daqem.knot.test.permission.TestPermissionManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Commands that are restricted by permission nodes, and commands to control the fake permission manager.
 */
public final class TestPermissionCommands {

    private static final AtomicInteger RUNS = new AtomicInteger();
    private static final AtomicBoolean REGISTER_LATE_COMMAND = new AtomicBoolean(false);
    private static final Command<CommandSourceStack> RUN = ctx -> RUNS.incrementAndGet();

    private TestPermissionCommands() {
    }

    public static void register() {
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("knot_perm_everyone")
                    .requires(Test.API.requirePermission("command.everyone", PermissionLevel.ALL))
                    .executes(RUN)
                    .then(Commands.argument("player", EntityArgument.player())
                            .requires(Test.API.requirePermission("command.everyone.other"))
                            .executes(RUN)));
            dispatcher.register(Commands.literal("knot_perm_operator")
                    .requires(Test.API.requirePermission("command.operator"))
                    .executes(RUN));
            dispatcher.register(Commands.literal("knot_perm_full_node")
                    .requires(Knot.PERMISSIONS.require("knot_test.command.full_node", PermissionLevel.ADMINS))
                    .executes(RUN));
            dispatcher.register(Commands.literal("knot_perm_full_node_default")
                    .requires(Knot.PERMISSIONS.require("knot_test.command.full_node_default"))
                    .executes(RUN));
            if (REGISTER_LATE_COMMAND.get()) {
                dispatcher.register(Commands.literal("knot_perm_late")
                        .requires(Test.API.requirePermission("command.late"))
                        .executes(RUN));
            }
            dispatcher.register(Commands.literal("knot_perm")
                    .then(Commands.literal("runs")
                            .executes(ctx -> RUNS.get()))
                    .then(Commands.literal("register_late_command")
                            .executes(ctx -> {
                                REGISTER_LATE_COMMAND.set(true);
                                return 1;
                            }))
                    .then(Commands.literal("report")
                            .executes(ctx -> {
                                String report = ctx.getSource().getServer().getCommands().suggestionBox().dumpReport().toString();
                                int index = report.indexOf("knot_test.command.everyone\"");
                                ctx.getSource().sendSuccess(() -> Component.literal(index < 0
                                        ? "missing"
                                        : report.substring(Math.max(0, index - 120), Math.min(report.length(), index + 80))), false);
                                return index < 0 ? 0 : 1;
                            }))
                    .then(Commands.literal("set")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument("node", StringArgument.word())
                                            .then(decision("allow"))
                                            .then(decision("deny"))
                                            .then(decision("unset"))))));
        });
    }

    private static LiteralArgumentBuilder<CommandSourceStack> decision(String decision) {
        return Commands.literal(decision).executes(ctx -> {
            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
            String node = StringArgument.getString(ctx, "node");
            if (decision.equals("unset")) {
                TestPermissionManager.unset(player.getUUID(), node);
            } else {
                TestPermissionManager.set(player.getUUID(), node, decision.equals("allow"));
            }
            ctx.getSource().getServer().getPlayerList().sendPlayerPermissionLevel(player);
            return 1;
        });
    }
}
