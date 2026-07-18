package com.girafi.minemenu.platform;

import com.girafi.minemenu.network.packet.server.PacketUseItem;
import com.girafi.minemenu.platform.services.IPlatformHelper;
import commonnetwork.api.Dispatcher;
import net.fabricmc.loader.api.FabricLoader;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void sendPacketUseItem(int slot) {
        Dispatcher.sendToServer(new PacketUseItem(slot));
    }
}
