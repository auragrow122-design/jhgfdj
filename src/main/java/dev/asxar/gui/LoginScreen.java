package dev.asxar.gui;

import dev.asxar.AsxarClient;
import dev.asxar.auth.AuthManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class LoginScreen extends Screen {
    private TextFieldWidget gmailField;
    private TextFieldWidget passField;

    public LoginScreen() {
        super(Text.literal("ASXAR — Kirish"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        gmailField = new TextFieldWidget(this.textRenderer, cx - 100, cy - 40, 200, 20,
                Text.literal("Gmail"));
        passField = new TextFieldWidget(this.textRenderer, cx - 100, cy - 10, 200, 20,
                Text.literal("Parol"));

        this.addDrawableChild(gmailField);
        this.addDrawableChild(passField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("KIRISH"), b -> {
            boolean ok = AuthManager.login(gmailField.getText().trim(), passField.getText());
            if (ok) {
                this.close();
                AsxarClient.onAuthenticated();
            } else {
                // xato matni
            }
        }).dimensions(cx - 100, cy + 30, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);
        RenderUtil.roundedRect(ctx, this.width / 2 - 140, this.height / 2 - 110, 280, 220, 16, 0xF0101014);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "ASXAR", this.width / 2,
                this.height / 2 - 90, 0xFFE01020);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Gmail va parolni kiriting",
                this.width / 2, this.height / 2 - 70, 0xFF8A8A94);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}