# Flat Bedrock

A Fabric mod for Minecraft 26.4 that makes bedrock one flat layer instead of the usual bumpy five:

- **Overworld:** a single layer at the very bottom (Y -64).
- **Nether:** a single layer at the very bottom (Y 0) and a single layer at the very top (Y 127).

It only changes how new chunks generate. Chunks that already exist keep their bedrock.

## How it works

Minecraft 26.4 keeps the bedrock floor and roof as their own worldgen rules (`minecraft:bedrock_floor` and `minecraft:bedrock_roof`). This mod's built-in data pack replaces those two rules with a flat version, so it works with any world type that uses them, including Large Biomes, Amplified and the Caves preset. There is no code, so there is nothing to break between game versions except the rule format.

Only the server (or the singleplayer game) needs it. Clients can have it installed too without any effect.

## Requires

- Minecraft 26.4
- Fabric Loader 0.19.5 or newer
- Fabric API

## License

MIT
