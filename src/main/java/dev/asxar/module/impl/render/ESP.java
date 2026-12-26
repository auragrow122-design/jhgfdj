package dev.asxar.module.impl.render;

import dev.asxar.module.Category;
import dev.asxar.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class ESP extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private float red = 1f, green = 0.1f, blue = 0.1f, alpha = 0.85f;
    private boolean tracers = true;

    public ESP() {
        super("ESP", "O'yinchilarni devor orqasidan ham ko'rsatadi.", Category.RENDER);
    }

    public void setColor(float r, float g, float b) {
        this.red = r; this.green = g; this.blue = b;
    }

    public void setTracers(boolean tracers) { this.tracers = tracers; }

    /** AsxarClient tomonidan WorldRenderEvents.AFTER_ENTITIES da chaqiriladi. */
    public void render(MatrixStack matrices, Camera camera) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        Vec3d cam = camera.getPos();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity p)) continue;
            if (p == mc.player || p.isInvisible()) continue;

            Box box = p.getBoundingBox().offset(-cam.x, -cam.y, -cam.z);
            drawBox(matrices, box, red, green, blue, alpha);
        }
    }

    private void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        VertexConsumer vc = mc.getBufferBuilders().getEntityVertexConsumers()
                .getBuffer(RenderLayer.getLines());
        Matrix4f m = matrices.peek().getPositionMatrix();

        WorldRenderer.drawBox(matrices, vc, box, r, g, b, a);
    }
}