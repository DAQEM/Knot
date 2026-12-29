package com.daqem.knot.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** Client-thread toast handle. Reusing the handle updates the visible notification. */
public final class Toasts {
    private final SystemToast.SystemToastId token;

    public Toasts(long durationMillis) {
        if (durationMillis <= 0) throw new IllegalArgumentException("Toast duration must be positive");
        token = new SystemToast.SystemToastId(durationMillis);
    }

    public static Toasts show(Component title, Component message) {
        var toast = new Toasts(5000);
        toast.showOrUpdate(title, message);
        return toast;
    }

    public void showOrUpdate(Component title, Component message) {
        SystemToast.addOrUpdate(Minecraft.getInstance().gui.toastManager(), token, title, message);
    }

    public void hide() {
        SystemToast.forceHide(Minecraft.getInstance().gui.toastManager(), token);
    }

    public boolean isQueuedOrVisible() {
        return Minecraft.getInstance().gui.toastManager().getToast(SystemToast.class, token) != null;
    }
}
