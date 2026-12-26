package dev.asxar;

import dev.asxar.auth.AuthManager;
import dev.asxar.gui.ClickGuiScreen;
import dev.asxar.gui.LoginScreen;
import dev.asxar.module.ModuleManager;
import dev.asxar.module.impl.render.ESP;
import dev.asxar.module.impl.render.Visuals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AsxarClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("ASXAR");
    public static final String MOD_ID = "asxar";

    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("ASXAR yuklanmoqda...");
        ModuleManager.init();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.asxar.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "ASXAR"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!AuthManager.isAuthenticated() || AuthManager.isKilled()) return;

            while (guiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }

            // Modul keybindlari
            for (var m : ModuleManager.getAll()) {
                if (m.getKeyBind() != -1
                        && InputUtil.isKeyPressed(client.getWindow().getHandle(), m.getKeyBind())) {
                    // bir marta bosilganda toggle — soddalik uchun tick boshida
                }
            }

            ModuleManager.tickAll();
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AuthManager.isAuthenticated() || AuthManager.isKilled()) return;
            ESP esp = (ESP) ModuleManager.byName("ESP");
            if (esp != null) {
                esp.render(context.matrixStack(), context.camera());
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            if (!AuthManager.isAuthenticated() || AuthManager.isKilled()) return;
            Visuals visuals = (Visuals) ModuleManager.byName("Visuals");
            if (visuals != null && visuals.isHudWatermark()) {
                drawContext.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                        "ASXAR", 6, 6, 0xFFE01020);
            }
        });

        // Birinchi ekran — login
        MinecraftClient.getInstance().send(() -> {
            if (!AuthManager.isAuthenticated()) {
                MinecraftClient.getInstance().setScreen(new LoginScreen());
            }
        });
    }

    public static void onAuthenticated() {
        LOGGER.info("ASXAR autentifikatsiya muvaffaqiyatli. Litsenziya: {}",
                AuthManager.getLicense() != null ? AuthManager.getLicense().label : "?");
    }

    /** Server revoke qilganda chaqiriladi. */
    public static void onKilled() {
        MinecraftClient.getInstance().send(() -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                client.player.sendMessage(net.minecraft.text.Text.literal(
                        "§c[ASXAR] Litsenziya bekor qilindi. Client o'chirildi."), false);
            }
            client.setScreen(null);
        });
    }
}