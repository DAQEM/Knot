package com.daqem.knot.test.resource;

import com.daqem.knot.Knot;
import com.daqem.knot.test.Test;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicInteger;

public class TestDataReloadListener extends SimplePreparableReloadListener<Integer> {

    public static final ResourceLocation ID = Test.API.getId("test_data_reload");
    public static final TestDataReloadListener INSTANCE = new TestDataReloadListener();

    private final AtomicInteger reloadCount = new AtomicInteger(0);
    private final AtomicInteger lastResourceCount = new AtomicInteger(0);

    public static void register() {
        Knot.RELOAD_REGISTRY.registerData(ID, INSTANCE);
    }

    @Override
    protected @NotNull Integer prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        return resourceManager.listResources("reload_test",
                id -> id.getNamespace().equals(Test.MOD_ID) && id.getPath().endsWith(".json")).size();
    }

    @Override
    protected void apply(@NotNull Integer resourceCount, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        this.lastResourceCount.set(resourceCount);
        this.reloadCount.incrementAndGet();
    }

    public int getReloadCount() {
        return this.reloadCount.get();
    }

    public int getLastResourceCount() {
        return this.lastResourceCount.get();
    }
}
