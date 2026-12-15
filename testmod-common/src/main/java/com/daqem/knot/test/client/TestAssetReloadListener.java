package com.daqem.knot.test.client;

import com.daqem.knot.Knot;
import com.daqem.knot.test.Test;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicInteger;

public class TestAssetReloadListener extends SimplePreparableReloadListener<Integer> {

    public static final ResourceLocation ID = Test.API.getId("test_asset_reload");
    public static final TestAssetReloadListener INSTANCE = new TestAssetReloadListener();

    private final AtomicInteger reloadCount = new AtomicInteger(0);
    private final AtomicInteger lastOverrideCount = new AtomicInteger(0);

    public static void register() {
        Knot.RELOAD_REGISTRY.registerAssets(ID, INSTANCE);
    }

    @Override
    protected @NotNull Integer prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        return resourceManager.listResources("knot/item_overrides",
                id -> id.getNamespace().equals(Test.MOD_ID) && id.getPath().endsWith(".json")).size();
    }

    @Override
    protected void apply(@NotNull Integer count, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        this.lastOverrideCount.set(count);
        this.reloadCount.incrementAndGet();
    }

    public int getReloadCount() {
        return this.reloadCount.get();
    }

    public int getLastOverrideCount() {
        return this.lastOverrideCount.get();
    }
}
