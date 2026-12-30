package net.bms.remnant.command

import net.bms.remnant.api.PlayerLedger
import net.bms.remnant.cache.LedgerCache
import com.mojang.brigadier.suggestion.SuggestionsBuilder

object RemnantCommandSuggestions {
    private fun SuggestionsBuilder.matches(values: Iterable<Any>) {
        for (value in values) {
            val text = value.toString()
            if (text.startsWith(remaining, true) || text.substringAfter(':').startsWith(remaining, true)) {
                suggest(text)
            }
        }
    }

    @JvmStatic
    val Keys = ledgerSuggestions { _, builder ->
        builder.matches(PlayerLedger.registeredKeys.keys)
        builder.buildFuture()
    }

    @JvmStatic
    val Names = ledgerSuggestions { server, builder ->
        val names = buildSet {
            addAll(LedgerCache.getOrCreate(server).usernames)
            server.playerList.players.mapNotNullTo(this) { it.gameProfile.name() }
        }
        builder.matches(names)
        builder.buildFuture()
    }

    @JvmStatic
    val Uuids = ledgerSuggestions { server, builder ->
        val uuids = buildSet {
            addAll(LedgerCache.getOrCreate(server).uuids)
            server.playerList.players.mapTo(this) { it.uuid }
        }
        builder.matches(uuids)
        builder.buildFuture()
    }
}
