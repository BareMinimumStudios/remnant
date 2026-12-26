package net.bms.remnant.command

import com.mojang.brigadier.suggestion.SuggestionProvider
import net.bms.remnant.api.PlayerLedger
import net.bms.remnant.cache.LedgerCache
import net.minecraft.commands.CommandSourceStack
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
    val Keys = SuggestionProvider<CommandSourceStack> { _, builder ->
        builder.matches(PlayerLedger.registeredKeys.keys)
        builder.buildFuture()
    }

    @JvmStatic
    val Names = SuggestionProvider<CommandSourceStack> { ctx, builder ->
        val names = buildSet {
            addAll(LedgerCache.getOrCreate(ctx.source.server).usernames)
            ctx.source.server.playerList.players.mapNotNullTo(this) { it.gameProfile.name() }
        }
        builder.matches(names)
        builder.buildFuture()
    }

    @JvmStatic
    val Uuids = SuggestionProvider<CommandSourceStack> { ctx, builder ->
        val uuids = buildSet {
            addAll(LedgerCache.getOrCreate(ctx.source.server).uuids)
            ctx.source.server.playerList.players.mapTo(this) { it.uuid }
        }
        builder.matches(uuids)
        builder.buildFuture()
    }
}
