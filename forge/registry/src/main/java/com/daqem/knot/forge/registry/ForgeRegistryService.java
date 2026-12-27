package com.daqem.knot.forge.registry;

import com.daqem.knot.forge.registry.client.*;
import com.daqem.knot.forge.registry.command.ForgeCommandArgumentRegistry;
import com.daqem.knot.forge.registry.creativetab.ForgeCreativeTabsRegistry;
import com.daqem.knot.forge.registry.entity.ForgeEntityAttributesRegistry;
import com.daqem.knot.forge.registry.fuel.ForgeFuelRegistry;
import com.daqem.knot.forge.registry.menu.ForgeMenuRegistry;
import com.daqem.knot.forge.registry.resource.ForgeReloadRegistry;
import com.daqem.knot.registry.Registrar;
import com.daqem.knot.registry.RegistryService;
import com.daqem.knot.registry.client.*;
import com.daqem.knot.registry.command.CommandArgumentRegistry;
import com.daqem.knot.registry.creativetab.CreativeTabsRegistry;
import com.daqem.knot.registry.entity.EntityAttributesRegistry;
import com.daqem.knot.registry.fuel.FuelRegistry;
import com.daqem.knot.registry.menu.MenuRegistry;
import com.daqem.knot.registry.resource.ReloadRegistry;

public class ForgeRegistryService implements RegistryService {

    public static final Registrar REGISTRAR = new ForgeRegistrar();
    public static final MenuRegistry MENU_REGISTRY = new ForgeMenuRegistry();
    public static final CreativeTabsRegistry CREATIVE_TABS_REGISTRY = new ForgeCreativeTabsRegistry();
    public static final EntityAttributesRegistry ENTITY_ATTRIBUTES_REGISTRY = new ForgeEntityAttributesRegistry();
    public static final EntityRendererRegistry ENTITY_RENDERER_REGISTRY = new ForgeEntityRendererRegistry();
    public static final BlockEntityRendererRegistry BLOCK_ENTITY_RENDERER_REGISTRY = new ForgeBlockEntityRendererRegistry();
    public static final ScreenRegistry SCREEN_REGISTRY = new ForgeScreenRegistry();
    public static final ReloadRegistry RELOAD_REGISTRY = new ForgeReloadRegistry();
    public static final KeyMappingRegistry KEY_MAPPING_REGISTRY = new ForgeKeyMappingRegistry();
    public static final ColorHandlerRegistry COLOR_HANDLER_REGISTRY = new ForgeColorHandlerRegistry();
    public static final EntityModelLayerRegistry ENTITY_MODEL_LAYER_REGISTRY = new ForgeEntityModelLayerRegistry();
    public static final ParticleProviderRegistry PARTICLE_PROVIDER_REGISTRY = new ForgeParticleProviderRegistry();
    public static final ConfigScreenRegistry CONFIG_SCREEN_REGISTRY = new ForgeConfigScreenRegistry();
    public static final FuelRegistry FUEL_REGISTRY = new ForgeFuelRegistry();
    public static final CommandArgumentRegistry COMMAND_ARGUMENT_REGISTRY = new ForgeCommandArgumentRegistry();
    public static final ItemPropertiesRegistry ITEM_PROPERTIES_REGISTRY = new ForgeItemPropertiesRegistry();
    public static final RenderTypeRegistry RENDER_TYPE_REGISTRY = new ForgeRenderTypeRegistry();
    
    @Override
    public Registrar getRegistrar() {
        return REGISTRAR;
    }

    @Override
    public MenuRegistry getMenuRegistry() {
        return MENU_REGISTRY;
    }

    @Override
    public CreativeTabsRegistry getCreativeTabsRegistry() {
        return CREATIVE_TABS_REGISTRY;
    }

    @Override
    public EntityAttributesRegistry getEntityAttributesRegistry() {
        return ENTITY_ATTRIBUTES_REGISTRY;
    }

    @Override
    public EntityRendererRegistry getEntityRendererRegistry() {
        return ENTITY_RENDERER_REGISTRY;
    }

    @Override
    public BlockEntityRendererRegistry getBlockEntityRendererRegistry() {
        return BLOCK_ENTITY_RENDERER_REGISTRY;
    }

    @Override
    public ScreenRegistry getScreenRegistry() {
        return SCREEN_REGISTRY;
    }

    @Override
    public ReloadRegistry getReloadRegistry() {
        return RELOAD_REGISTRY;
    }

    @Override
    public KeyMappingRegistry getKeyMappingRegistry() {
        return KEY_MAPPING_REGISTRY;
    }

    @Override
    public ColorHandlerRegistry getColorHandlerRegistry() {
        return COLOR_HANDLER_REGISTRY;
    }

    @Override
    public EntityModelLayerRegistry getEntityModelLayerRegistry() {
        return ENTITY_MODEL_LAYER_REGISTRY;
    }

    @Override
    public ParticleProviderRegistry getParticleProviderRegistry() {
        return PARTICLE_PROVIDER_REGISTRY;
    }

    @Override
    public ConfigScreenRegistry getConfigScreenRegistry() {
        return CONFIG_SCREEN_REGISTRY;
    }

    @Override
    public FuelRegistry getFuelRegistry() {
        return FUEL_REGISTRY;
    }

    @Override
    public CommandArgumentRegistry getCommandArgumentRegistry() {
        return COMMAND_ARGUMENT_REGISTRY;
    }

    @Override
    public ItemPropertiesRegistry getItemPropertiesRegistry() {
        return ITEM_PROPERTIES_REGISTRY;
    }

    @Override
    public RenderTypeRegistry getRenderTypeRegistry() {
        return RENDER_TYPE_REGISTRY;
    }
}
