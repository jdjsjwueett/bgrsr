package com.example.autonomous.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

public class TargetHud extends Module {
    public TargetHud() {
        super("TargetHUD", "Shows HP, armor and held item of the nearest player.");
    }

    @Override
    public void onHud(DrawContext ctx) {
        if (mc.player == null || mc.world == null) return;

        PlayerEntity target = null;
        double best = Double.MAX_VALUE;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            double d = mc.player.distanceTo(p);
            if (d < best) {
                best = d;
                target = p;
            }
        }

        int x = 5;
        int y = 60;

        if (target == null) {
            ctx.drawTextWithShadow(mc.textRenderer, "Target: none", x, y, 0xFFFFFFFF);
            return;
        }

        String item = target.getMainHandStack().isEmpty() ? "-" : target.getMainHandStack().getName().getString();
        int hpColor = target.getHealth() < 8 ? 0xFFFF5A5A : 0xFFFFFFFF;

        ctx.drawTextWithShadow(mc.textRenderer,
            String.format("%s  %.1fm", target.getName().getString(), best), x, y, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer,
            String.format("HP: %.1f/%.0f   Armor: %d", target.getHealth(), target.getMaxHealth(), target.getArmor()),
            x, y + 10, hpColor);
        ctx.drawTextWithShadow(mc.textRenderer, "Item: " + item, x, y + 20, 0xFFFFFFFF);
    }
}
