package com.voron;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VoronVisual implements ClientModInitializer {

public static KeyBinding zoomKey;

@Override
public void onInitializeClient() {
    System.out.println("[Voron Visual] Мод успешно загружен!");

    zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.voron.zoom",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "category.voron.visual"
    ));
}
}
