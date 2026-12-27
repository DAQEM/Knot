package com.daqem.knot.neoforge.registry.command;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.command.CommandArgumentRegistry;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class NeoForgeCommandArgumentRegistry implements CommandArgumentRegistry {

    private static final List<Entry<?, ?, ?>> ENTRIES = new ArrayList<>();

    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>
    void register(ResourceLocation id, Class<? extends A> clazz, Supplier<I> info) {
        ENTRIES.add(new Entry<>(id, clazz, info));
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> {
            for (Entry<?, ?, ?> entry : ENTRIES) {
                registerEntry(helper, entry);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>
    void registerEntry(RegisterEvent.RegisterHelper<ArgumentTypeInfo<?, ?>> helper, Entry<A, T, I> entry) {
        I instance = ArgumentTypeInfos.registerByClass((Class<A>) entry.clazz(), entry.info().get());
        helper.register(entry.id(), instance);
    }

    private record Entry<A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>, I extends ArgumentTypeInfo<A, T>>(
            ResourceLocation id,
            Class<? extends A> clazz,
            Supplier<I> info
    ) {
    }
}
