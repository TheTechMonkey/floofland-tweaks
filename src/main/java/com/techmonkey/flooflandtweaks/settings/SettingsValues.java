package com.techmonkey.flooflandtweaks.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.techmonkey.flooflandtweaks.FlooflandConfig;
import com.techmonkey.flooflandtweaks.buddingamethyst.BuddingAmethyst;
import com.techmonkey.flooflandtweaks.elytradrag.ElytraDrag;
import com.techmonkey.flooflandtweaks.grindstone.ToolsConfig;
import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import com.techmonkey.flooflandtweaks.keepapart.KeepApart;
import com.techmonkey.flooflandtweaks.lavaflow.LavaFlow;
import com.techmonkey.flooflandtweaks.mobtweaks.MobTweaks;
import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import com.techmonkey.flooflandtweaks.tosstofeed.FoodSeeker;
import com.techmonkey.flooflandtweaks.widerhoppers.WiderHoppersConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The shared (server-synced) settings of the Floofland Tweaks modules. They are kept in
 * config/floofland_tweaks.json, one section per tweak, so the file stays readable and editable by hand.
 */
public final class SettingsValues {

    public static final int RADIUS_MIN = 0, RADIUS_MAX = 8;
    public static final int MINECART_REACH_MIN = 0, MINECART_REACH_MAX = 2;
    public static final int RANGE_MIN = 1, RANGE_MAX = 32;
    public static final double DRAG_MIN = 0.01, DRAG_MAX = 0.30, DRAG_STEP = 0.01;
    public static final double SPEED_MIN = 0.0, SPEED_MAX = 1.0, SPEED_STEP = 0.05;
    public static final double FALL_MIN = 0.0, FALL_MAX = 20.0, FALL_STEP = 0.5;
    public static final int LAVA_DELAY_MIN = 5, LAVA_DELAY_MAX = 60, LAVA_DELAY_STEP = 5;
    public static final int GAP_MIN = 0, GAP_MAX = 64, GAP_STEP = 8;

    // Wider Hoppers
    public int hopperRadius = 2;
    public boolean hopperReachBelow = true;
    public int hopperMinecartReach = 2;
    // Toss to Feed
    public int tossRange = 10;
    // Grindstone Disenchantment
    public boolean grindstoneAllowCurses = false;
    // Elytra Drag
    public double elytraDrag = 0.08;
    public double elytraMinimumSpeed = 0.15;
    public double elytraMaxFallDistance = 3.0;
    public boolean elytraCancelRockets = true;
    // Lava Flow (ticks per block; spread stays vanilla). Nether speed defaults to the Overworld's on purpose.
    public int lavaOverworldDelay = 30;
    public int lavaNetherDelay = 30;
    // Mob tweaks
    public boolean mobsSunBurn = true;
    public boolean mobsWetSpidersCantClimb = true;
    public boolean mobsNoNetherSkeletons = true;
    // Blocks
    public boolean silkTouchBuddingAmethyst = true;
    // Items
    public boolean stackSingleItems = true;
    // Buildings (only land that hasn't been made yet)
    public boolean buildingsKeepApart = true;
    public int buildingsGap = 24;
    // Players
    public boolean unlockAllRecipes = true;
    public boolean quietAdvancements = true;
    public boolean hidePopUps = true;
    // Hidden items (creative menu, JEI and recipes)
    public boolean hideItems = true;
    public List<String> hiddenItems = new ArrayList<>(HiddenItems.DEFAULTS);

    public SettingsValues copy() {
        return fromJson(toJson());
    }

    /** Keeps every value inside its allowed range and on its step, so the files and the screen agree. */
    public SettingsValues clamp() {
        hopperRadius = Math.max(RADIUS_MIN, Math.min(RADIUS_MAX, hopperRadius));
        hopperMinecartReach = Math.max(MINECART_REACH_MIN, Math.min(MINECART_REACH_MAX, hopperMinecartReach));
        tossRange = Math.max(RANGE_MIN, Math.min(RANGE_MAX, tossRange));
        elytraDrag = snap(elytraDrag, DRAG_MIN, DRAG_MAX, DRAG_STEP, 0.08);
        elytraMinimumSpeed = snap(elytraMinimumSpeed, SPEED_MIN, SPEED_MAX, SPEED_STEP, 0.15);
        elytraMaxFallDistance = snap(elytraMaxFallDistance, FALL_MIN, FALL_MAX, FALL_STEP, 3.0);
        lavaOverworldDelay = (int) snap(lavaOverworldDelay, LAVA_DELAY_MIN, LAVA_DELAY_MAX, LAVA_DELAY_STEP, 30);
        lavaNetherDelay = (int) snap(lavaNetherDelay, LAVA_DELAY_MIN, LAVA_DELAY_MAX, LAVA_DELAY_STEP, 30);
        hiddenItems = HiddenItems.normalize(hiddenItems);
        buildingsGap = (int) snap(buildingsGap, GAP_MIN, GAP_MAX, GAP_STEP, 24);
        return this;
    }

    public static double snap(double value, double min, double max, double step, double fallback) {
        if (!Double.isFinite(value)) {
            value = fallback;
        }
        double clamped = Math.max(min, Math.min(max, value));
        double steps = Math.round((clamped - min) / step);
        double snapped = min + steps * step;
        return Math.round(Math.min(max, snapped) * 1000.0) / 1000.0;
    }

    // ---- network form: one flat JSON object ----

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("wider_hoppers.radius", hopperRadius);
        json.addProperty("wider_hoppers.reachBelow", hopperReachBelow);
        json.addProperty("wider_hoppers.minecartReach", hopperMinecartReach);
        json.addProperty("toss_to_feed.searchRange", tossRange);
        json.addProperty("grindstone.allowCurses", grindstoneAllowCurses);
        json.addProperty("elytra_drag.dragPerTick", elytraDrag);
        json.addProperty("elytra_drag.minimumSpeed", elytraMinimumSpeed);
        json.addProperty("elytra_drag.maxFallDistance", elytraMaxFallDistance);
        json.addProperty("elytra_drag.cancelRockets", elytraCancelRockets);
        json.addProperty("lava.overworldTicksPerBlock", lavaOverworldDelay);
        json.addProperty("lava.netherTicksPerBlock", lavaNetherDelay);
        json.addProperty("mobs.sunBurnsMonsters", mobsSunBurn);
        json.addProperty("mobs.wetSpidersCantClimb", mobsWetSpidersCantClimb);
        json.addProperty("mobs.noNetherSkeletons", mobsNoNetherSkeletons);
        json.addProperty("blocks.silkTouchBuddingAmethyst", silkTouchBuddingAmethyst);
        json.addProperty("items.stackSingleItems", stackSingleItems);
        json.addProperty("buildings.keepApart", buildingsKeepApart);
        json.addProperty("buildings.gap", buildingsGap);
        json.addProperty("players.unlockAllRecipes", unlockAllRecipes);
        json.addProperty("players.quietAdvancements", quietAdvancements);
        json.addProperty("players.hidePopUps", hidePopUps);
        json.addProperty("hidden_items.enabled", hideItems);
        json.add("hidden_items.items", toArray(hiddenItems));
        return json;
    }

    /** Reads the network form. Missing or broken values keep their defaults. */
    public static SettingsValues fromJson(JsonObject json) {
        SettingsValues v = new SettingsValues();
        v.hopperRadius = FlooflandConfig.intOr(json, "wider_hoppers.radius", v.hopperRadius);
        v.hopperReachBelow = FlooflandConfig.boolOr(json, "wider_hoppers.reachBelow", v.hopperReachBelow);
        v.hopperMinecartReach = FlooflandConfig.intOr(json, "wider_hoppers.minecartReach", v.hopperMinecartReach);
        v.tossRange = FlooflandConfig.intOr(json, "toss_to_feed.searchRange", v.tossRange);
        v.grindstoneAllowCurses = FlooflandConfig.boolOr(json, "grindstone.allowCurses", v.grindstoneAllowCurses);
        v.elytraDrag = FlooflandConfig.doubleOr(json, "elytra_drag.dragPerTick", v.elytraDrag);
        v.elytraMinimumSpeed = FlooflandConfig.doubleOr(json, "elytra_drag.minimumSpeed", v.elytraMinimumSpeed);
        v.elytraMaxFallDistance = FlooflandConfig.doubleOr(json, "elytra_drag.maxFallDistance", v.elytraMaxFallDistance);
        v.elytraCancelRockets = FlooflandConfig.boolOr(json, "elytra_drag.cancelRockets", v.elytraCancelRockets);
        v.lavaOverworldDelay = FlooflandConfig.intOr(json, "lava.overworldTicksPerBlock", v.lavaOverworldDelay);
        v.lavaNetherDelay = FlooflandConfig.intOr(json, "lava.netherTicksPerBlock", v.lavaNetherDelay);
        v.mobsSunBurn = FlooflandConfig.boolOr(json, "mobs.sunBurnsMonsters", v.mobsSunBurn);
        v.mobsWetSpidersCantClimb = FlooflandConfig.boolOr(json, "mobs.wetSpidersCantClimb", v.mobsWetSpidersCantClimb);
        v.mobsNoNetherSkeletons = FlooflandConfig.boolOr(json, "mobs.noNetherSkeletons", v.mobsNoNetherSkeletons);
        v.silkTouchBuddingAmethyst = FlooflandConfig.boolOr(json, "blocks.silkTouchBuddingAmethyst", v.silkTouchBuddingAmethyst);
        v.stackSingleItems = FlooflandConfig.boolOr(json, "items.stackSingleItems", v.stackSingleItems);
        v.buildingsKeepApart = FlooflandConfig.boolOr(json, "buildings.keepApart", v.buildingsKeepApart);
        v.buildingsGap = FlooflandConfig.intOr(json, "buildings.gap", v.buildingsGap);
        v.unlockAllRecipes = FlooflandConfig.boolOr(json, "players.unlockAllRecipes", v.unlockAllRecipes);
        v.quietAdvancements = FlooflandConfig.boolOr(json, "players.quietAdvancements", v.quietAdvancements);
        v.hidePopUps = FlooflandConfig.boolOr(json, "players.hidePopUps", v.hidePopUps);
        v.hideItems = FlooflandConfig.boolOr(json, "hidden_items.enabled", v.hideItems);
        v.hiddenItems = listOr(json, "hidden_items.items", v.hiddenItems);
        return v.clamp();
    }

    private static JsonArray toArray(List<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }

    /** A list of texts. An empty list stays empty; a missing or broken one means the default. */
    private static List<String> listOr(JsonObject json, String key, List<String> fallback) {
        try {
            if (!json.has(key)) {
                return fallback;
            }
            List<String> values = new ArrayList<>();
            json.getAsJsonArray(key).forEach(value -> values.add(value.getAsString()));
            return values;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    /** True when the two would load different recipes, which needs a data reload on the server. */
    public boolean hidesSameItems(SettingsValues other) {
        return hideItems == other.hideItems && (!hideItems || hiddenItems.equals(other.hiddenItems));
    }

    public static SettingsValues fromJsonString(String text) {
        JsonElement element = JsonParser.parseString(text);
        return fromJson(element.isJsonObject() ? element.getAsJsonObject() : new JsonObject());
    }

    // ---- config/floofland_tweaks.json ----

    /** Reads this game's config/floofland_tweaks.json. Missing sections or values mean defaults. */
    public static SettingsValues loadFiles() {
        JsonObject root = FlooflandConfig.read();
        SettingsValues v = new SettingsValues();
        JsonObject hoppers = FlooflandConfig.section(root, "wider_hoppers");
        v.hopperRadius = FlooflandConfig.intOr(hoppers, "radius", v.hopperRadius);
        v.hopperReachBelow = FlooflandConfig.boolOr(hoppers, "reachBelow", v.hopperReachBelow);
        v.hopperMinecartReach = FlooflandConfig.intOr(hoppers, "minecartReach", v.hopperMinecartReach);
        JsonObject toss = FlooflandConfig.section(root, "toss_to_feed");
        v.tossRange = FlooflandConfig.intOr(toss, "searchRange", v.tossRange);
        JsonObject grindstone = FlooflandConfig.section(root, "grindstone");
        v.grindstoneAllowCurses = FlooflandConfig.boolOr(grindstone, "allowCurses", v.grindstoneAllowCurses);
        JsonObject elytra = FlooflandConfig.section(root, "elytra_drag");
        v.elytraDrag = FlooflandConfig.doubleOr(elytra, "dragPerTick", v.elytraDrag);
        v.elytraMinimumSpeed = FlooflandConfig.doubleOr(elytra, "minimumSpeed", v.elytraMinimumSpeed);
        v.elytraMaxFallDistance = FlooflandConfig.doubleOr(elytra, "maxFallDistance", v.elytraMaxFallDistance);
        v.elytraCancelRockets = FlooflandConfig.boolOr(elytra, "cancelRockets", v.elytraCancelRockets);
        JsonObject lava = FlooflandConfig.section(root, "lava");
        v.lavaOverworldDelay = FlooflandConfig.intOr(lava, "overworldTicksPerBlock", v.lavaOverworldDelay);
        v.lavaNetherDelay = FlooflandConfig.intOr(lava, "netherTicksPerBlock", v.lavaNetherDelay);
        JsonObject mobs = FlooflandConfig.section(root, "mobs");
        v.mobsSunBurn = FlooflandConfig.boolOr(mobs, "sunBurnsMonsters", v.mobsSunBurn);
        v.mobsWetSpidersCantClimb = FlooflandConfig.boolOr(mobs, "wetSpidersCantClimb", v.mobsWetSpidersCantClimb);
        v.mobsNoNetherSkeletons = FlooflandConfig.boolOr(mobs, "noNetherSkeletons", v.mobsNoNetherSkeletons);
        JsonObject blocks = FlooflandConfig.section(root, "blocks");
        v.silkTouchBuddingAmethyst = FlooflandConfig.boolOr(blocks, "silkTouchBuddingAmethyst", v.silkTouchBuddingAmethyst);
        JsonObject items = FlooflandConfig.section(root, "items");
        v.stackSingleItems = FlooflandConfig.boolOr(items, "stackSingleItems", v.stackSingleItems);
        JsonObject buildings = FlooflandConfig.section(root, "buildings");
        v.buildingsKeepApart = FlooflandConfig.boolOr(buildings, "keepApart", v.buildingsKeepApart);
        v.buildingsGap = FlooflandConfig.intOr(buildings, "gap", v.buildingsGap);
        JsonObject players = FlooflandConfig.section(root, "players");
        v.unlockAllRecipes = FlooflandConfig.boolOr(players, "unlockAllRecipes", v.unlockAllRecipes);
        v.quietAdvancements = FlooflandConfig.boolOr(players, "quietAdvancements", v.quietAdvancements);
        v.hidePopUps = FlooflandConfig.boolOr(players, "hidePopUps", v.hidePopUps);
        JsonObject hidden = FlooflandConfig.section(root, "hidden_items");
        v.hideItems = FlooflandConfig.boolOr(hidden, "enabled", v.hideItems);
        v.hiddenItems = listOr(hidden, "items", v.hiddenItems);
        return v.clamp();
    }

    /** Writes the shared sections of config/floofland_tweaks.json and keeps the "client" section as it is. */
    public void saveFiles() {
        JsonObject sections = new JsonObject();
        JsonObject hoppers = new JsonObject();
        hoppers.addProperty("radius", hopperRadius);
        hoppers.addProperty("reachBelow", hopperReachBelow);
        hoppers.addProperty("minecartReach", hopperMinecartReach);
        sections.add("wider_hoppers", hoppers);
        JsonObject toss = new JsonObject();
        toss.addProperty("searchRange", tossRange);
        sections.add("toss_to_feed", toss);
        JsonObject grindstone = new JsonObject();
        grindstone.addProperty("allowCurses", grindstoneAllowCurses);
        sections.add("grindstone", grindstone);
        JsonObject elytra = new JsonObject();
        elytra.addProperty("dragPerTick", elytraDrag);
        elytra.addProperty("minimumSpeed", elytraMinimumSpeed);
        elytra.addProperty("maxFallDistance", elytraMaxFallDistance);
        elytra.addProperty("cancelRockets", elytraCancelRockets);
        sections.add("elytra_drag", elytra);
        JsonObject lava = new JsonObject();
        lava.addProperty("overworldTicksPerBlock", lavaOverworldDelay);
        lava.addProperty("netherTicksPerBlock", lavaNetherDelay);
        sections.add("lava", lava);
        JsonObject mobs = new JsonObject();
        mobs.addProperty("sunBurnsMonsters", mobsSunBurn);
        mobs.addProperty("wetSpidersCantClimb", mobsWetSpidersCantClimb);
        mobs.addProperty("noNetherSkeletons", mobsNoNetherSkeletons);
        sections.add("mobs", mobs);
        JsonObject blocks = new JsonObject();
        blocks.addProperty("silkTouchBuddingAmethyst", silkTouchBuddingAmethyst);
        sections.add("blocks", blocks);
        JsonObject items = new JsonObject();
        items.addProperty("stackSingleItems", stackSingleItems);
        sections.add("items", items);
        JsonObject buildings = new JsonObject();
        buildings.addProperty("keepApart", buildingsKeepApart);
        buildings.addProperty("gap", buildingsGap);
        sections.add("buildings", buildings);
        JsonObject players = new JsonObject();
        players.addProperty("unlockAllRecipes", unlockAllRecipes);
        players.addProperty("quietAdvancements", quietAdvancements);
        players.addProperty("hidePopUps", hidePopUps);
        sections.add("players", players);
        JsonObject hidden = new JsonObject();
        hidden.addProperty("enabled", hideItems);
        hidden.add("items", toArray(hiddenItems));
        sections.add("hidden_items", hidden);
        FlooflandConfig.writeSections(sections);
    }

    /** Puts these values into effect in the running game (server and client share these in singleplayer). */
    public void applyToGame() {
        WiderHoppersConfig.apply(hopperRadius, hopperReachBelow, hopperMinecartReach);
        FoodSeeker.setSearchRange(tossRange);
        ToolsConfig.setAllowCurses(grindstoneAllowCurses);
        ElytraDrag.Config elytra = new ElytraDrag.Config();
        elytra.dragPerTick = elytraDrag;
        elytra.minimumSpeed = elytraMinimumSpeed;
        elytra.maxFallDistance = elytraMaxFallDistance;
        elytra.cancelRockets = elytraCancelRockets;
        ElytraDrag.config = elytra;
        LavaFlow.apply(lavaOverworldDelay, lavaNetherDelay);
        MobTweaks.apply(mobsSunBurn, mobsWetSpidersCantClimb, mobsNoNetherSkeletons);
        BuddingAmethyst.apply(silkTouchBuddingAmethyst);
        SmartStacks.apply(stackSingleItems);
        KeepApart.apply(buildingsKeepApart, buildingsGap);
        PlayerTweaks.apply(unlockAllRecipes, quietAdvancements, hidePopUps);
        HiddenItems.apply(hideItems, hiddenItems);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SettingsValues v && toJson().equals(v.toJson());
    }

    @Override
    public int hashCode() {
        return Objects.hash(toJson().toString());
    }

    @Override
    public String toString() {
        return toJson().toString();
    }
}
