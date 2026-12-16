# Porting a Knot mod from 1.21.1 to 1.20.1 (Fabric + Forge)

For mods with the usual `common` / `fabric` / `neoforge` layout. The build files below were tested with a small mod that has a common mixin, an access transformer, an access widener and a payload. It built, and ran on a Fabric and a Forge dedicated server.

## Toolchain

| | Version | Notes |
|---|---|---|
| Java | 17 | Gradle, compilation and the game all run on 17 |
| Gradle | 8.14.9 | |
| Fabric Loom | `fabric-loom` 1.10.5 | `net.fabricmc.fabric-loom-remap` can't be used. It starts at 1.14, and Loom needs Java 21 from 1.11 on. `fabric-loom` 1.10.5 remaps to intermediary in the same way |
| ModDevGradle | `net.neoforged.moddev.legacyforge` 2.0.150 | |
| foojay resolver | 1.0.0 | Keep it. ModDevGradle starts its setup tool on a Java 21 toolchain, which foojay downloads if it is missing |
| Fabric | Loader 0.20.1, API 0.92.13+1.20.1 | |
| Forge | 47.4.29 | |
| Parchment | 2023.09.03 | |
| Mixin | 0.8.5 | The version that Forge runs |
| MixinExtras | 0.5.5 | |
| ModMenu, fabric-permissions-api, JEI | 7.2.2, 0.3.1, 15.20.0.135 | Newer JEI builds are made with a newer Loom, and Loom 1.10.5 refuses those |

Loom refuses any dependency that was built by a newer Loom. If you see that error, pick an older version of the dependency.

## Build files

### Root and `buildSrc`

- `build.gradle`: use the three plugin versions above with `apply false`.
- `settings.gradle`: include `forge` instead of `neoforge`. Add `includeGroup('fabric-loom')` to the filter of the Fabric repository, because the plugin ID has no `net.fabricmc` prefix.
- `gradle.properties`: `java_version=17`, `org.gradle.daemon=false`, `forge_version`, `mixin_version` and `mixinextras_version`.
- `multiloader-common.gradle`: expand `forge_version` instead of `neoforge_version`, and `META-INF/mods.toml` instead of `META-INF/neoforge.mods.toml`.
- `multiloader-loader.gradle` can stay as it is.

### `common/build.gradle`

```groovy
plugins {
    id 'multiloader-common'
    id 'net.neoforged.moddev.legacyforge'
}

legacyForge {
    // Vanilla mode. The jar keeps its Mojang names, because it is only ever compiled against.
    enable {
        mcpVersion = minecraft_version
        obfuscateJar = false
    }
    def at = file('src/main/resources/META-INF/accesstransformer.cfg')
    if (at.exists()) {
        accessTransformers.from(at.absolutePath)
    }
    parchment {
        minecraftVersion = parchment_minecraft
        mappingsVersion = parchment_version
    }
}

dependencies {
    compileOnly "org.spongepowered:mixin:${mixin_version}"
    compileOnly "io.github.llamalad7:mixinextras-common:${mixinextras_version}"
    annotationProcessor "io.github.llamalad7:mixinextras-common:${mixinextras_version}"

    implementation "com.daqem.knot:knot-common:${knot_version}"
}
```

The `commonJava` / `commonResources` configurations and the loader attributes stay the same.

### `fabric/build.gradle`

Replace the plugin ID with `fabric-loom`. Keep `useLegacyMixinAp = true`, `defaultRefmapName` and the `modImplementation` dependencies.

### `forge/build.gradle`

```groovy
plugins {
    id 'multiloader-loader'
    id 'net.neoforged.moddev.legacyforge'
}

def mixinConfigs = ["${mod_id}-common.mixins.json".toString()]

legacyForge {
    version = "${minecraft_version}-${forge_version}"
    // Access transformer, parchment, runs and mods: same as the neoForge block
}

mixin {
    add sourceSets.main, "${mod_id}.refmap.json"
    mixinConfigs.each { config it }
}

// Forge 1.20.1 reads mixin configs from the manifest, not from the mods.toml
jar {
    manifest.attributes('MixinConfigs': mixinConfigs.join(','))
}

dependencies {
    annotationProcessor "org.spongepowered:mixin:${mixin_version}:processor"
    compileOnly "io.github.llamalad7:mixinextras-common:${mixinextras_version}"
    annotationProcessor "io.github.llamalad7:mixinextras-common:${mixinextras_version}"

    modImplementation "com.daqem.knot:knot-forge:${knot_version}"
}
```

- Use `modImplementation` for every mod dependency, because Forge mods are published with SRG names. These dependencies are not transitive, so list each one.
- `build/libs` has the SRG jar, which is the one to ship and the one that gets published. `build/devlibs` has the Mojang-named jar.
- `gradle/scripts/publishing.gradle`: take the release file from `remapJar` on Fabric and `reobfJar` on Forge. Copy it from Knot, because `reobfJar` has to be looked up lazily.
- In a test mod, use `modRuntimeOnly` for JEI.

## Metadata

- Every `*.mixins.json` needs `"refmap": "${mod_id}.refmap.json"` and `"compatibilityLevel": "JAVA_17"`, also the one in `common`.
- `META-INF/mods.toml` uses `mandatory = true` instead of `type = "required"`. It has no `[[mixins]]` and no `[[accessTransformers]]`. Forge finds `META-INF/accesstransformer.cfg` by itself.
- Forge needs a `pack.mcmeta` with `pack_format` 15.
- Members in `accesstransformer.cfg` need SRG names, for example `public net.minecraft.server.MinecraftServer f_129766_ # tickCount`. Classes and constructors (`<init>`) keep their normal names. After a build, `build/moddev/artifacts/namedToIntermediate.tsrg` lists all names.
- The access widener keeps Mojang names. Loom converts it.

Version ranges treat `-PR` builds differently:

| | Accepts 2.0.0-PR1 and 2.0.0 | Goes wrong |
|---|---|---|
| Forge | `[2.0.0,)` | `[2.0.0-PR1,)` rejects 2.0.0, because Maven sorts `-PR1` after the release |
| Fabric | `>=2.0.0-PR1` | `>=2.0.0` rejects 2.0.0-PR1 |

## Mixins

- Forge runs Mixin 0.8.5, Fabric a newer fork. Something that only works on Fabric compiles fine and then crashes Forge:
  - `@Inject` into `<init>` only works at `RETURN` or `TAIL`. `@WrapOperation`, `@Redirect` and `@ModifyArg` can go anywhere in a constructor.
  - Injectors have no `order`.
- Knot contains MixinExtras for Forge, so a mod that requires Knot must not add it. A mod without Knot has to add `jarJar "io.github.llamalad7:mixinextras-forge:${mixinextras_version}"` if it uses MixinExtras.
- Use `remap = false` for methods that Forge adds, such as `getToolModifiedState`. Set it on the `@At` if only the call was added by Forge.
- A mixin can't target a method that the class only inherits. In 1.20.1, `checkMovementStatistics` is in `Player` and not in `ServerPlayer`, for example.
- Treat every warning from the annotation processor as an error. "Unable to locate obfuscation mapping" means that the mixin fails outside development. The processor doesn't notice a call that isn't in the target method, so check the 1.20.1 source too.
- `ForgeGui` replaces `Gui` without calling most of its methods. Use Knot's `HUD_RENDER`, or a separate hook for each loader.

## Networking

1.20.1 has no `StreamCodec` or `CustomPacketPayload`, so Knot has its own. Most packets only need other imports:

| 1.21.1 | 1.20.1 |
|---|---|
| `net.minecraft.network.codec.StreamCodec` | `com.daqem.knot.api.codec.StreamCodec` |
| `net.minecraft.network.codec.ByteBufCodecs` | `com.daqem.knot.api.codec.ByteBufCodecs` |
| `net.minecraft.network.protocol.common.custom.CustomPacketPayload` | `com.daqem.knot.networking.CustomPacketPayload` |
| `RegistryFriendlyByteBuf` | `net.minecraft.network.FriendlyByteBuf` |
| `ResourceLocation.STREAM_CODEC`, `ItemStack.STREAM_CODEC`, ... | `KnotStreamCodecs.RESOURCE_LOCATION`, `KnotStreamCodecs.ITEM_STACK`, ... |

- `composite`, `of`, `unit`, `map`, `.apply(ByteBufCodecs.list())`, `ByteBufCodecs.registry` and `KnotStreamCodecs.enumCodec` work as before. Registration and sending through `Knot.NETWORKING` did not change.
- A packet to the server can be at most 32,767 bytes.
- On Forge, players can also join when one side doesn't have a payload. Use `canSendToPlayer` and `canSendToServer` for optional payloads.
- A payload can only be registered once for each direction.

## Other changes in the Knot API

| 1.21.1 | 1.20.1 |
|---|---|
| `HUD_RENDER`: `(graphics, deltaTracker)` | `(graphics, float partialTick)` |
| `TOOLTIP_GATHER_COMPONENTS`: `(stack, context, flag, lines)` | `(stack, @Nullable player, flag, lines)` |
| `ADVANCEMENT`: `AdvancementHolder` | `Advancement` |
| `MODIFY_LOOT_TABLE`: `ResourceKey<LootTable>` | `ResourceLocation` |
| `MENU_REGISTRY`: `RegistryFriendlyByteBuf` | `FriendlyByteBuf` |
| `knot:components` ingredient | `knot:nbt` ingredient with `base` and `nbt` |
| `knot:component` item override condition | `knot:nbt` condition with `path` and `value` |
| `NeoForgeKnotComponentsIngredient` | `ForgeKnotNbtIngredient` |

All other event signatures are the same.

- `HURT_ITEM` only fires when a player damages the item, and never in creative mode.
- `RIGHT_CLICK_BLOCK` fires before the block reacts, so cancelling it also stops chests and other blocks with a menu.
- `CHAT_DECORATE` and `CHAT_RECEIVED` run on the server thread on both loaders.

## Minecraft changes that come up often

| 1.21.1 | 1.20.1 |
|---|---|
| `ResourceLocation.fromNamespaceAndPath(a, b)`, `.parse(a)` | `new ResourceLocation(a, b)`, `new ResourceLocation(a)`. Forge prints a removal warning for these, which is fine |
| Data components | `stack.getTag()`, `PotionUtils`, `EnchantedBookItem` |
| `Holder<Enchantment>`, `Holder<MobEffect>`, `Holder<Attribute>` | `Enchantment`, `MobEffect`, `Attribute` |
| `saveAdditional(tag, registries)`, `loadAdditional` | `saveAdditional(tag)`, `load(tag)` |
| `computeIfAbsent(new SavedData.Factory<>(...), key)` | `computeIfAbsent(load, create, key)` |
| `useItemOn`, `useWithoutItem` | `use` |
| `hurtAndBreak(amount, entity, slot)` | `hurtAndBreak(amount, entity, e -> e.broadcastBreakEvent(slot))` |
| `CraftingInput`, `RecipeHolder` | `CraftingContainer`, `Recipe` |
| `renderBackground(graphics, mouseX, mouseY, partialTick)` | `renderBackground(graphics)`, which a screen has to call itself |
| `mouseScrolled(x, y, scrollX, scrollY)` | `mouseScrolled(x, y, delta)` |
| `blitSprite` and `textures/gui/sprites` | `blit` with a texture, or `blitNineSliced` |
| `data/<id>/recipe`, `advancement`, `loot_table`, `tags/item`, `tags/block` | `recipes`, `advancements`, `loot_tables`, `tags/items`, `tags/blocks` |
| Recipe result `"id"` | `"item"` |
| `c:` tags on both loaders | `c:` on Fabric, `forge:` on Forge |
| `List.getFirst()`, `getLast()`, patterns in `switch` | Not in Java 17 |

Entity types registered with `EntityType.Builder` make Fabric log `No data fixer registered for <id>` as an error. It is harmless and comes from Minecraft.

## Per mod

| Mod | Look at |
|---|---|
| UILib | Doesn't use Knot. 4 access transformer entries name a member and need SRG names. Uses `blitSprite` |
| YamlConfig | Doesn't use Knot, but has payloads and many stream codecs. Copy Knot's `api/codec` and `CustomPacketPayload`, and write its own Fabric and Forge channels |
| ArcLib | Uses `RegistryFriendlyByteBuf` the most of all mods. `getCurrentSpell` in the access transformer needs its SRG name. `ItemEvents` uses `HURT_ITEM` |
| ItemRestrictions | 15 mixins, 2 of them in constructors |
| JobsPlus | 20 files with payloads. `EventItemTooltip` and `EventRenderHud` use changed events |
| JobsPlusTools | 11 mixins. `nibble` in the access transformer needs its SRG name |
| Necessities | Mixins in constructors |
| GriefLogger | 14 mixins. `content` in the access transformer needs its SRG name. `ChatEvent` uses `CHAT_RECEIVED` |
| TinyMobFarmRemastered | The access transformer has only classes and a constructor, which need no SRG names |

## Checking a port

1. Run `./gradlew clean build publishToMavenLocal --no-daemon` and read the mixin warnings.
2. Check that the Forge jar has the refmap, `MixinConfigs` in `META-INF/MANIFEST.MF` and SRG names (`m_123_`), and that the Fabric jar has `class_123` names.
3. Start both production servers with the jars from `build/libs`. Development runs don't show missing refmaps.
4. Call `MixinEnvironment.getCurrentEnvironment().audit()` from a temporary command to apply every mixin at once. In the Forge `data` run this also covers the client mixins, without opening a window.
