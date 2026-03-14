package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow @Final public GameOptions options;
    @Shadow public ClientPlayerEntity player;

    /**
     * Before input events are processed, consume the swap-hands key press
     * if either the selected hotbar slot or the offhand slot is locked.
     */
    @Inject(method = "handleInputEvents", at = @At("HEAD"))
    private void slotlock$consumeLockedSwapKey(CallbackInfo ci) {
        if (this.player == null) return;
        int selected = this.player.getInventory().getSelectedSlot();
        if (SlotLockManager.getInstance().isLocked(selected) || SlotLockManager.getInstance().isLocked(40)) {
            // Drain all pending presses so handleInputEvents never sees them
            while (this.options.swapHandsKey.wasPressed()) {
                // consumed
            }
        }
    }
}
