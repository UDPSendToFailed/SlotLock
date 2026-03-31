package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin {

    /**
     * Prevents the player from dropping an item via Q when the selected hotbar slot is locked.
     */
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void slotlock$preventLockedDrop(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        Inventory inventory = self.getInventory();
        if (SlotLockManager.getInstance().isLocked(inventory.getSelectedSlot())) {
            cir.setReturnValue(false);
        }
    }
}
