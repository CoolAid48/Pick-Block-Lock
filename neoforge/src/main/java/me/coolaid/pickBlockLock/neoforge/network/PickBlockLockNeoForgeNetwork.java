package me.coolaid.pickBlockLock.neoforge.network;

import me.coolaid.pickBlockLock.PickBlockLock;
import me.coolaid.pickBlockLock.network.PickBlockLockNetwork;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = PickBlockLock.MOD_ID)
public final class PickBlockLockNeoForgeNetwork {
    private PickBlockLockNeoForgeNetwork() {
    }

    @SubscribeEvent
    private static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PickBlockLock.MOD_ID);

        registrar.playToServer(
                PickBlockLockNetwork.PrioritySlotsPayload.TYPE,
                PickBlockLockNetwork.PrioritySlotsPayload.CODEC,
                (payload, context) -> PickBlockLock.updateServerPrioritySlots(context.player(), payload.slots())
        );
    }

    @SubscribeEvent
    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PickBlockLock.clearServerPrioritySlots(event.getEntity());
    }
}
