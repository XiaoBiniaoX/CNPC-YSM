package top.cnpcysmcompat.editor.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** ModelYSM-1.0.0 FlatButton, mapped to Forge 1.20.1 names. */
final class NpcWheelButton extends Button {
    NpcWheelButton(int x, int y, int width, int height, Component text, OnPress onPress) {
        super(x, y, width, height, text, onPress, DEFAULT_NARRATION);
    }

    @Override public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY();
        g.fillGradient(x, y, x + width, y + height, -12369342, -12369342);
        if (isHoveredOrFocused()) {
            g.fillGradient(x, y + 1, x + 1, y + height - 1, -790560, -790560);
            g.fillGradient(x, y, x + width, y + 1, -790560, -790560);
            g.fillGradient(x + width - 1, y + 1, x + width, y + height - 1, -790560, -790560);
            g.fillGradient(x, y + height - 1, x + width, y + height, -790560, -790560);
        }
        var font = Minecraft.getInstance().font;
        String text = getMessage().getString();
        if (font.width(text) > width - 4) text = font.plainSubstrByWidth(text, Math.max(1, width - 4 - font.width("…"))) + "…";
        int tx = x + (width - font.width(text)) / 2;
        int ty = y + Mth.clamp((height - 8) / 2, 1, Math.max(1, height - 9));
        g.drawString(font, text, tx, ty, 15986656, false);
    }
}
