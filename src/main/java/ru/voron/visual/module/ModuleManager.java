package ru.voron.visual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.voron.visual.modules.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // HUD
        modules.add(new WatermarkModule());
        modules.add(new ArrayListModule());
        modules.add(new InfoModule());
        modules.add(new ArmorModule());
        modules.add(new TargetHudModule());
        modules.add(new KeystrokesModule());
        // Render
        modules.add(new EspModule());
        modules.add(new TracersModule());
        modules.add(new HitParticlesModule());
        modules.add(new ZoomModule());
    }

    public List<Module> getAll() { return modules; }

    public List<Module> getAll(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == category) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return (T) m;
        return null;
    }

    public void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        for (Module m : modules) if (m.isEnabled()) m.onTick(mc);
    }

    public void renderHud(DrawContext ctx, float tickDelta) {
        for (Module m : modules) m.anim += ((m.isEnabled() ? 1f : 0f) - m.anim) * 0.18f;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        for (Module m : modules) if (m.isEnabled()) m.onHud(ctx, tickDelta);
    }
}
