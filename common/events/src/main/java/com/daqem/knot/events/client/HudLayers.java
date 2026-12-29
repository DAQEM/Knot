package com.daqem.knot.events.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Client-only layers. Lower order draws first, with ties broken by identifier. Hidden with F1. */
public final class HudLayers {
    public enum Anchor { BEFORE_VANILLA, AFTER_VANILLA }
    private record Layer(Identifier id, Anchor anchor, int order, ClientHudEvent.Render renderer) {}
    private static volatile List<Layer> layers = List.of();

    private HudLayers() {}

    public static synchronized void register(Identifier id, Anchor anchor, int order, ClientHudEvent.Render renderer) {
        if (layers.stream().anyMatch(layer -> layer.id.equals(id))) throw new IllegalArgumentException("Duplicate HUD layer " + id);
        var next = new ArrayList<>(layers);
        next.add(new Layer(id, anchor, order, renderer));
        next.sort(Comparator.comparingInt(Layer::order).thenComparing(Layer::id));
        layers = List.copyOf(next);
    }

    public static synchronized void unregister(Identifier id) {
        layers = layers.stream().filter(layer -> !layer.id.equals(id)).toList();
    }

    public static void render(Anchor anchor, GuiGraphicsExtractor graphics) {
        if (Minecraft.getInstance().gui.hud.isHidden()) return;
        for (var layer : layers) {
            if (layer.anchor != anchor) continue;
            graphics.nextStratum();
            layer.renderer.onRenderHud(graphics, graphics.deltaTracker());
        }
    }
}
