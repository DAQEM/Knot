package com.daqem.knot;

import com.daqem.knot.api.world.entity.player.FakePlayerService;
import com.daqem.knot.api.world.item.ItemTransferService;
import com.daqem.knot.api.world.fluid.FluidTransferService;
import com.daqem.knot.events.EventsService;
import com.daqem.knot.networking.NetworkingService;
import com.daqem.knot.networking.SplitNetworking;
import com.daqem.knot.permissions.PermissionsService;
import com.daqem.knot.registry.Registrar;
import com.daqem.knot.registry.Registry;
import com.daqem.knot.registry.client.*;
import com.daqem.knot.registry.creativetab.CreativeTabsRegistry;
import com.daqem.knot.registry.entity.EntityAttributesRegistry;
import com.daqem.knot.registry.fuel.FuelRegistry;
import com.daqem.knot.registry.menu.MenuRegistry;
import com.daqem.knot.registry.resource.ReloadRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

/**
 * The core API class for Knot.
 * <p>
 * This class serves as the central entry point for all Knot services.
 * To use this in your mod, create a static constant instance:
 * <pre>
 * public static final Knot API = new Knot("my_mod_id");
 * </pre>
 * Then you can access helpers via instance methods like {@code MyMod.API.register(Registries.ITEM)}.
 * </p>
 */
public class Knot {

    private static final Services SERVICES = ServiceLoader.load(Services.class).findFirst().orElseThrow();

    public interface Events extends EventsService {
    }

    static final SplitNetworking TRANSPORT = new SplitNetworking(SERVICES.getNetworking());
    public static final NetworkingService NETWORKING = TRANSPORT;
    public static final Registrar REGISTRAR = SERVICES.getRegistry().getRegistrar();
    public static final MenuRegistry MENU_REGISTRY = SERVICES.getRegistry().getMenuRegistry();
    public static final CreativeTabsRegistry CREATIVE_TABS_REGISTRY = SERVICES.getRegistry().getCreativeTabsRegistry();
    public static final EntityAttributesRegistry ENTITY_ATTRIBUTES_REGISTRY = SERVICES.getRegistry().getEntityAttributesRegistry();
    public static final EntityRendererRegistry ENTITY_RENDERER_REGISTRY = SERVICES.getRegistry().getEntityRendererRegistry();
    public static final BlockEntityRendererRegistry BLOCK_ENTITY_RENDERER_REGISTRY = SERVICES.getRegistry().getBlockEntityRendererRegistry();
    public static final ScreenRegistry SCREEN_REGISTRY = SERVICES.getRegistry().getScreenRegistry();
    public static final ReloadRegistry RELOAD_REGISTRY = SERVICES.getRegistry().getReloadRegistry();
    public static final KeyMappingRegistry KEY_MAPPING_REGISTRY = SERVICES.getRegistry().getKeyMappingRegistry();
    public static final ColorHandlerRegistry COLOR_HANDLER_REGISTRY = SERVICES.getRegistry().getColorHandlerRegistry();
    public static final EntityModelLayerRegistry ENTITY_MODEL_LAYER_REGISTRY = SERVICES.getRegistry().getEntityModelLayerRegistry();
    public static final ParticleProviderRegistry PARTICLE_PROVIDER_REGISTRY = SERVICES.getRegistry().getParticleProviderRegistry();
    public static final ConfigScreenRegistry CONFIG_SCREEN_REGISTRY = SERVICES.getRegistry().getConfigScreenRegistry();
    public static final FuelRegistry FUEL_REGISTRY = SERVICES.getRegistry().getFuelRegistry();
    public static final PermissionsService PERMISSIONS = SERVICES.getPermissions();
    public static final FakePlayerService FAKE_PLAYER = SERVICES.getFakePlayer();
    public static final ItemTransferService ITEM_TRANSFER = SERVICES.getItemTransfer();
    public static final FluidTransferService FLUID_TRANSFER = SERVICES.getFluidTransfer();

    private final String modId;
    public final Logger LOGGER;

    public Knot(@NotNull String modId) {
        this.modId = modId;
        this.LOGGER = LoggerFactory.getLogger(modId);
    }

    public String getModId() {
        return modId;
    }

    public Identifier getId(String path) {
        return Identifier.fromNamespaceAndPath(this.modId, path);
    }

    public MutableComponent translatable(String key) {
        return Component.translatable(this.modId + "." + key);
    }

    public MutableComponent translatable(String key, Object... args) {
        return Component.translatable(this.modId + "." + key, args);
    }

    public MutableComponent literal(String text) {
        return Component.literal(text);
    }

    public void info(String message) {
        LOGGER.info(message);
    }

    public void info(String message, Object... params) {
        LOGGER.info(message, params);
    }

    public void warn(String message) {
        LOGGER.warn(message);
    }

    public void warn(String message, Object... params) {
        LOGGER.warn(message, params);
    }

    public void error(String message) {
        LOGGER.error(message);
    }

    public void error(String message, Object... params) {
        LOGGER.error(message, params);
    }

    public void error(String message, Throwable t) {
        LOGGER.error(message, t);
    }

    public boolean hasPermission(CommandSourceStack source, String permissionNode) {
        return PERMISSIONS.check(source, this.modId + "." + permissionNode);
    }

    public boolean hasPermission(CommandSourceStack source, String permissionNode, PermissionLevel fallbackLevel) {
        return PERMISSIONS.check(source, this.modId + "." + permissionNode, fallbackLevel);
    }

    public boolean hasPermission(ServerPlayer player, String permissionNode) {
        return PERMISSIONS.check(player, this.modId + "." + permissionNode);
    }

    public boolean hasPermission(ServerPlayer player, String permissionNode, PermissionLevel fallbackLevel) {
        return PERMISSIONS.check(player, this.modId + "." + permissionNode, fallbackLevel);
    }

    /**
     * Creates a command requirement for a permission node of this mod. Defaults to level 2.
     * <pre>
     * Commands.literal("fly").requires(MyMod.API.requirePermission("command.fly"))
     * </pre>
     *
     * @param permissionNode The permission node without the mod id (e.g., "command.fly").
     * @return A requirement to pass to {@code .requires(...)}.
     * @see PermissionsService#require(String, PermissionLevel)
     */
    public <T extends PermissionSetSupplier> PermissionProviderCheck<T> requirePermission(String permissionNode) {
        return PERMISSIONS.require(this.modId + "." + permissionNode);
    }

    /**
     * Creates a command requirement for a permission node of this mod.
     *
     * @param permissionNode The permission node without the mod id (e.g., "command.fly").
     * @param fallbackLevel  The OP level to fall back to if no permission manager decides on the node.
     * @return A requirement to pass to {@code .requires(...)}.
     * @see PermissionsService#require(String, PermissionLevel)
     */
    public <T extends PermissionSetSupplier> PermissionProviderCheck<T> requirePermission(String permissionNode, PermissionLevel fallbackLevel) {
        return PERMISSIONS.require(this.modId + "." + permissionNode, fallbackLevel);
    }

    /**
     * Registers a command argument during common initialization on both peers. Return this same
     * type from the argument's type() method. Use SerializableArgument.singletonType for stateless arguments.
     */
    public <A extends SerializableArgument<?>> SerializableArgument.Type<A> registerArgumentType(
            String path, SerializableArgument.Type<A> type) {
        var registry = createRegistry(BuiltInRegistries.COMMAND_ARGUMENT_TYPE);
        registry.register(path, () -> type);
        registry.register();
        return type;
    }

    public <T> Registry<T> createRegistry(net.minecraft.core.Registry<T> registry) {
        return REGISTRAR.createRegistry(registry, this.modId);
    }
}