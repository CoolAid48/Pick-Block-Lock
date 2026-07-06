package me.coolaid.pickBlockLock.mixin;

import me.coolaid.pickBlockLock.PickBlockLock;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl implements ServerGamePacketListener {
    @Inject(method = "tryPickItem", at = @At("HEAD"))
    private void pickblocklock$beginPickBlock(ItemStack itemStack, CallbackInfo info) {
        PickBlockLock.beginPickBlock();
    }

    @Inject(method = "tryPickItem", at = @At("RETURN"))
    private void pickblocklock$endPickBlock(ItemStack itemStack, CallbackInfo info) {
        PickBlockLock.endPickBlock();
    }
}
