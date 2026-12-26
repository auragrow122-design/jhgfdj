package dev.asxar.mixin;

import dev.asxar.AsxarClient;
import dev.asxar.module.ModuleManager;
import dev.asxar.module.impl.render.Visuals;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyColorMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void asxar$skyColor(net.minecraft.util.math.Vec3d cameraPos, float tickDelta,
                                 CallbackInfoReturnable<Vec3d> cir) {
        Visuals v = (Visuals) ModuleManager.byName("Visuals");
        if (v != null && v.isCustomSky()) {
            cir.setReturnValue(new Vec3d(v.getSkyR(), v.getSkyG(), v.getSkyB()));
        }
    }
}