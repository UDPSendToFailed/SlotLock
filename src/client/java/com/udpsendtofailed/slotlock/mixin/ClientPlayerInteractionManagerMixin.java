package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {

    /**
     * Prevents right-click equipping an item if the target armor/offhand slot is locked.
     */
    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void slotlock$preventEquipToLockedSlot(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (!(player instanceof ClientPlayerEntity)) return;

        ItemStack held = player.getStackInHand(hand);
        if (held.isEmpty()) return;

        EquipmentSlot targetSlot = player.getPreferredEquipmentSlot(held);
        if (targetSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return;

        // Armor slots in PlayerInventory: 36 + entitySlotId (FEET=36, LEGS=37, CHEST=38, HEAD=39)
        int inventoryIndex = 36 + targetSlot.getEntitySlotId();
        if (SlotLockManager.getInstance().isLocked(inventoryIndex)) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
