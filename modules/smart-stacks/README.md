# Smart Stacks

A Fabric mod for Minecraft 26.4 that lets everything that already stacks stack to 1,073,741,823.

- **Only stackable items change.** If an item stacks in vanilla (64, 16, or anything above 1), it now stacks to over a billion. Items that don't stack, like tools, weapons, armor, potions, filled buckets, totems and cake, stay single.
- **Containers hold big stacks.** Chests, barrels, shulker boxes, hoppers, the player inventory and other containers with the normal slot limit hold big stacks. Containers that only take one item (jukebox, lectern and so on) keep their own limit.
- **Saves and syncs.** Big stacks survive saving, loading, and being sent between server and client, including stacks stored inside shulker boxes.
- **Bundles stay vanilla.** A bundle still fills up with 64 cobblestone or 16 ender pearls. Without this, a bundle could hold about a billion of anything.
- **Comparators stay vanilla.** Comparators read a chest as if the stacks were vanilla sized, so item sorters and fill meters keep working. A slot with more than a vanilla stack counts as one full slot.
- **/give works.** Giving yourself a stackable item no longer fails with "can't give more than -100".
- **Readable counts.** Counts of 1,000 and up are shortened in slots (1.2K, 45M, 1.0B) and the exact count is shown in the tooltip.

Install it on both the server and every client. Not compatible with Unlimited Stacks.

## Requires

- Minecraft 26.4
- Fabric Loader 0.19.5 or newer
- Fabric API

## Development

`gradlew runSelftestServer` starts a dev server, runs the checks in `src/selftest` (stack sizes, merging, saving, network, bundles, comparators), logs PASS or FAIL, and stops. The self-test is not part of the released jar.

## License

MIT
