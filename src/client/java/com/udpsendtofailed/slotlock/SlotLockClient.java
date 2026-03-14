package com.udpsendtofailed.slotlock;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SlotLockClient implements ClientModInitializer {

    public static final KeyBinding LOCK_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.slotlock.toggle",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_LEFT_ALT,
                    KeyBinding.Category.INVENTORY
            )
    );

    @Override
    public void onInitializeClient() {
        SlotLockManager.getInstance().load();

        // When no screen is open, toggle the lock on the selected hotbar slot
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (LOCK_KEY.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    int selected = client.player.getInventory().getSelectedSlot();
                    SlotLockManager.getInstance().toggle(selected);
                }
            }
        });
    }
}
