package com.fogoltor.modules.client;

import com.fogoltor.module.Category;
import com.fogoltor.module.Module;
import com.fogoltor.setting.BooleanSetting;
import com.fogoltor.setting.ModeSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ClientChatReceivedEvent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Додає час перед повідомленнями в чаті. */
public final class ChatTimestampsModule extends Module {
    private final ModeSetting format = add(new ModeSetting("Format", "24h", "24h", "12h"));
    private final BooleanSetting seconds = add(new BooleanSetting("Seconds", false));

    public ChatTimestampsModule() {
        super("Chat Timestamps", "Adds the time before chat messages", Category.CLIENT);
    }

    @Override
    public void onChat(ClientChatReceivedEvent event) {
        boolean twentyFour = format.is("24h");
        String pattern = (twentyFour ? "HH:mm" : "hh:mm") + (seconds.isEnabled() ? ":ss" : "") + (twentyFour ? "" : " a");
        String time = new SimpleDateFormat(pattern, Locale.ROOT).format(new Date());
        event.setMessage(Component.literal("[" + time + "] ").withStyle(ChatFormatting.GRAY).append(event.getMessage()));
    }
}
