package me.coolaid.pickBlockLock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class PickBlockLock {
    public static final String MOD_ID = "pickblocklock";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config", "pickblocklock.json");
    private static final ThreadLocal<Boolean> PICK_BLOCK_ACTIVE = ThreadLocal.withInitial(() -> false);
    private static final Map<UUID, int[]> SERVER_PRIORITY_SLOTS = new ConcurrentHashMap<>();

    private static Config config = new Config();
    private static Consumer<int[]> serverSyncer = slots -> {
    };

    public static void init() {
        loadConfig();
    }

    public static void beginPickBlock() {
        PICK_BLOCK_ACTIVE.set(true);
    }

    public static void endPickBlock() {
        PICK_BLOCK_ACTIVE.remove();
    }

    public static boolean isPickBlockActive() {
        return PICK_BLOCK_ACTIVE.get();
    }

    public static int findPriorityMatchingSlot(Inventory inventory, ItemStack targetStack) {
        if (targetStack.isEmpty()) {
            return Inventory.NOT_FOUND_INDEX;
        }

        for (int slot : getPrioritySlots(inventory)) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(targetStack, stack)) {
                return slot;
            }
        }

        return Inventory.NOT_FOUND_INDEX;
    }

    public static int findPriorityHotbarSlot(Inventory inventory) {
        int[] slots = getPrioritySlots(inventory);

        if (slots.length == 0) {
            return Inventory.NOT_FOUND_INDEX;
        }

        int slot = findPriorityHotbarSlot(inventory, slots, true, ItemStack::isEmpty);
        if (slot != Inventory.NOT_FOUND_INDEX) {
            return slot;
        }

        return findPriorityHotbarSlot(inventory, slots, false, stack -> true);
    }

    public static boolean isPrioritySlot(int slot) {
        for (int prioritySlot : getPrioritySlots()) {
            if (prioritySlot == slot) {
                return true;
            }
        }

        return false;
    }

    public static void setPrioritySlot(int slot, boolean priority) {
        if (!Inventory.isHotbarSlot(slot)) {
            return;
        }

        Set<Integer> slots = new LinkedHashSet<>();
        for (int prioritySlot : getPrioritySlots()) {
            slots.add(prioritySlot);
        }

        if (priority) {
            slots.add(slot);
        } else {
            slots.remove(slot);
        }

        config.prioritySlots = slots.stream().mapToInt(value -> value + 1).toArray();
        saveConfig();
        syncPrioritySlotsToServer();
    }

    public static void togglePrioritySlot(int slot) {
        setPrioritySlot(slot, !isPrioritySlot(slot));
    }

    public static int[] getPrioritySlots() {
        if (config.prioritySlots == null) {
            return new int[0];
        }

        return normalizeSlots(Arrays.stream(config.prioritySlots)
                .map(slot -> slot - 1)
                .toArray());
    }

    public static void setServerSyncer(Consumer<int[]> serverSyncer) {
        PickBlockLock.serverSyncer = serverSyncer == null ? slots -> {
        } : serverSyncer;
    }

    public static void syncPrioritySlotsToServer() {
        serverSyncer.accept(getPrioritySlots());
    }

    public static void updateServerPrioritySlots(Player player, int[] prioritySlots) {
        SERVER_PRIORITY_SLOTS.put(player.getUUID(), normalizeSlots(prioritySlots));
    }

    public static void clearServerPrioritySlots(Player player) {
        SERVER_PRIORITY_SLOTS.remove(player.getUUID());
    }

    private static int[] getPrioritySlots(Inventory inventory) {
        int[] syncedSlots = SERVER_PRIORITY_SLOTS.get(inventory.player.getUUID());
        return syncedSlots == null ? getPrioritySlots() : Arrays.copyOf(syncedSlots, syncedSlots.length);
    }

    private static int[] normalizeSlots(int[] slots) {
        if (slots == null) {
            return new int[0];
        }

        return Arrays.stream(slots)
                .filter(Inventory::isHotbarSlot)
                .distinct()
                .toArray();
    }

    private static int findPriorityHotbarSlot(Inventory inventory, int[] prioritySlots, boolean includeSelected, Predicate<ItemStack> predicate) {
        int selectedSlot = inventory.getSelectedSlot();
        int selectionSize = Inventory.getSelectionSize();
        int startOffset = includeSelected ? 0 : 1;

        for (int offset = startOffset; offset < selectionSize + startOffset; offset++) {
            int slot = (selectedSlot + offset) % selectionSize;
            if (containsSlot(prioritySlots, slot) && predicate.test(inventory.getItem(slot))) {
                return slot;
            }
        }

        return Inventory.NOT_FOUND_INDEX;
    }

    private static boolean containsSlot(int[] slots, int slot) {
        for (int configuredSlot : slots) {
            if (configuredSlot == slot) {
                return true;
            }
        }

        return false;
    }

    private static void loadConfig() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            if (Files.exists(CONFIG_PATH)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                    Config loadedConfig = GSON.fromJson(reader, Config.class);
                    config = loadedConfig == null ? new Config() : loadedConfig;
                }
            }

            normalizeConfig();
            saveConfig();
        } catch (IOException ignored) {
            config = new Config();
        }
    }

    private static void saveConfig() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException ignored) {
        }
    }

    private static void normalizeConfig() {
        List<Integer> slots = new ArrayList<>();

        if (config.prioritySlots != null) {
            for (int slot : config.prioritySlots) {
                if (slot >= 1 && slot <= Inventory.getSelectionSize() && !slots.contains(slot)) {
                    slots.add(slot);
                }
            }
        }

        config.prioritySlots = slots.stream().mapToInt(Integer::intValue).toArray();
    }

    private static final class Config {
        private int[] prioritySlots = new int[0];
    }
}
