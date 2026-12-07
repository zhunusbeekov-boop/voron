package ru.voron.visual.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.lwjgl.glfw.GLFW;
import ru.voron.visual.module.Category;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.NumSetting;

public class ZoomModule extends Module {
    public final NumSetting fov = add(new NumSetting("FOV", 30, 30, 70, 5));
    private Integer previous;

    public ZoomModule() { super("Zoom", Category.RENDER, "Hold C to zoom", false); }

    @Override
    public void onTick(MinecraftClient mc) {
        boolean zoom = mc.currentScreen == null
                && GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
        SimpleOption<Integer> opt = mc.options.getFov();
        if (zoom) {
            if (previous == null) previous = opt.getValue();
            opt.setValue((int) fov.value);
        } else {
            restore(mc);
        }
    }

    @Override
    public void onDisable() { restore(MinecraftClient.getInstance()); }

    private void restore(MinecraftClient mc) {
        if (previous != null) {
            mc.options.getFov().setValue(previous);
            previous = null;
        }
    }
}
