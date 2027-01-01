# Changelog

All notable changes to Knot are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [22.3.2] - 2027-01-01

### Fixed
- Fabric: `FabricPermissionsService.check(CommandSourceStack, ...)` now delegates through `Permissions.require(permissionNode, fallbackLevel).test(source)` and catches `Throwable` instead of `Exception`, preventing a `NoSuchMethodError` crash on player join when another mod bundles `fabric-permissions-api-v0` `0.7.0`.

## [22.3.1] - 2026-12-29

### Fixed
- `EntityHooks.generateLoot` now uses the entity instance's loot table (`getLootTable()`) instead of the entity type's default loot table, fixing sheep wool drops and custom entity loot tables.

## [22.2.13] - 2026-12-27

### Fixed
- `ENTITY_HURT_PLAYER`, `PLAYER_HURT_ENTITY`, and `PLAYER_HURT_PLAYER` no longer truncate modified damage to an integer on Fabric (#43).
- `ServerChunkEvent.LOAD` no longer passes an inverted `isNewChunk` boolean on Fabric (#44).
- `ClientScreenEvent.BEFORE_OPEN` now updates the local screen reference so replacement screens are initialized, skips initializing cancelled screens, and handles re-entrant `Gui#setScreen` calls cleanly (#45).
- `CLIENT_LEVEL_LOAD` and `CLIENT_LEVEL_UNLOAD` no longer fire twice on NeoForge, and `CLIENT_LEVEL_UNLOAD` now also fires during `clearClientLevel` when returning to the configuration phase (#46).
- `ItemEvent.ITEM_BREAK` on NeoForge now hooks `ItemStack#applyDamage` before `shrink(1)` instead of `PlayerDestroyItemEvent` (fixing missed armor/direct `hurtAndBreak` breaks and false positives when consuming the last item of a stack), and Fabric now skips `null` players for both `ITEM_BREAK` and `HURT_ITEM` (#47).
- `NeoForgeNetworkingService` now registers payload channels as `.optional()` so vanilla clients are not rejected when joining a NeoForge server running mods with optional networking (#48).

## [22.2.12] - 2026-12-20

### Fixed
- Fixed NeoForge clients without Knot being unable to join servers with Knot installed (`The server send registries with unknown keys: ResourceKey[neoforge:ingredient_serializer / knot:components]`, #49) by handling `knot:components` via ingredient codec and stream codec mixins and syncing it as NeoForge's built-in `neoforge:components` instead of registering it in the synced `neoforge:ingredient_serializer` registry.

## [22.2.11] - 2026-12-13

### Fixed
- Fixed NeoForge data reload listener parity bug in `NeoForgeReloadRegistry` where `DATA_LISTENERS.clear()` was called on the first `AddServerReloadListenersEvent`, causing subsequent `/reload` commands (and subsequent integrated server starts) to register zero Knot data reload listeners. Also removed `ASSET_LISTENERS.clear()` in `NeoForgeReloadRegistry.ClientEvents` for consistency.
- Fixed missing NeoForge hook for `AdvancementEvent.ADVANCEMENT` in `NeoForgeEventHooks` (`AdvancementEarnEvent`) to match Fabric's `PlayerAdvancementsMixin`.

## [22.2.10] - 2026-12-10

### Changed
- Ported Knot and `testmod` from Minecraft 26.2 to Minecraft 26.3 (Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, ModDevGradle `2.0.150`, Gradle `9.9.4`).
- Migrated `ToolHooks` (`addStrippable`, `addStrippables`, `removeStrippable`, `addFlattenable`, `addFlattenables`, `removeFlattenable`) and `PlayerEvent.STRIP_LOG` / `BlockEvent.TILL_SOIL` from removed `AxeItem`, `ShovelItem`, and `HoeItem` classes to Minecraft 26.3's `BlockTransformer` component (`ToolHooksStorage` paired with loader-specific `BlockTransformerMixin` on Fabric and NeoForge).
- Migrated `FabricFuelRegistry` and `NeoForgeFuelRegistry` from removed `FuelValueEvents` / `FurnaceFuelBurnTimeEvent` to setting `DataComponents.COOKING_FUEL` (`CookingFuel`) via `DefaultItemComponentEvents.MODIFY` on Fabric and `ModifyDefaultComponentsEvent` on NeoForge.
- Updated `FabricKnotComponentsIngredient` and `NeoForgeKnotComponentsIngredient` to use `DataComponentPatch#split()` instead of removed `DataComponentPatch#entrySet()`.
- Updated Mixin targets and signatures for Minecraft 26.3:
  - `KeyboardHandlerMixin` updated from `KeyEvent#scancode()` to `KeyEvent#keycode()`.
  - `GuiGraphicsExtractorMixin` updated to the 7-parameter `tooltip` overload on common/Fabric and the 8-parameter `tooltip` overload on NeoForge.
  - `DebugScreenOverlayMixin` updated `extractLines` handler for the added `scaledScreenWidth` parameter.
  - `FarmBlockMixin` updated from static `FarmlandBlock.turnToDirt` to instance `FarmlandBlock#turnToBaseBlock`.
  - `PotionSlotMixin` updated `BrewedPotionTrigger#trigger` target descriptor from `Holder<Potion>` to `PotionContents`.
  - `ItemStackMixin` (Fabric and NeoForge) updated `hurtAndBreak` / `applyDamage` callback signature from `Consumer<Item>` to `Consumer<ItemStack>`.
  - Unified Fabric `ItemEvent.DROP_ITEM` handling into `LivingEntityFabricMixin` (`LivingEntity#drop(ItemStack, boolean, Prediction)`), replacing `MixinMixin` and `ServerPlayerMixin`.
- Updated `testmod-neoforge` data generators (`DataGenerators`, `TestRecipeProvider`) for `GatherDataRegistryEntriesEvent` and reloadable `RecipeProvider`, and regenerated `testmod-common` resources.

### Fixed
- Replaced fragile `LocalCapture` in Fabric `LivingEntityFabricMixin#knot$onBlock` with `@ModifyExpressionValue` on `LivingEntity#applyItemBlocking` so `PlayerEvent.BLOCK_WITH_SHIELD` accurately captures the blocked damage amount.

## [21.2.10] - 2026-09-05

### Added
- Added FallingTree compatibility mixin (`FallingTreeCommonsImplMixin`) on Fabric to fire `BlockEvent.BREAK_BLOCK` when FallingTree breaks blocks.

## [21.2.9] - 2026-08-31

### Added
- Enhanced `ParticleProviderRegistry` with `SpriteParticleProvider` support on Fabric and NeoForge.

## [21.2.8] - 2026-08-30

### Added
- Added `MenuRegistry#createSimple` and `SimpleMenuConstructor` with Fabric and NeoForge implementations.

## [21.2.7] - 2026-08-28

### Added
- Added data-driven item model override system (`ItemOverride`, `ItemOverrideCondition`, `ItemOverrideConditionTypes`, `ItemOverrideManager`, `ItemModelResolverMixin`) with built-in conditions: `ComponentCondition`, `CustomNameCondition`, `DamageCondition`, `DisplayContextCondition`, `EnchantmentCondition`, `StackSizeCondition`, and `StoredEnchantmentCondition`, plus test cases.

## [21.2.6] - 2026-08-28

### Added
- Added `TabPopulator#getLookup` across common, Fabric, and NeoForge.

## [21.2.5] - 2026-08-27

### Added
- Implemented cross-loader `knot:components` custom recipe ingredient (`FabricKnotComponentsIngredient` and `NeoForgeKnotComponentsIngredient`).

### Fixed
- Resolved build failure introduced during custom ingredient integration.

## [21.2.4] - 2026-08-27

### Added
- Added `Knot#createRegistry` helper method.

## [21.2.3] - 2026-08-26

### Fixed
- Fixed inverted `BlockEvent.GET_DESTROY_SPEED` calculation in NeoForge `BlockBehaviourMixin`.

## [21.2.2] - 2026-08-01

### Added
- Added RightClickHarvest compatibility mixin (`RightClickHarvestPlatformImplMixin`) on Fabric.

## [21.2.1] - 2026-07-31

### Added
- Added ApothicEnchanting compatibility (`ApothicEnchantingCompat`, `ApothEnchantmentMenuMixin`) to capture and pass enchantment costs to `PlayerEvent.ENCHANT_ITEM`.

## [21.2.0] - 2026-07-30

### Added
- Added `FakePlayerService` and `ItemTransferService` implementations for Fabric and NeoForge.

### Changed
- Ported Knot to Minecraft 26.2.
- Switched publishing setup to `me.modmuss50.mod-publish-plugin` and updated platform naming in `publishing.gradle`.

### Fixed
- Updated `InteractionHand` handling in `EntityHooks`.

## [20.1.9] - 2026-07-05

### Added
- Added cross-loader `PermissionsService` backed by Fabric Permissions API on Fabric and `PermissionAPI` on NeoForge.

## [20.1.8] - 2026-07-05

### Added
- Added `PlayerEvent` join, quit, respawn, and clone events (`PLAYER_JOIN`, `PLAYER_QUIT`, `PLAYER_RESPAWN`, `PLAYER_CLONE`).
- Enhanced `ServerChunkEvent` with chunk load and unload hooks (`LOAD`, `UNLOAD`).

## [20.1.7] - 2026-04-27

### Fixed
- Updated `PlayerEvent.ENCHANT_ITEM` to pass `enchantmentCost` instead of the enchantment level.

## [20.1.6] - 2026-04-26

### Fixed
- Fixed `EntityEvent.PLAYER_DEATH` not firing by moving the death injection to `ServerPlayerMixin`.

## [20.1.5] - 2026-04-25

### Fixed
- Fixed Creeper explosion crash on NeoForge (`#8`) by splitting `ServerExplosionMixin` into loader-specific Fabric and NeoForge mixins.

## [20.1.4] - 2026-04-25

### Fixed
- Fixed breaking NeoForge event API change (`#9`).

## [20.1.3] - 2026-04-13

### Fixed
- Fixed NeoForge dedicated server startup crash in `NeoForgeNetworkingService`.

## [20.1.2] - 2026-04-10

### Fixed
- Fixed dedicated server startup crash caused by loading client-side classes by splitting `ClientLevelLifecycleEvent` and `ServerLevelLifecycleEvent`.

## [20.1.1] - 2026-04-07

### Changed
- Ported Knot to Minecraft 26.1.1.
- Added Maven publishing configuration for common modules.

### Fixed
- Fixed Fabric access widener packaging so `knot.accesswidener` applies properly on Fabric.

## [20.1.0] - 2026-02-28

### Added
- Initial release of the Knot multi-loader library with modular `common`, `fabric`, and `neoforge` subprojects (`api`, `core`, `networking`, `events`, `registry`), providing:
  - Cross-loader registry abstraction (`RegistryService`, `Registrar`, `Registry`, `RegistryEntry`), fuel, entity attributes, creative tabs, menus, and resource/data reload listeners.
  - Global data pack and resource pack loading (`GlobalPackRepository`, `GlobalPackPaths`).
  - Client registries for screens, key mappings, block entity renderers, entity renderers, entity model layers, block colors, and config screens.
  - Cross-loader networking (`NetworkingService`, `ServerboundContext`, `ClientboundContext`).
  - Common, client, and server event hooks (`TickEvent`, `BlockEvent`, `EntityEvent`, `PlayerEvent`, `MovementEvent`, `ItemEvent`, `LootEvent`, `AdvancementEvent`, `Client*Event`, `Server*Event`).
  - Platform and environment utilities (`Platform`, `PlatformInfo`, `ModInfo`, `KnotEnvironment`, `KnotPlatform`, `EntityHooks`, `ToolHooks`).
