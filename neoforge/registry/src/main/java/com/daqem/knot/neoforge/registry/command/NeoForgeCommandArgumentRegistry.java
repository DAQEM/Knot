package com.daqem.knot.neoforge.registry.command;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.command.CommandArgumentRegistry;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class NeoForgeCommandArgumentRegistry implements CommandArgumentRegistry {

    private record Entry<A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>>(
            Identifier id,
            Class<A> clazz,
            ArgumentTypeInfo<A, T> info
    ) {
        void register(RegisterEvent.RegisterHelper<ArgumentTypeInfo<?, ?>> helper) {
            helper.register(id, ArgumentTypeInfos.registerByClass(clazz, info));
        }
    }

    private static final List<Entry<?, ?>> ENTRIES = new ArrayList<>();

    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void register(
            Identifier id,
            Class<A> clazz,
            ArgumentTypeInfo<A, T> info
    ) {
        ENTRIES.add(new Entry<>(id, clazz, info));
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> {
            for (Entry<?, ?> entry : ENTRIES) {
                entry.register(helper);
            }
            ENTRIES.clear();
        });
    }
}
