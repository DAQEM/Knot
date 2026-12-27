package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientScreenEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow
    private @Nullable Screen screen;

    /**
     * The local also has to change, as the game initializes that screen after it has set the field.
     */
    @WrapOperation(method = "setScreen", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Gui;screen:Lnet/minecraft/client/gui/screens/Screen;", opcode = 181))
    private void knot$wrapScreenChange(Gui instance, Screen newScreen, Operation<Void> original, @Local(argsOnly = true) LocalRef<Screen> screenRef, @Share("alreadyOpened") LocalBooleanRef alreadyOpened) {
        Screen currentScreen = this.screen;
        MutableObject<Screen> screenWrapper = new MutableObject<>(newScreen);

        boolean cancelled = ClientScreenEvent.BEFORE_OPEN.invoker().onBeforeOpen(currentScreen, screenWrapper).cancelsEvent();
        boolean changedByListener = this.screen != currentScreen;

        if (cancelled) {
            alreadyOpened.set(changedByListener);
            screenRef.set(this.screen);
            return;
        }

        if (changedByListener && this.screen != null) {
            this.screen.removed();
        }

        screenRef.set(screenWrapper.get());
        original.call(instance, screenWrapper.get());
    }

    /**
     * A listener that cancels the event and calls {@link Gui#setScreen(Screen)} itself has already initialized its screen.
     */
    @Inject(
            method = "setScreen",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Gui;screen:Lnet/minecraft/client/gui/screens/Screen;", opcode = 181, shift = At.Shift.AFTER),
            cancellable = true
    )
    private void knot$skipSecondInit(CallbackInfo ci, @Share("alreadyOpened") LocalBooleanRef alreadyOpened) {
        if (alreadyOpened.get()) {
            ci.cancel();
        }
    }
}