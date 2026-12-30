package com.techmonkey.flooflandtweaks.settings.modmenu;

import com.techmonkey.flooflandtweaks.guitweaks.GuiTweaksSettings;
import com.techmonkey.flooflandtweaks.settings.FlooflandSettingsClient;
import com.techmonkey.flooflandtweaks.settings.SettingsValues;
import com.techmonkey.flooflandtweaks.settings.UpdateSettingsPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

/**
 * Settings for the Floofland Tweaks modules. On a server it shows the server's settings: operators can change them
 * (sent to the server when Done is pressed), everyone else sees them greyed out. In the main menu it changes this
 * computer's own files, used for singleplayer. The sort button switch is always this computer's own.
 */
public class SettingsScreen extends Screen {
    private static final int COLUMN_WIDTH = 150;
    private static final int GAP = 10;
    private static final int HEADER = 12;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFA0A0A0;

    private enum Mode { LOCAL, SINGLEPLAYER, SERVER_EDIT, SERVER_READ_ONLY }

    private record Header(String text, int x, int y) {}

    private final Screen parent;
    private final Mode mode;
    private final SettingsValues original;
    private final SettingsValues working;
    private final boolean originalSortButtons;
    private boolean sortButtons;
    private final List<Header> headers = new ArrayList<>();
    private record Placed(AbstractWidget widget, int y) {}

    /** The controls between the title and the Done button, with their positions before scrolling. */
    private final List<Placed> controls = new ArrayList<>();
    private int topY;
    private int row = 24;
    private int viewTop;
    private int viewBottom;
    private int maxScroll;
    private int scroll;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Floofland Tweaks"));
        this.parent = parent;
        var mc = net.minecraft.client.Minecraft.getInstance();
        boolean connected = mc.getConnection() != null;
        boolean serverHasMod = connected && ClientPlayNetworking.canSend(UpdateSettingsPayload.TYPE);
        if (!connected || !serverHasMod) {
            mode = Mode.LOCAL;
        } else if (mc.hasSingleplayerServer()) {
            mode = Mode.SINGLEPLAYER;
        } else if (mc.player != null && mc.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            mode = Mode.SERVER_EDIT;
        } else {
            mode = Mode.SERVER_READ_ONLY;
        }
        SettingsValues fromServer = FlooflandSettingsClient.fromServer();
        original = (mode == Mode.LOCAL || fromServer == null) ? SettingsValues.loadFiles() : fromServer.copy();
        working = original.copy();
        originalSortButtons = GuiTweaksSettings.showSortButtons();
        sortButtons = originalSortButtons;
    }

    private boolean editable() {
        return mode != Mode.SERVER_READ_ONLY;
    }

    @Override
    protected void init() {
        headers.clear();
        controls.clear();
        int total = COLUMN_WIDTH * 2 + GAP;
        int left = (width - total) / 2;
        int right = left + COLUMN_WIDTH + GAP;
        // Left column: 6 headers and 11 rows; right column: 5 headers and 11 rows. Rows close up a little on small windows.
        row = height >= 340 ? 24 : 21;
        int contentHeight = Math.max(6 * HEADER + 11 * row, 5 * HEADER + 11 * row) + 8 + 20;
        topY = Math.max(36, (height - contentHeight) / 2 + 10);
        // Added first, so they get clicks before a control scrolled partly behind them.
        int buttonsY = Math.min(topY + contentHeight - 20, height - 26);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> save()).bounds(left, buttonsY, COLUMN_WIDTH, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> close()).bounds(right, buttonsY, COLUMN_WIDTH, 20).build());

        // Left column: Wider Hoppers, Toss to Feed, Grindstone, Mobs, Players, Hidden items.
        int y = topY;
        y = header("Wider Hoppers", left, y);
        shared(new ValueSlider(left, y, COLUMN_WIDTH, "Pickup radius", SettingsValues.RADIUS_MIN, SettingsValues.RADIUS_MAX, 1,
                working.hopperRadius, v -> v == 0 ? "vanilla" : Integer.toString((int) v), v -> working.hopperRadius = (int) v),
                "Blocks a hopper reaches past each side to pick up dropped items. 0 is vanilla.");
        y += row;
        shared(onOff(left, y, "Reach below", working.hopperReachBelow, v -> working.hopperReachBelow = v),
                "Also pick up items below the hopper.");
        y += row;
        shared(new ValueSlider(left, y, COLUMN_WIDTH, "Minecart reach", SettingsValues.MINECART_REACH_MIN, SettingsValues.MINECART_REACH_MAX, 1,
                working.hopperMinecartReach, v -> v == 0 ? "vanilla" : Integer.toString((int) v), v -> working.hopperMinecartReach = (int) v),
                "Blocks a hopper minecart reaches from its middle, and above it. Never below. 0 is vanilla.");
        y += row;
        y = header("Toss to Feed", left, y);
        shared(new ValueSlider(left, y, COLUMN_WIDTH, "Food range", SettingsValues.RANGE_MIN, SettingsValues.RANGE_MAX, 1,
                working.tossRange, v -> (int) v + " blocks", v -> working.tossRange = (int) v),
                "How far animals notice their breeding food lying on the ground.");
        y += row;
        y = header("Grindstone Disenchantment", left, y);
        shared(onOff(left, y, "Pull off curses", working.grindstoneAllowCurses, v -> working.grindstoneAllowCurses = v),
                "Let curses be moved onto books at a grindstone.");
        y += row;
        y = header("Mobs", left, y);
        shared(onOff(left, y, "Monsters burn in sun", working.mobsSunBurn, v -> working.mobsSunBurn = v),
                "Spiders, creepers, endermen, witches and other monsters burn in daylight like zombies. Shade, water, rain and helmets protect them. Illagers don't burn.");
        y += row;
        shared(onOff(left, y, "Wet spiders slip", working.mobsWetSpidersCantClimb, v -> working.mobsWetSpidersCantClimb = v),
                "Spiders and cave spiders can't climb walls while in water or rain.");
        y += row;
        shared(onOff(left, y, "No Nether skeletons", working.mobsNoNetherSkeletons, v -> working.mobsNoNetherSkeletons = v),
                "Regular skeletons don't spawn in the Nether, also not from spawners. Wither skeletons do. Spawn eggs and commands still work.");
        y += row;
        y = header("Players", left, y);
        shared(onOff(left, y, "Know all recipes", working.unlockAllRecipes, v -> working.unlockAllRecipes = v),
                "Every player has every recipe in the recipe book right away. Turning this off doesn't take recipes back.");
        y += row;
        shared(onOff(left, y, "Quiet advancements", working.quietAdvancements, v -> working.quietAdvancements = v),
                "No chat messages or pop-ups when someone makes an advancement. They still count, and the advancements screen still shows them.");
        y += row;
        shared(onOff(left, y, "Hide pop-ups", working.hidePopUps, v -> working.hidePopUps = v),
                "No \"New Recipes Unlocked\", \"Press P\" (other players) or \"Chat messages can't be verified\" pop-ups in the top right corner.");
        y += row;
        y = header("Hidden items", left, y);
        shared(onOff(left, y, "Hide unused items", working.hideItems, v -> working.hideItems = v),
                "Items on the list are gone from the creative menu and JEI and can't be crafted. Ones already placed or stored still work.");
        y += row;
        Button list = Button.builder(Component.literal("Item list (" + working.hiddenItems.size() + ")..."), button -> this.minecraft.gui.setScreen(
                new HiddenItemsScreen(this, working.hiddenItems, editable(), items -> working.hiddenItems = items))).bounds(left, y, COLUMN_WIDTH, 20).build();
        list.setTooltip(Tooltip.create(Component.literal("Which items are hidden.")));
        control(list);
        y += row;
        int leftEnd = y;

        // Right column: Elytra Drag, Lava Flow, Blocks and Items, then this computer's own setting.
        y = topY;
        y = header("Elytra Drag", right, y);
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Brake strength", SettingsValues.DRAG_MIN, SettingsValues.DRAG_MAX, SettingsValues.DRAG_STEP,
                working.elytraDrag, v -> String.format(Locale.ROOT, "%.2f", v), v -> working.elytraDrag = v),
                "Share of speed lost each tick while holding sneak. 0.08 stops a fast glide in about 2 seconds.");
        y += row;
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Minimum speed", SettingsValues.SPEED_MIN, SettingsValues.SPEED_MAX, SettingsValues.SPEED_STEP,
                working.elytraMinimumSpeed, v -> String.format(Locale.ROOT, "%.2f", v), v -> working.elytraMinimumSpeed = v),
                "Braking stops below this speed (blocks per tick), so you can still glide slowly.");
        y += row;
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Max fall distance", SettingsValues.FALL_MIN, SettingsValues.FALL_MAX, SettingsValues.FALL_STEP,
                working.elytraMaxFallDistance, v -> (v == Math.rint(v) ? Integer.toString((int) v) : Double.toString(v)) + " blocks",
                v -> working.elytraMaxFallDistance = v),
                "While braking, fall damage never builds past this many blocks.");
        y += row;
        shared(onOff(right, y, "Brake stops rockets", working.elytraCancelRockets, v -> working.elytraCancelRockets = v),
                "Braking also ends a firework rocket boost.");
        y += row;
        y = header("Lava Flow", right, y);
        shared(lavaSpeed(right, y, "Overworld flow", working.lavaOverworldDelay, v -> working.lavaOverworldDelay = v),
                "Time lava takes to flow each block in the Overworld and the End. Vanilla: 1.5 s.");
        y += row;
        shared(lavaSpeed(right, y, "Nether flow", working.lavaNetherDelay, v -> working.lavaNetherDelay = v),
                "Time lava takes to flow each block in the Nether. Vanilla: 0.5 s.");
        y += row;
        y = header("Blocks and Items", right, y);
        shared(onOff(right, y, "Silk budding amethyst", working.silkTouchBuddingAmethyst, v -> working.silkTouchBuddingAmethyst = v),
                "A Silk Touch pickaxe picks up budding amethyst so you can move it. Off is vanilla: it always breaks.");
        y += row;
        shared(onOff(right, y, "Stack single items", working.stackSingleItems, v -> working.stackSingleItems = v),
                "Potions, stews, filled buckets, boats, minecarts, beds, cakes, saddles, enchanted books, banner patterns and goat horns stack. Using one takes one. Tools, armor, discs and totems never stack.");
        y += row;

        y = header("Buildings", right, y);
        shared(onOff(right, y, "Keep apart", working.buildingsKeepApart, v -> working.buildingsKeepApart = v),
                "Buildings on the surface stay off cities, villages and other big places. Only changes land that hasn't been made yet.");
        y += row;
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Gap", SettingsValues.GAP_MIN, SettingsValues.GAP_MAX, SettingsValues.GAP_STEP,
                working.buildingsGap, v -> (int) v + " blocks", v -> working.buildingsGap = (int) v),
                "Free space around cities, villages and other big places, measured from their edge.");
        y += row;
        y = header("This computer", right, y);
        CycleButton<Boolean> sort = CycleButton.booleanBuilder(Component.literal("Shown"), Component.literal("Hidden"), sortButtons)
                .create(right, y, COLUMN_WIDTH, 20, Component.literal("Sort buttons"), (button, value) -> sortButtons = value);
        sort.setTooltip(Tooltip.create(Component.literal("Sort It Out's sort buttons. Only changes this computer. Sorting with the sort key works either way.")));
        control(sort);
        y += row;

        viewTop = topY - 4;
        viewBottom = buttonsY - 4;
        maxScroll = Math.max(0, Math.max(leftEnd, y) - viewBottom);
        scrollTo(scroll);
    }

    /** Small windows and large GUI scales don't fit every row: the controls scroll, the title and Done stay in place. */
    private void scrollTo(int value) {
        scroll = Math.clamp(value, 0, maxScroll);
        for (Placed control : controls) {
            int y = control.y() - scroll;
            control.widget().setY(y);
            control.widget().setVisible(y + control.widget().getHeight() > viewTop && y < viewBottom);
        }
    }

    private void control(AbstractWidget widget) {
        controls.add(new Placed(widget, widget.getY()));
        addWidget(widget);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll > 0) {
            scrollTo(scroll - (int) Math.round(scrollY * row));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** Tabbing to a control that is partly out of view brings it, and the next one, into view. */
    @Override
    public void setFocused(GuiEventListener listener) {
        super.setFocused(listener);
        if (!minecraft.getLastInputType().isKeyboard()) {
            return;
        }
        for (Placed control : controls) {
            if (control.widget() == listener) {
                if (control.y() - scroll < viewTop + row) {
                    scrollTo(control.y() - viewTop - row);
                } else if (control.y() - scroll + 20 > viewBottom - row) {
                    scrollTo(control.y() + 20 - viewBottom + row);
                }
            }
        }
    }

    /** Lava speed in ticks per block, shown in seconds. */
    private ValueSlider lavaSpeed(int x, int y, String label, int ticks, java.util.function.IntConsumer set) {
        return new ValueSlider(x, y, COLUMN_WIDTH, label, SettingsValues.LAVA_DELAY_MIN, SettingsValues.LAVA_DELAY_MAX, SettingsValues.LAVA_DELAY_STEP,
                ticks, v -> seconds((int) v) + " s", v -> set.accept((int) v));
    }

    private static String seconds(int ticks) {
        String text = String.format(Locale.ROOT, "%.2f", ticks / 20.0);
        text = text.replaceAll("0+$", "");
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }

    private int header(String text, int x, int y) {
        headers.add(new Header(text, x, y + 2));
        return y + HEADER;
    }

    private CycleButton<Boolean> onOff(int x, int y, String label, boolean initial, java.util.function.Consumer<Boolean> set) {
        return CycleButton.onOffBuilder(initial).create(x, y, COLUMN_WIDTH, 20, Component.literal(label), (button, value) -> set.accept(value));
    }

    /** A control for a server-synced value: greyed out for players who can't change the server's settings. */
    private void shared(AbstractWidget widget, String help) {
        widget.setTooltip(Tooltip.create(Component.literal(help)));
        widget.active = editable();
        control(widget);
    }

    private void save() {
        if (sortButtons != originalSortButtons) {
            GuiTweaksSettings.setShowSortButtons(sortButtons);
        }
        working.clamp();
        if (editable() && !working.equals(original)) {
            if (mode == Mode.LOCAL) {
                working.saveFiles();
                working.applyToGame();
            } else {
                ClientPlayNetworking.send(new UpdateSettingsPayload(working.toJson().toString()));
            }
        }
        close();
    }

    private void close() {
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public void onClose() {
        close();
    }

    private String statusLine() {
        return switch (mode) {
            case LOCAL -> "Your singleplayer settings. Servers use their own.";
            case SINGLEPLAYER -> "Settings for this world and your other singleplayer worlds.";
            case SERVER_EDIT -> "Server settings. Done saves them for everyone online.";
            case SERVER_READ_ONLY -> "Server settings. Only operators can change these.";
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, topY - 30, WHITE);
        graphics.centeredText(font, statusLine(), width / 2, topY - 18, GRAY);
        graphics.enableScissor(0, viewTop, width, viewBottom);
        for (Header header : headers) {
            graphics.text(font, header.text(), header.x(), header.y() - scroll, WHITE);
        }
        for (Placed control : controls) {
            control.widget().extractRenderState(graphics);
        }
        graphics.disableScissor();
        if (maxScroll > 0) {
            int view = viewBottom - viewTop;
            int bar = Math.max(16, view * view / (view + maxScroll));
            int barY = viewTop + (view - bar) * scroll / maxScroll;
            int barX = width / 2 + COLUMN_WIDTH + GAP / 2 + 5;
            graphics.fill(barX, viewTop, barX + 3, viewBottom, 0x60000000);
            graphics.fill(barX, barY, barX + 3, barY + bar, GRAY);
        }
    }
}
