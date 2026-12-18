package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientRawInputEvent;
import com.daqem.knot.events.client.ClientScreenInputEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The game calls the screen from within a lambda, so these hooks wrap the call that runs the lambda instead.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

    @Shadow @Final private Minecraft minecraft;

    /**
     * Intercepts the raw key press right at the beginning of the handler.
     */
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void knot$onRawKeyPress(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (windowPointer == this.minecraft.getWindow().getWindow()) {
            if (ClientRawInputEvent.KEY_PRESSED.invoker().onKeyPressed(minecraft, key, scanCode, action, modifiers).cancelsEvent()) {
                ci.cancel();
            }
        }
    }

    /**
     * Wraps the screen's key pressed and key released logic.
     */
    @WrapOperation(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V"))
    private void knot$onScreenKey(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int key, @Local(argsOnly = true, ordinal = 1) int scanCode, @Local(argsOnly = true, ordinal = 2) int keyAction, @Local(argsOnly = true, ordinal = 3) int modifiers, @Local boolean[] handled) {
        Screen screen = this.minecraft.screen;
        if (keyAction == GLFW.GLFW_RELEASE) {
            if (ClientScreenInputEvent.KEY_RELEASED_PRE.invoker().onKeyReleased(minecraft, screen, key, scanCode, modifiers).cancelsEvent()) {
                handled[0] = true;
                return;
            }
            original.call(action, errorDescription, screenName);
            ClientScreenInputEvent.KEY_RELEASED_POST.invoker().onKeyReleased(minecraft, screen, key, scanCode, modifiers);
        } else {
            if (ClientScreenInputEvent.KEY_PRESSED_PRE.invoker().onKeyPressed(minecraft, screen, key, scanCode, modifiers).cancelsEvent()) {
                handled[0] = true;
                return;
            }
            original.call(action, errorDescription, screenName);
            ClientScreenInputEvent.KEY_PRESSED_POST.invoker().onKeyPressed(minecraft, screen, key, scanCode, modifiers);
        }
    }

    /**
     * Wraps the screen's char typed logic.
     */
    @WrapOperation(method = "charTyped", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V", ordinal = 0))
    private void knot$onScreenCharTyped(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int codePoint) {
        this.knot$typeChar((char) codePoint, () -> original.call(action, errorDescription, screenName));
    }

    /**
     * Code points outside the basic plane are typed as two separate chars.
     */
    @WrapOperation(method = "charTyped", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V", ordinal = 1))
    private void knot$onScreenSurrogateTyped(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local char surrogate) {
        this.knot$typeChar(surrogate, () -> original.call(action, errorDescription, screenName));
    }

    @Unique
    private void knot$typeChar(char character, Runnable original) {
        Screen screen = this.minecraft.screen;
        if (ClientScreenInputEvent.CHAR_TYPED_PRE.invoker().onCharTyped(minecraft, screen, character).cancelsEvent()) return;
        original.run();
        ClientScreenInputEvent.CHAR_TYPED_POST.invoker().onCharTyped(minecraft, screen, character);
    }
}
