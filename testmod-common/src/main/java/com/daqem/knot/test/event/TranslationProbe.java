package com.daqem.knot.test.event;

import com.daqem.knot.Knot;
import com.daqem.knot.test.Test;
import com.daqem.knot.translation.ServerTranslations;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;

import java.util.Map;

/** A server translation source whose text {@code /knot_translation <text>} replaces ({@code -} removes it). */
public final class TranslationProbe {
    public static final String KEY = "knot_test.synced";
    private static volatile Map<String, Map<String, String>> translations = Map.of("en_us", Map.of(KEY, "Initial"));

    private TranslationProbe() {}

    public static void register() {
        ServerTranslations.register(Test.API.getId("synced"), () -> translations);
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("knot_translation")
                        .then(Commands.argument("text", StringArgument.greedyString()).executes(ctx -> {
                            String text = StringArgument.getString(ctx, "text");
                            translations = text.equals("-") ? Map.of() : Map.of("en_us", Map.of(KEY, text));
                            ServerTranslations.refresh(ctx.getSource().getServer());
                            ctx.getSource().sendSuccess(() -> Component.literal("text=" + text), false);
                            return 1;
                        }))));
    }
}
