package org.lts.cleanstands.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import org.lts.cleanstands.CleanStandsConfig;

public class CleanStandsConfigScreen extends Screen {
    private static final int FIELD_HEIGHT = 20;
    private static final int TAB_QUICK = 0;
    private static final int TAB_ADVANCED = 1;
    private static final int TAB_ITEM_FRAMES = 2;
    private static final int[] ITEM_FRAME_DISTANCES = {16, 24, 32, 48, 64, 96, 0};
    private static final int[] ITEM_FRAME_BUDGETS = {64, 96, 128, 192, 256, 384, 0};

    private static final int PANEL_BG_COLOR = 0xF00D141F;
    private static final int PANEL_BORDER_COLOR = 0xFF2E435E;
    private static final int HEADER_BG_COLOR = 0xFF182638;
    private static final int SLOT_BG_COLOR = 0xFF0B1017;
    private static final int TEXT_COLOR_MAIN = 0xFFE0E6ED;
    private static final int TEXT_COLOR_MUTED = 0xFF8A99AD;

    private final Screen parent;
    private final CleanStandsConfig workingConfig;
    private int activeTab = TAB_QUICK;

    public CleanStandsConfigScreen(Screen parent) {
        super(Component.translatable("cleanstands.screen.title"));
        this.parent = parent;
        this.workingConfig = CleanStandsConfig.getInstance().copy();
    }

    private CleanStandsConfigScreen(Screen parent, CleanStandsConfig config, int activeTab) {
        super(Component.translatable("cleanstands.screen.title"));
        this.parent = parent;
        this.workingConfig = config;
        this.activeTab = activeTab;
    }

    @Override
    protected void init() {
        int contentWidth = Math.min(520, this.width - 24);
        int left = (this.width - contentWidth) / 2;
        int tabWidth = (contentWidth - 12) / 3;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.tab.quick").append(activeTab == TAB_QUICK ? " *" : ""),
                btn -> switchTab(TAB_QUICK)
        ).bounds(left, 32, tabWidth, FIELD_HEIGHT).build());

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.tab.advanced").append(activeTab == TAB_ADVANCED ? " *" : ""),
                btn -> switchTab(TAB_ADVANCED)
        ).bounds(left + tabWidth + 6, 32, tabWidth, FIELD_HEIGHT).build());

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.tab.item_frames").append(activeTab == TAB_ITEM_FRAMES ? " *" : ""),
                btn -> switchTab(TAB_ITEM_FRAMES)
        ).bounds(left + (tabWidth + 6) * 2, 32, tabWidth, FIELD_HEIGHT).build());

        if (activeTab == TAB_QUICK) {
            initQuickTab(left, contentWidth);
        } else if (activeTab == TAB_ADVANCED) {
            initAdvancedTab(left, contentWidth);
        } else {
            initItemFramesTab(left, contentWidth);
        }

        int buttonY = this.height - 30;
        int spacing = 6;
        int bottomBtnWidth = Math.min(150, Math.max(80, (this.width - 24 - spacing * 2) / 3));
        int totalBottomWidth = bottomBtnWidth * 3 + spacing * 2;
        int bottomStartX = (this.width - totalBottomWidth) / 2;

        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.reset"),
                btn -> resetDefaults()).bounds(bottomStartX, buttonY, bottomBtnWidth, FIELD_HEIGHT).build());

        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.save"),
                btn -> saveAndClose()).bounds(bottomStartX + bottomBtnWidth + spacing, buttonY, bottomBtnWidth, FIELD_HEIGHT).build());

        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.cancel"),
                btn -> closeScreen()).bounds(bottomStartX + (bottomBtnWidth + spacing) * 2, buttonY, bottomBtnWidth, FIELD_HEIGHT).build());
    }

    private void initQuickTab(int left, int width) {
        int y = 62;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.master", onOffBadge(workingConfig.enabled)),
                btn -> {
                    workingConfig.enabled = !workingConfig.enabled;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.armor_stand_mode", armorStandModeLabel()),
                btn -> {
                    cycleArmorStandMode();
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frames", onOffBadge(workingConfig.optimizeItemFrames)),
                btn -> {
                    workingConfig.optimizeItemFrames = !workingConfig.optimizeItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.notifications", onOffBadge(workingConfig.showNotifications)),
                btn -> {
                    workingConfig.showNotifications = !workingConfig.showNotifications;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.sounds", onOffBadge(workingConfig.playSounds)),
                btn -> {
                    workingConfig.playSounds = !workingConfig.playSounds;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    private void initAdvancedTab(int left, int width) {
        int y = 62;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_stand", onOffBadge(workingConfig.hideModels)),
                btn -> {
                    workingConfig.hideModels = !workingConfig.hideModels;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_held_items", onOffBadge(workingConfig.hideHeldItems)),
                btn -> {
                    workingConfig.hideHeldItems = !workingConfig.hideHeldItems;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_nametags", onOffBadge(workingConfig.hideNameTags)),
                btn -> {
                    workingConfig.hideNameTags = !workingConfig.hideNameTags;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.marker_only",
                        Component.translatable(workingConfig.markerOnly
                                ? "cleanstands.option.marker_only.markers"
                                : "cleanstands.option.marker_only.all")),
                btn -> {
                    workingConfig.markerOnly = !workingConfig.markerOnly;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    private void initItemFramesTab(int left, int width) {
        int y = 62;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frames", onOffBadge(workingConfig.optimizeItemFrames)),
                btn -> {
                    workingConfig.optimizeItemFrames = !workingConfig.optimizeItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_item_frame_models",
                        onOffBadge(workingConfig.hideItemFrameModels)),
                btn -> {
                    workingConfig.hideItemFrameModels = !workingConfig.hideItemFrameModels;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frame_distance",
                        itemFrameDistanceLabel(workingConfig.itemFrameRenderDistance)),
                btn -> {
                    workingConfig.itemFrameRenderDistance = nextItemFrameDistance(workingConfig.itemFrameRenderDistance);
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frame_budget",
                        itemFrameBudgetLabel(workingConfig.itemFrameRenderBudget)),
                btn -> {
                    workingConfig.itemFrameRenderBudget = nextItemFrameBudget(workingConfig.itemFrameRenderBudget);
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.cull_empty_item_frames",
                        onOffBadge(workingConfig.cullEmptyItemFrames)),
                btn -> {
                    workingConfig.cullEmptyItemFrames = !workingConfig.cullEmptyItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += 26;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.cull_back_item_frames",
                        onOffBadge(workingConfig.cullBackFacingItemFrames)),
                btn -> {
                    workingConfig.cullBackFacingItemFrames = !workingConfig.cullBackFacingItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
        graphics.fill(0, 0, this.width, this.height, PANEL_BG_COLOR);

        // Header Panel
        graphics.fill(0, 0, this.width, 28, HEADER_BG_COLOR);
        graphics.fill(0, 27, this.width, 28, PANEL_BORDER_COLOR);
        int titleX = (this.width - this.font.width(this.title)) / 2;
        graphics.text(this.font, this.title, titleX, 9, 0xFFFFFFFF, true);

        int contentWidth = Math.min(520, this.width - 24);
        int left = (this.width - contentWidth) / 2;

        int infoY = switch (activeTab) {
            case TAB_QUICK -> 198;
            case TAB_ADVANCED -> 172;
            default -> 224;
        };
        int infoHeight = Math.min(92, this.height - infoY - 38);
        if (infoHeight > 48) {
            drawEmbeddedPanel(graphics, left, infoY, contentWidth, infoHeight);
        }

        super.extractRenderState(graphics, mouseX, mouseY, tickDelta);
    }

    private void drawEmbeddedPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, PANEL_BG_COLOR);
        graphics.fill(x, y, x + width, y + 1, PANEL_BORDER_COLOR);
        graphics.fill(x, y + height - 1, x + width, y + height, PANEL_BORDER_COLOR);
        graphics.fill(x, y, x + 1, y + height, PANEL_BORDER_COLOR);
        graphics.fill(x + width - 1, y, x + width, y + height, PANEL_BORDER_COLOR);

        int headerHeight = 22;
        graphics.fill(x + 1, y + 1, x + width - 1, y + headerHeight, HEADER_BG_COLOR);
        graphics.fill(x + 1, y + headerHeight, x + width - 1, y + headerHeight + 1, PANEL_BORDER_COLOR);

        int slotX = x + 6;
        int slotY = y + 2;
        graphics.fill(slotX, slotY, slotX + 18, slotY + 18, SLOT_BG_COLOR);
        graphics.fill(slotX, slotY, slotX + 18, slotY + 1, PANEL_BORDER_COLOR);
        graphics.fill(slotX, slotY + 17, slotX + 18, slotY + 18, PANEL_BORDER_COLOR);
        graphics.fill(slotX, slotY, slotX + 1, slotY + 18, PANEL_BORDER_COLOR);
        graphics.fill(slotX + 17, slotY, slotX + 18, slotY + 18, PANEL_BORDER_COLOR);

        graphics.fakeItem(new ItemStack(Items.ARMOR_STAND), slotX + 1, slotY + 1);

        graphics.text(this.font, Component.translatable("cleanstands.info.panel_title"),
                slotX + 24, y + 7, TEXT_COLOR_MAIN, true);

        int textY = y + headerHeight + 8;
        int textWidth = width - 16;
        graphics.textWithWordWrap(this.font, Component.translatable("cleanstands.info.description"),
                x + 8, textY, textWidth, TEXT_COLOR_MUTED);
    }

    private void switchTab(int tab) {
        activeTab = tab;
        reopen();
    }

    private void resetDefaults() {
        CleanStandsConfig defaults = new CleanStandsConfig();
        workingConfig.enabled = defaults.enabled;
        workingConfig.hideArmorStands = defaults.hideArmorStands;
        workingConfig.hideModels = defaults.hideModels;
        workingConfig.hideHeldItems = defaults.hideHeldItems;
        workingConfig.hideNameTags = defaults.hideNameTags;
        workingConfig.markerOnly = defaults.markerOnly;
        workingConfig.showNotifications = defaults.showNotifications;
        workingConfig.playSounds = defaults.playSounds;
        workingConfig.optimizeItemFrames = defaults.optimizeItemFrames;
        workingConfig.hideItemFrameModels = defaults.hideItemFrameModels;
        workingConfig.cullEmptyItemFrames = defaults.cullEmptyItemFrames;
        workingConfig.cullBackFacingItemFrames = defaults.cullBackFacingItemFrames;
        workingConfig.itemFrameRenderDistance = defaults.itemFrameRenderDistance;
        workingConfig.itemFrameRenderBudget = defaults.itemFrameRenderBudget;
        reopen();
    }

    private void saveAndClose() {
        CleanStandsConfig.save(workingConfig);
        closeScreen();
    }

    private void reopen() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(new CleanStandsConfigScreen(parent, workingConfig, activeTab));
        }
    }

    private void closeScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            closeScreen();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
            saveAndClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private static Component onOffBadge(boolean value) {
        return Component.translatable(value ? "cleanstands.state.on" : "cleanstands.state.off")
                .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static Component statusBadge(boolean hidden) {
        return Component.translatable(hidden ? "cleanstands.state.hidden" : "cleanstands.state.visible")
                .withStyle(hidden ? ChatFormatting.RED : ChatFormatting.GREEN);
    }

    private Component armorStandModeLabel() {
        if (!workingConfig.enabled || !workingConfig.hideArmorStands) {
            return Component.translatable("cleanstands.mode.visible").withStyle(ChatFormatting.GREEN);
        }
        if (workingConfig.isNamesOnlyMode()) {
            return Component.translatable("cleanstands.mode.names_only").withStyle(ChatFormatting.YELLOW);
        }
        if (workingConfig.hideModels && workingConfig.hideHeldItems && workingConfig.hideNameTags) {
            return Component.translatable("cleanstands.mode.hidden").withStyle(ChatFormatting.RED);
        }
        return Component.translatable("cleanstands.mode.custom").withStyle(ChatFormatting.YELLOW);
    }

    private void cycleArmorStandMode() {
        workingConfig.enabled = true;
        workingConfig.markerOnly = false;

        if (!workingConfig.hideArmorStands) {
            workingConfig.hideArmorStands = true;
            workingConfig.hideModels = true;
            workingConfig.hideHeldItems = true;
            workingConfig.hideNameTags = true;
        } else if (workingConfig.hideModels && workingConfig.hideHeldItems && workingConfig.hideNameTags) {
            workingConfig.hideNameTags = false;
        } else {
            workingConfig.hideArmorStands = false;
        }
    }

    private static Component itemFrameDistanceLabel(int distance) {
        return distance <= 0
                ? Component.translatable("cleanstands.state.unlimited")
                : Component.translatable("cleanstands.state.blocks", distance);
    }

    private static int nextItemFrameDistance(int current) {
        for (int i = 0; i < ITEM_FRAME_DISTANCES.length; i++) {
            if (ITEM_FRAME_DISTANCES[i] == current) {
                return ITEM_FRAME_DISTANCES[(i + 1) % ITEM_FRAME_DISTANCES.length];
            }
        }
        return 32;
    }

    private static Component itemFrameBudgetLabel(int budget) {
        return budget <= 0
                ? Component.translatable("cleanstands.state.unlimited")
                : Component.translatable("cleanstands.state.frames", budget);
    }

    private static int nextItemFrameBudget(int current) {
        for (int i = 0; i < ITEM_FRAME_BUDGETS.length; i++) {
            if (ITEM_FRAME_BUDGETS[i] == current) {
                return ITEM_FRAME_BUDGETS[(i + 1) % ITEM_FRAME_BUDGETS.length];
            }
        }
        return 128;
    }
}
