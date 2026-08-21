package org.lts.cleanstands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CleanStandsConfigTest {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    @Test
    public void testDefaultConfigValues() {
        CleanStandsConfig config = new CleanStandsConfig();
        assertTrue(config.enabled, "CleanStands should be enabled by default");
        assertTrue(config.hideArmorStands, "hideArmorStands should be true by default");
        assertTrue(config.hideModels, "hideModels should be true by default");
        assertTrue(config.hideHeldItems, "hideHeldItems should be true by default");
        assertTrue(config.hideNameTags, "hideNameTags should be true by default");
        assertFalse(config.markerOnly, "markerOnly should be false by default");
        assertTrue(config.showNotifications, "showNotifications should be true by default");
        assertTrue(config.playSounds, "playSounds should be true by default");
        assertTrue(config.optimizeItemFrames, "item-frame optimization should be enabled by default");
        assertTrue(config.hideItemFrameModels, "item-frame models should be hidden by default");
        assertEquals(32, config.itemFrameRenderDistance, "distant item frames should be culled after 32 blocks");
    }

    @Test
    public void testCopyConstructor() {
        CleanStandsConfig original = new CleanStandsConfig();
        original.hideArmorStands = false;
        original.markerOnly = true;
        original.hideNameTags = false;
        original.itemFrameRenderDistance = 64;

        CleanStandsConfig copy = original.copy();
        assertEquals(original, copy);
        assertNotSame(original, copy);

        copy.hideArmorStands = true;
        assertNotEquals(original, copy);
    }

    @Test
    public void testJsonSerialization() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.hideArmorStands = true;
        config.markerOnly = true;
        config.hideNameTags = false;

        String json = GSON.toJson(config);
        assertNotNull(json);

        CleanStandsConfig parsed = GSON.fromJson(json, CleanStandsConfig.class);
        assertEquals(config, parsed);
        assertTrue(parsed.hideArmorStands);
        assertTrue(parsed.markerOnly);
        assertFalse(parsed.hideNameTags);
        assertEquals(32, parsed.itemFrameRenderDistance);
    }

    @Test
    public void testInvalidItemFrameDistanceFallsBackToDefault() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.itemFrameRenderDistance = -1;
        config.normalize();
        assertEquals(32, config.itemFrameRenderDistance);

        config.itemFrameRenderDistance = 0;
        config.normalize();
        assertEquals(0, config.itemFrameRenderDistance, "zero should keep vanilla unlimited distance");
    }

    @Test
    public void testVersionOneConfigGetsNewDefaults() {
        String oldJson = "{\"hideArmorStands\":false,\"showNotifications\":false}";
        CleanStandsConfig parsed = GSON.fromJson(oldJson, CleanStandsConfig.class);

        assertFalse(parsed.hideArmorStands);
        assertFalse(parsed.showNotifications);
        assertTrue(parsed.enabled);
        assertTrue(parsed.optimizeItemFrames);
        assertTrue(parsed.hideItemFrameModels);
        assertEquals(32, parsed.itemFrameRenderDistance);
    }

    @Test
    public void testNamesOnlyMode() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.hideArmorStands = true;
        config.hideModels = true;
        config.hideHeldItems = true;
        config.hideNameTags = false;
        config.markerOnly = false;

        assertTrue(config.isNamesOnlyMode());

        config.hideNameTags = true;
        assertFalse(config.isNamesOnlyMode());
    }
}
