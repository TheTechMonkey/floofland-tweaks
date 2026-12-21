# Floofland GUI Tweaks (client only)

- **White titles:** when Default Dark Mode or Floofland-Dark-Mod-GUIs is switched on, text in vanilla's dark grey
  label colour on inventory and container screens is drawn white. With the normal light GUI it stays dark grey
  (Default Dark Mode's text shader no longer runs in 26.4). Covers vanilla and modded screens.
- **TrashSlot:** a trash slot snapped to a corner or edge is placed from the snap on the screen as it is now,
  so it lines up on screens that share a type but change size (every Packed Up backpack tier).
  Once, it also clears TrashSlot's remembered settings for modded containers so they pick up the new defaults.
- **Sort It Out:** its sort buttons are hidden by default (Sort It Out has no setting for that). Turn them back on
  with Mod Menu > Floofland GUI Tweaks > Configure, or `showSortButtons=true` in
  `config/floofland_gui_tweaks.properties`. Sort with the sort key (bind it in Controls) or by double-clicking an empty slot.

The matching resource-pack part (TrashSlot on by default for modded containers) is in Floofland-Dark-Mod-GUIs.
Replaces Dark GUI Text.
