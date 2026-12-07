package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.BoolSetting;
import ru.voron.visual.util.RenderUtil;

public class InfoModule extends Module {
    public final BoolSetting coords = add(new BoolSetting("Coords", true));
    public final BoolSetting speed = add(new BoolSetting("Speed", true));
    public final BoolSetting fps = add(new BoolSetting("FPS", true));
    public final BoolSetting ping = add(new BoolSetting("Ping", true));

    private double px, pz;
    private float bps;
    private boolean init;

    public InfoModule() { super("Info", Category.HUD, "Coords, speed, FPS, ping", true); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!init) { px = mc.player.getX(); pz = mc.player.getZ(); init = true; }
        double dx = mc.player.getX() - px, dz = mc.player.getZ() - pz;
        float inst = (float) Math.sqrt(dx * dx + dz * dz) * 20f;
        bps += (inst - bps) * 0.2f;
        px = mc.player.getX();
        pz = mc.player.getZ();
    }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int y = 20;
        if (coords.value) {
            RenderUtil.label(ctx, mc.textRenderer, String.format("XYZ  %.1f  %.1f  %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), 2, y, 0xFFFFFFFF);
            y += 13;
        }
        if (speed.value) {
            RenderUtil.label(ctx, mc.textRenderer, String.format("Speed  %.1f b/s", bps), 2, y, 0xFFFFFFFF);
            y += 13;
        }
        if (fps.value) {
            RenderUtil.label(ctx, mc.textRenderer, "FPS  " + mc.getCurrentFps(), 2, y, 0xFFFFFFFF);
            y += 13;
        }
        if (ping.value) {
            RenderUtil.label(ctx, mc.textRenderer, "Ping  " + RenderUtil.ping(mc) + " ms", 2, y, 0xFFFFFFFF);
        }
    }
}
