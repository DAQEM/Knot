package com.daqem.knot.forge;

import com.daqem.knot.Services;
import com.daqem.knot.api.world.entity.player.FakePlayerService;
import com.daqem.knot.api.world.item.ItemTransferService;
import com.daqem.knot.forge.networking.ForgeNetworkingService;
import com.daqem.knot.forge.permissions.ForgePermissionsService;
import com.daqem.knot.forge.registry.ForgeRegistryService;
import com.daqem.knot.forge.world.entity.player.ForgeFakePlayerService;
import com.daqem.knot.forge.world.item.ForgeItemTransferService;
import com.daqem.knot.networking.NetworkingService;
import com.daqem.knot.permissions.PermissionsService;
import com.daqem.knot.registry.RegistryService;

public class ForgeServices implements Services {

    public static final ForgeNetworkingService NETWORKING = new ForgeNetworkingService();
    public static final ForgeRegistryService REGISTRY = new ForgeRegistryService();
    public static final ForgePermissionsService PERMISSIONS = new ForgePermissionsService();
    public static final ForgeFakePlayerService FAKE_PLAYER = new ForgeFakePlayerService();
    public static final ForgeItemTransferService ITEM_TRANSFER = new ForgeItemTransferService();

    @Override
    public NetworkingService getNetworking() {
        return NETWORKING;
    }

    @Override
    public RegistryService getRegistry() {
        return REGISTRY;
    }

    @Override
    public PermissionsService getPermissions() {
        return PERMISSIONS;
    }

    @Override
    public FakePlayerService getFakePlayer() {
        return FAKE_PLAYER;
    }

    @Override
    public ItemTransferService getItemTransfer() {
        return ITEM_TRANSFER;
    }
}