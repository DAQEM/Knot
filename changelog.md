# Changelog

All notable changes to Knot are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [23.6.2] - 2027-01-01

### Fixed
- Fabric: `FabricPermissionsService.check(CommandSourceStack, ...)` now delegates through `Permissions.require(permissionNode, fallbackLevel).test(source)` and catches `Throwable` instead of `Exception`, preventing a `NoSuchMethodError` crash on player join when another mod bundles `fabric-permissions-api-v0` `0.7.0`.

## [23.6.1] - 2027-01-01

### Fixed
- NeoForge: `BlockEvent.PLACE_BLOCK`, `PLANT_CROP` and `PLACE_BLOCK_POST` fire once per block when one item use places several blocks through `BlockItem.place` (a builder's wand, a trowel), as on Fabric. NeoForge reports such a use as a single `EntityMultiPlaceEvent`, so Knot fired once for the whole use. A bed or a door still fires once.

## [23.6.0] - 2026-12-30

### Added
- `RecipeViewer.Category#withClick`: a handler that runs on the client thread when the player left-clicks an entry's label in JEI or REI.
- `RecipeViewer.refresh(id)` and `RecipeViewer.recipes(id)`: re-read a category's entries at runtime. JEI now gets them from a recipe manager plugin and REI from a display generator, so a refresh needs no viewer reload.
- `ServerTranslations` and the client `SyncedTranslations`: server-owned translations sent to clients on join, after reloads and on `refresh`, added to the client language and removed again when a source empties.

### Changed
- Recipe viewer entries show their full label as a tooltip.

## [23.5.0] - 2026-12-29

### Added
- `Knot.Events.Server.DATA_SYNC` (`ServerDataSyncEvent.SYNC_PLAYER`), fired per player on join and for every online player after a resource reload, backed by Fabric `SYNC_DATA_PACK_CONTENTS` and NeoForge `OnDatapackSyncEvent`.

### Fixed
- The publish workflow attaches the Fabric and NeoForge jars from `fabric/core/build/libs` and `neoforge/core/build/libs` to the GitHub release and fails if they are missing.

## [23.4.0] - 2026-12-29

### Added
- Server inventory and XP snapshots, stat updates and biome and structure transitions.
- Codec-backed world data and UUID-based attachments for online and offline players.
- Automatic bounded play-packet splitting and reassembly with expiry and disconnect cleanup.
- Sided item extraction, fluid insertion and extraction, simulation and serializable command argument registration.
- Explicit shared key categories, ordered HUD layers and localized toast handles.
- Optional JEI and REI recipe lookup, ghost item targets and category registration. See the [26.4 API guide](docs/questlines-platform.md).

## [23.2.14] - 2026-12-27

### Fixed
- `ENTITY_HURT_PLAYER`, `PLAYER_HURT_ENTITY`, and `PLAYER_HURT_PLAYER` no longer truncate modified damage to an integer on Fabric (#43).
- `ServerChunkEvent.LOAD` no longer passes an inverted `isNewChunk` boolean on Fabric (#44).
- `ClientScreenEvent.BEFORE_OPEN` now updates the local screen reference so replacement screens are initialized, skips initializing cancelled screens, and handles re-entrant `Gui#setScreen` calls cleanly (#45).
- `CLIENT_LEVEL_LOAD` and `CLIENT_LEVEL_UNLOAD` no longer fire twice on NeoForge, and `CLIENT_LEVEL_UNLOAD` now also fires during `clearClientLevel` when returning to the configuration phase (#46).
- `ItemEvent.ITEM_BREAK` on NeoForge now hooks `ItemStack#applyDamage` before `shrink(1)` instead of `PlayerDestroyItemEvent` (fixing missed armor/direct `hurtAndBreak` breaks and false positives when consuming the last item of a stack), and Fabric now skips `null` players for both `ITEM_BREAK` and `HURT_ITEM` (#47).
- `NeoForgeNetworkingService` now registers payload channels as `.optional()` so vanilla clients are not rejected when joining a NeoForge server running mods with optional networking (#48).

## [23.2.13] - 2026-12-20

### Fixed
- Fixed NeoForge clients without Knot being unable to join servers with Knot installed (`The server send registries with unknown keys: ResourceKey[neoforge:ingredient_serializer / knot:components]`, #49) by handling `knot:components` via ingredient codec and stream codec mixins and syncing it as NeoForge's built-in `neoforge:components` instead of registering it in the synced `neoforge:ingredient_serializer` registry.

## [23.2.12] - 2026-12-13

### Added
- Added permission node requirements for commands. Minecraft 26.4 only accepts `PermissionProviderCheck` in `.requires(...)` and crashes on predicates such as `source -> API.hasPermission(source, "command.fly")`. Use these instead:
  - `Knot#requirePermission(String)` and `Knot#requirePermission(String, PermissionLevel)`, which prefix the node with the mod id.
  - `PermissionsService#require(String)` and `PermissionsService#require(String, PermissionLevel)` (`Knot.PERMISSIONS`), which take the full node.
  - The fallback level defaults to `PermissionLevel.GAMEMASTERS`. The console, command blocks and functions are checked against the fallback level.
- Added the `knot:permission_node` permission check type, so these requirements are included in command reports.

### Changed
- `ServerPlayer#permissions()` now returns a `LevelBasedPermissionSet` that carries the player. The permission level and the result of permission checks are unchanged.

### Fixed
- Permission nodes that are used in a command requirement are now registered through `PermissionGatherEvent.Nodes` on NeoForge, so permission managers can decide on them. Nodes that are only checked with `hasPermission` are still not registered and keep using the operator level on NeoForge.

## [23.2.11] - 2026-12-13

### Changed
- Ported Knot and `testmod` from Minecraft 26.3 to Minecraft 26.4 (Fabric API `0.169.4+26.4`, Fabric Loader `0.20.1`, Fabric Loom `1.20.2`, NeoForge `26.4.0.25-beta`, NeoForm `26.4-1`, ModDevGradle `2.0.150`, ModMenu `22.0.0-rc.1`, JEI `32.3.0.7`, Gradle `9.9.4`).
- Updated CI workflows (`.github/workflows/publish.yml` → `26.4`, `.github/workflows/test.yml` → `26.4-dev`) and `mc-test` suite configuration for Minecraft 26.4.
- Migrated Fabric and NeoForge client registries to Minecraft 26.4's `BuiltInClientRegistries` / `ClientRegistries`:
  - `FabricBlockEntityRendererRegistry`, `FabricEntityRendererRegistry`, and `FabricScreenRegistry` now register directly into `BuiltInClientRegistries.BLOCK_ENTITY_RENDERER`, `ENTITY_RENDERER`, and `MENU_SCREEN`.
  - `NeoForgeBlockEntityRendererRegistry`, `NeoForgeEntityRendererRegistry`, `NeoForgeScreenRegistry`, and `NeoForgeParticleProviderRegistry` migrated from removed `EntityRenderersEvent.RegisterRenderers`, `RegisterMenuScreensEvent`, and `RegisterParticleProvidersEvent` to `RegisterEvent` (`ClientRegistries.*`, using `ParticleResources.instantiateSpriteParticleRegistration` for sprite particle providers).
- Migrated `NeoForgeMenuRegistry#open` from removed `ServerPlayer#openMenu(MenuProvider, Consumer)` to NeoForge's `IMenuProviderExtension#writeClientSideData`.
- Migrated `ServerCommandEvent.Perform`, Fabric `CommandsMixin`, and `NeoForgeEventHooks#onCommandPerform` from `ParseResults<CommandSourceStack>` to Minecraft 26.4's `ParseBox.Result` (and static `Commands.performCommand`).
- Updated Mixin targets and signatures for Minecraft 26.4:
  - `DebugScreenOverlayMixin` migrated from removed `extractLines` to `extractRenderState(GuiGraphicsExtractor)` using `DebugGroupContents` (`leftPriority` / `rightPriority`).
  - `AbstractContainerScreenMixin`, `HudMixin`, and `ScreenMixin` updated to single-parameter `(GuiGraphicsExtractor)` signatures, reading `mouseX()`, `mouseY()`, and `deltaTracker()` from `GuiGraphicsExtractor`.
  - `GuiGraphicsExtractorMixin` (common, Fabric, and NeoForge) updated `tooltip` descriptor from `boolean` (`Z`) to `int linesBeforeExtraSpace` (`I`).
  - `LivingEntityFabricMixin#knot$onBlock` updated `@ModifyExpressionValue` target on `LivingEntity#applyItemBlocking` from `float` to `Optional<Float>`.
  - `ClientLevelMixin`, `ServerLevelMixin`, `IntegratedServerMixin`, `DedicatedServerMixin`, `GrindstoneMenuMixin`, and `PotionSlotMixin` updated super-constructor signatures for 26.4 `Level`, `MinecraftServer`, and `Slot` (`Slot.Section`).
- Updated `testmod-common` (`BoxOfSecretsScreen`, `SimpleTestScreen`, `BoxOfSecretsMenu`, `TestCommands`, `TestEventTracker`) for 26.4 `AbstractContainerScreen`, `Slot.Section`, `ParseBox.Result`, and `SerializableArgument` (`StringArgument`, `BooleanArgument`, `IntegerArgument`).

### Fixed
- Fixed `BlockTransformerMixin` (Fabric and NeoForge) sound comparison for `BlockTransformData#sound()` changing from `Holder<SoundEvent>` to `Optional<Holder<SoundEvent>>`, preserving `PlayerEvent.STRIP_LOG` and `BlockEvent.TILL_SOIL`.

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
