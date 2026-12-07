package ru.voron.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.voron.visual.config.Config;
import ru.voron.visual.gui.ClickGui;
import ru.voron.visual.module.ModuleManager;
import ru.voron.visual.modules.HitParticlesModule;
import ru.voron.visual.modules.TargetHudModule;

public class VoronVisual implements ClientModInitializer {
    public static final String NAME = "Voron Visual";
    public static ModuleManager modules;
    private boolean prevOpenKey;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        Config.load(modules.getAll());

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !prevOpenKey && mc.currentScreen == null && mc.player != null) {
                mc.setScreen(new ClickGui());
            }
            prevOpenKey = down;
            modules.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("voronvisual", "hud"),
                (ctx, tickCounter) -> modules.renderHud(ctx, 0f));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world instanceof ClientWorld cw && player == MinecraftClient.getInstance().player) {
                if (entity instanceof LivingEntity le) TargetHudModule.hit(le);
                HitParticlesModule hp = modules.get(HitParticlesModule.class);
                if (hp != null) hp.spawn(cw, entity);
            }
            return ActionResult.PASS;
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save(modules.getAll()));
    }
}
