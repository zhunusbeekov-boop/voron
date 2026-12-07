package ru.voron.visual.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import ru.voron.visual.Theme;

public class RenderUtil {

    public static void label(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        int w = tr.getWidth(text);
        ctx.fill(x, y, x + w + 8, y + 12, 0x90000000);
        ctx.fill(x, y, x + 2, y + 12, Theme.accent(y * 0.004));
        ctx.drawTextWithShadow(tr, text, x + 5, y + 2, color);
    }

    /** Рисует линию из маленьких квадратиков (без низкоуровневого рендера). */
    public static void line2d(DrawContext ctx, double x1, double y1, double x2, double y2, int color) {
        double dx = x2 - x1, dy = y2 - y1;
        int steps = (int) Math.min(700, Math.max(Math.abs(dx), Math.abs(dy)) / 2);
        if (steps < 1) return;
        for (int i = 0; i <= steps; i++) {
            int px = (int) (x1 + dx * i / steps);
            int py = (int) (y1 + dy * i / steps);
            ctx.fill(px, py, px + 2, py + 2, color);
        }
    }

    public static int ping(MinecraftClient mc) {
        if (mc.player == null || mc.getNetworkHandler() == null) return 0;
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? 0 : e.getLatency();
    }
}
