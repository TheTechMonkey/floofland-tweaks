package com.techmonkey.flooflandtweaks.settings;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client side: uses the server's settings while connected (Elytra Drag runs on the client for your own flight),
 * and goes back to this computer's own files after leaving.
 */
public final class FlooflandSettingsClient implements ClientModInitializer {
    /** The last settings the connected server sent, or null when not connected to a server that has this mod. */
    private static volatile SettingsValues fromServer;
    /** How many settings packets arrived since the game started (the dev test reads this). */
    private static volatile int received;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SettingsPayload.TYPE, (payload, context) -> {
            SettingsValues values;
            try {
                values = SettingsValues.fromJsonString(payload.json());
            } catch (RuntimeException e) {
                FlooflandSettings.LOGGER.warn("Ignoring unreadable settings from the server", e);
                return;
            }
            fromServer = values;
            received++;
            if (!context.client().hasSingleplayerServer()) {
                values.applyToGame();
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (fromServer != null) {
                fromServer = null;
                SettingsValues.loadFiles().applyToGame();
            }
        });
    }

    public static SettingsValues fromServer() {
        return fromServer;
    }

    public static int receivedCount() {
        return received;
    }
}
