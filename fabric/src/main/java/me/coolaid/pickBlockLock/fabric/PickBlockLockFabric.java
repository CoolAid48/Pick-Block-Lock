package me.coolaid.pickBlockLock.fabric;

import me.coolaid.pickBlockLock.PickBlockLock;
import me.coolaid.pickBlockLock.network.PickBlockLockNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class PickBlockLockFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        PickBlockLock.init();

        PayloadTypeRegistry.serverboundPlay().register(
                PickBlockLockNetwork.PrioritySlotsPayload.TYPE,
                PickBlockLockNetwork.PrioritySlotsPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                PickBlockLockNetwork.PrioritySlotsPayload.TYPE,
                (payload, context) -> PickBlockLock.updateServerPrioritySlots(context.player(), payload.slots())
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> PickBlockLock.clearServerPrioritySlots(handler.player)
        );
    }
}
