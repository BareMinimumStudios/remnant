package net.bms.remnant.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.MinecraftServer
import java.util.concurrent.CompletableFuture

internal fun ledgerName() = StringArgumentType.string()

internal fun ledgerSuggestions(
    generate: (MinecraftServer, SuggestionsBuilder) -> CompletableFuture<Suggestions>
): SuggestionProvider<CommandSourceStack> =
    SuggestionProvider { context, builder -> generate(context.source.server, builder) }
