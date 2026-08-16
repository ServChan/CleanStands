package org.lts.cleanstands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;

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
import java.util.logging.Level;
import java.util.logging.Logger;

public class CleanStandsConfig {
    private static final Logger LOGGER = Logger.getLogger("CleanStands");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile CleanStandsConfig INSTANCE;

    public boolean hideArmorStands = true;
    public boolean hideModels = true;
    public boolean hideHeldItems = true;
    public boolean hideNameTags = true;
    public boolean markerOnly = false;
    public boolean showNotifications = true;
    public boolean playSounds = true;

    public CleanStandsConfig() {
    }

    public CleanStandsConfig(CleanStandsConfig other) {
        if (other != null) {
            this.hideArmorStands = other.hideArmorStands;
            this.hideModels = other.hideModels;
            this.hideHeldItems = other.hideHeldItems;
            this.hideNameTags = other.hideNameTags;
            this.markerOnly = other.markerOnly;
            this.showNotifications = other.showNotifications;
            this.playSounds = other.playSounds;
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

    public boolean shouldHideEntity(Entity entity) {
        if (!hideArmorStands || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        if (markerOnly) {
            return (stand.isMarker() || stand.isInvisible()) && hideModels;
        }
        return hideModels;
    }

    public boolean shouldHideState(ArmorStandRenderState state) {
        if (!hideArmorStands || state == null) {
            return false;
        }
        if (markerOnly) {
            return (state.isMarker || state.isInvisible) && hideModels;
        }
        return hideModels;
    }

    public boolean shouldHideLayers(LivingEntityRenderState state) {
        if (!hideArmorStands || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        if (markerOnly) {
            if (!asState.isMarker && !asState.isInvisible) {
                return false;
            }
        }
        return hideHeldItems || hideModels;
    }

    public boolean shouldHideNameTags(EntityRenderState state) {
        if (!hideArmorStands || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        if (markerOnly) {
            if (!asState.isMarker && !asState.isInvisible) {
                return false;
            }
        }
        return hideNameTags || hideModels;
    }

    public boolean shouldHideName(Entity entity) {
        if (!hideArmorStands || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        if (markerOnly) {
            if (!stand.isMarker() && !stand.isInvisible()) {
                return false;
            }
        }
        return hideNameTags || hideModels;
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
                return loaded;
            }
        } catch (JsonSyntaxException | IOException e) {
            LOGGER.log(Level.WARNING, "Failed to load cleanstands.json, attempting backup recovery", e);
            Path backupPath = getBackupConfigPath();
            if (Files.exists(backupPath)) {
                try (BufferedReader reader = Files.newBufferedReader(backupPath, StandardCharsets.UTF_8)) {
                    CleanStandsConfig backupLoaded = GSON.fromJson(reader, CleanStandsConfig.class);
                    if (backupLoaded != null) {
                        LOGGER.info("Successfully recovered cleanstands configuration from backup");
                        save(backupLoaded);
                        return backupLoaded;
                    }
                } catch (Exception backupException) {
                    LOGGER.log(Level.SEVERE, "Failed to load backup configuration", backupException);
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
            LOGGER.log(Level.SEVERE, "Failed to save cleanstands configuration", e);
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
        return hideArmorStands == that.hideArmorStands &&
                hideModels == that.hideModels &&
                hideHeldItems == that.hideHeldItems &&
                hideNameTags == that.hideNameTags &&
                markerOnly == that.markerOnly &&
                showNotifications == that.showNotifications &&
                playSounds == that.playSounds;
    }

    @Override
    public int hashCode() {
        return Objects.hash(hideArmorStands, hideModels, hideHeldItems, hideNameTags, markerOnly, showNotifications, playSounds);
    }
}
