package com.techmonkey.flooflandtweaks.grindstone;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;

public final class ClientController {
    private static Component status;
    private static long statusUntil;

    private ClientController() {
    }

    public static void split(GrindstoneScreen screen) {
        send(screen.getMenu().containerId, ExtractRequestPayload.MODE_SPLIT, "");
    }

    public static void all(GrindstoneScreen screen) {
        send(screen.getMenu().containerId, ExtractRequestPayload.MODE_ALL, "");
    }

    public static void extract(int containerId, String enchantmentId) {
        send(containerId, ExtractRequestPayload.MODE_PICK, enchantmentId);
    }

    private static void send(int containerId, int mode, String enchantmentId) {
        if (!ClientPlayNetworking.canSend(ExtractRequestPayload.TYPE)) {
            show(Component.translatable("floofland_tweaks.grindstone.message.server_required"));
            return;
        }
        ClientPlayNetworking.send(new ExtractRequestPayload(containerId, mode, enchantmentId));
        show(Component.translatable("floofland_tweaks.grindstone.message.working"));
    }

    public static void handleResult(ExtractResultPayload result) {
        String key = switch (result.status()) {
            case ExtractResultPayload.COMPLETE -> "floofland_tweaks.grindstone.message.complete";
            case ExtractResultPayload.PARTIAL -> "floofland_tweaks.grindstone.message.partial";
            case ExtractResultPayload.NO_BOOKS -> "floofland_tweaks.grindstone.message.books";
            case ExtractResultPayload.NO_SPACE -> "floofland_tweaks.grindstone.message.space";
            case ExtractResultPayload.NOT_FOUND -> "floofland_tweaks.grindstone.message.not_found";
            case ExtractResultPayload.NONE -> "floofland_tweaks.grindstone.message.none";
            default -> "floofland_tweaks.grindstone.message.invalid";
        };
        show(Component.translatable(key, result.extracted()));
    }

    public static Component status() {
        return status != null && System.currentTimeMillis() < statusUntil ? status : null;
    }

    private static void show(Component message) {
        status = message;
        statusUntil = System.currentTimeMillis() + 5000L;
    }
}
