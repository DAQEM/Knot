package com.daqem.knot.registry.pack;

import com.daqem.knot.api.Logger;
import net.minecraft.FileUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

public class GlobalPackRepository extends FolderRepositorySource {

    private final Path folder;
    private final PackType packType;
    private final PackSource packSource;

    public GlobalPackRepository(Path folder, PackType packType, PackSource packSource) {
        super(folder, packType, packSource);
        this.folder = folder;
        this.packType = packType;
        this.packSource = packSource;
    }

    @Override
    public void loadPacks(@NotNull Consumer<Pack> consumer) {
        try {
            FileUtil.createDirectoriesSafe(this.folder);
            FolderRepositorySource.discoverPacks(this.folder, false, (path, resourcesSupplier) -> {
                String name = path.getFileName().toString();
                String id = "knot/" + name;
                Pack.Info info = Pack.readPackInfo(id, resourcesSupplier);
                if (info != null) {
                    // Always enabled and always on top, so it can't be turned off or moved in the pack screen
                    consumer.accept(Pack.create(
                            id,
                            Component.literal(name),
                            true,
                            resourcesSupplier,
                            info,
                            this.packType,
                            Pack.Position.TOP,
                            true,
                            this.packSource
                    ));
                }
            });
        } catch (IOException e) {
            Logger.error("Failed to load global packs from {}", this.folder, e);
        }
    }
}
