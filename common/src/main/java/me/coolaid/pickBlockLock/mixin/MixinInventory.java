package me.coolaid.pickBlockLock.mixin;

import me.coolaid.pickBlockLock.PickBlockLock;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class MixinInventory {
    @Inject(method = "findSlotMatchingItem", at = @At("HEAD"), cancellable = true)
    private void pickblocklock$findPriorityMatchingItem(ItemStack targetStack, CallbackInfoReturnable<Integer> info) {
        if (!PickBlockLock.isPickBlockActive()) {
            return;
        }

        int slot = PickBlockLock.findPriorityMatchingSlot((Inventory) (Object) this, targetStack);
        if (slot != Inventory.NOT_FOUND_INDEX) {
            info.setReturnValue(slot);
        }
    }

    @Inject(method = "getSuitableHotbarSlot", at = @At("HEAD"), cancellable = true)
    private void pickblocklock$getPriorityHotbarSlot(CallbackInfoReturnable<Integer> info) {
        if (!PickBlockLock.isPickBlockActive()) {
            return;
        }

        int slot = PickBlockLock.findPriorityHotbarSlot((Inventory) (Object) this);
        if (slot != Inventory.NOT_FOUND_INDEX) {
            info.setReturnValue(slot);
        }
    }
}
