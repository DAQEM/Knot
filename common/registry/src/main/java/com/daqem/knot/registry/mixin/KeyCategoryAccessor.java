package com.daqem.knot.registry.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(KeyMapping.Category.class)
public interface KeyCategoryAccessor {
    @Accessor("SORT_ORDER")
    static List<KeyMapping.Category> knot$categories() {
        throw new AssertionError();
    }
}
