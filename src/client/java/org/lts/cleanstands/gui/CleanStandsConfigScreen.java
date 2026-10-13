package org.lts.cleanstands.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.lts.cleanstands.CleanStandsConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CleanStandsConfigScreen extends Screen {
    private static final int FOOTER = 33;
    private static final int ROW_WIDTH = 310;
    private static final List<Integer> ITEM_FRAME_DISTANCES = List.of(16, 24, 32, 48, 64, 96, 0);
    private static final List<Integer> ITEM_FRAME_BUDGETS = List.of(64, 96, 128, 192, 256, 384, 0);
    private static final List<Integer> SIGN_TEXT_DISTANCES = List.of(0, 16, 24, 32, 48);

    private final Screen parent;
    private final CleanStandsConfig workingConfig;
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget, this::remember, tab -> {
    });
    private final List<ListTab> tabs = new ArrayList<>();
    private MenuTabBar tabBar;
    private int activeTab;

    public CleanStandsConfigScreen(Screen parent) {
        super(Component.translatable("cleanstands.screen.title"));
        this.parent = parent;
        this.workingConfig = CleanStandsConfig.getInstance().copy();
    }

    @Override
    protected void init() {
        tabs.clear();
        tabs.add(tab("cleanstands.tab.quick", this::quickTab));
        tabs.add(tab("cleanstands.tab.advanced", this::advancedTab));
        tabs.add(tab("cleanstands.tab.item_frames", this::itemFramesTab));
        tabs.add(tab("cleanstands.tab.signs", this::signsTab));
        int selected = activeTab;
        tabBar = MenuTabBar.builder(tabManager, this.width).addTabs(tabs.toArray(Tab[]::new)).build();
        addRenderableWidget(tabBar);

        int gap = 8;
        int buttonWidth = Math.min(100, (this.width - 24 - gap * 2) / 3);
        int left = (this.width - buttonWidth * 3 - gap * 2) / 2;
        int y = this.height - 27;
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.reset"), button -> resetDefaults())
                .bounds(left, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.save"), button -> saveAndClose())
                .bounds(left + buttonWidth + gap, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.cancel"), button -> closeScreen())
                .bounds(left + (buttonWidth + gap) * 2, y, buttonWidth, 20).build());

        tabBar.selectTab(Math.max(0, Math.min(tabs.size() - 1, selected)), false);
        tabBar.arrangeElements(this.width);
        int top = tabBar.getRectangle().bottom();
        tabManager.setTabArea(new ScreenRectangle(0, top, this.width, this.height - FOOTER - top));
    }

    private ListTab tab(String key, Consumer<OptionList> content) {
        OptionList list = new OptionList(this.minecraft, ROW_WIDTH);
        list.onChange(this::refreshAll);
        content.accept(list);
        list.refresh();
        return new ListTab(Component.translatable(key), list);
    }

    private void remember(Tab tab) {
        int index = tabs.indexOf(tab);
        if (index >= 0) {
            activeTab = index;
        }
    }

    private void quickTab(OptionList list) {
        list.text(Component.translatable("cleanstands.info.description"));
        list.toggle(Component.translatable("cleanstands.option.master"), null,
                () -> workingConfig.enabled, value -> workingConfig.enabled = value, null);
        list.action(Component.translatable("cleanstands.option.armor_stand_mode"), Component.translatable("cleanstands.option.armor_stand_mode.hint"),
                this::armorStandModeLabel, this::cycleArmorStandMode, null);
        list.toggle(Component.translatable("cleanstands.option.item_frames"), null,
                () -> workingConfig.optimizeItemFrames, value -> workingConfig.optimizeItemFrames = value, this::enabled);
        list.toggle(Component.translatable("cleanstands.option.notifications"), null,
                () -> workingConfig.showNotifications, value -> workingConfig.showNotifications = value, null);
        list.toggle(Component.translatable("cleanstands.option.sounds"), null,
                () -> workingConfig.playSounds, value -> workingConfig.playSounds = value, null);
    }

    private void advancedTab(OptionList list) {
        list.toggle(Component.translatable("cleanstands.option.hide_stand"), null,
                () -> workingConfig.hideModels, value -> workingConfig.hideModels = value, this::enabled);
        list.toggle(Component.translatable("cleanstands.option.hide_held_items"), null,
                () -> workingConfig.hideHeldItems, value -> workingConfig.hideHeldItems = value, this::enabled);
        list.toggle(Component.translatable("cleanstands.option.hide_nametags"), null,
                () -> workingConfig.hideNameTags, value -> workingConfig.hideNameTags = value, this::enabled);
        list.cycle(Component.translatable("cleanstands.option.marker_only"), null, List.of(false, true),
                markers -> Component.translatable(markers ? "cleanstands.option.marker_only.markers" : "cleanstands.option.marker_only.all"),
                () -> workingConfig.markerOnly, value -> workingConfig.markerOnly = value, this::enabled);
        list.toggle(Component.translatable("cleanstands.option.optimize_holograms"), Component.translatable("cleanstands.option.optimize_holograms.hint"),
                () -> workingConfig.optimizeHolograms, value -> workingConfig.optimizeHolograms = value, this::enabled);
    }

    private void itemFramesTab(OptionList list) {
        list.toggle(Component.translatable("cleanstands.option.item_frames"), null,
                () -> workingConfig.optimizeItemFrames, value -> workingConfig.optimizeItemFrames = value, this::enabled);
        list.toggle(Component.translatable("cleanstands.option.hide_item_frame_models"), Component.translatable("cleanstands.option.hide_item_frame_models.hint"),
                () -> workingConfig.hideItemFrameModels, value -> workingConfig.hideItemFrameModels = value, this::framesEnabled);
        list.cycle(Component.translatable("cleanstands.option.item_frame_distance"), Component.translatable("cleanstands.option.item_frame_distance.hint"),
                ITEM_FRAME_DISTANCES, CleanStandsConfigScreen::distanceLabel,
                () -> workingConfig.itemFrameRenderDistance, value -> workingConfig.itemFrameRenderDistance = value, this::framesEnabled);
        list.cycle(Component.translatable("cleanstands.option.item_frame_budget"), Component.translatable("cleanstands.option.item_frame_budget.hint"),
                ITEM_FRAME_BUDGETS, CleanStandsConfigScreen::itemFrameBudgetLabel,
                () -> workingConfig.itemFrameRenderBudget, value -> workingConfig.itemFrameRenderBudget = value, this::framesEnabled);
        list.toggle(Component.translatable("cleanstands.option.cull_empty_item_frames"), null,
                () -> workingConfig.cullEmptyItemFrames, value -> workingConfig.cullEmptyItemFrames = value, this::framesEnabled);
        list.toggle(Component.translatable("cleanstands.option.cull_back_item_frames"), null,
                () -> workingConfig.cullBackFacingItemFrames, value -> workingConfig.cullBackFacingItemFrames = value, this::framesEnabled);
    }

    private void signsTab(OptionList list) {
        list.toggle(Component.translatable("cleanstands.option.optimize_signs"), Component.translatable("cleanstands.option.optimize_signs.hint"),
                () -> workingConfig.optimizeSigns, value -> workingConfig.optimizeSigns = value, this::enabled);
        list.cycle(Component.translatable("cleanstands.option.sign_text_distance"), null, SIGN_TEXT_DISTANCES, CleanStandsConfigScreen::distanceLabel,
                () -> workingConfig.signTextRenderDistance, value -> workingConfig.signTextRenderDistance = value, this::enabled);
    }

    private boolean enabled() {
        return workingConfig.enabled;
    }

    private boolean framesEnabled() {
        return workingConfig.enabled && workingConfig.optimizeItemFrames;
    }

    private void refreshAll() {
        for (ListTab tab : tabs) {
            tab.list.refresh();
        }
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        int top = tabBar == null ? 0 : tabBar.getRectangle().bottom();
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, top, 16, 16);
        extractMenuBackground(graphics, 0, top, this.width, this.height);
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
        refreshAll();
    }

    private void saveAndClose() {
        CleanStandsConfig.save(workingConfig);
        closeScreen();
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
        if (tabBar != null && tabBar.keyPressed(event)) {
            return true;
        }
        if (super.keyPressed(event)) {
            return true;
        }
        if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
            saveAndClose();
            return true;
        }
        return false;
    }

    private Component armorStandModeLabel() {
        if (!workingConfig.enabled || !workingConfig.hideArmorStands) {
            return Component.translatable("cleanstands.mode.visible");
        }
        if (workingConfig.isNamesOnlyMode()) {
            return Component.translatable("cleanstands.mode.names_only");
        }
        if (workingConfig.hideModels && workingConfig.hideHeldItems && workingConfig.hideNameTags) {
            return Component.translatable("cleanstands.mode.hidden");
        }
        return Component.translatable("cleanstands.mode.custom");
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

    private static final class ListTab implements Tab {
        private final Component title;
        private final OptionList list;
        private final FrameLayout layout = new FrameLayout();

        ListTab(Component title, OptionList list) {
            this.title = title;
            this.list = list;
            layout.addChild(list);
        }

        @Override
        public Component getTabTitle() {
            return title;
        }

        @Override
        public Component getTabExtraNarration() {
            return Component.empty();
        }

        @Override
        public void visitChildren(Consumer<AbstractWidget> consumer) {
            consumer.accept(list);
        }

        @Override
        public void doLayout(ScreenRectangle area) {
            list.place(area.left(), area.top(), area.width(), area.height());
        }

        @Override
        public Layout getLayout() {
            return layout;
        }
    }
}
