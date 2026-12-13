package com.fogoltor.modules.hud;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PingModule extends Module {
    private int tick;
    private String text;

    public PingModule() {
        super("Ping", "Shows your latency to the server", Category.HUD);
    }

    @Override
    public boolean showInList() {
        return false;
    }

    /** Пінг оновлюється раз на пів секунди. */
    @Override
    public void onTick() {
        if (text != null && tick++ % 10 != 0) {
            return;
        }
        if (mc.hasSingleplayerServer()) {
            text = "Singleplayer";
            return;
        }
        ClientPacketListener connection = mc.getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(mc.player.getUUID());
        text = "Ping: " + (info == null ? "?" : String.valueOf(info.getLatency())) + " ms";
    }

    @Override
    public String getHudText() {
        return text;
    }
}
