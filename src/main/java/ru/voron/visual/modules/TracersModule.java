package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import ru.voron.visual.Theme;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.NumSetting;
import ru.voron.visual.util.RenderUtil;

import java.util.*;

/** Линии к игрокам. Рисуются на экране (HUD), позиция игрока проецируется вручную. */
public class TracersModule extends Module {
    public final NumSetting range = add(new NumSetting("Range", 128, 16, 256, 16));
    public final NumSetting max = add(new NumSetting("Max", 8, 1, 20, 1));

    private final Map<UUID, Vec3d> smooth = new HashMap<>();
    private Vec3d eye;

    public TracersModule() { super("Tracers", Category.RENDER, "Lines to nearby players", false); }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        Vec3d realEye = mc.player.getEyePos();
        eye = eye == null ? realEye : eye.add(realEye.subtract(eye).multiply(0.5));

        float yaw = mc.player.getYaw(), pitch = mc.player.getPitch();
        Vec3d f = Vec3d.fromPolar(pitch, yaw);
        double yr = Math.toRadians(yaw);
        Vec3d r = new Vec3d(-Math.cos(yr), 0, -Math.sin(yr));
        Vec3d u = r.crossProduct(f);

        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        double aspect = (double) w / h;
        double tanHalf = Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);

        double r2 = range.value * range.value;
        List<PlayerEntity> list = new ArrayList<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player && p.squaredDistanceTo(mc.player) <= r2) list.add(p);
        }
        list.sort(Comparator.comparingDouble(p -> p.squaredDistanceTo(mc.player)));

        Set<UUID> seen = new HashSet<>();
        int i = 0;
        for (PlayerEntity p : list) {
            if (i >= (int) max.value) break;
            Vec3d pos = p.getBoundingBox().getCenter();
            Vec3d s = smooth.get(p.getUuid());
            s = s == null ? pos : s.add(pos.subtract(s).multiply(0.4));
            smooth.put(p.getUuid(), s);
            seen.add(p.getUuid());

            Vec3d rel = s.subtract(eye);
            double x = rel.dotProduct(r), y = rel.dotProduct(u), z = Math.max(rel.dotProduct(f), 0.05);
            double sx = w / 2.0 * (1 + x / (z * tanHalf * aspect));
            double sy = h / 2.0 * (1 - y / (z * tanHalf));
            sx = Math.max(0, Math.min(w, sx));
            sy = Math.max(0, Math.min(h, sy));
            RenderUtil.line2d(ctx, w / 2.0, h, sx, sy, Theme.accent(i * 0.1));
            i++;
        }
        smooth.keySet().retainAll(seen);
    }
}
