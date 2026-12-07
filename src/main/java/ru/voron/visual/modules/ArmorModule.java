package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import ru.voron.visual.Theme;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;

public class ArmorModule extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorModule() { super("ArmorHUD", Category.HUD, "Armor and durability above hotbar", true); }

    @Override
    public void onHud(DrawContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();
        int x = w / 2 - 36;
        int y = h - 68;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, y);
                if (stack.isDamageable() && stack.getMaxDamage() > 0) {
                    float f = (float) (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                    ctx.fill(x + 1, y + 17, x + 15, y + 18, 0xFF202020);
                    ctx.fill(x + 1, y + 17, x + 1 + (int) (14 * f), y + 18,
                            Theme.lerp(0xFFFF4040, 0xFF40FF70, f));
                }
            }
            x += 18;
        }
    }
}
