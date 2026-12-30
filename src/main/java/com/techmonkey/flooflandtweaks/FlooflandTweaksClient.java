package com.techmonkey.flooflandtweaks;

import com.techmonkey.flooflandtweaks.fog.client.FogClient;
import com.techmonkey.flooflandtweaks.grindstone.GrindstoneDisenchantmentClient;
import com.techmonkey.flooflandtweaks.guitweaks.FlooflandGuiTweaks;
import com.techmonkey.flooflandtweaks.hiddenitems.client.HiddenItemsClient;
import com.techmonkey.flooflandtweaks.nosoliciting.client.NoSolicitingClient;
import com.techmonkey.flooflandtweaks.settings.FlooflandSettingsClient;
import com.techmonkey.flooflandtweaks.smartstacks.client.SmartStacksClient;
import net.fabricmc.api.ClientModInitializer;

/** Client side of Floofland Tweaks. */
public final class FlooflandTweaksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new SmartStacksClient().onInitializeClient();
        new GrindstoneDisenchantmentClient().onInitializeClient();
        new NoSolicitingClient().onInitializeClient();
        new FogClient().onInitializeClient();
        new FlooflandGuiTweaks().onInitializeClient();
        new HiddenItemsClient().onInitializeClient();
        new FlooflandSettingsClient().onInitializeClient();
    }
}
