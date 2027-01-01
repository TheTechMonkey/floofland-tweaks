# Floofland Tweaks

TechMonkey's small tweaks for the Floofland Minecraft 26.4 Fabric pack, as one mod (`floofland_tweaks`).
Install it on the server and every client. Needs Fabric API.

| Tweak | What it does |
|---|---|
| Toss to Feed | Animals walk to their breeding food dropped nearby (10 blocks by default), eat one item and go into love mode. |
| Free Enchants | Any enchantments can be combined; Infinity bows fire without an arrow in the inventory. |
| Distracting Trims | Armor with a gold trim counts as gold, so piglins stay neutral. |
| Elytra Drag | Sneak while gliding to brake. |
| Smart Stacks | Items that already stack go over a billion. So do potions, water bottles, stews, filled buckets (not ones with a mob), boats, minecarts, beds, cakes, saddles, enchanted books, banner patterns and goat horns, and using one takes one. Tools, weapons, armor, discs, totems, shulker boxes and bundles stay single. Single items can be turned off. |
| Wider Hoppers | Hoppers pick up items from a wider area, and hopper minecarts from up to 2 blocks around and above them. |
| Flat Bedrock | One flat bedrock layer in the Overworld floor and the Nether floor and roof (new chunks only). |
| Grindstone Disenchantment | Pick, split or combine enchantments into books at a grindstone. |
| No Soliciting | A sign (`floofland_tweaks:no_soliciting_sign`) that keeps wandering traders out of an area. |
| Fog Block | A block (`floofland_tweaks:fog_block`, crafted from glass, wool and an amethyst shard) that makes low fog in the open space above it, also through up to 4 blocks of floor. Right-click it for color, thickness, height, spread and glow. |
| Rail Placement Fix | Sneak-place rails to pick curves and slopes. |
| Deco Loop Fix | Stops a Decocraft StackOverflowError from decorations resting on filler that loops back. |
| Deco Freeze Fix | Stops the server from freezing when Decocraft repairs furniture at the edge of a loading chunk (with Lithium and WorldEdit installed). |
| Deco Bench Inventory | Decocraft's benches and decomposers show your whole inventory instead of only the hotbar, and shift-click works: finished items go to your inventory, materials and fuel go into the bench. |
| Back Slot | Bundles fit in the Trinkets back slot next to Packed Up backpacks. |
| Lava Flow | Set how fast lava flows, separately for the Overworld and the Nether. |
| Mob Tweaks | Monsters (spiders, creepers, endermen, witches and the rest, not illagers) burn in daylight like zombies; spiders can't climb while in water or rain; regular skeletons don't spawn in the Nether (wither skeletons do), and ghasts and endermen don't take their place in soul sand valleys. Each can be turned off. |
| Silk Budding Amethyst | A Silk Touch pickaxe picks up budding amethyst (vanilla never drops it). Can be turned off. |
| Keep Apart | Surface buildings stay off cities, villages and other big places. Can be turned off. |
| All Recipes | Every player knows every recipe from the start, without pop-ups. Can be turned off. |
| Quiet Advancements | No chat messages or pop-ups for advancements. They still count. Can be turned off. |
| Hidden Pop-ups | No "New Recipes Unlocked!" "Press P" (other players) or "Chat messages can't be verified" pop-ups in the top right corner. Can be turned off. |
| Recipe Priority | When two crafting recipes fit the same grid, the more specific one wins: sycamore planks make Cluttered's sycamore bookshelf, any other planks the plain one. |
| Hidden Items | Items nobody uses are gone from the creative menu and JEI, and their recipes don't load. Placed or stored ones keep working. Starts with five parts of Tom's Simple Storage (both wireless terminals, Inventory Proxy, Level Emitter, Inventory Configurator). |
| GUI tweaks | White titles for Default Dark Mode, TrashSlot alignment, Sort It Out sort buttons hidden. |

## Settings

Mod Menu > Floofland Tweaks > Configure, saved in `config/floofland_tweaks.json`:

| Section | Settings | Default |
|---|---|---|
| `wider_hoppers` | `radius` (0 to 8), `reachBelow`, `minecartReach` (0 to 2) | 2, true, 2 |
| `toss_to_feed` | `searchRange` (1 to 32 blocks) | 10 |
| `grindstone` | `allowCurses` | false |
| `elytra_drag` | `dragPerTick`, `minimumSpeed`, `maxFallDistance`, `cancelRockets` | 0.08, 0.15, 3, true |
| `lava` | `overworldTicksPerBlock`, `netherTicksPerBlock` (5 to 60) | 30, 30 (vanilla Nether is 10) |
| `mobs` | `sunBurnsMonsters`, `wetSpidersCantClimb`, `noNetherSkeletons` | true, true, true |
| `blocks` | `silkTouchBuddingAmethyst` | true |
| `items` | `stackSingleItems` | true |
| `buildings` | `keepApart`, `gap` | true, 24 |
| `players` | `unlockAllRecipes`, `quietAdvancements`, `hidePopUps` | true, true, true |
| `hidden_items` | `enabled`, `items` (list of item ids) | true, the five above |
| `client` | `showSortButtons` (this computer only) | false |

The server's file decides: it is sent to everyone who joins, so all players use the same values. On a server only
operators can change them (in singleplayer or LAN, the host can). Changes are saved on the server, take effect
right away and go out to everyone online. Everyone else sees the values greyed out. Leaving a server puts your own
file back for singleplayer. The file can still be edited by hand while the server is stopped.

## Building

`gradlew build` makes `build\libs\floofland-tweaks-<version>+26.4.jar`. Put these in `libs\` first (compile only,
never bundled): TrashSlot, Sort It Out, Mod Menu, JEI and Decocraft for 26.4.

Code is in `src\main\java\com\techmonkey\flooflandtweaks`, one package per tweak; mixins are in `mixin.common`,
`mixin.client`, and `mixin.decocraft` / `mixin.trashslot` / `mixin.sortitout` (optional, only when those mods are installed).

## 2.17.0

Adds Deco Bench Inventory. Decocraft's benches only had the nine hotbar slots and ignored shift-click, so a finished item
could not go to the main inventory without closing the bench. Needs the update on the server and every client.

## 2.16.4

Fixed: with "No Nether skeletons" on, soul sand valleys filled up with ghasts and endermen. At most about 2 of each now spawn around a player there, close to what the plain game has. With the setting off, nothing changes.

## 2.16.3

Fixed: with Decocraft installed, water showed inside every boat.

Fixed: with Fresh Animations: Extensions, sitting in a boat from another mod hid the water in a large patch up and to the left.

## 2.16.2

Fixed: with EMI and JEI installed together, Tom's Simple Storage lost its + button, search sync and dragging into filters. EMI skips the JEI support of mods that list EMI support, and Tom's lists some that isn't in its jar.

## 2.16.1

Adds Deco Freeze Fix. While a chunk loads, Decocraft adds missing furniture pieces, and Lithium's WorldEdit support looks
for hoppers next to each one. At a chunk's edge that could wait for a chunk that was waiting for this one, and the server
stopped until its watchdog killed it. Those pieces are now placed at the end of the tick.

## 2.16.0

Adds Recipe Priority: plain crafting recipes are checked from specific to general instead of in load order, so a recipe for "any planks" no longer takes over one for a single kind. Sorted once when recipes load.

## 2.15.0

Adds Hidden Items: a synced list of items that disappear from the creative menu, JEI and crafting. Edit it in Mod Menu (type an id or hold the item). Changing it on a server reloads the recipes for everyone online. The items themselves stay, so nothing placed or stored is lost.

## 2.12.0

Adds Keep Apart: surface buildings from any mod stay off Epic Structures cities, villages, mansions, and the big places of
Dungeons and Taverns, with a gap (24 blocks from their edge by default). Bigger places win, in the order listed in
`KeepApart`. Things underground stay. The outlines come from the seed, so the result is the same whichever land loads
first. Only land that hasn't been made yet changes. Synced settings under Buildings. A building that fails to generate is logged and left out instead of stopping the world. The Katters Structures data pack
from 2.11.0 is gone (Katters is no longer in the pack).

## 2.10.0

Adds All Recipes (every player gets every recipe on joining, and new ones within 5 seconds of a `/reload` or a recipe
edit) and Quiet Advancements (no chat messages or pop-ups), and hides the recipe, "Press P" and unverified chat pop-ups. All are synced on/off settings under Players.
(2.9.0 was withdrawn.)

## 2.8.0

The Fog Block takes any color: 72 swatches, a shade square with a rainbow bar, or a web color code. Color and glow
changes show at once on the fog that is already there. Fog blocks from 2.7.0 keep their colors.

## 2.7.0

Adds the Fog Block. Fog flows from the open space above it along the floor, around things and through doorways, not
through walls. The settings are saved in the block and sent to everyone; the screen previews changes live. Each
player's game draws the fog itself (about 130 big, faint sheets by default), so the server does no work for it.
With Iris, the shader pack must keep faint particles and not darken them. Complementary needs two edits (the Floofland
pack's copy has them): `alphaTest.gbuffers_textured=GREATER 0.004` in `shaders.properties`, and in
`lib/lighting/mainLighting.glsl` `vanillaAO = 1.0;` for `GBUFFERS_TEXTURED` after `vanillaAO = glColor.a;`.

## 2.6.0

Smart Stacks also stacks items vanilla keeps single (list above). Only identical ones stack. Using one takes one:
powder snow buckets, the anvil and the grindstone needed fixes for that. Shift-clicking an anvil result does one job.
Synced on/off setting under Blocks and Items; turned off, existing stacks stay but no new ones form.

## 2.5.0

Adds Silk Budding Amethyst: a Silk Touch pickaxe drops the block itself. Synced on/off setting under Blocks.

## 2.4.1

- Living Wind's anemometer gets its own recipe (copper on the two top corners, copper in the middle, stick below)
  because its original shape was the copper pickaxe's and took that recipe over. It ships as an always-on built-in
  data pack (Living Wind's own file would otherwise win) and only applies when Living Wind is installed.
- Lava Flow keeps only the speed settings; how far lava spreads is back to vanilla in every dimension (the reach
  sliders could only give 1, 2, 3 or 7 blocks).

## 2.4.0

Removes No Floating Islands: Moog's Voyager Structures left the pack, so the two Lithostitched modifiers that
pointed at its islands are gone.

## 2.3.0

Adds Mob Tweaks: monsters burn in daylight (same rules as zombies: shade, water, rain and helmets protect; illagers and
ravagers are left out, witches burn) and wet spiders can't climb. Both are synced settings under Mobs.

## 2.2.0

Adds No Floating Islands: two Lithostitched modifiers in `data/floofland_tweaks/lithostitched/worldgen_modifier` give
`mvs:floating_islands` and `mvs:large_floating_island` a spawn condition that is never true.

## 2.1.0

Adds Lava Flow. By default Nether lava behaves like Overworld lava (slow, 3 blocks of reach); set the Nether to 0.5 s and
7 blocks for vanilla behavior. The End uses the Overworld values.

## 2.0.0

Version 2.0.0 is one project and one mod id instead of 13 merged mods. Because ids changed, it is for new worlds:
the No Soliciting sign is now `floofland_tweaks:no_soliciting_sign`, network ids are `floofland_tweaks:*`, and the
settings moved from the separate config files to `config/floofland_tweaks.json`.

## License

GPL-3.0-or-later (Grindstone Disenchantment was GPL). See LICENSE.
