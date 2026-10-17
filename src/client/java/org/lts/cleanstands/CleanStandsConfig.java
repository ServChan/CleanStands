package org.lts.cleanstands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class CleanStandsConfig {
    private static final ModLog LOGGER = ModLog.root();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final int DEFAULT_ITEM_FRAME_DISTANCE = 0;
    public static final int DEFAULT_ITEM_FRAME_BUDGET = 0;

    private static volatile CleanStandsConfig INSTANCE;

    public boolean enabled = true;
    public boolean hideArmorStands = true;
    public boolean hideModels = true;
    public boolean hideHeldItems = true;
    public boolean hideNameTags = true;
    public boolean markerOnly = false;
    public boolean optimizeHolograms = true;
    public boolean showNotifications = true;
    public boolean playSounds = true;
    public boolean optimizeItemFrames = true;
    public boolean hideItemFrameModels = true;
    public boolean cullEmptyItemFrames = true;
    public boolean cullBackFacingItemFrames = true;
    public boolean optimizeSigns = true;
    public boolean cullHiddenFrames = true;
    public boolean cullHiddenStands = true;
    public boolean cullItemFaces = true;
    public boolean cacheItemModels = true;
    public boolean cullOffscreenSigns = true;
    public boolean cacheTextLayout = true;
    public boolean fastNameTags = true;

    public int itemFrameRenderDistance = DEFAULT_ITEM_FRAME_DISTANCE;

    public int itemFrameRenderBudget = DEFAULT_ITEM_FRAME_BUDGET;

    public int signTextRenderDistance = 0;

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
            this.optimizeHolograms = other.optimizeHolograms;
            this.showNotifications = other.showNotifications;
            this.playSounds = other.playSounds;
            this.optimizeItemFrames = other.optimizeItemFrames;
            this.hideItemFrameModels = other.hideItemFrameModels;
            this.cullEmptyItemFrames = other.cullEmptyItemFrames;
            this.cullBackFacingItemFrames = other.cullBackFacingItemFrames;
            this.itemFrameRenderDistance = other.itemFrameRenderDistance;
            this.itemFrameRenderBudget = other.itemFrameRenderBudget;
            this.optimizeSigns = other.optimizeSigns;
            this.signTextRenderDistance = other.signTextRenderDistance;
            this.cullHiddenFrames = other.cullHiddenFrames;
            this.cullHiddenStands = other.cullHiddenStands;
            this.cullItemFaces = other.cullItemFaces;
            this.cacheItemModels = other.cacheItemModels;
            this.cullOffscreenSigns = other.cullOffscreenSigns;
            this.cacheTextLayout = other.cacheTextLayout;
            this.fastNameTags = other.fastNameTags;
        }
    }

    public static CleanStandsConfig getInstance() {
        CleanStandsConfig current = INSTANCE;
        if (current == null) {
            synchronized (CleanStandsConfig.class) {
                current = INSTANCE;
                if (current == null) {
                    current = load();
                    INSTANCE = current;
                }
            }
        }
        return current;
    }

    public static void setInstance(CleanStandsConfig config) {
        synchronized (CleanStandsConfig.class) {
            INSTANCE = config != null ? config : new CleanStandsConfig();
        }
    }

    public CleanStandsConfig copy() {
        return new CleanStandsConfig(this);
    }

    public void copyFrom(CleanStandsConfig other) {
        CleanStandsConfig source = other != null ? other : new CleanStandsConfig();
        this.enabled = source.enabled;
        this.hideArmorStands = source.hideArmorStands;
        this.hideModels = source.hideModels;
        this.hideHeldItems = source.hideHeldItems;
        this.hideNameTags = source.hideNameTags;
        this.markerOnly = source.markerOnly;
        this.optimizeHolograms = source.optimizeHolograms;
        this.showNotifications = source.showNotifications;
        this.playSounds = source.playSounds;
        this.optimizeItemFrames = source.optimizeItemFrames;
        this.hideItemFrameModels = source.hideItemFrameModels;
        this.cullEmptyItemFrames = source.cullEmptyItemFrames;
        this.cullBackFacingItemFrames = source.cullBackFacingItemFrames;
        this.itemFrameRenderDistance = source.itemFrameRenderDistance;
        this.itemFrameRenderBudget = source.itemFrameRenderBudget;
        this.optimizeSigns = source.optimizeSigns;
        this.signTextRenderDistance = source.signTextRenderDistance;
        this.cullHiddenFrames = source.cullHiddenFrames;
        this.cullHiddenStands = source.cullHiddenStands;
        this.cullItemFaces = source.cullItemFaces;
        this.cacheItemModels = source.cacheItemModels;
        this.cullOffscreenSigns = source.cullOffscreenSigns;
        this.cacheTextLayout = source.cacheTextLayout;
        this.fastNameTags = source.fastNameTags;
    }

    public boolean cullsHiddenFrames() {
        return enabled && cullHiddenFrames;
    }

    public boolean cullsHiddenStands() {
        return enabled && cullHiddenStands;
    }

    public boolean cullsItemFaces() {
        return enabled && cullItemFaces;
    }

    public boolean cachesItemModels() {
        return enabled && cacheItemModels;
    }

    public boolean cullsOffscreenSigns() {
        return enabled && cullOffscreenSigns;
    }

    public boolean cachesTextLayout() {
        return enabled && cacheTextLayout;
    }

    public boolean usesFastNameTags() {
        return enabled && fastNameTags;
    }

    boolean drawsStandModel(boolean isMarker, boolean isInvisible, boolean invisibleToPlayer) {
        if (enabled && hideArmorStands && hideModels && targetsStand(isMarker, isInvisible)) {
            return false;
        }
        return !invisibleToPlayer;
    }

    boolean drawsStandEquipment(boolean isMarker, boolean isInvisible, boolean hasEquipment) {
        if (enabled && hideArmorStands && hideHeldItems && targetsStand(isMarker, isInvisible)) {
            return false;
        }
        return hasEquipment;
    }

    public boolean onlyNameTagDrawn(ArmorStand stand, boolean occluded) {
        if (!usesFastNameTags() || stand.isPassenger() || stand.displayFireAnimation()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.shouldEntityAppearGlowing(stand)) {
            return false;
        }
        if (occluded) {
            return true;
        }
        boolean invisibleToPlayer = stand.isInvisible() && stand.isInvisibleTo(player);
        return !drawsStandModel(stand.isMarker(), stand.isInvisible(), invisibleToPlayer)
                && !drawsStandEquipment(stand.isMarker(), stand.isInvisible(), hasEquipment(stand));
    }

    public boolean showsStandNameTag(ArmorStand stand) {
        return stand.isCustomNameVisible() && stand.hasCustomName() && !shouldHideName(stand);
    }

    private boolean targetsStand(boolean isMarker, boolean isInvisible) {
        return !markerOnly || isMarker || isInvisible;
    }

    public boolean shouldHideEntity(Entity entity) {
        if (!enabled || !hideArmorStands || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        return fullyHidesStand(stand.isMarker(), stand.isInvisible());
    }

    boolean fullyHidesStand(boolean isMarker, boolean isInvisible) {
        if (!hideModels || !hideHeldItems || !hideNameTags) {
            return false;
        }
        return targetsStand(isMarker, isInvisible);
    }

    public boolean shouldSkipEmptyStand(Entity entity) {
        if (!enabled || !optimizeHolograms || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        boolean targeted = hideArmorStands && targetsStand(stand.isMarker(), stand.isInvisible());
        boolean hidesName = targeted && hideNameTags;
        boolean hidesLayers = targeted && hideHeldItems;
        boolean hidesModel = targeted && hideModels;

        if (stand.displayFireAnimation()) {
            return false;
        }
        if (!hidesName && stand.isCustomNameVisible()) {
            return false;
        }
        if (!hidesLayers && hasEquipment(stand)) {
            return false;
        }
        if (hidesModel) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !stand.isInvisibleTo(player)) {
            return false;
        }
        return !minecraft.shouldEntityAppearGlowing(stand);
    }

    private static boolean hasEquipment(ArmorStand stand) {
        for (EquipmentSlot slot : Slots.ALL) {
            if (!stand.getItemBySlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean shouldHideModel(ArmorStandRenderState state) {
        if (!enabled || !hideArmorStands || state == null || !hideModels) {
            return false;
        }
        return targetsStand(state.isMarker, state.isInvisible);
    }

    public boolean shouldHideLayers(LivingEntityRenderState state) {
        if (!enabled || !hideArmorStands || !hideHeldItems || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        return targetsStand(asState.isMarker, asState.isInvisible);
    }

    public boolean shouldSkipEmptyLayers(LivingEntityRenderState state) {
        return enabled && optimizeHolograms && state instanceof ArmorStandRenderState asState && hasNoEquipment(asState);
    }

    private static boolean hasNoEquipment(ArmorStandRenderState state) {
        return state.headEquipment.isEmpty()
                && state.chestEquipment.isEmpty()
                && state.legsEquipment.isEmpty()
                && state.feetEquipment.isEmpty()
                && state.rightHandItemState.isEmpty()
                && state.leftHandItemState.isEmpty()
                && state.headItem.isEmpty()
                && state.wornHeadType == null;
    }

    public boolean shouldHideNameTags(EntityRenderState state) {
        if (!enabled || !hideArmorStands || !hideNameTags || !(state instanceof ArmorStandRenderState asState)) {
            return false;
        }
        return targetsStand(asState.isMarker, asState.isInvisible);
    }

    public boolean shouldHideName(Entity entity) {
        if (!enabled || !hideArmorStands || !hideNameTags || !(entity instanceof ArmorStand stand)) {
            return false;
        }
        return targetsStand(stand.isMarker(), stand.isInvisible());
    }

    public boolean shouldCacheNameTags() {
        return enabled && optimizeHolograms;
    }

    public boolean isNamesOnlyMode() {
        return enabled && hideArmorStands && hideModels && hideHeldItems && !hideNameTags && !markerOnly;
    }

    public boolean shouldHideItemFrameModel() {
        return enabled && optimizeItemFrames && hideItemFrameModels;
    }

    public boolean shouldCullItemFrame(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (!handlesItemFrames() || !(entity instanceof ItemFrame frame)) {
            return false;
        }

        ItemFrameBudgetManager.observeCamera(cameraX, cameraY, cameraZ);
        if (ItemFrameBudgetManager.isInteractionTarget(frame)) {
            return false;
        }

        if (shouldCullItemFrameBeforeBudget(frame, cameraX, cameraY, cameraZ)) {
            return true;
        }

        return optimizeItemFrames && ItemFrameBudgetManager.shouldCull(frame);
    }

    public boolean handlesItemFrames() {
        return enabled && (optimizeItemFrames || cullBackFacingItemFrames);
    }

    public boolean limitsItemFrames() {
        return enabled && optimizeItemFrames && itemFrameRenderBudget > 0;
    }

    public boolean shouldCullItemFrameBeforeBudget(ItemFrame frame, double cameraX, double cameraY, double cameraZ) {
        if (!handlesItemFrames() || frame == null) {
            return false;
        }
        if (optimizeItemFrames && cullEmptyItemFrames && hideItemFrameModels && frame.getItem().isEmpty()) {
            return true;
        }

        if (optimizeItemFrames && itemFrameRenderDistance > 0) {
            double dx = frame.getX() - cameraX;
            double dy = frame.getY() - cameraY;
            double dz = frame.getZ() - cameraZ;
            double maxDistance = itemFrameRenderDistance;
            if (dx * dx + dy * dy + dz * dz > maxDistance * maxDistance) {
                return true;
            }
        }

        return cullBackFacingItemFrames
                && ItemFrameBudgetManager.isOcclusionCullingAllowed()
                && isHiddenBehindWall(frame, cameraX, cameraY, cameraZ);
    }

    private static boolean isHiddenBehindWall(ItemFrame frame, double cameraX, double cameraY, double cameraZ) {
        Direction facing = frame.getDirection();
        BlockPos pos = frame.getPos();
        int supportX = pos.getX() - facing.getStepX();
        int supportY = pos.getY() - facing.getStepY();
        int supportZ = pos.getZ() - facing.getStepZ();
        return FrameOcclusion.isHiddenBehindSupport(facing, supportX, supportY, supportZ,
                cameraX, cameraY, cameraZ, LevelOpaqueCells.of(frame.level()));
    }

    public void cullSignText(SignBlockEntity sign, SignRenderState state, Vec3 camera) {
        if (!enabled || state == null || camera == null || (state.frontText == null && state.backText == null)) {
            return;
        }
        BlockPos pos = sign.getBlockPos();
        if (signTextRenderDistance > 0) {
            double dx = pos.getX() + 0.5 - camera.x;
            double dy = pos.getY() + 0.5 - camera.y;
            double dz = pos.getZ() + 0.5 - camera.z;
            if (dx * dx + dy * dy + dz * dz > (double) signTextRenderDistance * signTextRenderDistance) {
                state.frontText = null;
                state.backText = null;
                return;
            }
        }
        if (!optimizeSigns) {
            return;
        }
        BlockState blockState = sign.getBlockState();
        if (!(blockState.getBlock() instanceof SignBlock signBlock)) {
            return;
        }
        Vec3 center = signBlock.getSignHitboxCenterPosition(blockState);
        float yRotation = signBlock.getYRotationDegrees(blockState);
        double normalX = SignTextCulling.frontNormalX(yRotation);
        double normalZ = SignTextCulling.frontNormalZ(yRotation);
        double centerX = pos.getX() + center.x;
        double centerY = pos.getY() + center.y;
        double centerZ = pos.getZ() + center.z;
        if (SignTextCulling.isSideTurnedAway(normalX, normalZ, centerX, centerY, centerZ, camera.x, camera.y, camera.z)) {
            state.frontText = null;
        } else if (SignTextCulling.isSideTurnedAway(-normalX, -normalZ, centerX, centerY, centerZ, camera.x, camera.y, camera.z)) {
            state.backText = null;
        }
    }

    public boolean shouldSkipSignLine(FormattedCharSequence line) {
        return enabled && optimizeSigns && SignTextCulling.isBlankLine(line);
    }

    public void normalize() {
        itemFrameRenderDistance = switch (itemFrameRenderDistance) {
            case 0, 16, 24, 32, 48, 64, 96 -> itemFrameRenderDistance;
            default -> DEFAULT_ITEM_FRAME_DISTANCE;
        };
        itemFrameRenderBudget = switch (itemFrameRenderBudget) {
            case 0, 64, 96, 128, 192, 256, 384 -> itemFrameRenderBudget;
            default -> DEFAULT_ITEM_FRAME_BUDGET;
        };
        signTextRenderDistance = switch (signTextRenderDistance) {
            case 0, 16, 24, 32, 48 -> signTextRenderDistance;
            default -> 0;
        };
    }

    public static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("cleanstands.json");
    }

    public static Path getBackupConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("cleanstands.json.bak");
    }

    private static Path getCorruptConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("cleanstands.json.corrupt");
    }

    public static CleanStandsConfig load() {
        Path path = getConfigPath();
        if (!Files.exists(path)) {
            CleanStandsConfig fresh = new CleanStandsConfig();
            writeToDisk(fresh);
            return fresh;
        }

        CleanStandsConfig loaded = read(path);
        if (loaded != null) {
            return loaded;
        }

        LOGGER.warn("Config {} is unreadable; trying the backup", path);
        quarantine(path);
        Path backupPath = getBackupConfigPath();
        if (Files.exists(backupPath)) {
            CleanStandsConfig recovered = read(backupPath);
            if (recovered != null) {
                LOGGER.info("Recovered config from backup {}", backupPath);
                writeToDisk(recovered);
                return recovered;
            }
        }

        CleanStandsConfig fallback = new CleanStandsConfig();
        writeToDisk(fallback);
        return fallback;
    }

    private static CleanStandsConfig read(Path path) {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            CleanStandsConfig parsed = GSON.fromJson(reader, CleanStandsConfig.class);
            if (parsed != null) {
                parsed.normalize();
            }
            return parsed;
        } catch (JsonParseException | IOException e) {
            LOGGER.warn("Could not read {}", path, e);
            return null;
        }
    }

    private static void quarantine(Path path) {
        try {
            Files.move(path, getCorruptConfigPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Could not move unreadable {} aside", path, e);
        }
    }

    public static void save(CleanStandsConfig config) {
        if (config == null) {
            return;
        }
        config.normalize();
        setInstance(config);
        AsyncWriter.submit(config.copy());
    }

    private static boolean writeToDisk(CleanStandsConfig config) {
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
                } catch (IOException e) {
                    LOGGER.warn("Could not refresh backup {}", bakPath, e);
                }
            }

            try {
                Files.move(tmpPath, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmpPath, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            LOGGER.error("Could not save {}", path, e);
            try {
                Files.deleteIfExists(tmpPath);
            } catch (IOException ignored) {
            }
            return false;
        }
    }

    private static final class Slots {
        private static final EquipmentSlot[] ALL = EquipmentSlot.values();

        private Slots() {
        }
    }

    private static final class AsyncWriter {
        private static final AtomicReference<CleanStandsConfig> PENDING = new AtomicReference<>();
        private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "CleanStands config writer");
            thread.setDaemon(true);
            return thread;
        });

        static {
            Runtime.getRuntime().addShutdownHook(new Thread(AsyncWriter::flush, "CleanStands config flush"));
        }

        private AsyncWriter() {
        }

        static void submit(CleanStandsConfig snapshot) {
            PENDING.set(snapshot);
            try {
                EXECUTOR.execute(AsyncWriter::drain);
            } catch (RejectedExecutionException e) {
                drain();
            }
        }

        private static void drain() {
            CleanStandsConfig next = PENDING.getAndSet(null);
            if (next != null) {
                writeToDisk(next);
            }
        }

        private static void flush() {
            EXECUTOR.shutdown();
            try {
                if (!EXECUTOR.awaitTermination(2, TimeUnit.SECONDS)) {
                    LOGGER.warn("Timed out waiting for the config writer; saving {} directly", getConfigPath());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            drain();
        }
    }

    private static final class LevelOpaqueCells implements FrameOcclusion.OpaqueCells {
        private static final LevelOpaqueCells SHARED = new LevelOpaqueCells();

        private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        private Level level;

        static LevelOpaqueCells of(Level level) {
            SHARED.level = level;
            return SHARED;
        }

        @Override
        public boolean isOpaque(int x, int y, int z) {
            return level.getBlockState(cursor.set(x, y, z)).isSolidRender();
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
                optimizeHolograms == that.optimizeHolograms &&
                showNotifications == that.showNotifications &&
                playSounds == that.playSounds &&
                optimizeItemFrames == that.optimizeItemFrames &&
                hideItemFrameModels == that.hideItemFrameModels &&
                cullEmptyItemFrames == that.cullEmptyItemFrames &&
                cullBackFacingItemFrames == that.cullBackFacingItemFrames &&
                itemFrameRenderDistance == that.itemFrameRenderDistance &&
                itemFrameRenderBudget == that.itemFrameRenderBudget &&
                optimizeSigns == that.optimizeSigns &&
                signTextRenderDistance == that.signTextRenderDistance &&
                cullHiddenFrames == that.cullHiddenFrames &&
                cullHiddenStands == that.cullHiddenStands &&
                cullItemFaces == that.cullItemFaces &&
                cacheItemModels == that.cacheItemModels &&
                cullOffscreenSigns == that.cullOffscreenSigns &&
                cacheTextLayout == that.cacheTextLayout &&
                fastNameTags == that.fastNameTags;
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, hideArmorStands, hideModels, hideHeldItems, hideNameTags, markerOnly,
                optimizeHolograms, showNotifications, playSounds, optimizeItemFrames, hideItemFrameModels,
                cullEmptyItemFrames, cullBackFacingItemFrames, itemFrameRenderDistance, itemFrameRenderBudget,
                optimizeSigns, signTextRenderDistance, cullHiddenFrames, cullHiddenStands, cullItemFaces,
                cacheItemModels, cullOffscreenSigns, cacheTextLayout, fastNameTags);
    }
}
