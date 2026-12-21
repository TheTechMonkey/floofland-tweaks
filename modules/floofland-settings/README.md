# Floofland Settings (module of Floofland Tweaks)

One settings screen for the Floofland Tweaks modules: Mod Menu > Floofland Tweaks > Configure.

| Setting | File | Default |
| --- | --- | --- |
| Wider Hoppers: pickup radius (0 to 8), reach below | `config/wider_hoppers.json` | 2, on |
| Toss to Feed: food range (1 to 32 blocks) | `config/toss-to-feed.json` | 10 |
| Grindstone Disenchantment: allow curses | `config/grindstone-disenchantment.json` | off |
| Elytra Drag: brake strength, minimum speed, max fall distance, cancel rockets | `config/elytra-drag.json` | 0.08, 0.15, 3, on |
| Sort It Out sort buttons (this computer only) | `config/floofland_gui_tweaks.properties` | hidden |

## Server sync

- The server reads the files above and sends the values to every player who joins, so everyone plays
  with the server's settings. Leaving a server puts your own files back for singleplayer.
- On a server, only operators (and the host in singleplayer or LAN) can change settings. Changes are
  checked and saved on the server, take effect right away and go out to everyone online.
- Other players see the server's values with the controls greyed out.
- The sort button switch is a personal display setting and is never synced.

Built against the compiled jars of the other modules, so build those first (`build-floofland-tweaks.ps1`).
