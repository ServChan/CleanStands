package org.lts.cleanstands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.core.Direction;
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
        assertTrue(config.optimizeHolograms, "hologram optimizations should be enabled by default");
        assertTrue(config.showNotifications, "showNotifications should be true by default");
        assertTrue(config.playSounds, "playSounds should be true by default");
        assertTrue(config.optimizeItemFrames, "item-frame optimization should be enabled by default");
        assertTrue(config.hideItemFrameModels, "item-frame models should be hidden by default");
        assertTrue(config.cullEmptyItemFrames, "invisible empty frames should be culled by default");
        assertTrue(config.cullBackFacingItemFrames, "back-facing frames should be culled by default");
        assertEquals(32, config.itemFrameRenderDistance, "distant item frames should be culled after 32 blocks");
        assertEquals(128, config.itemFrameRenderBudget, "only the nearest 128 frames should render by default");
        assertTrue(config.optimizeSigns, "sign text optimizations should be enabled by default");
        assertEquals(0, config.signTextRenderDistance, "sign text keeps the vanilla distance by default");
    }

    @Test
    public void testCopyConstructor() {
        CleanStandsConfig original = new CleanStandsConfig();
        original.hideArmorStands = false;
        original.markerOnly = true;
        original.hideNameTags = false;
        original.itemFrameRenderDistance = 64;
        original.itemFrameRenderBudget = 256;
        original.optimizeHolograms = false;

        CleanStandsConfig copy = original.copy();
        assertEquals(original, copy);
        assertNotSame(original, copy);

        copy.hideArmorStands = true;
        assertNotEquals(original, copy);

        CleanStandsConfig signCopy = original.copy();
        signCopy.signTextRenderDistance = 32;
        assertNotEquals(original, signCopy);

        CleanStandsConfig hologramCopy = original.copy();
        hologramCopy.optimizeHolograms = true;
        assertNotEquals(original, hologramCopy);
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
        assertEquals(128, parsed.itemFrameRenderBudget);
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

        config.itemFrameRenderBudget = -1;
        config.normalize();
        assertEquals(128, config.itemFrameRenderBudget);

        config.itemFrameRenderBudget = 0;
        config.normalize();
        assertEquals(0, config.itemFrameRenderBudget, "zero should disable the nearest-frame budget");

        config.signTextRenderDistance = 17;
        config.normalize();
        assertEquals(0, config.signTextRenderDistance);

        config.signTextRenderDistance = 24;
        config.normalize();
        assertEquals(24, config.signTextRenderDistance);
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
        assertTrue(parsed.cullEmptyItemFrames);
        assertTrue(parsed.cullBackFacingItemFrames);
        assertTrue(parsed.optimizeHolograms);
        assertEquals(32, parsed.itemFrameRenderDistance);
        assertEquals(128, parsed.itemFrameRenderBudget);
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

    @Test
    public void testFullEntityCullMatchesGranularToggles() {
        CleanStandsConfig config = new CleanStandsConfig();

        assertTrue(config.fullyHidesStand(false, false));

        config.hideNameTags = false;
        assertFalse(config.fullyHidesStand(false, false));

        config.hideNameTags = true;
        config.markerOnly = true;
        assertFalse(config.fullyHidesStand(false, false), "decorative stands stay visible in marker-only mode");
        assertTrue(config.fullyHidesStand(true, false), "marker stands are fully culled");
        assertTrue(config.fullyHidesStand(false, true), "invisible stands are fully culled");

        config.hideHeldItems = false;
        assertFalse(config.fullyHidesStand(true, true), "a partial toggle disables the whole-entity cull");
    }
}
