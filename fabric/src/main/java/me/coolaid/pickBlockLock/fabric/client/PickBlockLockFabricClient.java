package me.coolaid.pickBlockLock.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.coolaid.pickBlockLock.PickBlockLock;
import me.coolaid.pickBlockLock.client.PickBlockPriorityScreen;
import me.coolaid.pickBlockLock.network.PickBlockLockNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PickBlockLockFabricClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.parse(PickBlockLock.MOD_ID));

    private static final KeyMapping OPEN_PRIORITY_SCREEN_KEY = new KeyMapping(
            "key.pickblocklock.open_priority_screen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            CATEGORY
    );

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(OPEN_PRIORITY_SCREEN_KEY);
        PickBlockLock.setServerSyncer(PickBlockLockFabricClient::syncPrioritySlotsToServer);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> PickBlockLock.syncPrioritySlotsToServer());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_PRIORITY_SCREEN_KEY.consumeClick()) {
                if (client.player != null && !hasScreenOpen(client)) {
                    client.setScreenAndShow(new PickBlockPriorityScreen(null));
                }
            }
        });
    }

    private static void syncPrioritySlotsToServer(int[] slots) {
        try {
            if (ClientPlayNetworking.canSend(PickBlockLockNetwork.PrioritySlotsPayload.TYPE)) {
                ClientPlayNetworking.send(new PickBlockLockNetwork.PrioritySlotsPayload(slots));
            }
        } catch (IllegalStateException ignored) {
        }
    }

    private static boolean hasScreenOpen(net.minecraft.client.Minecraft minecraft) {
        try {
            return net.minecraft.client.Minecraft.class.getField("screen").get(minecraft) != null;
        } catch (ReflectiveOperationException ignored) {
        }

        try {
            return minecraft.gui.getClass().getMethod("screen").invoke(minecraft.gui) != null;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
