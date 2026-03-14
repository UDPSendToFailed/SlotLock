package com.udpsendtofailed.slotlock.mixin;

import com.udpsendtofailed.slotlock.SlotLockClient;
import com.udpsendtofailed.slotlock.SlotLockManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    @Shadow
    private Slot focusedSlot;

    /**
     * Draws a lock indicator on slots belonging to the player inventory that are locked.
     */
    @Inject(
            method = "drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V",
            at = @At("TAIL")
    )
    private void slotlock$renderLockIndicator(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!(slot.inventory instanceof PlayerInventory)) return;
        if (!SlotLockManager.getInstance().isLocked(slot.getIndex())) return;

        int x = slot.x;
        int y = slot.y;

        // Subtle red tint across the slot
        context.fill(x, y, x + 16, y + 16, 0x18FF4444);

        // Padlock at bottom-left of slot
        slotlock$drawPadlock(context, x + 1, y + 10);
    }

    /**
     * When our keybind is pressed inside the screen, toggle the lock on the hovered slot.
     */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void slotlock$onKeyPressed(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
        if (SlotLockClient.LOCK_KEY.matchesKey(keyInput)) {
            if (this.focusedSlot != null && this.focusedSlot.inventory instanceof PlayerInventory) {
                SlotLockManager.getInstance().toggle(this.focusedSlot.getIndex());
                cir.setReturnValue(true);
            }
        }
    }

    /**
     * Cancels any click action on a locked slot, or any swap targeting a locked hotbar slot.
     */
    @Inject(
            method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void slotlock$blockLockedSlotInteraction(Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
        if (slot != null && slot.inventory instanceof PlayerInventory && SlotLockManager.getInstance().isLocked(slot.getIndex())) {
            ci.cancel();
            return;
        }
        // SWAP targets a hotbar slot by index (0-8) or offhand (40)
        if (actionType == SlotActionType.SWAP && SlotLockManager.getInstance().isLocked(button)) {
            ci.cancel();
            return;
        }
        // QUICK_MOVE (shift-click) on an equippable item — block if the destination armor slot is locked
        if (actionType == SlotActionType.QUICK_MOVE && slot != null && !slot.getStack().isEmpty()) {
            PlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null) {
                ItemStack stack = slot.getStack();
                EquipmentSlot equipSlot = player.getPreferredEquipmentSlot(stack);
                if (equipSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    int armorIndex = 36 + equipSlot.getEntitySlotId();
                    if (SlotLockManager.getInstance().isLocked(armorIndex)) {
                        ci.cancel();
                        return;
                    }
                }
                // Offhand slot (shield, etc.)
                if (equipSlot == EquipmentSlot.OFFHAND && SlotLockManager.getInstance().isLocked(40)) {
                    ci.cancel();
                }
            }
        }
    }

    /**
     * Draws a 5×5 pixel padlock icon using fill calls.
     *
     *  .XXX.   shackle arch
     *  X...X   shackle sides
     *  XXXXX   body
     *  XXOXX   body + keyhole
     *  XXXXX   body
     */
    @Unique
    private static void slotlock$drawPadlock(DrawContext context, int x, int y) {
        int bg = 0x90000000;
        int gold = 0xFFFFD700;
        int body = 0xFFDAA520;
        int hole = 0xFF1A1A1A;

        // Dark background for contrast
        context.fill(x - 1, y - 1, x + 6, y + 6, bg);

        // Shackle arch
        context.fill(x + 1, y, x + 4, y + 1, gold);
        // Shackle left bar
        context.fill(x, y + 1, x + 1, y + 2, gold);
        // Shackle right bar
        context.fill(x + 4, y + 1, x + 5, y + 2, gold);

        // Body
        context.fill(x, y + 2, x + 5, y + 5, body);

        // Keyhole
        context.fill(x + 2, y + 3, x + 3, y + 4, hole);
    }
}
