package com.techmonkey.flooflandtweaks.settings;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server side of the Floofland Tweaks settings. The server's config files are the truth: they are read when the
 * server starts, sent to every player who joins, and changed only by operators (or the singleplayer/LAN host).
 */
public final class FlooflandSettings implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("floofland_tweaks");

    /** The values in effect on this server (or in this game, before any server starts). */
    private static volatile SettingsValues serverValues = new SettingsValues();

    @Override
    public void onInitialize() {
        // Runs after the other modules' initializers (listed last), so these values win.
        serverValues = SettingsValues.loadFiles();
        serverValues.applyToGame();

        PayloadTypeRegistry.clientboundPlay().register(SettingsPayload.TYPE, SettingsPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UpdateSettingsPayload.TYPE, UpdateSettingsPayload.CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            serverValues = SettingsValues.loadFiles();
            serverValues.applyToGame();
            LOGGER.info("Floofland Tweaks settings: {}", serverValues);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendTo(handler.getPlayer()));
        ServerPlayNetworking.registerGlobalReceiver(UpdateSettingsPayload.TYPE,
                (payload, context) -> handleUpdate(context.server(), context.player(), payload.json()));
    }

    public static SettingsValues serverValues() {
        return serverValues;
    }

    /** Operators, and the owner of a singleplayer or LAN world, may change the settings. */
    public static boolean canEdit(MinecraftServer server, ServerPlayer player) {
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) || server.isSingleplayerOwner(player.nameAndId());
    }

    private static void sendTo(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, SettingsPayload.TYPE)) {
            ServerPlayNetworking.send(player, new SettingsPayload(serverValues.toJson().toString()));
        }
    }

    private static void handleUpdate(MinecraftServer server, ServerPlayer player, String json) {
        if (!canEdit(server, player)) {
            LOGGER.warn("{} tried to change Floofland Tweaks settings without operator permission", player.getPlainTextName());
            player.sendSystemMessage(Component.literal("Only operators can change Floofland Tweaks settings.").withStyle(ChatFormatting.RED));
            sendTo(player);
            return;
        }
        SettingsValues incoming;
        try {
            incoming = SettingsValues.fromJsonString(json);
        } catch (RuntimeException e) {
            LOGGER.warn("Ignoring unreadable settings from {}", player.getPlainTextName(), e);
            sendTo(player);
            return;
        }
        if (incoming.equals(serverValues)) {
            sendTo(player);
            return;
        }
        boolean reload = !incoming.hidesSameItems(serverValues);
        serverValues = incoming;
        incoming.saveFiles();
        incoming.applyToGame();
        LOGGER.info("{} changed Floofland Tweaks settings: {}", player.getPlainTextName(), incoming);
        player.sendSystemMessage(Component.literal("Floofland Tweaks settings saved on the server.").withStyle(ChatFormatting.GRAY));
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
            sendTo(online);
        }
        if (reload) {
            // Recipes of hidden items are left out while recipes load, so load them again (JEI and the recipe book follow).
            server.reloadResources(server.getPackRepository().getSelectedIds()).exceptionally(error -> {
                LOGGER.error("Reloading recipes after changing the hidden items failed", error);
                return null;
            });
        }
    }
}
