<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/remnant/main/docs/assets/remnant-banner.webp" alt="Remnant" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/remnant"><img src="https://img.shields.io/badge/Modrinth-202020?logo=modrinth&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/remnant#downloads"><img src="https://img.shields.io/badge/CurseForge-303030?logo=curseforge&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/remnant"><img src="https://img.shields.io/badge/Source-242424?logo=github&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
</div>

<p align="center" style="text-align: center;"><strong>Minecraft 1.20.1, 1.21.1, 26.3, 26.4 &amp; 26.4.1 · Fabric, Forge &amp; NeoForge · Server-side library</strong></p>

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

[Developer API](https://github.com/BareMinimumStudios/remnant#developer-api) · [Changelog](https://github.com/BareMinimumStudios/remnant/blob/main/CHANGELOG.md) · [Bare Minimum License v1.1](https://github.com/BareMinimumStudios/remnant/blob/main/LICENSE)

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="100%"></a>
</p>

<p align="center" style="text-align: center;">Use code <strong><code>bareminimum</code></strong> to get <strong>25% off your first month</strong>!</p>
