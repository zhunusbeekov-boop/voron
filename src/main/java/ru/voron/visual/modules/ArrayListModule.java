package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import ru.voron.visual.Theme;
import ru.voron.visual.VoronVisual;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;

import java.util.ArrayList;
import java.util.List;

public class ArrayListModule extends Module {
    public ArrayListModule() { super("ArrayList", Category.HUD, "List of enabled modules", true); }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        List<Module> shown = new ArrayList<>();
        for (Module m : VoronVisual.modules.getAll()) if (m.anim > 0.02f) shown.add(m);
        shown.sort((a, b) -> tr.getWidth(b.name) - tr.getWidth(a.name));

        int w = mc.getWindow().getScaledWidth();
        int y = 2, i = 0;
        for (Module m : shown) {
            float a = m.anim;
            int tw = tr.getWidth(m.name);
            int x = (int) (w - (tw + 8) * a);
            int color = Theme.accent(i * 0.08);
            ctx.fill(x - 3, y, w, y + 12, 0x90000000);
            ctx.fill(w - 2, y, w, y + 12, color);
            ctx.drawTextWithShadow(tr, m.name, x, y + 2, color);
            y += (int) (12 * a);
            i++;
        }
    }
}
