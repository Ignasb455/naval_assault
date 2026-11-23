package gunmayhem.net.messages;

import gunmayhem.core.GameWorld;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.stages.ClassicStage;
import gunmayhem.net.ClientHandler;
import gunmayhem.net.GameServer;
import gunmayhem.net.Json;
import gunmayhem.net.state.LobbyState;
import gunmayhem.net.state.MatchOverState;
import gunmayhem.net.state.RunningState;
import gunmayhem.net.state.ServerState;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;

/**
 * Sends client messages down the server's chain and prints which link dealt
 * with each one. Run with {@code java -cp out gunmayhem.Main chain}.
 *
 * <p>The point to watch: the same message ends up at a different link
 * depending on the situation - a jump is done during a match, stopped by a
 * guard in the lobby, and swallowed once the match is decided - and nothing
 * outside the links decides which.
 */
public final class ChainDemo {
    private ChainDemo() { }

    public static void run() throws IOException {
        MessageHandler chain = MessageChain.standard();
        printChain(chain);

        // A real connection over loopback, because a join replies down it.
        try (ServerSocket listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
             Socket clientEnd = new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort());
             Socket serverEnd = listener.accept()) {
            ClientHandler slot0 = new ClientHandler(serverEnd, 0);
            ClientHandler slot7 = new ClientHandler(serverEnd, 7); // nobody plays slot 7

            GameServer server = new GameServer(0);
            GameWorld world = new GameWorld(
                List.of(new PlayerSpec(0, "Ignas"), new PlayerSpec(1, "Nedas")), new ClassicStage());
            ServerState lobby = new LobbyState(server);
            ServerState running = new RunningState(server, world);
            ServerState over = new MatchOverState(server, world);

            System.out.println();
            System.out.printf("%-12s %-6s %-46s %s%n", "state", "slot", "message", "dealt with by");
            send(chain, lobby, slot0, "{\"type\":\"join\",\"name\":\"Ignas\"}");
            send(chain, lobby, slot0, "{\"type\":\"jump\"}");
            send(chain, running, slot0, "{\"name\":\"no type at all\"}");
            send(chain, running, slot0, "{\"type\":\"input\",\"left\":true,\"right\":false}");
            send(chain, running, slot0, "{\"type\":\"jump\"}");
            send(chain, running, slot0, "{\"type\":\"shoot\"}");
            send(chain, running, slot7, "{\"type\":\"jump\"}");
            send(chain, running, slot0, "{\"type\":\"dance\"}");
            send(chain, over, slot0, "{\"type\":\"jump\"}");

            System.out.println();
            System.out.println("Ignas is holding left: " + world.playerById(0).wantLeft
                + ", bullets in flight: " + world.bullets().size());
        }
    }

    private static void printChain(MessageHandler first) {
        System.out.println("The chain every client message goes down:");
        int links = 0;
        for (MessageHandler link = first; link != null; link = link.next()) {
            System.out.println("  " + (++links) + ". " + link.name());
        }
        System.out.println("  (anything left over is ignored)");
    }

    private static void send(MessageHandler chain, ServerState state, ClientHandler client,
                             String json) {
        Map<String, Object> body = Json.parseObject(json);
        MessageHandler by = chain.handle(new IncomingMessage(client, body, state, 2));
        System.out.printf("%-12s %-6d %-46s %s%n", state.name(), client.playerId(), json,
            by == null ? "nobody - fell off the end" : by.name());
    }
}
