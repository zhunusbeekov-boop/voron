package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.voron.visual.Theme;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;

public class KeystrokesModule extends Module {
    private final float[] a = new float[4];

    public KeystrokesModule() { super("Keystrokes", Category.HUD, "WASD display", false); }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean[] down = {
                mc.options.forwardKey.isPressed(), mc.options.leftKey.isPressed(),
                mc.options.backKey.isPressed(), mc.options.rightKey.isPressed()
        };
        String[] names = {"W", "A", "S", "D"};
        int s = 20, x0 = 8, y0 = mc.getWindow().getScaledHeight() / 2 - 20;
        int[][] pos = {{x0 + s + 2, y0}, {x0, y0 + s + 2}, {x0 + s + 2, y0 + s + 2}, {x0 + 2 * (s + 2), y0 + s + 2}};
        for (int i = 0; i < 4; i++) {
            a[i] += ((down[i] ? 1f : 0f) - a[i]) * 0.3f;
            int bg = Theme.lerp(0x90000000, Theme.withAlpha(Theme.accent(i * 0.1), 0xD0), a[i]);
            ctx.fill(pos[i][0], pos[i][1], pos[i][0] + s, pos[i][1] + s, bg);
            int tw = mc.textRenderer.getWidth(names[i]);
            ctx.drawTextWithShadow(mc.textRenderer, names[i], pos[i][0] + (s - tw) / 2, pos[i][1] + 6, 0xFFFFFFFF);
        }
    }
}
