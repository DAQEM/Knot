package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.server.ServerCommandEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {

    @Inject(
            method = "performCommand(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/ParseBox$Result;Ljava/lang/String;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void knot$onPerformCommand(CommandSourceStack executionContext, ParseBox.Result command, String commandString, CallbackInfo ci) {
        MutableObject<ParseBox.Result> resultsRef = new MutableObject<>(command);
        MutableObject<Throwable> exceptionRef = new MutableObject<>(null);

        EventResult result = ServerCommandEvent.PERFORM.invoker().onPerform(executionContext, commandString, resultsRef, exceptionRef);

        if (result.cancelsEvent()) {
            ci.cancel();
        }
    }
}
