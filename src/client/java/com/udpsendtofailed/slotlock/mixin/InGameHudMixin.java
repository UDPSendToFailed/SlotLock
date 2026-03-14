package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void slotlock$renderHotbarLockIndicators(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        int hotbarX = screenWidth / 2 - 91;
        int hotbarY = screenHeight - 19;

        for (int slot = 0; slot < 9; slot++) {
            if (SlotLockManager.getInstance().isLocked(slot)) {
                // Item area starts at +3,+3 inside the hotbar slot frame
                int itemX = hotbarX + slot * 20 + 3;
                int itemY = hotbarY + 3;

                // Subtle tint
                context.fill(itemX, itemY, itemX + 16, itemY + 16, 0x18FF4444);

                // Small padlock at bottom-left of the slot item area
                slotlock$drawPadlock(context, itemX + 1, itemY + 10);
            }
        }
    }

    @Unique
    private static void slotlock$drawPadlock(DrawContext context, int x, int y) {
        int bg = 0x90000000;
        int gold = 0xFFFFD700;
        int body = 0xFFDAA520;
        int hole = 0xFF1A1A1A;

        context.fill(x - 1, y - 1, x + 6, y + 6, bg);
        context.fill(x + 1, y, x + 4, y + 1, gold);
        context.fill(x, y + 1, x + 1, y + 2, gold);
        context.fill(x + 4, y + 1, x + 5, y + 2, gold);
        context.fill(x, y + 2, x + 5, y + 5, body);
        context.fill(x + 2, y + 3, x + 3, y + 4, hole);
    }
}
