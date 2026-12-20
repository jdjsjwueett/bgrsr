package com.example.autonomous;

import com.example.autonomous.gui.MenuScreen;
import com.example.autonomous.module.Module;
import com.example.autonomous.module.Modules;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public class AutonomousClient implements ClientModInitializer {
    public static final Logger LOG = LogUtils.getLogger();

    private static final int[] MENU_KEYS = {
        GLFW.GLFW_KEY_RIGHT_SHIFT, GLFW.GLFW_KEY_RIGHT_CONTROL, GLFW.GLFW_KEY_INSERT
    };

    private boolean prevDown;
    private boolean greeted;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::onHud);
        LOG.info("Autonomous Client loaded, {} modules", Modules.ALL.size());
    }

    private void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            greeted = false;
            prevDown = false;
            return;
        }

        if (!greeted) {
            greeted = true;
            mc.player.sendMessage(Text.literal("[Autonomous] loaded. Menu: Right Shift / Right Ctrl / Insert"), false);
        }

        long window = mc.getWindow().getHandle();
        boolean down = false;
        for (int key : MENU_KEYS) {
            if (GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS) {
                down = true;
                break;
            }
        }

        if (down && !prevDown) {
            if (mc.currentScreen == null) {
                mc.setScreen(new MenuScreen());
            } else if (mc.currentScreen instanceof MenuScreen) {
                mc.currentScreen.close();
            }
        }
        prevDown = down;

        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            try {
                m.onTick();
            } catch (Throwable t) {
                LOG.error("Module {} crashed and was disabled", m.name, t);
                m.setEnabled(false);
            }
        }
    }

    private void onHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        ctx.drawTextWithShadow(mc.textRenderer, "Autonomous | RShift", 5, 5, 0xFFFFFFFF);

        int y = 17;
        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            ctx.drawTextWithShadow(mc.textRenderer, m.name, 5, y, 0xFF55FF55);
            y += 10;
        }

        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            try {
                m.onHud(ctx);
            } catch (Throwable t) {
                LOG.error("Module {} HUD crashed and was disabled", m.name, t);
                m.setEnabled(false);
            }
        }
    }
}
