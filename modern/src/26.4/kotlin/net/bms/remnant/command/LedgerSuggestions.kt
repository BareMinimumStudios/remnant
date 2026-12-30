package net.bms.remnant.command

import net.minecraft.commands.arguments.StringArgument
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.suggestions.SuggestionProviders
import net.minecraft.server.MinecraftServer
import java.util.concurrent.CompletableFuture

internal fun ledgerName() = StringArgument.string()

internal fun ledgerSuggestions(
    generate: (MinecraftServer, SuggestionsBuilder) -> CompletableFuture<Suggestions>
): SuggestionProvider<CommandSourceStack> =
    SuggestionProviders.serverOnly { server, _, builder -> generate(server, builder) }
