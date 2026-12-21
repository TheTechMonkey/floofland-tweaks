# Deco Loop Fix

Small Fabric fix for **Decocraft 4.0.1 on Minecraft 26.4**.

Decorations that rest on the block below them (kitchen, round and square sinks) look at the
collision shape of that block. If that block is a Decocraft filler that leads back to the same
decoration, Decocraft asks the two blocks about each other forever and the game crashes with a
`StackOverflowError` (usually while drawing chunks, right after joining).

This mod notices when that question loops back to itself and stops it, so the decoration just sits
at its normal height instead of crashing the game. Nothing else about Decocraft changes.

Install on the server and on every client. Needs Decocraft. MIT licensed.
