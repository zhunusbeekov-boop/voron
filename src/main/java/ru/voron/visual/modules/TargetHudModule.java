package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import ru.voron.visual.Theme;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;

public class TargetHudModule extends Module {
    private static LivingEntity target;
    private static long lastHit;
    private float shown;

    public TargetHudModule() { super("TargetHUD", Category.HUD, "Health of the last entity you hit", true); }

    public static void hit(LivingEntity e) {
        target = e;
        lastHit = System.currentTimeMillis();
    }

    @Override
    public void onHud(DrawContext ctx, float td) {
        if (target == null) return;
        if (System.currentTimeMillis() - lastHit > 4000 || target.isRemoved()) { target = null; return; }

        MinecraftClient mc = MinecraftClient.getInstance();
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int x = w / 2 + 24, y = h / 2 + 24, bw = 120, bh = 34;

        float max = Math.max(1f, target.getMaxHealth());
        float hp = Math.max(0f, target.getHealth());
        shown += (hp - shown) * 0.12f;

        ctx.fill(x, y, x + bw, y + bh, 0xA0000000);
        ctx.fill(x, y, x + 2, y + bh, Theme.accent(0));
        ctx.drawTextWithShadow(mc.textRenderer, target.getName().getString(), x + 7, y + 5, 0xFFFFFFFF);
        ctx.fill(x + 7, y + 20, x + bw - 7, y + 26, 0xFF202028);
        int fill = (int) ((bw - 14) * Math.min(1f, shown / max));
        ctx.fill(x + 7, y + 20, x + 7 + fill, y + 26, Theme.accent(0.2));
        String t = String.format("%.1f", hp);
        ctx.drawTextWithShadow(mc.textRenderer, t, x + bw - 7 - mc.textRenderer.getWidth(t), y + 5, 0xFFB0B0B0);
    }
}
