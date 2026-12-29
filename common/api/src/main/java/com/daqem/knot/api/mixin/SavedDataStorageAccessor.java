package com.daqem.knot.api.mixin;

import net.minecraft.world.level.storage.SavedDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SavedDataStorage.class)
public interface SavedDataStorageAccessor {
    @Accessor("closed")
    boolean knot$isClosed();
}
