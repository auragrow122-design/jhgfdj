package dev.asxar.module.impl.combat;

import dev.asxar.module.Category;
import dev.asxar.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class KillAura extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private double range = 4.2;
    private int cps = 10;
    private long lastAttack = 0L;

    public KillAura() {
        super("KillAura", "Atrofdagi o'yinchilarga avtomatik zarba beradi.", Category.COMBAT);
    }

    public void setRange(double range) { this.range = range; }
    public void setCps(int cps) { this.cps = cps; }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (mc.player.getAttackCooldownProgress(0f) < 0.9f) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < 1000L / Math.max(1, cps)) return;

        PlayerEntity target = null;
        double best = Double.MAX_VALUE;

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isDead() || p.getHealth() <= 0) continue;
            double dist = mc.player.distanceTo(p);
            if (dist > range) continue;
            if (dist < best) {
                best = dist;
                target = p;
            }
        }

        if (target == null) return;

        // Yuzni nishonga burish
        mc.player.lookAt(net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                target.getPos().add(0, target.getHeight() * 0.5, 0));

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }
}