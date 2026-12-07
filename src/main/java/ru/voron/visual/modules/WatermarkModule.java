package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import ru.voron.visual.Theme;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.BoolSetting;

public class WatermarkModule extends Module {
    public final BoolSetting showName = add(new BoolSetting("Username", true));

    public WatermarkModule() { super("Watermark", Category.HUD, "Voron Visual logo", true); }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        String title = "Voron Visual";
        String extra = showName.value ? "  |  " + mc.player.getName().getString() : "";
        int w = tr.getWidth(title) + tr.getWidth(extra) + 10;
        ctx.fill(2, 2, 2 + w, 15, 0x90000000);
        ctx.fill(2, 2, 4, 15, Theme.accent(0));
        ctx.fill(2, 15, 2 + w, 16, Theme.accent(0.3));
        int x = 7;
        for (int i = 0; i < title.length(); i++) {
            String ch = String.valueOf(title.charAt(i));
            ctx.drawTextWithShadow(tr, ch, x, 5, Theme.accent(i * 0.06));
            x += tr.getWidth(ch);
        }
        if (!extra.isEmpty()) ctx.drawTextWithShadow(tr, extra, x, 5, 0xFFB0B0B0);
    }
}
