package com.daqem.knot.fabric.registry.command;

import com.daqem.knot.registry.command.CommandArgumentRegistry;
import com.mojang.brigadier.arguments.ArgumentType;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public class FabricCommandArgumentRegistry implements CommandArgumentRegistry {

    @Override
    @SuppressWarnings("unchecked")
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>
    void register(ResourceLocation id, Class<? extends A> clazz, Supplier<I> info) {
        ArgumentTypeRegistry.registerArgumentType(id, (Class<A>) clazz, info.get());
    }
}
