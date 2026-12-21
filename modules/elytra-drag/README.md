# Elytra Drag

A Fabric mod for Minecraft 26.4. Hold sneak while gliding to brake.

- Braking slows you each tick until you drop below a minimum speed, so you can still glide slowly.
- It cancels an active firework rocket boost.
- While braking, fall distance stops building, so a braked landing hurts much less.

Settings are in `config/elytra-drag.json` (drag per tick, minimum speed, fall distance cap, rocket cancelling). In Floofland Tweaks the server sends its values to every client that joins, and ops can change them in Mod Menu.

Both the server and every client need it, because your own flight is calculated on your client.

MIT license.
