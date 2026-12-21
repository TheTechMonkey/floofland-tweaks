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
    private static final int ROW = 24;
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
    private int topY;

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
        int total = COLUMN_WIDTH * 2 + GAP;
        int left = (width - total) / 2;
        int right = left + COLUMN_WIDTH + GAP;
        topY = Math.max(40, (height - 190) / 2 + 16);

        // Left column: Wider Hoppers, Toss to Feed, Grindstone.
        int y = topY;
        y = header("Wider Hoppers", left, y);
        shared(new ValueSlider(left, y, COLUMN_WIDTH, "Pickup radius", SettingsValues.RADIUS_MIN, SettingsValues.RADIUS_MAX, 1,
                working.hopperRadius, v -> v == 0 ? "vanilla" : Integer.toString((int) v), v -> working.hopperRadius = (int) v),
                "Blocks a hopper reaches past each side to pick up dropped items. 0 is vanilla.");
        y += ROW;
        shared(onOff(left, y, "Reach below", working.hopperReachBelow, v -> working.hopperReachBelow = v),
                "Also pick up items below the hopper.");
        y += ROW;
        y = header("Toss to Feed", left, y);
        shared(new ValueSlider(left, y, COLUMN_WIDTH, "Food range", SettingsValues.RANGE_MIN, SettingsValues.RANGE_MAX, 1,
                working.tossRange, v -> (int) v + " blocks", v -> working.tossRange = (int) v),
                "How far animals notice their breeding food lying on the ground.");
        y += ROW;
        y = header("Grindstone Disenchantment", left, y);
        shared(onOff(left, y, "Pull off curses", working.grindstoneAllowCurses, v -> working.grindstoneAllowCurses = v),
                "Let curses be moved onto books at a grindstone.");

        // Right column: Elytra Drag, then this computer's own setting.
        y = topY;
        y = header("Elytra Drag", right, y);
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Brake strength", SettingsValues.DRAG_MIN, SettingsValues.DRAG_MAX, SettingsValues.DRAG_STEP,
                working.elytraDrag, v -> String.format(Locale.ROOT, "%.2f", v), v -> working.elytraDrag = v),
                "Share of speed lost each tick while holding sneak. 0.08 stops a fast glide in about 2 seconds.");
        y += ROW;
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Minimum speed", SettingsValues.SPEED_MIN, SettingsValues.SPEED_MAX, SettingsValues.SPEED_STEP,
                working.elytraMinimumSpeed, v -> String.format(Locale.ROOT, "%.2f", v), v -> working.elytraMinimumSpeed = v),
                "Braking stops below this speed (blocks per tick), so you can still glide slowly.");
        y += ROW;
        shared(new ValueSlider(right, y, COLUMN_WIDTH, "Max fall distance", SettingsValues.FALL_MIN, SettingsValues.FALL_MAX, SettingsValues.FALL_STEP,
                working.elytraMaxFallDistance, v -> (v == Math.rint(v) ? Integer.toString((int) v) : Double.toString(v)) + " blocks",
                v -> working.elytraMaxFallDistance = v),
                "While braking, fall damage never builds past this many blocks.");
        y += ROW;
        shared(onOff(right, y, "Brake stops rockets", working.elytraCancelRockets, v -> working.elytraCancelRockets = v),
                "Braking also ends a firework rocket boost.");
        y += ROW;
        y = header("This computer", right, y);
        CycleButton<Boolean> sort = CycleButton.booleanBuilder(Component.literal("Shown"), Component.literal("Hidden"), sortButtons)
                .create(right, y, COLUMN_WIDTH, 20, Component.literal("Sort buttons"), (button, value) -> sortButtons = value);
        sort.setTooltip(Tooltip.create(Component.literal("Sort It Out's sort buttons. Only changes this computer. Sorting with the sort key works either way.")));
        addRenderableWidget(sort);
        y += ROW;

        int buttonsY = Math.max(y, topY + 5 * ROW + 3 * HEADER) + 8;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> save()).bounds(left, buttonsY, COLUMN_WIDTH, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> close()).bounds(right, buttonsY, COLUMN_WIDTH, 20).build());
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
        addRenderableWidget(widget);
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
        for (Header header : headers) {
            graphics.text(font, header.text(), header.x(), header.y(), WHITE);
        }
    }
}
