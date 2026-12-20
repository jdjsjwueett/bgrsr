package com.example.autonomous.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class AuraPlus extends Module {
    public double range = 3.8;
    public boolean players = true;
    public boolean mobs = false;
    public boolean rotate = true;
    public boolean requireSight = true;

    public AuraPlus() {
        super("AuraPlus", "Attacks the nearest target when the attack cooldown is full.");
    }

    @Override
    public void onTick() {
        PlayerEntity me = mc.player;
        if (me == null || mc.world == null || mc.interactionManager == null) return;
        if (!me.isAlive() || me.isUsingItem()) return;
        if (me.getAttackCooldownProgress(0.5f) < 1.0f) return;

        LivingEntity target = findTarget(me);
        if (target == null) return;

        if (rotate) face(me, target);

        mc.interactionManager.attackEntity(me, target);
        me.swingHand(Hand.MAIN_HAND);
    }

    private LivingEntity findTarget(PlayerEntity me) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;

        for (Entity e : mc.world.getEntities()) {
            if (e == me || !(e instanceof LivingEntity living) || !living.isAlive()) continue;

            boolean isPlayer = e instanceof PlayerEntity;
            boolean isHostile = e instanceof HostileEntity;
            if (!(isPlayer && players) && !(isHostile && mobs)) continue;

            double d = me.distanceTo(e);
            if (d > range) continue;
            if (requireSight && !me.canSee(e)) continue;

            if (d < bestDist) {
                bestDist = d;
                best = living;
            }
        }
        return best;
    }

    private void face(PlayerEntity me, LivingEntity target) {
        Vec3d eye = me.getEyePos();
        Vec3d c = target.getBoundingBox().getCenter();
        double dx = c.x - eye.x;
        double dy = c.y - eye.y;
        double dz = c.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);

        me.setYaw((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        me.setPitch((float) -Math.toDegrees(Math.atan2(dy, flat)));
    }
}
