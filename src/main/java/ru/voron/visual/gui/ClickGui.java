package ru.voron.visual.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.voron.visual.Theme;
import ru.voron.visual.VoronVisual;
import ru.voron.visual.config.Config;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.BoolSetting;
import ru.voron.visual.setting.ModeSetting;
import ru.voron.visual.setting.NumSetting;
import ru.voron.visual.setting.Setting;

/** Мышь читается напрямую через GLFW, чтобы не зависеть от изменений API ввода между версиями. */
public class ClickGui extends Screen {
    private static final int W = 110, HEAD = 18, ROW = 14, SROW = 12, GAP = 10, X0 = 20, Y0 = 20;

    private NumSetting dragging;
    private int dragX;
    private boolean prevLeft, prevRight;

    public ClickGui() { super(Text.literal("Voron Visual")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void removed() { Config.save(VoronVisual.modules.getAll()); }

    private int panelX(int i) { return X0 + i * (W + GAP); }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float td) {
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        boolean left = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (left && !prevLeft) click(mx, my, 0);
        if (right && !prevRight) click(mx, my, 1);
        if (!left) dragging = null;
        else if (dragging != null) setFromMouse(mx);
        prevLeft = left;
        prevRight = right;

        ctx.fill(0, 0, width, height, 0x70000000);
        Module hover = null;
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int px = panelX(i), y = Y0;
            ctx.fill(px, y, px + W, y + HEAD, 0xE0101018);
            ctx.fill(px, y + HEAD - 2, px + W, y + HEAD, Theme.accent(i * 0.2));
            ctx.drawTextWithShadow(textRenderer, cats[i].title, px + 6, y + 5, 0xFFFFFFFF);
            y += HEAD;
            for (Module m : VoronVisual.modules.getAll(cats[i])) {
                boolean over = inside(mx, my, px, y, W, ROW);
                if (over) hover = m;
                int bg = m.isEnabled() ? Theme.withAlpha(Theme.accent(y * 0.003), 0xB0)
                        : (over ? 0xD0202030 : 0xC0181820);
                ctx.fill(px, y, px + W, y + ROW, bg);
                ctx.drawTextWithShadow(textRenderer, m.name, px + 6, y + 3,
                        m.isEnabled() ? 0xFFFFFFFF : 0xFFAAAAAA);
                if (!m.settings.isEmpty())
                    ctx.drawTextWithShadow(textRenderer, m.expanded ? "-" : "+", px + W - 10, y + 3, 0xFF888888);
                y += ROW;
                if (m.expanded) {
                    for (Setting s : m.settings) {
                        drawSetting(ctx, s, px, y);
                        y += SROW;
                    }
                }
            }
        }
        if (hover != null) {
            String d = hover.description + "  (RMB: settings)";
            ctx.drawTextWithShadow(textRenderer, d, (width - textRenderer.getWidth(d)) / 2, height - 16, 0xFFCCCCCC);
        }
    }

    private void drawSetting(DrawContext ctx, Setting s, int px, int y) {
        ctx.fill(px, y, px + W, y + SROW, 0xD00C0C12);
        if (s instanceof BoolSetting b) {
            ctx.drawTextWithShadow(textRenderer, s.name, px + 8, y + 2, 0xFFDDDDDD);
            String t = b.value ? "ON" : "OFF";
            ctx.drawTextWithShadow(textRenderer, t, px + W - 6 - textRenderer.getWidth(t), y + 2,
                    b.value ? Theme.accent(0) : 0xFF777777);
        } else if (s instanceof NumSetting n) {
            double ratio = (n.value - n.min) / (n.max - n.min);
            ctx.fill(px, y, px + (int) (W * ratio), y + SROW, Theme.withAlpha(Theme.accent(0), 0x70));
            ctx.drawTextWithShadow(textRenderer, s.name, px + 8, y + 2, 0xFFDDDDDD);
            String t = n.display();
            ctx.drawTextWithShadow(textRenderer, t, px + W - 6 - textRenderer.getWidth(t), y + 2, 0xFFFFFFFF);
        } else if (s instanceof ModeSetting md) {
            ctx.drawTextWithShadow(textRenderer, s.name, px + 8, y + 2, 0xFFDDDDDD);
            String t = md.get();
            ctx.drawTextWithShadow(textRenderer, t, px + W - 6 - textRenderer.getWidth(t), y + 2, Theme.accent(0));
        }
    }

    private void setFromMouse(double mx) {
        if (dragging == null) return;
        double ratio = Math.max(0, Math.min(1, (mx - dragX) / W));
        double v = dragging.min + ratio * (dragging.max - dragging.min);
        v = Math.round(v / dragging.step) * dragging.step;
        dragging.value = Math.max(dragging.min, Math.min(dragging.max, v));
    }

    private void click(double mx, double my, int btn) {
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int px = panelX(i), y = Y0 + HEAD;
            for (Module m : VoronVisual.modules.getAll(cats[i])) {
                if (inside(mx, my, px, y, W, ROW)) {
                    if (btn == 0) m.toggle();
                    else if (btn == 1 && !m.settings.isEmpty()) m.expanded = !m.expanded;
                    return;
                }
                y += ROW;
                if (m.expanded) {
                    for (Setting s : m.settings) {
                        if (inside(mx, my, px, y, W, SROW)) {
                            if (btn == 0) {
                                if (s instanceof BoolSetting b) b.value = !b.value;
                                else if (s instanceof ModeSetting md) md.cycle();
                                else if (s instanceof NumSetting n) {
                                    dragging = n;
                                    dragX = px;
                                    setFromMouse(mx);
                                }
                            }
                            return;
                        }
                        y += SROW;
                    }
                }
            }
        }
    }
}
