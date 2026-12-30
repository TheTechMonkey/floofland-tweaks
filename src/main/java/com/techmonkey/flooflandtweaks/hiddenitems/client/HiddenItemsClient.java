package com.techmonkey.flooflandtweaks.hiddenitems.client;

import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import com.techmonkey.flooflandtweaks.mixin.client.CreativeModeTabsAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Refreshes the creative menu and JEI when the list of hidden items changes. */
public final class HiddenItemsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HiddenItems.onChange(() -> Minecraft.getInstance().execute(HiddenItemsClient::refresh));
    }

    private static void refresh() {
        // The creative menu fills its tabs and search again the next time it opens.
        CreativeModeTabsAccessor.floofland_tweaks$setCachedParameters(null);
        if (FabricLoader.getInstance().isModLoaded("jei")) {
            HiddenItemsJei.refresh();
        }
    }
}
