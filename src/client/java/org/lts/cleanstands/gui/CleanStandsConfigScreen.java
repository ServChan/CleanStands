package org.lts.cleanstands.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lts.cleanstands.CleanStandsConfig;

public class CleanStandsConfigScreen extends Screen {
    private static final int FIELD_HEIGHT = 20;
    private static final int CONTENT_TOP = 62;
    private static final int MAX_ROW_STEP = 26;
    private static final int MIN_ROW_STEP = FIELD_HEIGHT + 1;
    private static final int QUICK_ROWS = 5;
    private static final int ADVANCED_ROWS = 5;
    private static final int ITEM_FRAME_ROWS = 6;
    private static final int SIGN_ROWS = 2;
    private static final int TAB_COUNT = 4;
    private static final int TAB_QUICK = 0;
    private static final int TAB_ADVANCED = 1;
    private static final int TAB_ITEM_FRAMES = 2;
    private static final int TAB_SIGNS = 3;
    private static final int[] ITEM_FRAME_DISTANCES = {16, 24, 32, 48, 64, 96, 0};
    private static final int[] ITEM_FRAME_BUDGETS = {64, 96, 128, 192, 256, 384, 0};
    private static final int[] SIGN_TEXT_DISTANCES = {0, 16, 24, 32, 48};

    private static final int PANEL_BG_COLOR = 0xF00D141F;
    private static final int PANEL_BORDER_COLOR = 0xFF2E435E;
    private static final int HEADER_BG_COLOR = 0xFF182638;
    private static final int SLOT_BG_COLOR = 0xFF0B1017;
    private static final int TEXT_COLOR_MAIN = 0xFFE0E6ED;
    private static final int TEXT_COLOR_MUTED = 0xFF8A99AD;

    private final Screen parent;
    private final CleanStandsConfig workingConfig;
    private final ItemStack panelIcon = new ItemStack(Items.ARMOR_STAND);
    private int activeTab = TAB_QUICK;
    private int rowStep = MAX_ROW_STEP;

    public CleanStandsConfigScreen(Screen parent) {
        super(Component.translatable("cleanstands.screen.title"));
        this.parent = parent;
        this.workingConfig = CleanStandsConfig.getInstance().copy();
    }

    @Override
    protected void init() {
        int contentWidth = Math.min(520, this.width - 24);
        int left = (this.width - contentWidth) / 2;
        int tabWidth = (contentWidth - 6 * (TAB_COUNT - 1)) / TAB_COUNT;
        int available = this.height - 36 - CONTENT_TOP - FIELD_HEIGHT;
        int rows = activeRows();
        rowStep = Math.max(MIN_ROW_STEP, Math.min(MAX_ROW_STEP, rows > 1 ? available / (rows - 1) : MAX_ROW_STEP));

        addTabButton("cleanstands.tab.quick", TAB_QUICK, left, tabWidth);
        addTabButton("cleanstands.tab.advanced", TAB_ADVANCED, left, tabWidth);
        addTabButton("cleanstands.tab.item_frames", TAB_ITEM_FRAMES, left, tabWidth);
        addTabButton("cleanstands.tab.signs", TAB_SIGNS, left, tabWidth);

        switch (activeTab) {
            case TAB_QUICK -> initQuickTab(left, contentWidth);
            case TAB_ADVANCED -> initAdvancedTab(left, contentWidth);
            case TAB_ITEM_FRAMES -> initItemFramesTab(left, contentWidth);
            default -> initSignsTab(left, contentWidth);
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

    private void addTabButton(String key, int tab, int left, int tabWidth) {
        addRenderableWidget(Button.builder(
                Component.translatable(key).append(activeTab == tab ? " *" : ""),
                btn -> switchTab(tab)
        ).bounds(left + (tabWidth + 6) * tab, 32, tabWidth, FIELD_HEIGHT).build());
    }

    private void initSignsTab(int left, int width) {
        int y = CONTENT_TOP;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.optimize_signs", onOffBadge(workingConfig.optimizeSigns)),
                btn -> {
                    workingConfig.optimizeSigns = !workingConfig.optimizeSigns;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.sign_text_distance",
                        distanceLabel(workingConfig.signTextRenderDistance)),
                btn -> {
                    workingConfig.signTextRenderDistance = nextInCycle(SIGN_TEXT_DISTANCES,
                            workingConfig.signTextRenderDistance, 0);
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    private void initQuickTab(int left, int width) {
        int y = CONTENT_TOP;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.master", onOffBadge(workingConfig.enabled)),
                btn -> {
                    workingConfig.enabled = !workingConfig.enabled;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.armor_stand_mode", armorStandModeLabel()),
                btn -> {
                    cycleArmorStandMode();
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frames", onOffBadge(workingConfig.optimizeItemFrames)),
                btn -> {
                    workingConfig.optimizeItemFrames = !workingConfig.optimizeItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.notifications", onOffBadge(workingConfig.showNotifications)),
                btn -> {
                    workingConfig.showNotifications = !workingConfig.showNotifications;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.sounds", onOffBadge(workingConfig.playSounds)),
                btn -> {
                    workingConfig.playSounds = !workingConfig.playSounds;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    private void initAdvancedTab(int left, int width) {
        int y = CONTENT_TOP;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_stand", onOffBadge(workingConfig.hideModels)),
                btn -> {
                    workingConfig.hideModels = !workingConfig.hideModels;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_held_items", onOffBadge(workingConfig.hideHeldItems)),
                btn -> {
                    workingConfig.hideHeldItems = !workingConfig.hideHeldItems;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_nametags", onOffBadge(workingConfig.hideNameTags)),
                btn -> {
                    workingConfig.hideNameTags = !workingConfig.hideNameTags;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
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

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.optimize_holograms",
                        onOffBadge(workingConfig.optimizeHolograms)),
                btn -> {
                    workingConfig.optimizeHolograms = !workingConfig.optimizeHolograms;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());
    }

    private void initItemFramesTab(int left, int width) {
        int y = CONTENT_TOP;
        int buttonWidth = width - 40;
        int btnX = left + 20;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frames", onOffBadge(workingConfig.optimizeItemFrames)),
                btn -> {
                    workingConfig.optimizeItemFrames = !workingConfig.optimizeItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.hide_item_frame_models",
                        onOffBadge(workingConfig.hideItemFrameModels)),
                btn -> {
                    workingConfig.hideItemFrameModels = !workingConfig.hideItemFrameModels;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frame_distance",
                        distanceLabel(workingConfig.itemFrameRenderDistance)),
                btn -> {
                    workingConfig.itemFrameRenderDistance = nextInCycle(ITEM_FRAME_DISTANCES, workingConfig.itemFrameRenderDistance, 32);
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.item_frame_budget",
                        itemFrameBudgetLabel(workingConfig.itemFrameRenderBudget)),
                btn -> {
                    workingConfig.itemFrameRenderBudget = nextInCycle(ITEM_FRAME_BUDGETS, workingConfig.itemFrameRenderBudget, 128);
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.option.cull_empty_item_frames",
                        onOffBadge(workingConfig.cullEmptyItemFrames)),
                btn -> {
                    workingConfig.cullEmptyItemFrames = !workingConfig.cullEmptyItemFrames;
                    reopen();
                }
        ).bounds(btnX, y, buttonWidth, FIELD_HEIGHT).build());

        y += rowStep;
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

        graphics.fill(0, 0, this.width, 28, HEADER_BG_COLOR);
        graphics.fill(0, 27, this.width, 28, PANEL_BORDER_COLOR);
        int titleX = (this.width - this.font.width(this.title)) / 2;
        graphics.text(this.font, this.title, titleX, 9, 0xFFFFFFFF, true);

        int contentWidth = Math.min(520, this.width - 24);
        int left = (this.width - contentWidth) / 2;

        int infoY = CONTENT_TOP + (activeRows() - 1) * rowStep + FIELD_HEIGHT + 12;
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

        graphics.fakeItem(panelIcon, slotX + 1, slotY + 1);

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
        workingConfig.optimizeHolograms = defaults.optimizeHolograms;
        workingConfig.showNotifications = defaults.showNotifications;
        workingConfig.playSounds = defaults.playSounds;
        workingConfig.optimizeItemFrames = defaults.optimizeItemFrames;
        workingConfig.hideItemFrameModels = defaults.hideItemFrameModels;
        workingConfig.cullEmptyItemFrames = defaults.cullEmptyItemFrames;
        workingConfig.cullBackFacingItemFrames = defaults.cullBackFacingItemFrames;
        workingConfig.itemFrameRenderDistance = defaults.itemFrameRenderDistance;
        workingConfig.itemFrameRenderBudget = defaults.itemFrameRenderBudget;
        workingConfig.optimizeSigns = defaults.optimizeSigns;
        workingConfig.signTextRenderDistance = defaults.signTextRenderDistance;
        reopen();
    }

    private void saveAndClose() {
        CleanStandsConfig.save(workingConfig);
        closeScreen();
    }

    private int activeRows() {
        return switch (activeTab) {
            case TAB_QUICK -> QUICK_ROWS;
            case TAB_ADVANCED -> ADVANCED_ROWS;
            case TAB_ITEM_FRAMES -> ITEM_FRAME_ROWS;
            default -> SIGN_ROWS;
        };
    }

    private void reopen() {
        GuiEventListener focused = getFocused();
        int focusedIndex = focused != null ? children().indexOf(focused) : -1;
        rebuildWidgets();
        boolean keyboard = this.minecraft != null && this.minecraft.getLastInputType().isKeyboard();
        if (keyboard && focusedIndex >= 0 && focusedIndex < children().size()) {
            setInitialFocus(children().get(focusedIndex));
        }
    }

    private void closeScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }

    @Override
    public void onClose() {
        closeScreen();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
            saveAndClose();
            return true;
        }
        return false;
    }

    private static Component onOffBadge(boolean value) {
        return Component.translatable(value ? "cleanstands.state.on" : "cleanstands.state.off")
                .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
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

    private static Component distanceLabel(int distance) {
        return distance <= 0
                ? Component.translatable("cleanstands.state.unlimited")
                : Component.translatable("cleanstands.state.blocks", distance);
    }

    private static Component itemFrameBudgetLabel(int budget) {
        return budget <= 0
                ? Component.translatable("cleanstands.state.unlimited")
                : Component.translatable("cleanstands.state.frames", budget);
    }

    private static int nextInCycle(int[] values, int current, int fallback) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return fallback;
    }
}
