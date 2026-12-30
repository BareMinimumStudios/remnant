<p align="center">
<img src="docs/assets/remnant-banner.webp" alt="Remnant" width="100%">
</p>

<p align="center">
<a href="https://modrinth.com/mod/remnant"><img src="https://img.shields.io/badge/Modrinth-202020?logo=modrinth&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/remnant-opc"><img src="https://img.shields.io/badge/CurseForge-303030?logo=curseforge&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant"><img src="https://img.shields.io/badge/Source-242424?logo=github&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
</p>

<p align="center"><strong>Minecraft 1.20.1, 1.21.1, 26.3, 26.4 &amp; 26.4.1 · Fabric, Forge &amp; NeoForge · Server-side library</strong></p>

Alex logged out with the highest score on your server. When you open the leaderboard the next morning, you still want to see who you need to beat.

**Remnant** lets the leaderboard mod look up Alex's last score while Alex is offline. Other mods can use it to remember a quest stage, a rank or the last contract a player signed.

## What gets saved?

Each mod chooses which values to share. When a player leaves, Remnant saves those values with the world. When they return, Remnant clears the old copy so the mod can read their current data.

Your mods provide the leaderboards, quests and menus. Remnant handles the offline lookups. You don't need an external account or a database.

## Installing Remnant

**Joining a server?** You only need Remnant on your own computer if a mod in your client pack requires it.

**Running a server or playing singleplayer?** Check whether the mod that needs Remnant already includes it. If it does, skip the extra download. Otherwise, put the matching Remnant JAR in the server's or singleplayer profile's `mods` folder.

- **1.20.1** · Fabric or Forge 47.4.20+ · Java 17
- **1.21.1** · Fabric or NeoForge · Java 21
- **26.3, 26.4 and 26.4.1** · Fabric or NeoForge · Java 25

On **Fabric**, install Fabric API and Fabric Language Kotlin for your Minecraft version. For 1.20.1, use Fabric API 0.92.12 or later and Fabric Language Kotlin 1.13.7 or later.

On **Forge or NeoForge**, install the matching version of Kotlin for Forge.

- **1.20.1** · 4.13.0 or later
- **1.21.1** · 5.11.0 or later
- **26.3** · 6.5.0 or later
- **26.4 and 26.4.1** · 6.6.0 or later

Back up your world before moving to 26.x. The save format changed, so players may need to join and log out once to refresh their saved values.

## Checking a player's data

As a server operator, run `/remnant keys` to see what your installed mods track. If the list is empty, check that the mod providing the feature is installed and supports Remnant.

- `/remnant players` lists offline players and how many values Remnant has for each one.
- `/remnant list name Alex` shows the values available for Alex.
- `/remnant get name Alex example:score` reads one value. Replace `example:score` with a key from your server.

Press **Tab** to complete a name, UUID or key. To look up a player by UUID, replace `name Alex` with `uuid` followed by their UUID.

If Alex is online, they won't appear in the offline list. If you added a mod after Alex left, ask them to join and log out once. The `remove` and `clear` commands delete saved values, so check the list first.

## Developer API

### 1. Define a value

Remnant 3.x stores registered payloads as Java `Record` values. A small value and codec can look like this:

```java
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Contract(String label, boolean signed) {
    public static final Codec<Contract> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.STRING.fieldOf("label").forGetter(Contract::label),
            Codec.BOOL.fieldOf("signed").forGetter(Contract::signed)
        ).apply(instance, Contract::new)
    );
}
```

### 2. Register it

Register keys during initialization. The example uses 26.x names. On 1.21.1, replace `Identifier` with `ResourceLocation`. On 1.20.1, import `net.minecraft.resources.ResourceLocation` and use `new ResourceLocation("example", "contract")` for the key.

```java
import net.bms.remnant.api.PlayerLedger;
import net.bms.remnant.api.PlayerLedgerKey;
import net.minecraft.resources.Identifier;

public static final PlayerLedgerKey<Contract> CONTRACT = PlayerLedger.register(
    Identifier.fromNamespaceAndPath("example", "contract"),
    Contract.CODEC,
    player -> new Contract(player.getName().getString(), true)
);
```

Registration IDs are unique. Attempting to register the same ID twice throws immediately instead of silently replacing the first entry.

### 3. Read a player

```java
import net.bms.remnant.api.PlayerLedger;
import net.bms.remnant.player.LedgerPlayer;

LedgerPlayer player = PlayerLedger.getPlayer(server, uuid);

if (player instanceof LedgerPlayer.Offline offline) {
    Contract contract = offline.getPlayer().entry(CONTRACT);
}
```

`PlayerLedger.getPlayer(...)` prefers the live `ServerPlayer` when the player is online. If they are offline and Remnant has a snapshot, it returns `LedgerPlayer.Offline`. If neither is available, `getPlayer(...)` throws `IllegalStateException`. Use `getOfflinePlayer(...)` for a cache-only lookup that returns `null` when there is no snapshot. An individual snapshot can be missing a key, so `entry(...)` can also return `null`.

## Adding Remnant to a project

Build your target first. The release helper stages a local Maven repository at `build/repository`. Point your consumer at that folder and choose one matching loader module. For example, in a Cloche project:

```kotlin
repositories { maven { url = uri("../remnant/build/repository") } }

// Inside the Fabric target's dependencies block
val remnant = "net.bms.remnant:remnant-fabric:3.1.1+26.4.1"
modImplementation(remnant)
include(remnant) // Omit this line to require a separate installation.
```

For Minecraft 1.20.1, use `net.bms.remnant:remnant-forge:3.1.1+1.20.1` or `net.bms.remnant:remnant-fabric:3.1.1+1.20.1`. For NeoForge use `remnant-neoforge`. Change the Minecraft suffix to match your target. When using a separate installation, declare `remnant` as required in the host mod's loader metadata. For Jar-in-Jar, keep the original nested JAR intact, including its license and metadata. Both approaches need the runtime libraries listed above. These coordinates refer to the local build only. For published artifacts, Modrinth Maven uses `maven.modrinth:oLPaySSb:<version>+<minecraft>-<loader>`.

On 26.x, read registered values through `entry`. An offline player is a ledger snapshot. Closing it does not write vanilla player data.

## Building and publishing

Run `./scripts/build.ps1 -Minecraft all` on Windows or `MINECRAFT_TARGET=all bash scripts/build.sh` on Linux with Python 3.11+ and JDKs 17, 21 and 25. Each folder under `build/release/<minecraft>/3.1.1/` contains both JARs, checksums and release notes. See [development instructions](https://github.com/BareMinimumStudios/remnant/blob/HEAD/DEVELOPMENT.md).

Manual runs of **Prepare or publish** default to preparation only. Choose a destination to upload. **Pushing a matching release tag publishes to GitHub, Modrinth and CurseForge.** Use `v<version>+<minecraft>` (for example, `v3.1.1+26.4.1`). A bare version tag targets 1.21.1.

Manual and tagged runs share one queue per Minecraft version. Each run waits for earlier runs for that version to finish. Different Minecraft versions can run in parallel. GitHub includes both loaders under one tag. Modrinth and CurseForge use loader-specific names such as `3.1.1+1.20.1-forge` and `3.1.1+26.4.1-fabric`.

Remnant continues the work of Offline Player Cache (OPC) at Bare Minimum Studios.

## Downloads

[Modrinth](https://modrinth.com/mod/remnant) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/remnant-opc)

Remnant is licensed under the **Bare Minimum License (BML) v1.1**. See the [full license](https://github.com/BareMinimumStudios/remnant/blob/HEAD/LICENSE).

## Sponsor

<p align="center">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="100%"></a>
</p>

<p align="center">Use code <strong><code>bareminimum</code></strong> to get <strong>25% off your first month</strong>!</p>
