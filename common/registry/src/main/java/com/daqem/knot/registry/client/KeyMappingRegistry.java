package com.daqem.knot.registry.client;

import com.daqem.knot.registry.mixin.KeyCategoryAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public interface KeyMappingRegistry {
    /** Register a mapping only. Consumers already registering their own categories may continue doing so. */
    void register(KeyMapping mapping);

    /** During client init, create or reuse a category. Use the returned value for all mappings sharing this id. */
    default KeyMapping.Category registerCategory(Identifier id) {
        return KeyCategoryAccessor.knot$categories().stream().filter(c -> c.id().equals(id)).findFirst()
                .orElseGet(() -> KeyMapping.Category.register(id));
    }
}
