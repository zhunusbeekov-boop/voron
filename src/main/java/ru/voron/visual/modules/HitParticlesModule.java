package ru.voron.visual.modules;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.ModeSetting;
import ru.voron.visual.setting.NumSetting;

import java.util.Random;

public class HitParticlesModule extends Module {
    public final ModeSetting type = add(new ModeSetting("Type", 0, "Crit", "Star", "Hearts", "Flame"));
    public final NumSetting amount = add(new NumSetting("Amount", 12, 1, 40, 1));
    private final Random r = new Random();

    public HitParticlesModule() { super("HitParticles", Category.RENDER, "Particles when you hit something", false); }

    public void spawn(ClientWorld w, Entity e) {
        if (!isEnabled()) return;
        ParticleEffect p;
        switch (type.index) {
            case 1: p = ParticleTypes.END_ROD; break;
            case 2: p = ParticleTypes.HEART; break;
            case 3: p = ParticleTypes.FLAME; break;
            default: p = ParticleTypes.CRIT; break;
        }
        int n = (int) amount.value;
        for (int i = 0; i < n; i++) {
            double x = e.getX() + (r.nextDouble() - 0.5) * e.getWidth() * 1.5;
            double y = e.getY() + r.nextDouble() * e.getHeight();
            double z = e.getZ() + (r.nextDouble() - 0.5) * e.getWidth() * 1.5;
            w.addParticleClient(p, x, y, z, (r.nextDouble() - 0.5) * 0.4, r.nextDouble() * 0.3, (r.nextDouble() - 0.5) * 0.4);
        }
    }
}
