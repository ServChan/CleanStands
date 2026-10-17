package org.lts.cleanstands;

public enum ConfigPreset {
    LOSSLESS("lossless"),
    CLEAN("clean"),
    MAX_FPS("max_fps");

    private final String id;

    ConfigPreset(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public void applyTo(CleanStandsConfig config) {
        config.enabled = true;
        config.cullHiddenFrames = true;
        config.cullHiddenStands = true;
        config.cullItemFaces = true;
        config.cacheItemModels = true;
        config.cullOffscreenSigns = true;
        config.cacheTextLayout = true;
        config.fastNameTags = true;
        config.optimizeHolograms = true;
        config.optimizeSigns = true;
        config.cullBackFacingItemFrames = true;

        boolean hide = this != LOSSLESS;
        config.hideArmorStands = hide;
        config.hideModels = true;
        config.hideHeldItems = true;
        config.hideNameTags = true;
        config.markerOnly = false;
        config.optimizeItemFrames = hide;
        config.hideItemFrameModels = true;
        config.cullEmptyItemFrames = true;

        boolean limit = this == MAX_FPS;
        config.itemFrameRenderDistance = limit ? 32 : 0;
        config.itemFrameRenderBudget = limit ? 128 : 0;
        config.signTextRenderDistance = limit ? 24 : 0;
    }

    public boolean matches(CleanStandsConfig config) {
        CleanStandsConfig expected = config.copy();
        applyTo(expected);
        expected.showNotifications = config.showNotifications;
        expected.playSounds = config.playSounds;
        return expected.equals(config);
    }

    public static ConfigPreset detect(CleanStandsConfig config) {
        for (ConfigPreset preset : values()) {
            if (preset.matches(config)) {
                return preset;
            }
        }
        return null;
    }

    public ConfigPreset next() {
        ConfigPreset[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
