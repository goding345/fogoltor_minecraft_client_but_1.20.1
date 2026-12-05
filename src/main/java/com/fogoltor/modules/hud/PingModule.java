package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PingModule extends Module {
    public PingModule() {
        super("Ping", "Shows your latency to the server", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    @Override
    public String getHudText() {
        if (mc.player == null) {
            return null;
        }
        if (mc.hasSingleplayerServer()) {
            return "Singleplayer";
        }
        ClientPacketListener connection = mc.getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(mc.player.getUUID());
        return "Ping: " + (info == null ? "?" : String.valueOf(info.getLatency())) + " ms";
    }
}
