package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.server.ServerCommandEvent;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {

    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private void knot$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        MutableObject<ParseResults<CommandSourceStack>> resultsRef = new MutableObject<>(parseResults);
        MutableObject<Throwable> exceptionRef = new MutableObject<>(null);

        EventResult result = ServerCommandEvent.PERFORM.invoker().onPerform(parseResults.getContext().getSource(), command, resultsRef, exceptionRef);

        if (result.cancelsEvent()) {
            ci.cancel();
        }
    }
}
