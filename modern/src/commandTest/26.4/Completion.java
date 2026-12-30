import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.bms.remnant.command.RemnantCommands;
import static org.mockito.Mockito.*;

class Completion {
    private final Commands commands = new Commands(RemnantCommands.INSTANCE::register);
    private final SuggestionContext context = mock(SuggestionContext.class);

    Completion() {
        var server = CommandTest.source.getServer();
        var permissions = CommandTest.source.permissions();
        when(context.server()).thenReturn(server);
        when(context.permissions()).thenReturn(permissions);
    }

    Suggestions suggest(String input) throws Exception {
        return commands.suggestionBox().parse(input, context).computeSuggestions().get();
    }
}
