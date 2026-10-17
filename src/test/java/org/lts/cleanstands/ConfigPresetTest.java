package org.lts.cleanstands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigPresetTest {
    @Test
    public void testDefaultsAreTheCleanPreset() {
        assertEquals(ConfigPreset.CLEAN, ConfigPreset.detect(new CleanStandsConfig()));
    }

    @Test
    public void testEveryPresetIsDetectedAfterApplying() {
        for (ConfigPreset preset : ConfigPreset.values()) {
            CleanStandsConfig config = new CleanStandsConfig();
            config.cullItemFaces = false;
            preset.applyTo(config);
            assertEquals(preset, ConfigPreset.detect(config), preset.id());
        }
    }

    @Test
    public void testFeedbackTogglesDoNotBreakDetection() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.showNotifications = false;
        config.playSounds = false;
        assertEquals(ConfigPreset.CLEAN, ConfigPreset.detect(config));
    }

    @Test
    public void testManualChangeIsCustom() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.cacheTextLayout = false;
        assertNull(ConfigPreset.detect(config));
    }

    @Test
    public void testLosslessPresetChangesNothingVisible() {
        CleanStandsConfig config = new CleanStandsConfig();
        ConfigPreset.LOSSLESS.applyTo(config);
        assertFalse(config.hideArmorStands);
        assertFalse(config.optimizeItemFrames);
        assertEquals(0, config.itemFrameRenderDistance);
        assertEquals(0, config.itemFrameRenderBudget);
        assertEquals(0, config.signTextRenderDistance);
        assertTrue(config.cullHiddenFrames);
        assertTrue(config.cullItemFaces);
    }

    @Test
    public void testMaxFpsPresetUsesValidLimits() {
        CleanStandsConfig config = new CleanStandsConfig();
        ConfigPreset.MAX_FPS.applyTo(config);
        CleanStandsConfig normalized = config.copy();
        normalized.normalize();
        assertEquals(config, normalized, "preset values must survive normalize()");
        assertTrue(config.limitsItemFrames());
    }

    @Test
    public void testNextCyclesThroughAllPresets() {
        assertEquals(ConfigPreset.CLEAN, ConfigPreset.LOSSLESS.next());
        assertEquals(ConfigPreset.MAX_FPS, ConfigPreset.CLEAN.next());
        assertEquals(ConfigPreset.LOSSLESS, ConfigPreset.MAX_FPS.next());
    }
}
