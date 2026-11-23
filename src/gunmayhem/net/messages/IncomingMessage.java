package gunmayhem.net.messages;

import gunmayhem.core.GameWorld;
import gunmayhem.core.Player;
import gunmayhem.net.ClientHandler;
import gunmayhem.net.state.ServerState;
import java.util.Map;

/**
 * One message from a client, as it travels down the {@link MessageHandler}
 * chain, together with what a handler needs to act on it: who sent it, what
 * the server is doing, and how many clients are connected.
 *
 * @param client           who sent it, and where replies go
 * @param body             the parsed JSON object
 * @param state            the server's state when the message is handled
 * @param connectedClients how many clients are connected, for the join log
 */
public record IncomingMessage(ClientHandler client, Map<String, Object> body,
                              ServerState state, int connectedClients) {

    /** The message's {@code type}, or null if it has none or it is not a string. */
    public String type() {
        return body.get("type") instanceof String t ? t : null;
    }

    /** The match being played, or null in the lobby. */
    public GameWorld world() {
        return state.world();
    }

    /** The sender's character in the current match, or null if they have none. */
    public Player player() {
        GameWorld world = world();
        return world == null ? null : world.playerById(client.playerId());
    }
}
