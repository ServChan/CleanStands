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
        assertTrue(config.hideArmorStands, "hideArmorStands should be true by default");
        assertTrue(config.hideModels, "hideModels should be true by default");
        assertTrue(config.hideHeldItems, "hideHeldItems should be true by default");
        assertTrue(config.hideNameTags, "hideNameTags should be true by default");
        assertFalse(config.markerOnly, "markerOnly should be false by default");
        assertTrue(config.showNotifications, "showNotifications should be true by default");
        assertTrue(config.playSounds, "playSounds should be true by default");
    }

    @Test
    public void testCopyConstructor() {
        CleanStandsConfig original = new CleanStandsConfig();
        original.hideArmorStands = false;
        original.markerOnly = true;
        original.hideNameTags = false;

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
    }
}
