package com.daqem.knot.test.client;

import com.daqem.knot.Knot;
import com.daqem.knot.client.Toasts;
import com.daqem.knot.events.client.HudLayers;
import com.daqem.knot.registry.mixin.KeyCategoryAccessor;
import com.daqem.knot.test.Test;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public final class ClientFeatures {
    private static KeyMapping.Category category;
    private static int stage;
    private static boolean ordered;

    public static void init() {
        var id = Test.API.getId("example");
        category = Knot.KEY_MAPPING_REGISTRY.registerCategory(id);
        Knot.KEY_MAPPING_REGISTRY.register(new KeyMapping("key.knot_test.one", -1, category));
        Knot.KEY_MAPPING_REGISTRY.register(new KeyMapping("key.knot_test.two", -1, Knot.KEY_MAPPING_REGISTRY.registerCategory(id)));
        HudLayers.register(Test.API.getId("last"), HudLayers.Anchor.AFTER_VANILLA, 20, (g, d) -> ordered = stage == 2);
        HudLayers.register(Test.API.getId("first"), HudLayers.Anchor.BEFORE_VANILLA, 0, (g, d) -> stage = 1);
        HudLayers.register(Test.API.getId("middle"), HudLayers.Anchor.AFTER_VANILLA, 10, (g, d) -> stage = stage == 1 ? 2 : 0);
    }

    public static String probe() {
        var toast = Toasts.show(Component.translatable("key.category.knot_test.example"), Component.translatable("key.knot_test.one"));
        toast.showOrUpdate(category.label(), Component.translatable("key.knot_test.two"));
        long categories = KeyCategoryAccessor.knot$categories().stream().filter(category::equals).count();
        return "ordered=" + ordered + " categories=" + categories + " toast=" + toast.isQueuedOrVisible();
    }
}
