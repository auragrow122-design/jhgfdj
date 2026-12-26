package dev.asxar.mixin;

import dev.asxar.module.ModuleManager;
import dev.asxar.module.impl.misc.Optimization;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityCullMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void asxar$cull(Entity entity, double x, double y, double z, float yaw,
                             float tickDelta, org.joml.MatrixStack matrices,
                             net.minecraft.client.render.VertexConsumerProvider vertexConsumers,
                             int light, CallbackInfo ci) {
        Optimization opt = Optimization.get();
        if (opt == null || !opt.isEntityCulling()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (entity == mc.player) return;

        if (entity.squaredDistanceTo(mc.player) > opt.getCullDistance() * opt.getCullDistance()) {
            ci.cancel();
        }
    }
}