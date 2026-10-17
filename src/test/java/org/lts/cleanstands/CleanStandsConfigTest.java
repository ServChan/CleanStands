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
        assertEquals(0, config.itemFrameRenderDistance, "item frames keep the vanilla distance by default");
        assertEquals(0, config.itemFrameRenderBudget, "no item frame limit by default");
        assertTrue(config.cullHiddenFrames, "frames behind walls should be skipped by default");
        assertTrue(config.cullHiddenStands, "stands behind walls should be skipped by default");
        assertTrue(config.cullItemFaces, "hidden item faces should be skipped by default");
        assertTrue(config.cacheItemModels, "item models in frames should be cached by default");
        assertTrue(config.cullOffscreenSigns, "off-screen signs should be skipped by default");
        assertTrue(config.cacheTextLayout, "text layouts should be cached by default");
        assertTrue(config.fastNameTags, "label-only stands should take the fast path by default");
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
        assertEquals(0, parsed.itemFrameRenderDistance);
        assertEquals(0, parsed.itemFrameRenderBudget);
    }

    @Test
    public void testInvalidItemFrameDistanceFallsBackToDefault() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.itemFrameRenderDistance = -1;
        config.normalize();
        assertEquals(CleanStandsConfig.DEFAULT_ITEM_FRAME_DISTANCE, config.itemFrameRenderDistance);

        config.itemFrameRenderDistance = 0;
        config.normalize();
        assertEquals(0, config.itemFrameRenderDistance, "zero should keep vanilla unlimited distance");

        config.itemFrameRenderBudget = -1;
        config.normalize();
        assertEquals(CleanStandsConfig.DEFAULT_ITEM_FRAME_BUDGET, config.itemFrameRenderBudget);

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
        assertTrue(parsed.cullHiddenFrames);
        assertTrue(parsed.cacheTextLayout);
        assertEquals(0, parsed.itemFrameRenderDistance);
        assertEquals(0, parsed.itemFrameRenderBudget);
    }

    @Test
    public void testCopyFromAndCopyKeepEveryField() {
        CleanStandsConfig changed = new CleanStandsConfig();
        changed.cullHiddenFrames = false;
        changed.cullHiddenStands = false;
        changed.cullItemFaces = false;
        changed.cacheItemModels = false;
        changed.cullOffscreenSigns = false;
        changed.cacheTextLayout = false;
        changed.fastNameTags = false;
        changed.itemFrameRenderBudget = 256;

        CleanStandsConfig target = new CleanStandsConfig();
        target.copyFrom(changed);
        assertEquals(changed, target);
        assertEquals(changed, changed.copy());
        assertEquals(changed.hashCode(), changed.copy().hashCode());
    }

    @Test
    public void testLosslessSwitchesFollowMasterToggle() {
        CleanStandsConfig config = new CleanStandsConfig();
        assertTrue(config.cullsHiddenFrames());
        assertTrue(config.cullsItemFaces());
        assertTrue(config.cachesTextLayout());

        config.enabled = false;
        assertFalse(config.cullsHiddenFrames());
        assertFalse(config.cullsHiddenStands());
        assertFalse(config.cullsItemFaces());
        assertFalse(config.cachesItemModels());
        assertFalse(config.cullsOffscreenSigns());
        assertFalse(config.cachesTextLayout());
        assertFalse(config.usesFastNameTags());
    }

    @Test
    public void testFrameLimitsNeedSimplification() {
        CleanStandsConfig config = new CleanStandsConfig();
        config.itemFrameRenderBudget = 128;
        assertTrue(config.limitsItemFrames());

        config.optimizeItemFrames = false;
        assertFalse(config.limitsItemFrames());
        assertTrue(config.handlesItemFrames(), "back-facing frames are still skipped without simplification");

        config.cullBackFacingItemFrames = false;
        assertFalse(config.handlesItemFrames());
    }

    @Test
    public void testStandDrawDecisions() {
        CleanStandsConfig config = new CleanStandsConfig();
        assertFalse(config.drawsStandModel(false, false, false), "hidden mode drops the model");
        assertFalse(config.drawsStandEquipment(false, false, true), "hidden mode drops the equipment");

        config.hideArmorStands = false;
        assertTrue(config.drawsStandModel(false, false, false));
        assertFalse(config.drawsStandModel(true, true, true), "an invisible stand draws no model");
        assertTrue(config.drawsStandEquipment(false, false, true));
        assertFalse(config.drawsStandEquipment(false, false, false));

        config.hideArmorStands = true;
        config.markerOnly = true;
        assertTrue(config.drawsStandModel(false, false, false), "decorative stands stay in marker-only mode");
        assertFalse(config.drawsStandModel(true, false, false));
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
