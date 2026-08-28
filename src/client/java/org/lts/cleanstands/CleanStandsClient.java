package org.lts.cleanstands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import org.lts.cleanstands.gui.CleanStandsConfigScreen;

public final class CleanStandsClient implements ClientModInitializer {
    public static final String MOD_ID = "cleanstands";

    private static KeyMapping toggleKey;
    private static KeyMapping toggleItemFramesKey;
    private static KeyMapping configKey;

    @Override
    public void onInitializeClient() {
        // Parse the config once up front and publish it as the shared instance.
        CleanStandsConfig.getInstance();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "general")
        );

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cleanstands.toggle",
                GLFW.GLFW_KEY_UNKNOWN,
                category
        ));

        toggleItemFramesKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cleanstands.toggle_item_frames",
                GLFW.GLFW_KEY_UNKNOWN,
                category
        ));

        configKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cleanstands.config",
                GLFW.GLFW_KEY_UNKNOWN,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                CleanStandsConfig config = CleanStandsConfig.getInstance();
                config.hideArmorStands = !config.hideArmorStands;
                if (config.hideArmorStands) {
                    config.enabled = true;
                    // If every sub-toggle was left off, the hotkey would report HIDDEN while
                    // changing nothing on screen. Restore a sensible "hide everything" state.
                    if (!config.hideModels && !config.hideHeldItems && !config.hideNameTags) {
                        config.hideModels = true;
                        config.hideHeldItems = true;
                        config.hideNameTags = true;
                    }
                }
                CleanStandsConfig.save(config);

                if (client.player != null) {
                    if (config.showNotifications) {
                        Component prefix = Component.literal("[CleanStands] ").withStyle(ChatFormatting.GOLD);
                        Component status = config.hideArmorStands
                                ? Component.translatable("cleanstands.toast.hidden").withStyle(ChatFormatting.RED)
                                : Component.translatable("cleanstands.toast.visible").withStyle(ChatFormatting.GREEN);
                        client.player.sendOverlayMessage(prefix.copy().append(status));
                    }

                    if (config.playSounds) {
                        client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f,
                                config.hideArmorStands ? 1.2f : 0.8f);
                    }
                }
            }

            while (toggleItemFramesKey.consumeClick()) {
                CleanStandsConfig config = CleanStandsConfig.getInstance();
                config.optimizeItemFrames = !config.optimizeItemFrames;
                if (config.optimizeItemFrames) {
                    config.enabled = true;
                }
                CleanStandsConfig.save(config);

                if (client.player != null) {
                    if (config.showNotifications) {
                        Component prefix = Component.literal("[CleanStands] ").withStyle(ChatFormatting.GOLD);
                        Component status = config.optimizeItemFrames
                                ? Component.translatable("cleanstands.toast.frames_optimized").withStyle(ChatFormatting.GREEN)
                                : Component.translatable("cleanstands.toast.frames_vanilla").withStyle(ChatFormatting.YELLOW);
                        client.player.sendOverlayMessage(prefix.copy().append(status));
                    }

                    if (config.playSounds) {
                        client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f,
                                config.optimizeItemFrames ? 1.2f : 0.8f);
                    }
                }
            }

            while (configKey.consumeClick()) {
                client.setScreenAndShow(new CleanStandsConfigScreen(MinecraftScreenAccess.getScreen(client)));
            }

            ItemFrameBudgetManager.update(client);
        });
    }
}
