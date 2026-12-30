# Changelog

All notable changes to Knot are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.1.5] - 2026-12-30

### Fixed
- Fixed a world-loading crash with Apotheosis on Forge 1.20.1 (#55). The `CAN_APPLY_AT_TABLE` event now follows the enchantment check when Apotheosis moves it into its own helper.

## [2.1.4] - 2026-12-30

### Fixed
- Fixed a world-loading failure on Minecraft 1.20.1 when another mod changes how `RecipeManager` iterates recipes. Knot now filters the incoming recipe map directly (#55).

## [2.1.3] - 2026-12-29

### Fixed
- `EntityHooks.generateLoot` now uses the entity instance's loot table (`getLootTable()`) instead of the entity type's default loot table, fixing sheep wool drops and custom entity loot tables.

## [2.1.2] - 2026-12-27

### Fixed
- Fixed `ClassCastException` during recipe loading in `RecipeManagerMixin` (`#55`) that prevented worlds (including Safe Mode) from loading on Minecraft 1.20.1 by restricting the `Map#entrySet()` injection to `ordinal = 0`.

## [2.0.1] - 2026-12-19

### Fixed
- Fixed `NullPointerException` on Forge when emptying mob buckets (e.g. axolotl, fish, tadpole buckets) or supplier-based modded buckets in `BucketItemMixin` by calling Forge's `BucketItem#getFluid()` instead of reading the null `content` field directly.

## [2.0.0] - 2026-12-18

Backport of Knot 9.2.0 (Minecraft 1.21.1) to Minecraft 1.20.1 for Fabric and Forge. The modules, services, registries, networking and events are kept, except for the API differences below. See [docs/porting-1.20.1.md](docs/porting-1.20.1.md) for how to port a mod that uses Knot.

### Changed
- Backported Knot and `testmod` to Minecraft 1.20.1 (Java 17, Fabric API `0.92.13+1.20.1`, Fabric Loader `0.20.1`, Forge `47.4.29`, Parchment `2023.09.03`, ModMenu `7.2.2`, fabric-permissions-api `0.3.1`).
- Forge replaces NeoForge. `knot-forge` takes the place of `knot-neoforge`, and the `com.daqem.knot.neoforge` packages are now `com.daqem.knot.forge`.
- The build uses `fabric-loom` `1.10.5`, `net.neoforged.moddev.legacyforge` `2.0.150` and Gradle `8.14.9`. Loom 1.11 and newer require Java 21. JEI is pinned to `15.20.0.135`, because newer versions are built with a newer Loom.
- `knot-forge` is published with SRG names and `knot-fabric` with intermediary names, both with `knot.refmap.json`. `knot-common` uses Mojang names.
- `knot-forge` contains MixinExtras `0.5.5`, which Forge 1.20.1 does not have.
- CI: `publish.yml` runs on `1.20.1`, `test.yml` on `1.20.1`, `1.20.1-dev` and `1.20.1-snapshot`, and `publish-snapshot.yml` publishes snapshots from `1.20.1-snapshot` to the DAQEM Maven snapshots.

### API differences from 9.2.0
- Knot has its own `StreamCodec`, `ByteBufCodecs` (`com.daqem.knot.api.codec`) and `CustomPacketPayload` (`com.daqem.knot.networking`), because Minecraft 1.20.1 has none. They work like those of 1.21.1, with `FriendlyByteBuf` instead of `RegistryFriendlyByteBuf`. `KnotStreamCodecs` has the codecs that are constants on Minecraft classes in 1.21.1.
- The `knot:components` ingredient and the `knot:component` item override condition are replaced by `knot:nbt`.
- `HUD_RENDER` passes a `float` instead of a `DeltaTracker`, and `TOOLTIP_GATHER_COMPONENTS` the `Player` instead of a `TooltipContext`.
- `ADVANCEMENT` passes an `Advancement` instead of an `AdvancementHolder`, and `MODIFY_LOOT_TABLE` a `ResourceLocation` instead of a `ResourceKey`.
- `RIGHT_CLICK_BLOCK` is fired before the block is used, because 1.20.1 has one method for using a block with and without an item.
- `HURT_ITEM` is only fired for items that are damaged by a player.
- Clients and servers on Forge can connect when one of them does not have a payload. `canSendToPlayer` and `canSendToServer` tell whether the other side has it.

### Fixed
- `FILL_BUCKET` now fires before the filled bucket is given to the player. Listeners always get the filled bucket, also when the player holds several empty buckets or is in creative mode, where they got an empty stack before. Items that a listener adds to the inventory are no longer overwritten when the player holds one empty bucket.
- Cancelling `RIGHT_CLICK_BLOCK` works again. The callback now returns the correct result type.
- `TabPopulator#addAfter` with several items keeps their order on Forge.

## [9.2.0] - 2026-12-18

Backport of Knot 23.2.12 (Minecraft 26.4) to Minecraft 1.21.1. The modules, services, registries, networking and events of 26.4 are kept, except for the API differences below.

### Changed
- Backported Knot and `testmod` to Minecraft 1.21.1 (Java 21, Fabric API `0.116.19+1.21.1`, Fabric Loader `0.20.1`, NeoForge `21.1.268`, Parchment `2024.11.17`, ModMenu `11.0.5`, fabric-permissions-api `0.3.1`).
- The build uses `net.fabricmc.fabric-loom-remap` `1.17.21`, ModDevGradle `2.0.150` and Gradle `9.9.4`. Loom 1.18 and newer require Java 25. JEI is pinned to `19.54.0.429`, the last version that does not need the separate `mezz_config` mod.
- `knot-fabric` is published with intermediary names and `knot.refmap.json`. `knot-common` and `knot-neoforge` use Mojang names.
- Replaced mixins on classes that do not exist in 1.21.1, such as `BlockTransformer` and `ServerExplosion`, with mixins on `AxeItem`, `HoeItem`, `ShovelItem` and `Explosion`.
- CI: `publish.yml` runs on `1.21.1`, `test.yml` on `1.21.1-dev`, and the new `publish-snapshot.yml` publishes snapshots from `1.21.1-snapshot` to the DAQEM Maven snapshots.

### API differences from 23.2.12
- Minecraft's own 1.21.1 names apply: `ResourceLocation` instead of `Identifier` and `GuiGraphics` instead of `GuiGraphicsExtractor`.
- Permission levels are `int` (`Commands.LEVEL_*`) instead of `PermissionLevel`, and `requirePermission(...)` and `require(...)` return a `Predicate<CommandSourceStack>`. The `knot:permission_node` check type does not exist.
- `ServerCommandEvent.Perform` passes `ParseResults<CommandSourceStack>` instead of `ParseBox.Result`.
- The chunk data events pass a `CompoundTag` instead of `SerializableChunkData`, and the client recipe event passes the `RecipeManager`.
- Item overrides use baked models. The `model` of an override points to a file in `models/item`.
- Block entity renderers have one type parameter, and block colors use `BlockColor`.
- `TILL_SOIL` is only fired on the server.

### Fixed
- `SCREEN_BEFORE_OPEN`: a screen that a listener opens with `Minecraft#setScreen` is no longer initialized twice when the listener cancels the event. If the listener does not cancel, its screen now gets `removed()` before the requested screen opens.
- `CLIENT_LEVEL_LOAD` and `CLIENT_LEVEL_UNLOAD` no longer fire twice on NeoForge.
- `CLIENT_LEVEL_UNLOAD` now also fires on Fabric when a server sends the client back to the configuration phase, as it already did on NeoForge.
- `ITEM_BREAK` on NeoForge now fires once for every item that a player breaks, including armor and direct `ItemStack#hurtAndBreak` calls. It no longer fires when a stack is only used up, such as when placing the last block.
- `ITEM_BREAK` on Fabric no longer fires with a `null` player when a dispenser or mob breaks an item.
- `ENTITY_HURT_PLAYER`, `PLAYER_HURT_ENTITY` and `PLAYER_HURT_PLAYER` no longer round modified damage down to a whole number on Fabric.
- `CHUNK_LOAD` no longer passes an inverted `isNewChunk` on Fabric.
- Cancelling `RIGHT_CLICK_BLOCK` now returns `ItemInteractionResult.FAIL` from `useItemOn`.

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
