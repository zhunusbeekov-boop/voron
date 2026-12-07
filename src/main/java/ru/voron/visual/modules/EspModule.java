package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.BoolSetting;
import ru.voron.visual.setting.NumSetting;

/**
 * ESP через встроенное свечение игры (через стены).
 * Само свечение включает EntityMixin, спрашивая shouldGlow().
 */
public class EspModule extends Module {
    public final BoolSetting players = add(new BoolSetting("Players", true));
    public final BoolSetting items = add(new BoolSetting("Items", false));
    public final NumSetting range = add(new NumSetting("Range", 128, 16, 256, 16));

    public EspModule() { super("ESP", Category.RENDER, "Glowing outline through walls", false); }

    public boolean shouldGlow(Entity e) {
        if (!isEnabled()) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || e == mc.player) return false;
        boolean ok = (players.value && e instanceof PlayerEntity) || (items.value && e instanceof ItemEntity);
        if (!ok) return false;
        return e.squaredDistanceTo(mc.player) <= range.value * range.value;
    }
}
