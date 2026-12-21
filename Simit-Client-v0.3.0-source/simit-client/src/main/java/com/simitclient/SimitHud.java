package com.simitclient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class SimitHud {
    private static final int TEXT = 0xFFF5EEFF;
    private static final int PURPLE = 0xFFB477FF;
    private static final int CARD = 0xB8171222;

    private SimitHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(SimitClient.MOD_ID, "simit_hud"),
                SimitHud::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        int x = 10;
        int y = 10;

        if (SimitSettings.isEnabled(SimitModule.FPS_MONITOR)) {
            drawLine(graphics, x, y, "FPS  " + client.getFps());
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.COORDINATES)) {
            var pos = client.player.blockPosition();
            drawLine(graphics, x, y, "XYZ  " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ());
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.KEYSTROKES)) {
            String keys = key(client.options.keyUp, "W") + "  "
                    + key(client.options.keyLeft, "A") + "  "
                    + key(client.options.keyDown, "S") + "  "
                    + key(client.options.keyRight, "D");
            drawLine(graphics, x, y, "KEYS  " + keys);
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.CPS_COUNTER)) {
            drawLine(graphics, x, y, "CPS  L " + SimitClient.getLeftCps() + "  R " + SimitClient.getRightCps());
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.ARMOR_HUD)) {
            StringBuilder armor = new StringBuilder("ARMOR  ");
            int count = 0;
            for (ItemStack stack : client.player.getArmorSlots()) {
                if (!stack.isEmpty()) {
                    if (count > 0) armor.append("  ");
                    armor.append(stack.getHoverName().getString());
                    if (stack.isDamageableItem()) {
                        int remaining = Math.max(0, 100 - (int) (100.0 * stack.getDamageValue() / stack.getMaxDamage()));
                        armor.append(" ").append(remaining).append('%');
                    }
                    count++;
                }
            }
            if (count == 0) armor.append("empty");
            drawLine(graphics, x, y, armor.toString());
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.TARGET_HUD)
                && client.crosshairPickEntity instanceof LivingEntity target) {
            String targetText = "TARGET  " + target.getDisplayName().getString()
                    + "  " + Math.round(target.getHealth()) + " HP";
            drawLine(graphics, x, y, targetText);
            y += 19;
        }

        if (SimitSettings.isEnabled(SimitModule.AUTO_MINER)) {
            drawLine(graphics, x, y, "AUTO MINER  " + SimitAutoMiner.getStatus());
        }
    }

    private static String key(net.minecraft.client.KeyMapping mapping, String label) {
        return mapping.isDown() ? "[" + label + "]" : label;
    }

    private static void drawLine(GuiGraphics graphics, int x, int y, String text) {
        int width = Minecraft.getInstance().font.width(text) + 14;
        graphics.fill(x, y - 4, x + width, y + 13, CARD);
        graphics.fill(x, y - 4, x + 2, y + 13, PURPLE);
        graphics.drawString(Minecraft.getInstance().font, Component.literal(text), x + 7, y, TEXT);
    }
}
