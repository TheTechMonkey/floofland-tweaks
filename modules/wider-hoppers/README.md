# Wider Hoppers

Fabric mod for Minecraft 26.4. Vanilla hoppers pick up dropped items from a wider area. No new blocks.

## Config

`config/wider_hoppers.json` is created on first use:

```json
{
  "radius": 2,
  "reachBelow": true
}
```

- `radius`: blocks to reach past each side of the hopper (0 to 8). 0 means vanilla.
- `reachBelow`: also pick up items below the hopper.

Only the server's config matters. In Floofland Tweaks, ops can change it in Mod Menu while playing. Hopper minecarts are unchanged.
