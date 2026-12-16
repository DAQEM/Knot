package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientRawInputEvent;
import com.daqem.knot.events.client.ClientScreenInputEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The game calls the screen from within a lambda, so most of these hooks wrap the call that runs the lambda instead.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow @Final private Minecraft minecraft;

    @Shadow private int activeButton;

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void knot$onRawMouseClicked(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (window == this.minecraft.getWindow().getWindow()) {
            if (ClientRawInputEvent.MOUSE_CLICKED_PRE.invoker().onMouseClicked(minecraft, button, action, modifiers).cancelsEvent()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "onPress", at = @At("RETURN"))
    private void knot$onRawMouseClickedPost(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (window == this.minecraft.getWindow().getWindow()) {
            ClientRawInputEvent.MOUSE_CLICKED_POST.invoker().onMouseClicked(minecraft, button, action, modifiers);
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void knot$onRawMouseScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        if (windowPointer == this.minecraft.getWindow().getWindow()) {
            if (ClientRawInputEvent.MOUSE_SCROLLED.invoker().onMouseScrolled(minecraft, xOffset, yOffset).cancelsEvent()) {
                ci.cancel();
            }
        }
    }

    @WrapOperation(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V", ordinal = 0))
    private void knot$onScreenMouseClicked(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int button, @Local(ordinal = 0) double mouseX, @Local(ordinal = 1) double mouseY, @Local boolean[] handled) {
        Screen screen = this.minecraft.screen;
        if (ClientScreenInputEvent.MOUSE_CLICKED_PRE.invoker().onMouseClicked(minecraft, screen, mouseX, mouseY, button).cancelsEvent()) {
            handled[0] = true;
            return;
        }
        original.call(action, errorDescription, screenName);
        ClientScreenInputEvent.MOUSE_CLICKED_POST.invoker().onMouseClicked(minecraft, screen, mouseX, mouseY, button);
    }

    @WrapOperation(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V", ordinal = 1))
    private void knot$onScreenMouseReleased(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int button, @Local(ordinal = 0) double mouseX, @Local(ordinal = 1) double mouseY, @Local boolean[] handled) {
        Screen screen = this.minecraft.screen;
        if (ClientScreenInputEvent.MOUSE_RELEASED_PRE.invoker().onMouseReleased(minecraft, screen, mouseX, mouseY, button).cancelsEvent()) {
            handled[0] = true;
            return;
        }
        original.call(action, errorDescription, screenName);
        ClientScreenInputEvent.MOUSE_RELEASED_POST.invoker().onMouseReleased(minecraft, screen, mouseX, mouseY, button);
    }

    /**
     * This version only passes the vertical scroll to the screen, so the horizontal one is calculated the same way as the game does.
     */
    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDD)Z"))
    private boolean knot$onScreenMouseScrolled(Screen screen, double mouseX, double mouseY, double scrollY, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) double xOffset) {
        double scrollX = (this.minecraft.options.discreteMouseScroll().get() ? Math.signum(xOffset) : xOffset) * this.minecraft.options.mouseWheelSensitivity().get();
        if (ClientScreenInputEvent.MOUSE_SCROLLED_PRE.invoker().onMouseScrolled(minecraft, screen, mouseX, mouseY, scrollX, scrollY).cancelsEvent()) return true;
        boolean result = original.call(screen, mouseX, mouseY, scrollY);
        ClientScreenInputEvent.MOUSE_SCROLLED_POST.invoker().onMouseScrolled(minecraft, screen, mouseX, mouseY, scrollX, scrollY);
        return result;
    }

    /**
     * The first wrapped call in this method reports the mouse movement, the second one the dragging.
     */
    @WrapOperation(method = "onMove", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;wrapScreenError(Ljava/lang/Runnable;Ljava/lang/String;Ljava/lang/String;)V", ordinal = 1))
    private void knot$onScreenMouseDragged(Runnable action, String errorDescription, String screenName, Operation<Void> original, @Local(ordinal = 2) double mouseX, @Local(ordinal = 3) double mouseY, @Local(ordinal = 4) double dragX, @Local(ordinal = 5) double dragY) {
        Screen screen = this.minecraft.screen;
        int button = this.activeButton;
        if (ClientScreenInputEvent.MOUSE_DRAGGED_PRE.invoker().onMouseDragged(minecraft, screen, mouseX, mouseY, button, dragX, dragY).cancelsEvent()) return;
        original.call(action, errorDescription, screenName);
        ClientScreenInputEvent.MOUSE_DRAGGED_POST.invoker().onMouseDragged(minecraft, screen, mouseX, mouseY, button, dragX, dragY);
    }
}
