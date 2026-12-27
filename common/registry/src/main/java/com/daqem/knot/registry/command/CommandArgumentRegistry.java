package com.daqem.knot.registry.command;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.resources.Identifier;

public interface CommandArgumentRegistry {

    <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void register(
            Identifier id,
            Class<A> clazz,
            ArgumentTypeInfo<A, T> info
    );
}
