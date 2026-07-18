package com.girafi.minemenu.platform;

import com.girafi.minemenu.network.packet.server.PacketUseItem;
import com.girafi.minemenu.platform.services.IPlatformHelper;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public void sendPacketUseItem(int slot) {
        ClientPacketDistributor.sendToServer(new PacketUseItem(slot));
    }
}
