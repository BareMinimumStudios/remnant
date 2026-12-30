import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import net.bms.remnant.api.PlayerLedger;
import net.bms.remnant.cache.LedgerCache;
import net.bms.remnant.command.RemnantCommands;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.SavedDataStorage;
import java.util.List;
import java.util.UUID;
import static org.mockito.Mockito.*;

public class CommandTest {
    record Score(int points) {}
    static final CommandDispatcher<CommandSourceStack> commands = new CommandDispatcher<>();
    static CommandSourceStack source;
    static Completion completion;

    static ServerPlayer player(String name, String id) {
        var player = mock(ServerPlayer.class);
        var uuid = UUID.fromString(id);
        when(player.getGameProfile()).thenReturn(new GameProfile(uuid, name));
        when(player.getUUID()).thenReturn(uuid);
        return player;
    }

    static void expect(String input, String... values) throws Exception {
        var result = completion.suggest("remnant " + input);
        var actual = result.getList().stream().map(s -> s.getText()).sorted().toList();
        if (!actual.equals(List.of(values))) throw new AssertionError(input + " -> " + actual);
    }

    public static void main(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var server = mock(MinecraftServer.class);
        var level = mock(ServerLevel.class);
        var data = mock(SavedDataStorage.class);
        var players = mock(PlayerList.class);
        var cache = new LedgerCache();
        when(server.overworld()).thenReturn(level);
        when(level.getDataStorage()).thenReturn(data);
        doReturn(cache).when(data).computeIfAbsent(any());
        when(server.getPlayerList()).thenReturn(players);
        String alice = "11111111-1111-1111-1111-111111111111";
        String bob = "22222222-2222-2222-2222-222222222222";
        var online = player("Alice", alice);
        when(players.getPlayers()).thenReturn(List.of(online));
        PlayerLedger.register(Identifier.parse("test:score"), Codec.INT.xmap(Score::new, Score::points), p -> new Score(1));
        cache.cache(player("Bob", bob));
        source = mock(CommandSourceStack.class);
        when(source.getServer()).thenReturn(server);
        RemnantCommands.INSTANCE.register(commands);
        var root = commands.getRoot().getChild("remnant");
        when(source.permissions()).thenReturn(PermissionSet.NO_PERMISSIONS);
        if (root.canUse(source)) throw new AssertionError("Unprivileged access");
        when(source.permissions()).thenReturn(PermissionSet.ALL_PERMISSIONS);
        if (!root.canUse(source)) throw new AssertionError("Admin access");
        completion = new Completion();
        expect("", "clear", "get", "keys", "list", "players", "remove");
        for (String op : List.of("get", "remove", "clear", "list")) {
            expect(op + " name ", "Alice", "Bob");
            expect(op + " name aL", "Alice");
            expect(op + " name z");
            expect(op + " uuid 22", bob);
            expect(op + " uuid 11", alice);
            if (op.equals("get") || op.equals("remove")) {
                expect(op + " name Bob sc", "test:score");
                expect(op + " uuid " + alice + " test:s", "test:score");
            }
        }
        System.out.println("Command registration and suggestions passed");
    }
}
