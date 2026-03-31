package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ClientPlayerInteractionManagerMixin {

    /**
     * Prevents right-click equipping an item if the target armor/offhand slot is locked.
     */
    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void slotlock$preventEquipToLockedSlot(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(player instanceof LocalPlayer)) return;

        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) return;

        EquipmentSlot targetSlot = player.getEquipmentSlotForItem(held);
        if (targetSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return;

        // Armor slots in PlayerInventory: 36 + index (FEET=36, LEGS=37, CHEST=38, HEAD=39)
        int inventoryIndex = 36 + targetSlot.getIndex();
        if (SlotLockManager.getInstance().isLocked(inventoryIndex)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
