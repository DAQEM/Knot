package com.daqem.knot.fabric.registry.command;

import com.daqem.knot.registry.command.CommandArgumentRegistry;
import com.mojang.brigadier.arguments.ArgumentType;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.resources.Identifier;

public class FabricCommandArgumentRegistry implements CommandArgumentRegistry {

    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void register(
            Identifier id,
            Class<A> clazz,
            ArgumentTypeInfo<A, T> info
    ) {
        ArgumentTypeRegistry.registerArgumentType(id, clazz, info);
    }
}
