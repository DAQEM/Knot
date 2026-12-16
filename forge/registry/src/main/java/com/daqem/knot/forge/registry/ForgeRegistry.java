package com.daqem.knot.forge.registry;

import com.daqem.knot.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ForgeRegistry<T> implements com.daqem.knot.registry.Registry<T> {

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modId;
    private final Map<ResourceLocation, ForgeRegistryEntry<T>> entries = new LinkedHashMap<>();

    public ForgeRegistry(Registry<T> registry, String modId) {
        this.registryKey = registry.key();
        this.modId = modId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends T> RegistryEntry<I> register(String name, Supplier<I> factory) {
        ResourceLocation id = new ResourceLocation(modId, name);
        ResourceKey<? extends Registry<I>> specificRegistryKey = (ResourceKey<? extends Registry<I>>) this.registryKey;
        ForgeRegistryEntry<I> entry = new ForgeRegistryEntry<>(specificRegistryKey, id, factory);
        entries.put(id, (ForgeRegistryEntry<T>) entry);
        return entry;
    }

    @Override
    public void register() {
        // In Forge, the act of registration is passively picked up during the RegisterEvent hook handled by the Registrar.
        // This is safe to leave empty, maintaining unified API parity.
    }

    public void onRegisterEvent(RegisterEvent event) {
        event.register(this.registryKey, helper -> {
            entries.forEach((id, entry) -> {
                T instance = entry.getFactory().get();
                helper.register(id, instance);
                entry.resolve(instance);
            });
            entries.clear();
        });
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    @Override
    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.registryKey;
    }
}