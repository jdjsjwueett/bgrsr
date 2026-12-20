package com.example.autonomous.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class PearlPredictor extends Module {
    private Vec3d landing;

    public PearlPredictor() {
        super("PearlPredictor", "Shows where the ender pearl in your hand will land.");
    }

    @Override
    public void onTick() {
        landing = null;
        PlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        if (!p.getMainHandStack().isOf(Items.ENDER_PEARL) && !p.getOffHandStack().isOf(Items.ENDER_PEARL)) return;

        Vec3d pos = p.getEyePos().subtract(0, 0.1, 0);
        Vec3d pv = p.getVelocity();
        Vec3d vel = p.getRotationVec(1.0f).multiply(1.5)
            .add(pv.x, p.isOnGround() ? 0 : pv.y, pv.z);

        for (int i = 0; i < 150; i++) {
            Vec3d next = pos.add(vel);

            BlockHitResult hit = mc.world.raycast(new RaycastContext(
                pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));

            if (hit.getType() != HitResult.Type.MISS) {
                landing = hit.getPos();
                return;
            }

            pos = next;
            vel = vel.multiply(0.99).subtract(0, 0.03, 0);
            if (pos.y < mc.world.getBottomY()) return;
        }
    }

    @Override
    public void onHud(DrawContext ctx) {
        if (landing == null || mc.player == null) return;

        String text = String.format("Pearl: %.0f %.0f %.0f  (%.1fm)",
            landing.x, landing.y, landing.z, mc.player.getEyePos().distanceTo(landing));

        int x = ctx.getScaledWindowWidth() / 2 - mc.textRenderer.getWidth(text) / 2;
        int y = ctx.getScaledWindowHeight() / 2 + 20;
        ctx.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFC864FF);
    }
}
