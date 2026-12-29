# Changelog

All notable changes to Knot are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [21.3.1] - 2026-12-29

### Fixed
- `EntityHooks.generateLoot` now uses the entity instance's loot table (`getLootTable()`) instead of the entity type's default loot table, fixing sheep wool drops and custom entity loot tables.

## [21.2.12] - 2026-12-27

### Fixed
- `ENTITY_HURT_PLAYER`, `PLAYER_HURT_ENTITY`, and `PLAYER_HURT_PLAYER` no longer truncate modified damage to an integer on Fabric (#43).
- `ServerChunkEvent.LOAD` no longer passes an inverted `isNewChunk` boolean on Fabric (#44).
- `ClientScreenEvent.BEFORE_OPEN` now updates the local screen reference so replacement screens are initialized, skips initializing cancelled screens, and handles re-entrant `Gui#setScreen` calls cleanly (#45).
- `CLIENT_LEVEL_LOAD` and `CLIENT_LEVEL_UNLOAD` no longer fire twice on NeoForge, and `CLIENT_LEVEL_UNLOAD` now also fires during `clearClientLevel` when returning to the configuration phase (#46).
- `ItemEvent.ITEM_BREAK` on NeoForge now hooks `ItemStack#applyDamage` before `shrink(1)` instead of `PlayerDestroyItemEvent` (fixing missed armor/direct `hurtAndBreak` breaks and false positives when consuming the last item of a stack), and Fabric now skips `null` players for both `ITEM_BREAK` and `HURT_ITEM` (#47).
- `NeoForgeNetworkingService` now registers payload channels as `.optional()` so vanilla clients are not rejected when joining a NeoForge server running mods with optional networking (#48).

## [21.2.11] - 2026-12-20

### Fixed
- Fixed NeoForge clients without Knot being unable to join servers with Knot installed (`The server send registries with unknown keys: ResourceKey[neoforge:ingredient_serializer / knot:components]`, #49) by handling `knot:components` via ingredient codec and stream codec mixins and syncing it as NeoForge's built-in `neoforge:components` instead of registering it in the synced `neoforge:ingredient_serializer` registry.
