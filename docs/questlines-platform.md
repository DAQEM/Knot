# Platform APIs for Minecraft 26.4

Use Java 25. The snippets below assume a mod instance named `API`, created with
`new Knot("example")`. Put client initialization in the physical client entrypoint.
The common API has no mandatory recipe viewer dependency.

## Server player changes

Register once during common initialization. The five callbacks live in
`com.daqem.knot.events.common.entity.player.PlayerChanges` and are also available
through `Knot.Events.Player`.

```java
Knot.Events.Player.INVENTORY_CHANGED.register((player, slots) -> {
    for (var slot : slots) {
        API.info("Slot {} changed from {} to {}", slot.index(), slot.before(), slot.after());
    }
});
Knot.Events.Player.STAT_CHANGED.register((player, stat, before, after) ->
        API.info("{} changed by {}", stat, after - before));
Knot.Events.Player.XP_CHANGED.register((player, before, after) ->
        API.info("Levels {} to {}", before.level(), after.level()));
Knot.Events.Player.BIOME_CHANGED.register((player, before, after) ->
        API.info("Biome {} to {}", before.biome(), after.biome()));
Knot.Events.Player.STRUCTURE_CHANGED.register((player, before, after) ->
        API.info("Structures {} to {}", before.structures(), after.structures()));
```

These are observations on the logical server. Stats fire for each changed value,
including resets. Inventory and XP compare the final state once per server tick.
A change reversed in that tick produces no notification. The slot list covers
player inventory and equipment, including in-place count and component changes.
Treat the detached stacks as read-only. XP snapshots include level, fractional
progress and vanilla total experience, which commands may change independently.

The initial join establishes a baseline. Clones inherit that baseline. Movement
to a new block or dimension checks biome and overlapping structure pieces.
Locations include the dimension, position, biome key and immutable set of
structure keys. A dimension change also reports a biome transition if the keys
match. Stationary world edits are picked up when the player next moves.
## Join and reload data sync

Send server data to clients from `Knot.Events.Server.DATA_SYNC`. It fires once
per player while the player joins (`joined == true`) and once per online
player after a successful resource reload (`joined == false`). On join it runs
during the same login as `PLAYER_JOIN`, but the order differs between loaders.
It runs on the server thread right before tags and recipes are sent, so the
player can already receive payloads and reloaded data is up to date.

```java
Knot.Events.Server.DATA_SYNC.register((player, joined) ->
        Knot.NETWORKING.sendToPlayerIfSupported(player, new BookPayload(BOOK.snapshot())));
```

`RELOAD_SYNC_PLAYERS` still fires once with the whole player list after
`PlayerList#reloadResources`.

## Server translations

Use `com.daqem.knot.translation.ServerTranslations` for texts that the server
owns, for example translations that come with a data pack. Register one source
during common initialization. The supplier returns language code to key to
text.

```java
ServerTranslations.register(API.getId("book"), () -> Book.current().languages());
// After a change outside a resource reload:
ServerTranslations.refresh(server);
```

Knot reads every source and sends it to each player on `DATA_SYNC`, so on join
and after every reload. It only sends a source when the player's client lacks
that version. `refresh(server)` sends changed sources to all online players.
Return an immutable map, or a new map once the texts change. Knot keeps a copy
of what it sent and compares by equality. Sources go out in parts of about
512 KiB. Keys and texts longer than 32,767 characters are skipped with a
warning. Clients without Knot are skipped.

The client adds the texts while its language loads and reloads the language when
a source changes. For the default language `en_us`, resource packs win, so a
client resource pack can still override the server's English. For the selected
language, the server's text wins over the English fallback of resource packs.
An empty source removes its texts. Leaving the server drops all of them.
`com.daqem.knot.client.translation.SyncedTranslations` has `has(key)` and
`get(source)` for client code.

## World data and offline players

Declare one key per namespaced file. Both classes are in
`com.daqem.knot.api.data`. Use the live server thread, including stopping
callbacks before storage closes. Never retain a value across server instances.

```java
static final WorldData<Integer> REVISION =
        new WorldData<>(API.getId("revision"), Codec.INT, () -> 0);
static final PlayerAttachment<Integer> POINTS =
        new PlayerAttachment<>(API.getId("points"), Codec.INT, () -> 0);

static void grant(MinecraftServer server, UUID recipient) {
    POINTS.update(server, recipient, old -> old + 1);
    REVISION.update(server, old -> old + 1);
}
```

`get(player)` and `get(server, uuid)` share the same record even after respawn or
reconnect. `find(server, uuid)` does not create a player record. Use `remove`
to delete it. Creation, replacement, update and removal mark data dirty.
Call `markDirty(server)` after editing a mutable value in place. Prefer immutable
values and codecs that round-trip with the server registry context.

Vanilla world-wide SavedDataStorage saves dirty records at world save and
shutdown under `data/<namespace>/<path>.dat`. Attachments are maps keyed by UUID
strings. The codec value is stored under `data.value` inside the NBT file. No
vanilla player files are opened. An unreadable existing file or partial decode
fails access instead of creating a replacement. Repair the file before restarting.
Disk writes and I/O error reporting use vanilla SavedData semantics.

## Large play packets

Continue using `Knot.NETWORKING.registerClientbound`, `registerServerbound` and
the usual send methods. Use a deterministic, side-effect-free stream codec.
Knot measures registered payloads before sending. Small packets keep their own
channel and can be encoded again by the loader. A codec's own bounds still apply.
For example, use `ByteBufCodecs.byteArray(2 * 1024 * 1024)` for a two MiB
field. Splitting cannot enlarge a field limited by its codec.

Above 32,767 bytes serverbound or 1,048,576 bytes clientbound, messages require
both the original channel and the direction-specific
Knot split channel on the peer. Optional sends skip unsupported peers. Direct
sends fail before transmitting any parts. The encoded limit is 8 MiB per
message and split channel names are limited to 256 characters.
Parts carry up to 24 KiB. Consecutive indices, channel, declared size, exact
part lengths and the decoded end of input are checked before dispatch. Assembly
allows two transfers per connection, 128 transfers and 64 MiB reserved per
receiving direction. A transfer expires 30 seconds after the first part.
Disconnect and shutdown discard unfinished transfers. Application handlers
must still validate permissions and payload contents.

## Commands and automation

During common initialization register a `SerializableArgument.Type` using
`API.registerArgumentType("example", SerializableArgument.singletonType(INSTANCE))`.
Return that same type from the argument's `type()` method. Pass
`INSTANCE.toBrigadier()` to `Commands.argument`. For parameterized arguments
supply `new SerializableArgument.Type<>(mapCodec, streamCodec)`. Both peers
need the type to synchronize the command tree.

```java
var request = new ItemStack(Items.STONE, 8);
var available = Knot.ITEM_TRANSFER.extractItem(level, pos, Direction.UP, request, true);
var taken = Knot.ITEM_TRANSFER.extractItem(level, pos, Direction.UP, request);
int accepted = Knot.FLUID_TRANSFER.insertFluid(level, pos, Direction.UP, Fluids.WATER, 1000, true);
int drained = Knot.FLUID_TRANSFER.extractFluid(level, pos, Direction.UP, Fluids.WATER, 1000, false);
```

Extraction matches item and components, returning the actual stack taken.
The existing item insertion API returns the remainder. Fluid operations return
the amount moved in whole millibuckets. Use `transfer` with a `DataComponentPatch`
for a specific fluid variant. Simulation rolls back the loader transaction.
Transfers are independent operations. Check every committed result, even after
simulation. Missing or unloaded targets return empty or zero.

## Client features

```java
var category = Knot.KEY_MAPPING_REGISTRY.registerCategory(API.getId("book"));
Knot.KEY_MAPPING_REGISTRY.register(new KeyMapping("key.example.book", InputConstants.KEY_K, category));
HudLayers.register(API.getId("progress"), HudLayers.Anchor.AFTER_VANILLA, 20,
        (graphics, delta) -> graphics.text(Minecraft.getInstance().font,
                Component.translatable("example.progress"), 8, 8, 0xffffffff));
var notification = Toasts.show(Component.translatable("example.completed"),
        Component.translatable("example.reward"));
```

Localize `key.category.example.book` and the mapping and message keys. Reusing the
same category id is safe. Choose one owner for category registration. Consumers
already using a loader event can keep calling plain `register(mapping)`.
`com.daqem.knot.events.client.HudLayers` orders named layers before or after
vanilla by ascending integer and identifier. F1 hides them. Use `unregister(id)`
to remove a layer. `com.daqem.knot.client.Toasts` handles support
`showOrUpdate`, `hide` and a custom duration in milliseconds.

## Optional viewers

Use `com.daqem.knot.client.viewer.RecipeViewer`. Register during client init.
Supply icons and recipes lazily so item components are bound when stacks are
constructed. A category is a client-side list of labeled outputs, each with
an optional input. Supply only data visible to the current player.

```java
RecipeViewer.registerGhostTargets(EditorScreen.class,
        screen -> new Rect2i(80, 20, screen.width - 160, 140),
        (screen, stack) -> List.of(new RecipeViewer.Target(
                new Rect2i(90, 30, 16, 16), screen::setGhost)));
RecipeViewer.registerCategory(new RecipeViewer.Category(API.getId("rewards"),
        Component.translatable("example.rewards"), () -> new ItemStack(Items.BOOK),
        () -> List.of(new RecipeViewer.Recipe(API.getId("first_reward"),
                Component.translatable("example.first_reward"), ItemStack.EMPTY,
                new ItemStack(Items.DIAMOND)))));
```

Register the exact screen class. The panel and drop rectangles use absolute
GUI coordinates. A drop provides an item copy without inventory mutation.

Both viewers answer lookups from a snapshot of the recipe supplier. The
snapshot is taken when the viewer loads its plugins. Call
`RecipeViewer.refresh(id)` on the client thread after the data behind a
category changed, for example after a sync from the server. Later lookups and
category lists use the new entries. A recipe screen that is already open keeps
what it shows until it is opened again. `RecipeViewer.recipes(id)` returns the
current snapshot. Lookups match inputs and outputs by item and ignore components.

```java
RecipeViewer.registerCategory(new RecipeViewer.Category(API.getId("rewards"),
        Component.translatable("example.rewards"), () -> new ItemStack(Items.BOOK),
        Rewards::entries).withClick(recipe -> Rewards.open(recipe.id())));
Rewards.onSync(() -> RecipeViewer.refresh(API.getId("rewards")));
```

`withClick` runs the handler on the client thread after the player
left-clicks the label of an entry. Clicks on the slots keep their usual
viewer behavior. The handler runs once the viewer finished handling the
input, so it may open another screen. Hovering the label shows the full text.

JEI gets the entries from an `ISimpleRecipeManagerPlugin` and the click from an
`IJeiInputHandler` added in `createRecipeExtras`. REI gets them from a
`DynamicDisplayGenerator` and a left-click listener over the label. REI
26.4.827's clickable label only reacts to the right mouse button, so Knot does
not use it.

`RecipeViewer.active()` reports the available adapter. From a click handler,
call `RecipeViewer.openRecipes(stack)`. It returns false when no viewer is
available. JEI takes precedence if both runtimes are active. JEI 32.3.0.7
and REI 26.4.827 have adapters. No EMI release targeting 26.4 was available
when these integrations were checked.

## Verification

Run `./gradlew --max-workers=2 test :testmod-fabric:compileJava :testmod-neoforge:compileJava`.
For a game test use the command below, replacing `none` with `jei` or `rei`
to exercise that viewer. JEI remains the default test mod runtime.
The test looks up bedrock from a custom category, checks that the active adapter
matches the requested viewer and verifies that a ghost drop copies the item.
The `viewer_click_and_refresh` case adds an entry, refreshes the category, looks
it up and clicks a label in a real JEI layout or REI widget list.
The REI test adds REI and its dependencies only to the client. REI 26.4.827's
own server plugin tries to load `LocalPlayer` during recipe registration,
so keep that viewer on the client when running a dedicated server.

```sh
ORG_GRADLE_PROJECT_testViewer=none GRADLE_OPTS=-Dorg.gradle.workers.max=2 \
  flock /tmp/questlines-26.4-mctest.lock mc-test run . --loaders fabric,neoforge --filter knot_state
```
