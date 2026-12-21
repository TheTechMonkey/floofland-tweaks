# Toss to Feed

A Fabric mod for Minecraft 26.4. Adult animals notice their breeding food lying on the ground within 10 blocks (changeable in the Floofland Tweaks settings, saved in `config/toss-to-feed.json`), walk over, eat one item from the stack and go into love mode, the same as if you fed them by hand.

- Animals on breeding cooldown, babies and animals already in love ignore dropped food.
- An animal that can't reach the food (fenced off, no path) gives up and leaves that item alone for a while.
- Each animal checks once a second, spread across ticks, so large farms stay cheap.
- Works with any animal that uses the normal breeding food check, including modded animals and changed breeding items.

Only the server needs it.

MIT license.
