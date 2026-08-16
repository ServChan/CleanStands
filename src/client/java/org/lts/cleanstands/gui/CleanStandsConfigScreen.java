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
        int tabWidth = (contentWidth - 6) / 2;

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.tab.quick").append(activeTab == TAB_QUICK ? " *" : ""),
                btn -> switchTab(TAB_QUICK)
        ).bounds(left, 32, tabWidth, FIELD_HEIGHT).build());

        addRenderableWidget(Button.builder(
                Component.translatable("cleanstands.tab.advanced").append(activeTab == TAB_ADVANCED ? " *" : ""),
                btn -> switchTab(TAB_ADVANCED)
        ).bounds(left + tabWidth + 6, 32, tabWidth, FIELD_HEIGHT).build());

        if (activeTab == TAB_QUICK) {
            initQuickTab(left, contentWidth);
        } else {
            initAdvancedTab(left, contentWidth);
        }

        int buttonY = this.height - 30;
        int bottomBtnWidth = 100;
        int spacing = 6;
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
                Component.translatable("cleanstands.option.enabled", statusBadge(workingConfig.hideArmorStands)),
                btn -> {
                    workingConfig.hideArmorStands = !workingConfig.hideArmorStands;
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
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
        graphics.fill(0, 0, this.width, this.height, 0xE010141C);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);

        int contentWidth = Math.min(520, this.width - 24);
        int left = (this.width - contentWidth) / 2;

        int infoY = (activeTab == TAB_QUICK ? 172 : 148);
        int infoHeight = this.height - infoY - 38;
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
        workingConfig.hideArmorStands = defaults.hideArmorStands;
        workingConfig.hideModels = defaults.hideModels;
        workingConfig.hideHeldItems = defaults.hideHeldItems;
        workingConfig.hideNameTags = defaults.hideNameTags;
        workingConfig.markerOnly = defaults.markerOnly;
        workingConfig.showNotifications = defaults.showNotifications;
        workingConfig.playSounds = defaults.playSounds;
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
}
