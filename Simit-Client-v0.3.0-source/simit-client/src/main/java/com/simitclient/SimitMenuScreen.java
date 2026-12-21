package com.simitclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SimitMenuScreen extends Screen {
    private static final int PURPLE = 0xFFB477FF;
    private static final int MUTED = 0xFFB9AFC8;
    private static final int PANEL = 0xEE130F1D;

    public SimitMenuScreen() {
        super(Component.literal("Simit Client"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(500, this.width - 24);
        int panelLeft = (this.width - panelWidth) / 2;
        int buttonGap = 10;
        int buttonWidth = (panelWidth - 54) / 2;
        int buttonHeight = 23;
        int panelHeight = 320;
        int top = (this.height - panelHeight) / 2 + 82;

        SimitModule[] modules = SimitModule.values();
        for (int i = 0; i < modules.length; i++) {
            SimitModule module = modules[i];
            int column = i % 2;
            int row = i / 2;
            int x = panelLeft + 18 + column * (buttonWidth + buttonGap);
            int y = top + row * 29;

            Button button = Button.builder(buttonText(module), pressed -> {
                SimitSettings.toggle(module);
                pressed.setMessage(buttonText(module));
            }).bounds(x, y, buttonWidth, buttonHeight).build();
            this.addRenderableWidget(button);
        }
    }

    private static Component buttonText(SimitModule module) {
        String state = SimitSettings.isEnabled(module) ? "AÇIK" : "KAPALI";
        return Component.literal(module.title() + "  •  " + state);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB9080710);

        int panelWidth = Math.min(500, this.width - 24);
        int panelHeight = 320;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 3, PURPLE);
        graphics.fill(left + 14, top + 56, left + panelWidth - 14, top + 57, 0xFF443450);

        graphics.drawString(this.font, "SIMIT CLIENT", left + 18, top + 17, PURPLE);
        graphics.drawString(this.font, "1.21.11  |  FABRIC  |  DARK PURPLE", left + 18, top + 34, MUTED);
        graphics.drawString(this.font, "HUD & GÖRSEL YARDIMCILAR", left + 18, top + 68, 0xFFFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawString(this.font, "Menü: Sağ SHIFT", left + 18, top + 278, MUTED);
        graphics.drawString(this.font, "Çok oyunculuda sunucu izinleri geçerlidir.", left + 18, top + 294, MUTED);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
