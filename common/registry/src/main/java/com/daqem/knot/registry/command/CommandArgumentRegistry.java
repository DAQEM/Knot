package com.daqem.knot.registry.command;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public interface CommandArgumentRegistry {

    <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>
    void register(ResourceLocation id, Class<? extends A> clazz, Supplier<I> info);
}
