package com.daqem.knot.events.mixin.server;

import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.storage.LevelVersion;
import com.daqem.knot.events.server.ServerLevelDataEvent;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PrimaryLevelData.class)
public abstract class PrimaryLevelDataMixin {

    @Inject(method = "parse", at = @At("RETURN"))
    private static <T> void knot$onParse(Dynamic<T> input, DataFixer dataFixer, int playerDataVersion, @Nullable CompoundTag loadedPlayerTag, LevelSettings settings, LevelVersion levelVersion, PrimaryLevelData.SpecialWorldProperty specialWorldProperty, WorldOptions worldOptions, Lifecycle worldGenSettingsLifecycle, CallbackInfoReturnable<PrimaryLevelData> cir) {
        if (cir.getReturnValue() != null) {
            ServerLevelDataEvent.LOAD.invoker().onLoad(cir.getReturnValue(), input);
        }
    }

    @Inject(method = "setTagData", at = @At("HEAD"))
    private void knot$onSetTagData(RegistryAccess registry, CompoundTag tag, @Nullable CompoundTag playerTag, CallbackInfo ci) {
        ServerLevelDataEvent.SAVE.invoker().onSave((PrimaryLevelData) (Object) this, registry, tag);
    }
}
