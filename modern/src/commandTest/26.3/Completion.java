import com.mojang.brigadier.suggestion.Suggestions;

class Completion {
    Suggestions suggest(String input) throws Exception {
        var dispatcher = CommandTest.commands;
        return dispatcher.getCompletionSuggestions(dispatcher.parse(input, CommandTest.source)).get();
    }
}
