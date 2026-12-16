package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ParticleProviderRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeParticleProviderRegistry implements ParticleProviderRegistry {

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
