package me.coolaid.pickBlockLock.client;

import me.coolaid.pickBlockLock.PickBlockLock;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class PickBlockPriorityScreen extends Screen {
    private static final int SLOT_SIZE = 24;
    private static final int ITEM_OFFSET = 4;
    private static final int SLOT_GAP = 3;
    private static final int HOTBAR_SLOTS = 9;
    private static final int HOTBAR_WIDTH = HOTBAR_SLOTS * SLOT_SIZE + (HOTBAR_SLOTS - 1) * SLOT_GAP;
    private static final int PANEL_PADDING = 14;
    private static final int PANEL_HEIGHT = 98;
    private static final int BUTTON_WIDTH = 90;
    private static final int BUTTON_HEIGHT = 20;
    private static final int LOCK_TEXTURE_SIZE = 16;
    private static final int LOCK_ICON_SIZE = 9;
    private static final Identifier LOCK_TEXTURE = Identifier.parse(PickBlockLock.MOD_ID + ":textures/gui/lock.png");

    private final Screen parent;

    public PickBlockPriorityScreen(Screen parent) {
        super(Component.translatable("screen.pickblocklock.priority_slots.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(this.width / 2 - BUTTON_WIDTH / 2, panelY() + PANEL_HEIGHT - BUTTON_HEIGHT - 10, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(this.parent);
    }

    @Override
    protected void repositionElements() {
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelX = this.width / 2 - (HOTBAR_WIDTH + PANEL_PADDING * 2) / 2;
        int panelY = panelY();
        int hotbarX = this.width / 2 - HOTBAR_WIDTH / 2;
        int hotbarY = panelY + 38;

        graphics.fill(panelX, panelY, panelX + HOTBAR_WIDTH + PANEL_PADDING * 2, panelY + PANEL_HEIGHT, 0xCC101010);
        graphics.outline(panelX, panelY, HOTBAR_WIDTH + PANEL_PADDING * 2, PANEL_HEIGHT, 0xAAFFFFFF);
        graphics.centeredText(this.font, this.title.copy().withStyle(ChatFormatting.BOLD), this.width / 2, panelY + 10, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.translatable("screen.pickblocklock.priority_slots.subtitle"), this.width / 2, panelY + 22, 0xFFB0B0B0);

        for (int slot = 0; slot < HOTBAR_SLOTS; slot++) {
            renderSlot(graphics, slot, hotbarX + slot * (SLOT_SIZE + SLOT_GAP), hotbarY, mouseX, mouseY);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int slot = slotAt(event.x(), event.y());
            if (slot != Inventory.NOT_FOUND_INDEX) {
                PickBlockLock.togglePrioritySlot(slot);
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    private void renderSlot(GuiGraphicsExtractor graphics, int slot, int x, int y, int mouseX, int mouseY) {
        boolean priority = PickBlockLock.isPrioritySlot(slot);
        boolean hovered = contains(mouseX, mouseY, x, y, SLOT_SIZE, SLOT_SIZE);
        int fillColor = priority ? 0x8840B960 : hovered ? 0x663A3A3A : 0x44101010;
        int borderColor = priority ? 0xFF64E87A : hovered ? 0xFFFFFFFF : 0xFF777777;

        graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, fillColor);
        graphics.outline(x, y, SLOT_SIZE, SLOT_SIZE, borderColor);

        ItemStack stack = itemInSlot(slot);
        if (!stack.isEmpty()) {
            graphics.item(stack, x + ITEM_OFFSET, y + ITEM_OFFSET);
            graphics.itemDecorations(this.font, stack, x + ITEM_OFFSET, y + ITEM_OFFSET);
        } else {
            graphics.centeredText(this.font, Integer.toString(slot + 1), x + SLOT_SIZE / 2, y + 8, 0xFF888888);
        }

        if (priority) {
            renderLockIcon(graphics, x + SLOT_SIZE - LOCK_ICON_SIZE, y + 2);
        }

        if (hovered) {
            Component state = priority
                    ? Component.translatable("screen.pickblocklock.priority_slots.locked").withStyle(ChatFormatting.GREEN)
                    : Component.translatable("screen.pickblocklock.priority_slots.unlocked").withStyle(ChatFormatting.GRAY);
            graphics.setComponentTooltipForNextFrame(
                    this.font,
                    List.of(Component.translatable("screen.pickblocklock.priority_slots.slot", slot + 1), state),
                    mouseX,
                    mouseY
            );
        }
    }

    private ItemStack itemInSlot(int slot) {
        if (this.minecraft.player == null) {
            return ItemStack.EMPTY;
        }

        return this.minecraft.player.getInventory().getItem(slot);
    }

    private static void renderLockIcon(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                LOCK_TEXTURE,
                x,
                y,
                0.0F,
                0.0F,
                LOCK_ICON_SIZE,
                LOCK_ICON_SIZE,
                LOCK_TEXTURE_SIZE,
                LOCK_TEXTURE_SIZE,
                LOCK_TEXTURE_SIZE,
                LOCK_TEXTURE_SIZE
        );
    }

    private int slotAt(double mouseX, double mouseY) {
        int hotbarX = this.width / 2 - HOTBAR_WIDTH / 2;
        int hotbarY = panelY() + 38;

        for (int slot = 0; slot < HOTBAR_SLOTS; slot++) {
            int x = hotbarX + slot * (SLOT_SIZE + SLOT_GAP);
            if (contains(mouseX, mouseY, x, hotbarY, SLOT_SIZE, SLOT_SIZE)) {
                return slot;
            }
        }

        return Inventory.NOT_FOUND_INDEX;
    }

    private int panelY() {
        return Math.max(28, this.height / 2 - PANEL_HEIGHT / 2);
    }

    private static boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
