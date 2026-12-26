package dev.asxar.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.asxar.auth.AuthManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AdminPanelScreen extends Screen {
    private JsonArray users = new JsonArray();
    private String status = "Yuklanmoqda...";

    public AdminPanelScreen() {
        super(Text.literal("ASXAR — Admin panel"));
    }

    @Override
    protected void init() {
        AuthManager.fetchAdminUsers().thenAccept(arr -> {
            if (arr != null) {
                users = arr;
                status = "Faol foydalanuvchilar: " + arr.size();
            } else {
                status = "Serverga ulanmadi";
            }
        });
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0xE0000000);
        RenderUtil.roundedRect(ctx, this.width / 2 - 220, 30, 440, this.height - 60, 14, 0xF0101014);

        ctx.drawCenteredTextWithShadow(this.textRenderer, "ASXAR ADMIN PANEL", this.width / 2, 45,
                0xFFE01020);
        ctx.drawTextWithShadow(this.textRenderer, status, 40, 70, 0xFFFFFFFF);

        int y = 95;
        for (int i = 0; i < Math.min(users.size(), 12); i++) {
            JsonObject u = users.get(i).getAsJsonObject();
            String gmail = u.has("gmail") ? u.get("gmail").getAsString() : "?";
            String lic = u.has("license") ? u.get("license").getAsString() : "?";
            boolean active = u.has("active") && u.get("active").getAsBoolean();

            ctx.drawTextWithShadow(this.textRenderer,
                    (active ? "● " : "○ ") + gmail + "  [" + lic + "]",
                    50, y, active ? 0xFF30D060 : 0xFF8A8A94);

            // Revoke tugmasi
            int bx = this.width - 150;
            RenderUtil.roundedRect(ctx, bx, y - 2, 100, 16, 4, active ? 0xFF7A0A10 : 0xFF22222A);
            ctx.drawTextWithShadow(this.textRenderer, active ? "O'CHIRISH" : "TIKLASH",
                    bx + 10, y, 0xFFFFFFFF);

            y += 22;
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int y = 95;
        int bx = this.width - 150;
        for (int i = 0; i < Math.min(users.size(), 12); i++) {
            if (mx >= bx && mx <= bx + 100 && my >= y - 2 && my <= y + 14) {
                JsonObject u = users.get(i).getAsJsonObject();
                String gmail = u.get("gmail").getAsString();
                boolean active = u.get("active").getAsBoolean();
                AuthManager.adminSetActive(gmail, !active);
                return true;
            }
            y += 22;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}