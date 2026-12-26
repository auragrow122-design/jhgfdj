package dev.asxar.module.impl.combat;

import dev.asxar.module.Category;
import dev.asxar.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private int cps = 12;
    private long lastAttack = 0L;

    public TriggerBot() {
        super("TriggerBot", "Krossxair nishonda bo'lsa avtomatik uradi.", Category.COMBAT);
    }

    public void setCps(int cps) { this.cps = cps; }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (target == null || target == mc.player) return;
        if (mc.player.getAttackCooldownProgress(0f) < 0.9f) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < 1000L / Math.max(1, cps)) return;

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }
}