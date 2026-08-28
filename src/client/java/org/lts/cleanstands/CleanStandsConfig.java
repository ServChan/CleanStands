package org.lts.cleanstands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CleanStandsConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("CleanStands");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile CleanStandsConfig INSTANCE;

    public boolean enabled = true;
    public boolean hideArmorStands = true;
    public boolean hideModels = true;
    public boolean hideHeldItems = true;
    public boolean hideNameTags = true;
    public boolean markerOnly = false;
    public boolean showNotifications = true;
    public boolean playSounds = true;
    public boolean optimizeItemFrames = true;
    public boolean hideItemFrameModels = true;
    public boolean cullEmptyItemFrames = true;
    public boolean cullBackFacingItemFrames = true;
    /** Zero means vanilla/unlimited distance. */
    public int itemFrameRenderDistance = 32;
    /** Zero means no count limit. The nearest frames are kept when limited. */
    public int itemFrameRenderBudget = 128;

    public CleanStandsConfig() {
    }

    public CleanStandsConfig(CleanStandsConfig other) {
        if (other != null) {
            this.enabled = other.enabled;
            this.hideArmorStands = other.hideArmorStands;
            this.hideModels = other.hideModels;
            this.hideHeldItems = other.hideHeldItems;
            this.hideNameTags = other.hideNameTags;
            this.markerOnly = other.markerOnly;
            this.showNotifications = other.showNotifications;
            this.playSounds = other.playSounds;
            this.optimizeItemFrames = other.optimizeItemFrames;
            this.hideItemFrameModels = other.hideItemFrameModels;
            this.cullEmptyItemFrames = other.cullEmptyItemFrames;
            this.cullBackFacingItemFrames = other.cullBackFacingItemFrames;
            this.itemFrameRenderDistance = other.itemFrameRenderDistance;
            this.itemFrameRenderBudget = other.itemFrameRenderBudget;
        }
    }

    public static CleanStandsConfig getInstance() {
        if (INSTANCE == null) {
            synchronized (CleanStandsConfig.class) {
                if (INSTANCE == null) {
                    INSTANCE = load();
                }
            }
        }
        return INSTANCE;
    }

    public static void setInstance(CleanStandsConfig config) {
        synchronized (CleanStandsConfig.class) {
            INSTANCE = config != null ? config : new CleanStandsConfig();
        }
    }

    public CleanStandsConfig copy() {
        return new CleanStandsConfig(this);
    }

    /**
     * Whole-entity pre-extraction cull. Only returns {@code true} when every visible part of the
     * armor stand is being hidden, so it stays consistent with the granular render hooks
     * ({@link #shouldHideModel}, {@link #shouldHideLayers}, {@link #shouldHideNameTags}); otherwise a
     * partial toggle (e.g. names-only) would be silently swallowed by the early cull.
     */
    public boolean shouldHideEntity(Entity entity) {
        if (!enabled || !hideArmorStands || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        return fullyHidesStand(stand.isMarker(), stand.isInvisible());
    }

    /**
     * Whether the current settings leave nothing of an armor stand rendered, given the stand's
     * marker/invisible flags. Split out so the whole-entity cull decision can be unit tested
     * without a live {@code ArmorStand} instance.
     */
    boolean fullyHidesStand(boolean isMarker, boolean isInvisible) {
        if (!hideModels || !hideHeldItems || !hideNameTags) {
            return false;
        }
        return !markerOnly || isMarker || isInvisible;
    }

    public boolean shouldHideModel(ArmorStandRenderState state) {
        if (!enabled || !hideArmorStands || state == null || !hideModels) {
            return false;
        }
        return !markerOnly || state.isMarker || state.isInvisible;
    }

    public boolean shouldHideLayers(LivingEntityRenderState state) {
        if (!enabled || !hideArmorStands || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        if (markerOnly) {
            if (!asState.isMarker && !asState.isInvisible) {
                return false;
            }
        }
        return hideHeldItems;
    }

    public boolean shouldHideNameTags(EntityRenderState state) {
        if (!enabled || !hideArmorStands || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        if (markerOnly) {
            if (!asState.isMarker && !asState.isInvisible) {
                return false;
            }
        }
        return hideNameTags;
    }

    public boolean shouldHideName(Entity entity) {
        if (!enabled || !hideArmorStands || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        if (markerOnly) {
            if (!stand.isMarker() && !stand.isInvisible()) {
                return false;
            }
        }
        return hideNameTags;
    }

    public boolean isNamesOnlyMode() {
        return enabled && hideArmorStands && hideModels && hideHeldItems && !hideNameTags && !markerOnly;
    }

    public boolean shouldHideItemFrameModel() {
        return enabled && optimizeItemFrames && hideItemFrameModels;
    }

    public boolean shouldCullItemFrame(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (!enabled || !optimizeItemFrames || !(entity instanceof ItemFrame frame)) {
            return false;
        }

        // Never hide the frame the player is currently looking at, so it stays visible while
        // being interacted with (placing/rotating an item, reading a map) regardless of the
        // distance, back-face, empty and budget rules below.
        if (ItemFrameBudgetManager.isInteractionTarget(frame)) {
            return false;
        }

        if (shouldCullItemFrameBeforeBudget(frame, cameraX, cameraY, cameraZ)) {
            return true;
        }

        return ItemFrameBudgetManager.shouldCull(frame);
    }

    public boolean shouldCullItemFrameBeforeBudget(ItemFrame frame, double cameraX, double cameraY, double cameraZ) {
        if (!enabled || !optimizeItemFrames || frame == null) {
            return false;
        }
        if (cullEmptyItemFrames && hideItemFrameModels && frame.getItem().isEmpty()) {
            return true;
        }

        double dx = frame.getX() - cameraX;
        double dy = frame.getY() - cameraY;
        double dz = frame.getZ() - cameraZ;
        if (itemFrameRenderDistance > 0) {
            double maxDistance = itemFrameRenderDistance;
            if (dx * dx + dy * dy + dz * dz > maxDistance * maxDistance) {
                return true;
            }
        }

        if (cullBackFacingItemFrames) {
            return isCameraBehindItemFrame(frame.getDirection(), frame.getX(), frame.getY(), frame.getZ(),
                    cameraX, cameraY, cameraZ);
        }
        return false;
    }

    static boolean isCameraBehindItemFrame(Direction facing, double frameX, double frameY, double frameZ,
                                           double cameraX, double cameraY, double cameraZ) {
        double cameraSide = (cameraX - frameX) * facing.getStepX()
                + (cameraY - frameY) * facing.getStepY()
                + (cameraZ - frameZ) * facing.getStepZ();
        return cameraSide < -0.25;
    }

    public void normalize() {
        itemFrameRenderDistance = switch (itemFrameRenderDistance) {
            case 0, 16, 24, 32, 48, 64, 96 -> itemFrameRenderDistance;
            default -> 32;
        };
        itemFrameRenderBudget = switch (itemFrameRenderBudget) {
            case 0, 64, 96, 128, 192, 256, 384 -> itemFrameRenderBudget;
            default -> 128;
        };
    }

    public static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("cleanstands.json");
    }

    public static Path getBackupConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("cleanstands.json.bak");
    }

    public static CleanStandsConfig load() {
        Path path = getConfigPath();
        if (!Files.exists(path)) {
            CleanStandsConfig fresh = new CleanStandsConfig();
            save(fresh);
            return fresh;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            CleanStandsConfig loaded = GSON.fromJson(reader, CleanStandsConfig.class);
            if (loaded != null) {
                loaded.normalize();
                return loaded;
            }
        } catch (JsonSyntaxException | IOException e) {
            LOGGER.warn("Failed to load cleanstands.json, attempting backup recovery", e);
            Path backupPath = getBackupConfigPath();
            if (Files.exists(backupPath)) {
                try (BufferedReader reader = Files.newBufferedReader(backupPath, StandardCharsets.UTF_8)) {
                    CleanStandsConfig backupLoaded = GSON.fromJson(reader, CleanStandsConfig.class);
                    if (backupLoaded != null) {
                        backupLoaded.normalize();
                        LOGGER.info("Successfully recovered cleanstands configuration from backup");
                        save(backupLoaded);
                        return backupLoaded;
                    }
                } catch (Exception backupException) {
                    LOGGER.error("Failed to load backup configuration", backupException);
                }
            }
        }

        CleanStandsConfig fallback = new CleanStandsConfig();
        save(fallback);
        return fallback;
    }

    public static boolean save(CleanStandsConfig config) {
        if (config == null) {
            return false;
        }
        config.normalize();
        Path path = getConfigPath();
        Path tmpPath = path.resolveSibling("cleanstands.json.tmp");
        Path bakPath = getBackupConfigPath();

        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            try (BufferedWriter writer = Files.newBufferedWriter(tmpPath, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                GSON.toJson(config, writer);
            }

            if (Files.exists(path)) {
                try {
                    Files.copy(path, bakPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                }
            }

            try {
                Files.move(tmpPath, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmpPath, path, StandardCopyOption.REPLACE_EXISTING);
            }

            setInstance(config);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to save cleanstands configuration", e);
            try {
                Files.deleteIfExists(tmpPath);
            } catch (IOException ignored) {
            }
            return false;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CleanStandsConfig that = (CleanStandsConfig) o;
        return enabled == that.enabled &&
                hideArmorStands == that.hideArmorStands &&
                hideModels == that.hideModels &&
                hideHeldItems == that.hideHeldItems &&
                hideNameTags == that.hideNameTags &&
                markerOnly == that.markerOnly &&
                showNotifications == that.showNotifications &&
                playSounds == that.playSounds &&
                optimizeItemFrames == that.optimizeItemFrames &&
                hideItemFrameModels == that.hideItemFrameModels &&
                cullEmptyItemFrames == that.cullEmptyItemFrames &&
                cullBackFacingItemFrames == that.cullBackFacingItemFrames &&
                itemFrameRenderDistance == that.itemFrameRenderDistance &&
                itemFrameRenderBudget == that.itemFrameRenderBudget;
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, hideArmorStands, hideModels, hideHeldItems, hideNameTags, markerOnly,
                showNotifications, playSounds, optimizeItemFrames, hideItemFrameModels, cullEmptyItemFrames,
                cullBackFacingItemFrames, itemFrameRenderDistance, itemFrameRenderBudget);
    }
}
