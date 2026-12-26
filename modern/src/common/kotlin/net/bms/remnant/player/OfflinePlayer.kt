package net.bms.remnant.player

import com.mojang.authlib.GameProfile
import net.bms.remnant.cache.PlayerLedgerEntry
import net.bms.remnant.api.PlayerLedgerKey
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.player.Player
import org.jetbrains.annotations.ApiStatus

/**
 * Lightweight [Player] representation backed by an offline ledger snapshot.
 */
@ApiStatus.AvailableSince("1.0")
class OfflinePlayer(server: MinecraftServer, val ledger: PlayerLedgerEntry, profile: GameProfile) : Player(server.overworld(), profile), AutoCloseable {
    @Suppress("UNCHECKED_CAST")
    fun <R : Record> entry(key: PlayerLedgerKey<R>): R? {
        return ledger[key] as? R
    }

    fun entries(): Set<Map.Entry<PlayerLedgerKey<out Record>, Record>> {
        return ledger.entries
    }

    fun keys(): Collection<PlayerLedgerKey<*>> = ledger.keys

    fun values(): Collection<Record> = ledger.values

    override fun gameMode(): net.minecraft.world.level.GameType? = null

    // A ledger snapshot has no authority to overwrite the player's live save.
    override fun close() = Unit
}
