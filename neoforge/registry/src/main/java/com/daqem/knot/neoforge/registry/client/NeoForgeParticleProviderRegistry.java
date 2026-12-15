package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ParticleProviderRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class NeoForgeParticleProviderRegistry implements ParticleProviderRegistry {

    private static final List<Consumer<RegisterParticleProvidersEvent>> REGISTRATIONS = new ArrayList<>();

    @Override
    public <T extends ParticleOptions> void register(ParticleType<@NotNull T> type, ParticleProvider<@NotNull T> provider) {
        REGISTRATIONS.add(event -> event.registerSpecial(type, provider));
    }

    @Override
    public <T extends ParticleOptions> void register(ParticleType<@NotNull T> type, SpriteParticleProvider<@NotNull T> provider) {
        REGISTRATIONS.add(event -> event.registerSpriteSet(type, provider::create));
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        REGISTRATIONS.forEach(registration -> registration.accept(event));
        REGISTRATIONS.clear();
    }
}
