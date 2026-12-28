<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/remnant/HEAD/docs/assets/remnant-banner.webp" alt="Remnant" width="1080">
</p>

<p align="center" style="text-align: center;">
<a href="https://modrinth.com/mod/remnant"><img src="https://img.shields.io/badge/Modrinth-202020?logo=modrinth&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant#downloads"><img src="https://img.shields.io/badge/CurseForge-303030?logo=curseforge&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant"><img src="https://img.shields.io/badge/Source-242424?logo=github&amp;logoColor=FFFFFF&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/remnant?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Report an issue" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/remnant?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/remnant"><img src="https://img.shields.io/github/stars/BareMinimumStudios/remnant?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Stars" height="28"></a>
</p>

<p align="center"><strong>1.20.1 · Fabric &amp; Forge<br>1.21.1, 26.3, 26.4 and 26.4.1 · Fabric &amp; NeoForge</strong></p>

## What happens when a player logs out?

Imagine you're checking your town's leaderboard after the rest of your group has gone to bed. Your friend's score should still be there. **Remnant** lets a mod keep that score available until your friend signs back in.

The mod that tracks the score tells Remnant what to remember. When your friend disconnects, Remnant saves those values with the world. The next time they join, Remnant clears the old snapshot so the mod can read their current score. The same approach works for a quest log, a rank or a signed contract.

Remnant is a library. The mods in your pack provide the leaderboard, quests and other features. Installing Remnant alone won't add a menu or automatically copy every player's inventory. The data stays in your world, with no external account or cloud service.

## Do I need to install it?

- **Joining a server?** Remnant runs on the server. You can join without installing it separately unless another mod in your pack needs it locally.
- **Running a server or playing singleplayer?** If a mod lists Remnant as required, put the JAR for your exact Minecraft version and loader in the server or profile's `mods` folder. If the mod already bundles Remnant, you can skip the extra copy.
- **Updating a world?** Back it up first. On 26.x, the ledger uses Minecraft's newer saved data format. Plan for players to join and log out again to refresh older snapshots.

| Minecraft | Java | Fabric needs | Forge or NeoForge needs |
| --- | --- | --- | --- |
| 1.20.1 | 17 | Fabric API 0.92.12+ and Fabric Language Kotlin 1.13.7+ | Forge 47.4.20+ and Kotlin for Forge 4.13.0+ |
| 1.21.1 | 21 | Fabric API and Fabric Language Kotlin | NeoForge with Kotlin for Forge 5.11.0+ |
| 26.3 | 25 | Fabric API and Fabric Language Kotlin | NeoForge with Kotlin for Forge 6.5.0+ |
| 26.4 and 26.4.1 | 25 | Fabric API and Fabric Language Kotlin | NeoForge with Kotlin for Forge 6.6.0+ |

## Checking a missing value

If you're a server operator, start with `/remnant keys`. Each key identifies a value that an installed mod has registered. If the list is empty, check that the mod providing the feature is installed and supports Remnant.

1. Run `/remnant players` to see who's cached and how many values each player has.
2. Try `/remnant list name Alex` to see Alex's values. Substitute the player's actual name.
3. Use `/remnant get name Alex example:score` with a key from step one. You can also replace `name Alex` with `uuid` followed by the player's UUID.

An online player won't appear in the offline list. If a player left before you added the feature, have them join and log out once. The `remove` and `clear` commands delete cached data, so use the lookup commands first.

Remnant is licensed under the **Bare Minimum License (BML) v1.1**. See the [full license](https://github.com/BareMinimumStudios/remnant/blob/HEAD/LICENSE).

## Sponsor

[![Sponsor Banner](https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png)](https://bisecthosting.com/bareminimum)

Use code **`bareminimum`** to get **25% off your first month**!
