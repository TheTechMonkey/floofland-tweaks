# Floofland Tweaks

TechMonkey's small tweak mods for the Floofland Minecraft 26.4 Fabric pack, combined into one jar.
Install it on the server and every client. Needs Fabric API.

| Module | What it does |
|---|---|
| Toss to Feed | Animals walk to food dropped within 10 blocks, eat one item and go into love mode. |
| Free Enchants | Any enchantments can be combined; Infinity bows fire without an arrow in the inventory. |
| Distracting Trims | Armor with a gold trim counts as gold, so piglins stay neutral. |
| Elytra Drag | Sneak while gliding to brake (config/elytra-drag.json). |
| Smart Stacks | Items that already stack go over a billion; single items stay single. |
| Wider Hoppers | Hoppers pick up items from a wider area (config/wider_hoppers.json). |
| Flat Bedrock | One flat bedrock layer in the Overworld floor and the Nether floor and roof (new chunks only). |
| Grindstone Disenchantment | Pick, split or combine enchantments into books at a grindstone. |
| No Soliciting | A sign that keeps wandering traders out of an area. |
| Rail Placement Fix | Sneak-place rails to pick curves and slopes. |
| Deco Loop Fix | Stops a Decocraft StackOverflowError from decorations resting on filler that loops back. |
| Back Slot | Bundles fit in the Trinkets back slot next to Packed Up backpacks. |
| Floofland GUI Tweaks | Client GUI fixes for Default Dark Mode, TrashSlot and Sort It Out (Mod Menu settings). |

## How it is built

`modules\` holds each tweak's own Gradle project, unchanged. Build a module with its own `gradlew build`,
then run `merge-floofland-tweaks.ps1 -JarDir <folder with the module jars>`. The merge copies every class
and resource as it is and only replaces `fabric.mod.json` (one combined file that `provides` every old mod id)
and `deco_loop_fix.mixins.json` (not required, so the jar also starts without Decocraft).

Because nothing is renamed, worlds, config files, block ids and network ids from the separate mods carry over.
Remove the 13 separate jars when you install this one: the loader refuses to start with both, since this jar
provides the same mod ids.

## License

Grindstone Disenchantment is GPL-3.0-or-later, so the combined jar is GPL-3.0-or-later (see LICENSE).
The other modules are MIT and keep their MIT license on their own (LICENSE-<module>, and each module folder).

The separate repos (toss-to-feed, free-enchants, smart-stacks and the rest) are replaced by this one.
