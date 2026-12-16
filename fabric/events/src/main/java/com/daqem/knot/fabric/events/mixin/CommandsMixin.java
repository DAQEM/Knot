package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.server.ServerCommandEvent;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Commands.class)
public abstract class CommandsMixin {

    @Inject(
            method = "performCommand",
            at = @At("HEAD"),
            cancellable = true
    )
    private void knot$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfoReturnable<Integer> cir) {
        MutableObject<ParseResults<CommandSourceStack>> resultsRef = new MutableObject<>(parseResults);
        MutableObject<Throwable> exceptionRef = new MutableObject<>(null);

        EventResult result = ServerCommandEvent.PERFORM.invoker().onPerform(resultsRef, exceptionRef);

        if (result.cancelsEvent()) {
            cir.setReturnValue(0);
        }
    }
}