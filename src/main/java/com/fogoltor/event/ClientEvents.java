package com.fogoltor.event;

import com.fogoltor.core.FpsTracker;
import com.fogoltor.gui.Theme;
import com.fogoltor.module.Module;
import com.fogoltor.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Єдиний диспетчер подій Forge. Використовує кешований масив активних модулів,
 * тому на кожну подію не перебираються вимкнені модулі і не створюються ітератори.
 */
public final class ClientEvents {
    private final ModuleManager modules;
    private final Minecraft mc = Minecraft.getInstance();

    public ClientEvents(ModuleManager modules) {
        this.modules = modules;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.level == null) {
            return;
        }
        for (Module module : modules.active()) {
            module.onTick();
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS || mc.screen != null || event.getKey() < 0) {
            return;
        }
        for (Module module : modules.getAll()) {
            if (module.getKey() == event.getKey()) {
                module.onKeyPress();
            }
        }
    }

    @SubscribeEvent
    public void onGuiPost(RenderGuiEvent.Post event) {
        FpsTracker.frame();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        Theme.alphaMul = 1.0F;
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        for (Module module : modules.active()) {
            module.onRenderHud(event.getGuiGraphics(), width, height);
        }
    }

    @SubscribeEvent
    public void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        for (Module module : modules.active()) {
            module.onOverlayPre(event);
        }
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        for (Module module : modules.active()) {
            module.onChat(event);
        }
    }

    @SubscribeEvent
    public void onComputeFov(ViewportEvent.ComputeFov event) {
        for (Module module : modules.active()) {
            module.onComputeFov(event);
        }
    }

    @SubscribeEvent
    public void onFogColor(ViewportEvent.ComputeFogColor event) {
        for (Module module : modules.active()) {
            module.onFogColor(event);
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        for (Module module : modules.active()) {
            module.onRenderHand(event);
        }
    }

    @SubscribeEvent
    public void onBlockHighlight(RenderHighlightEvent.Block event) {
        for (Module module : modules.active()) {
            module.onBlockHighlight(event);
        }
    }

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent event) {
        for (Module module : modules.active()) {
            module.onRenderWorld(event);
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.getEntity() != mc.player) {
            return;
        }
        for (Module module : modules.active()) {
            module.onAttack(event);
        }
    }
}
