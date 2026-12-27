package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.mojang.serialization.Dynamic;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.PrimaryLevelData;

public interface ServerLevelDataEvent {

    Event<Load> LOAD = EventFactory.createLoop(Load.class);
    Event<Save> SAVE = EventFactory.createLoop(Save.class);

    interface Load {
        void onLoad(PrimaryLevelData levelData, Dynamic<?> input);
    }

    interface Save {
        void onSave(PrimaryLevelData levelData, RegistryAccess registryAccess, CompoundTag tag);
    }
}
