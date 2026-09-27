package org.lts.cleanstands.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import org.lts.cleanstands.NameTagCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Objects;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin extends LivingEntity implements NameTagCache {
    @Unique
    private Component cleanstands$displayName;
    @Unique
    private Component cleanstands$keyCustomName;
    @Unique
    private PlayerTeam cleanstands$keyTeam;
    @Unique
    private Component cleanstands$keyPrefix;
    @Unique
    private Component cleanstands$keySuffix;
    @Unique
    private Object cleanstands$keyColor;

    protected ArmorStandMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public Component cleanstands$cachedDisplayName() {
        Component customName = this.getCustomName();
        PlayerTeam team = this.getTeam();
        Component prefix = team != null ? team.getPlayerPrefix() : null;
        Component suffix = team != null ? team.getPlayerSuffix() : null;
        Object color = team != null ? team.getColor() : null;
        if (cleanstands$displayName == null
                || customName != cleanstands$keyCustomName
                || team != cleanstands$keyTeam
                || prefix != cleanstands$keyPrefix
                || suffix != cleanstands$keySuffix
                || !Objects.equals(color, cleanstands$keyColor)) {
            cleanstands$displayName = this.getDisplayName();
            cleanstands$keyCustomName = customName;
            cleanstands$keyTeam = team;
            cleanstands$keyPrefix = prefix;
            cleanstands$keySuffix = suffix;
            cleanstands$keyColor = color;
        }
        return cleanstands$displayName;
    }
}
