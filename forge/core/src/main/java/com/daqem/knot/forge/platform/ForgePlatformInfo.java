package com.daqem.knot.forge.platform;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import com.daqem.knot.api.platform.KnotEnvironment;
import com.daqem.knot.api.platform.KnotPlatform;
import com.daqem.knot.api.platform.ModInfo;
import com.daqem.knot.api.platform.PlatformInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

public class ForgePlatformInfo implements PlatformInfo {

    @Override
    public KnotPlatform getPlatform() {
        return KnotPlatform.FORGE;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Optional<ModInfo> getMod(String modId) {
        return ModList.get().getMods().stream()
                .filter(info -> info.getModId().equals(modId))
                .findFirst()
                .map(ForgeModInfo::new);
    }

    @Override
    public Collection<ModInfo> getAllMods() {
        return ModList.get().getMods().stream()
                .map(ForgeModInfo::new)
                .collect(Collectors.toList());
    }

    @Override
    public KnotEnvironment getEnvironment() {
        return FMLEnvironment.dist == Dist.CLIENT
                ? KnotEnvironment.PHYSICAL_CLIENT
                : KnotEnvironment.DEDICATED_SERVER;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public Path getConfigFolder() {
        return FMLPaths.CONFIGDIR.get().toAbsolutePath().normalize();
    }

    @Override
    public Path getGameFolder() {
        return FMLPaths.GAMEDIR.get().toAbsolutePath().normalize();
    }

    @Override
    public Path getModsFolder() {
        return FMLPaths.MODSDIR.get().toAbsolutePath().normalize();
    }

    @Override
    public ItemStack mixPotion(ItemStack ingredient, ItemStack potion) {
        ItemStack output = BrewingRecipeRegistry.getOutput(potion, ingredient);
        return output.isEmpty() ? potion : output;
    }

    @Override
    public Optional<InputStream> openResource(String modId, String resourcePath) throws IOException {
        var modContainer = ModList.get().getModContainerById(modId);
        if (modContainer.isPresent()) {
            Path path = modContainer.get().getModInfo().getOwningFile().getFile().findResource(resourcePath.split("/"));
            if (Files.isRegularFile(path)) {
                return Optional.of(Files.newInputStream(path));
            }
        }
        return Optional.empty();
    }
}