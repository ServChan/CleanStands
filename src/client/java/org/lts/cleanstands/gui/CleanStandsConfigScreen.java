package org.lts.cleanstands.gui;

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
import org.lts.cleanstands.ConfigPreset;
import org.lts.cleanstands.render.RenderStats;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CleanStandsConfigScreen extends Screen {
    private static final int FOOTER = 33;
    private static final int ROW_WIDTH = 340;
    private static final List<Integer> ITEM_FRAME_DISTANCES = List.of(0, 16, 24, 32, 48, 64, 96);
    private static final List<Integer> ITEM_FRAME_BUDGETS = List.of(0, 64, 96, 128, 192, 256, 384);
    private static final List<Integer> SIGN_TEXT_DISTANCES = List.of(0, 16, 24, 32, 48);

    private final Screen parent;
    private final CleanStandsConfig original;
    private final CleanStandsConfig working;
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget, this::remember, tab -> {
    });
    private final List<ListTab> tabs = new ArrayList<>();
    private MenuTabBar tabBar;
    private int activeTab;
    private boolean closing;

    public CleanStandsConfigScreen(Screen parent) {
        super(Component.translatable("cleanstands.screen.title"));
        this.parent = parent;
        this.original = CleanStandsConfig.getInstance().copy();
        this.working = original.copy();
    }

    @Override
    protected void init() {
        tabs.clear();
        tabs.add(tab("cleanstands.tab.overview", this::overviewTab));
        tabs.add(tab("cleanstands.tab.item_frames", this::itemFramesTab));
        tabs.add(tab("cleanstands.tab.signs", this::signsTab));
        tabs.add(tab("cleanstands.tab.stands", this::standsTab));
        int selected = activeTab;
        tabBar = MenuTabBar.builder(tabManager, this.width).addTabs(tabs.toArray(Tab[]::new)).build();
        addRenderableWidget(tabBar);

        int gap = 8;
        int buttonWidth = Math.min(110, (this.width - 24 - gap * 2) / 3);
        int left = (this.width - buttonWidth * 3 - gap * 2) / 2;
        int y = this.height - 27;
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.reset"), button -> resetDefaults())
                .bounds(left, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.cancel"), button -> cancel())
                .bounds(left + buttonWidth + gap, y, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("cleanstands.button.done"), button -> saveAndClose())
                .bounds(left + (buttonWidth + gap) * 2, y, buttonWidth, 20).build());

        tabBar.selectTab(Math.max(0, Math.min(tabs.size() - 1, selected)), false);
        tabBar.arrangeElements(this.width);
        int top = tabBar.getRectangle().bottom();
        tabManager.setTabArea(new ScreenRectangle(0, top, this.width, this.height - FOOTER - top));
    }

    private ListTab tab(String key, Consumer<OptionList> content) {
        OptionList list = new OptionList(this.minecraft, ROW_WIDTH);
        list.onChange(this::changed);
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

    private void overviewTab(OptionList list) {
        list.panel(this::overviewStats, 6);
        list.toggle(t("option.master"), t("option.master.desc"),
                () -> working.enabled, value -> working.enabled = value, null);
        list.header(t("header.preset"), null);
        list.action(t("option.preset"), null, presetNames(), this::presetLabel, this::cyclePreset, null);
        list.note(this::presetDescription);
        list.header(t("header.feedback"), null);
        list.toggle(t("option.notifications"), t("option.notifications.desc"),
                () -> working.showNotifications, value -> working.showNotifications = value, null);
        list.toggle(t("option.sounds"), null,
                () -> working.playSounds, value -> working.playSounds = value, null);
        list.note(t("info.keys"));
    }

    private void itemFramesTab(OptionList list) {
        list.panel(this::frameStats, 3);
        list.header(t("header.lossless"), t("header.lossless.desc"));
        list.toggle(t("option.cull_hidden_frames"), t("option.cull_hidden_frames.desc"),
                () -> working.cullHiddenFrames, value -> working.cullHiddenFrames = value, this::enabled);
        list.toggle(t("option.cull_back_item_frames"), t("option.cull_back_item_frames.desc"),
                () -> working.cullBackFacingItemFrames, value -> working.cullBackFacingItemFrames = value, this::enabled);
        list.toggle(t("option.cull_item_faces"), t("option.cull_item_faces.desc"),
                () -> working.cullItemFaces, value -> working.cullItemFaces = value, this::enabled);
        list.toggle(t("option.cache_item_models"), t("option.cache_item_models.desc"),
                () -> working.cacheItemModels, value -> working.cacheItemModels = value, this::enabled);
        list.header(t("header.simplify"), t("header.simplify.frames"));
        list.toggle(t("option.item_frames"), t("option.item_frames.desc"),
                () -> working.optimizeItemFrames, value -> working.optimizeItemFrames = value, this::enabled);
        list.toggle(t("option.hide_item_frame_models"), t("option.hide_item_frame_models.desc"),
                () -> working.hideItemFrameModels, value -> working.hideItemFrameModels = value, this::framesSimplified);
        list.toggle(t("option.cull_empty_item_frames"), t("option.cull_empty_item_frames.desc"),
                () -> working.cullEmptyItemFrames, value -> working.cullEmptyItemFrames = value, this::framesSimplified);
        list.cycle(t("option.item_frame_distance"), t("option.item_frame_distance.desc"),
                ITEM_FRAME_DISTANCES, CleanStandsConfigScreen::distanceLabel,
                () -> working.itemFrameRenderDistance, value -> working.itemFrameRenderDistance = value, this::framesSimplified);
        list.cycle(t("option.item_frame_budget"), t("option.item_frame_budget.desc"),
                ITEM_FRAME_BUDGETS, CleanStandsConfigScreen::itemFrameBudgetLabel,
                () -> working.itemFrameRenderBudget, value -> working.itemFrameRenderBudget = value, this::framesSimplified);
    }

    private void signsTab(OptionList list) {
        list.panel(this::signStats, 2);
        list.header(t("header.lossless"), t("header.lossless.desc"));
        list.toggle(t("option.cull_offscreen_signs"), t("option.cull_offscreen_signs.desc"),
                () -> working.cullOffscreenSigns, value -> working.cullOffscreenSigns = value, this::enabled);
        list.toggle(t("option.optimize_signs"), t("option.optimize_signs.desc"),
                () -> working.optimizeSigns, value -> working.optimizeSigns = value, this::enabled);
        list.toggle(t("option.cache_text"), t("option.cache_text.desc"),
                () -> working.cacheTextLayout, value -> working.cacheTextLayout = value, this::enabled);
        list.header(t("header.simplify"), t("header.simplify.signs"));
        list.cycle(t("option.sign_text_distance"), t("option.sign_text_distance.desc"), SIGN_TEXT_DISTANCES,
                CleanStandsConfigScreen::distanceLabel,
                () -> working.signTextRenderDistance, value -> working.signTextRenderDistance = value, this::enabled);
    }

    private void standsTab(OptionList list) {
        list.panel(this::standStats, 2);
        list.action(t("option.armor_stand_mode"), t("option.armor_stand_mode.desc"), standModeNames(),
                this::armorStandModeLabel, this::cycleArmorStandMode, this::enabled);
        list.header(t("header.lossless"), t("header.lossless.desc"));
        list.toggle(t("option.cull_hidden_stands"), t("option.cull_hidden_stands.desc"),
                () -> working.cullHiddenStands, value -> working.cullHiddenStands = value, this::enabled);
        list.toggle(t("option.fast_name_tags"), t("option.fast_name_tags.desc"),
                () -> working.fastNameTags, value -> working.fastNameTags = value, this::enabled);
        list.toggle(t("option.optimize_holograms"), t("option.optimize_holograms.desc"),
                () -> working.optimizeHolograms, value -> working.optimizeHolograms = value, this::enabled);
        list.toggle(t("option.cache_text"), t("option.cache_text.desc"),
                () -> working.cacheTextLayout, value -> working.cacheTextLayout = value, this::enabled);
        list.header(t("header.hide"), t("header.hide.stands"));
        list.toggle(t("option.hide_stand"), null,
                () -> working.hideModels, value -> working.hideModels = value, this::standsHidden);
        list.toggle(t("option.hide_held_items"), null,
                () -> working.hideHeldItems, value -> working.hideHeldItems = value, this::standsHidden);
        list.toggle(t("option.hide_nametags"), null,
                () -> working.hideNameTags, value -> working.hideNameTags = value, this::standsHidden);
        list.cycle(t("option.marker_only"), t("option.marker_only.desc"), List.of(false, true),
                markers -> t(markers ? "option.marker_only.markers" : "option.marker_only.all"),
                () -> working.markerOnly, value -> working.markerOnly = value, this::standsHidden);
    }

    private static Component t(String key) {
        return Component.translatable("cleanstands." + key);
    }

    private boolean enabled() {
        return working.enabled;
    }

    private boolean framesSimplified() {
        return working.enabled && working.optimizeItemFrames;
    }

    private boolean standsHidden() {
        return working.enabled && working.hideArmorStands;
    }

    private void changed() {
        working.normalize();
        CleanStandsConfig.setInstance(working);
        for (ListTab tab : tabs) {
            tab.list.refresh();
        }
    }

    private List<Component> overviewStats() {
        RenderStats.Snapshot stats = RenderStats.latest();
        List<Component> lines = statusLines(stats);
        if (lines != null) {
            return lines;
        }
        return List.of(framesLine(stats), facesLine(stats), itemsLine(stats), signsLine(stats), textLine(stats), standsLine(stats));
    }

    private List<Component> frameStats() {
        RenderStats.Snapshot stats = RenderStats.latest();
        List<Component> lines = statusLines(stats);
        return lines != null ? lines : List.of(framesLine(stats), facesLine(stats), itemsLine(stats));
    }

    private List<Component> signStats() {
        RenderStats.Snapshot stats = RenderStats.latest();
        List<Component> lines = statusLines(stats);
        return lines != null ? lines : List.of(signsLine(stats), textLine(stats));
    }

    private List<Component> standStats() {
        RenderStats.Snapshot stats = RenderStats.latest();
        List<Component> lines = statusLines(stats);
        return lines != null ? lines : List.of(standsLine(stats), textLine(stats));
    }

    private List<Component> statusLines(RenderStats.Snapshot stats) {
        if (!working.enabled) {
            return List.of(t("stats.off"));
        }
        if (this.minecraft == null || this.minecraft.level == null || !stats.live()) {
            return List.of(t("stats.idle"));
        }
        return null;
    }

    private static Component framesLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.frames", stats.framesDrawn(), stats.framesOccluded());
    }

    private static Component facesLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.faces",
                stats.percent(stats.quadsCulled(), stats.quadsChecked()), stats.quadsCulled(), stats.quadsChecked());
    }

    private static Component itemsLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.items",
                stats.percent(stats.itemReused(), stats.itemReused() + stats.itemBuilt()));
    }

    private static Component signsLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.signs", stats.signsDrawn(), stats.signsOffscreen());
    }

    private static Component textLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.text",
                stats.percent(stats.textReused(), stats.textReused() + stats.textBuilt()));
    }

    private static Component standsLine(RenderStats.Snapshot stats) {
        return Component.translatable("cleanstands.stats.stands", stats.standsDrawn(), stats.standsNameOnly(), stats.standsOccluded());
    }

    private List<Component> presetNames() {
        List<Component> names = new ArrayList<>();
        for (ConfigPreset preset : ConfigPreset.values()) {
            names.add(t("preset." + preset.id()));
        }
        names.add(t("preset.custom"));
        return names;
    }

    private Component presetLabel() {
        ConfigPreset preset = ConfigPreset.detect(working);
        return t("preset." + (preset == null ? "custom" : preset.id()));
    }

    private Component presetDescription() {
        ConfigPreset preset = ConfigPreset.detect(working);
        return t("preset." + (preset == null ? "custom" : preset.id()) + ".desc");
    }

    private void cyclePreset() {
        ConfigPreset current = ConfigPreset.detect(working);
        ConfigPreset next = current == null ? ConfigPreset.LOSSLESS : current.next();
        next.applyTo(working);
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        int top = tabBar == null ? 0 : tabBar.getRectangle().bottom();
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, top, 16, 16);
        extractMenuBackground(graphics, 0, top, this.width, this.height);
    }

    private void resetDefaults() {
        working.copyFrom(new CleanStandsConfig());
        changed();
    }

    private void cancel() {
        CleanStandsConfig.setInstance(original);
        close();
    }

    private void saveAndClose() {
        CleanStandsConfig.save(working);
        close();
    }

    private void close() {
        closing = true;
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }

    @Override
    public void onClose() {
        saveAndClose();
    }

    @Override
    public void removed() {
        if (!closing) {
            CleanStandsConfig.save(working);
        }
        super.removed();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (tabBar != null && tabBar.keyPressed(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    private List<Component> standModeNames() {
        return List.of(t("mode.visible"), t("mode.hidden"), t("mode.names_only"), t("mode.custom"));
    }

    private Component armorStandModeLabel() {
        if (!working.hideArmorStands) {
            return t("mode.visible");
        }
        if (working.isNamesOnlyMode()) {
            return t("mode.names_only");
        }
        if (working.hideModels && working.hideHeldItems && working.hideNameTags && !working.markerOnly) {
            return t("mode.hidden");
        }
        return t("mode.custom");
    }

    private void cycleArmorStandMode() {
        working.markerOnly = false;
        if (!working.hideArmorStands) {
            working.hideArmorStands = true;
            working.hideModels = true;
            working.hideHeldItems = true;
            working.hideNameTags = true;
        } else if (working.hideModels && working.hideHeldItems && working.hideNameTags) {
            working.hideNameTags = false;
        } else {
            working.hideArmorStands = false;
        }
    }

    private static Component distanceLabel(int distance) {
        return distance <= 0
                ? t("state.unlimited")
                : Component.translatable("cleanstands.state.blocks", distance);
    }

    private static Component itemFrameBudgetLabel(int budget) {
        return budget <= 0
                ? t("state.unlimited")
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
