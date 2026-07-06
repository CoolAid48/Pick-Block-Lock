package me.coolaid.pickBlockLock.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.coolaid.pickBlockLock.PickBlockLock;
import me.coolaid.pickBlockLock.client.PickBlockPriorityScreen;
import me.coolaid.pickBlockLock.network.PickBlockLockNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = PickBlockLock.MOD_ID, value = Dist.CLIENT)
public final class PickBlockLockNeoForgeClient {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.parse(PickBlockLock.MOD_ID));

    private static final KeyMapping OPEN_PRIORITY_SCREEN_KEY = new KeyMapping(
            "key.pickblocklock.open_priority_screen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            CATEGORY
    );

    private static boolean serverSupportsPrioritySync;

    static {
        PickBlockLock.setServerSyncer(PickBlockLockNeoForgeClient::syncPrioritySlotsToServer);
    }

    private PickBlockLockNeoForgeClient() {
    }

    @SubscribeEvent
    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(OPEN_PRIORITY_SCREEN_KEY);
    }

    @SubscribeEvent
    private static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        serverSupportsPrioritySync = event.getPlayer().connection.hasChannel(PickBlockLockNetwork.PrioritySlotsPayload.TYPE);
        PickBlockLock.syncPrioritySlotsToServer();
    }

    @SubscribeEvent
    private static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        serverSupportsPrioritySync = false;
    }

    @SubscribeEvent
    private static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_PRIORITY_SCREEN_KEY.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && !hasScreenOpen(minecraft)) {
                minecraft.setScreenAndShow(new PickBlockPriorityScreen(null));
            }
        }
    }

    private static void syncPrioritySlotsToServer(int[] slots) {
        if (serverSupportsPrioritySync) {
            ClientPacketDistributor.sendToServer(new PickBlockLockNetwork.PrioritySlotsPayload(slots));
        }
    }

    private static boolean hasScreenOpen(Minecraft minecraft) {
        try {
            return Minecraft.class.getField("screen").get(minecraft) != null;
        } catch (ReflectiveOperationException ignored) {
        }

        try {
            return minecraft.gui.getClass().getMethod("screen").invoke(minecraft.gui) != null;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
