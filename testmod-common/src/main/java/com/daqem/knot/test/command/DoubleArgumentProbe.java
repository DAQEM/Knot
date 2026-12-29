package com.daqem.knot.test.command;

import com.daqem.knot.Knot;
import com.daqem.knot.test.Test;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.SerializableArgument;

/** Minimal custom argument that doubles a parsed integer. */
public final class DoubleArgumentProbe implements SerializableArgument.ContextFree<Integer> {
    private static final DoubleArgumentProbe INSTANCE = new DoubleArgumentProbe();
    private static final Type<DoubleArgumentProbe> TYPE = Test.API.registerArgumentType(
            "twice", SerializableArgument.singletonType(INSTANCE));

    @Override public Integer parse(StringReader reader) throws CommandSyntaxException {
        return Math.multiplyExact(reader.readInt(), 2);
    }

    @Override public Type<DoubleArgumentProbe> type() {
        return TYPE;
    }

    public static void register() {
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("knot_twice")
                        .then(Commands.argument("value", INSTANCE.toBrigadier())
                                .executes(ctx -> ctx.getArgument("value", Integer.class)))));
    }
}
