package com.udpsendtofailed.slotlock;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class SlotLockClient implements ClientModInitializer {

    public static final KeyMapping LOCK_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.slotlock.toggle",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_LEFT_ALT,
                    KeyMapping.Category.INVENTORY
            )
    );

    @Override
    public void onInitializeClient() {
        SlotLockManager.getInstance().load();

        // When no screen is open, toggle the lock on the selected hotbar slot
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (LOCK_KEY.consumeClick()) {
                if (client.screen == null && client.player != null) {
                    int selected = client.player.getInventory().getSelectedSlot();
                    SlotLockManager.getInstance().toggle(selected);
                }
            }
        });
    }
}
