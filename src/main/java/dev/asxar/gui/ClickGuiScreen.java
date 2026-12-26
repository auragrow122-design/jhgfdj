package dev.asxar.gui;

import dev.asxar.module.Category;
import dev.asxar.module.Module;
import dev.asxar.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 190;
    private static final int PANEL_H = 260;
    private static final int GAP = 18;
    private static final int BG = 0xF0101014;
    private static final int PANEL = 0xFF16161C;
    private static final int ACCENT = 0xFFE01020;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFF8A8A94;

    public ClickGuiScreen() {
        super(Text.literal("ASXAR"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x90000000); // fon

        int totalW = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int startY = (this.height - PANEL_H) / 2;

        int i = 0;
        for (Category cat : Category.values()) {
            int px = startX + i * (PANEL_W + GAP);
            renderPanel(ctx, cat, px, startY, mouseX, mouseY);
            i++;
        }

        // Watermark
        ctx.drawTextWithShadow(this.textRenderer, "ASXAR", 12, 10, ACCENT);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderPanel(DrawContext ctx, Category cat, int x, int y, int mx, int my) {
        RenderUtil.roundedRect(ctx, x, y, PANEL_W, PANEL_H, 12, PANEL);
        RenderUtil.roundedRect(ctx, x, y, PANEL_W, 30, 12, ACCENT);
        ctx.drawTextWithShadow(this.textRenderer, cat.label, x + 10, y + 10, TEXT);

        List<Module> mods = ModuleManager.byCategory(cat);
        int my0 = y + 38;
        for (Module m : mods) {
            boolean hover = mx >= x + 8 && mx <= x + PANEL_W - 8 && my >= my0 && my <= my0 + 22;
            int rowBg = m.isEnabled() ? 0xFF3A0A10 : (hover ? 0xFF22222A : 0x00000000);
            if (rowBg != 0) RenderUtil.roundedRect(ctx, x + 8, my0, PANEL_W - 16, 22, 6, rowBg);

            ctx.drawTextWithShadow(this.textRenderer, m.getName(), x + 16, my0 + 7,
                    m.isEnabled() ? ACCENT : TEXT);
            my0 += 26;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int totalW = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int startY = (this.height - PANEL_H) / 2;

        int i = 0;
        for (Category cat : Category.values()) {
            int px = startX + i * (PANEL_W + GAP);
            List<Module> mods = ModuleManager.byCategory(cat);
            int my0 = startY + 38;
            for (Module m : mods) {
                if (mouseX >= px + 8 && mouseX <= px + PANEL_W - 8
                        && mouseY >= my0 && mouseY <= my0 + 22) {
                    m.toggle();
                    return true;
                }
                my0 += 26;
            }
            i++;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}