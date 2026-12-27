package com.daqem.knot.fabric.platform;

import com.daqem.knot.api.platform.KnotEnvironment;
import com.daqem.knot.api.platform.KnotPlatform;
import com.daqem.knot.api.platform.ModInfo;
import com.daqem.knot.api.platform.PlatformInfo;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.locale.Language;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

public class FabricPlatformInfo implements PlatformInfo {

    @Override
    public KnotPlatform getPlatform() {
        return KnotPlatform.FABRIC;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Optional<ModInfo> getMod(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(FabricModInfo::new);
    }

    @Override
    public Collection<ModInfo> getAllMods() {
        return FabricLoader.getInstance().getAllMods().stream()
                .map(FabricModInfo::new)
                .collect(Collectors.toList());
    }

    @Override
    public KnotEnvironment getEnvironment() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT
                ? KnotEnvironment.PHYSICAL_CLIENT
                : KnotEnvironment.DEDICATED_SERVER;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getConfigFolder() {
        return FabricLoader.getInstance().getConfigDir().toAbsolutePath().normalize();
    }

    @Override
    public Path getGameFolder() {
        return FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();
    }

    @Override
    public Path getModsFolder() {
        return FabricLoader.getInstance().getGameDir().resolve("mods").toAbsolutePath().normalize();
    }

    @Override
    public @Nullable InputStream openResource(String path) {
        InputStream stream = Language.class.getResourceAsStream(path);
        if (stream == null) {
            String normalized = path.startsWith("/") ? path.substring(1) : path;
            stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(normalized);
        }
        return stream;
    }
}