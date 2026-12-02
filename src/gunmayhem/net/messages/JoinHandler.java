package gunmayhem.net.messages;

import gunmayhem.core.GameConfig;
import gunmayhem.net.ClientHandler;
import gunmayhem.net.Json;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * {@code join}: take the nickname the client chose and welcome them. Comes
 * before the match guards, because joining is the one thing a client does
 * while there is no match yet.
 */
public final class JoinHandler extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        if (!"join".equals(msg.type())) {
            return false;
        }
        ClientHandler client = msg.client();
        Object raw = msg.body().get("name");
        client.setName(raw instanceof String s ? s : null);
        client.send(welcomeJson(client));
        System.out.println("\"" + client.name() + "\" joined as slot " + client.playerId()
            + "  (" + msg.connectedClients() + "/" + GameConfig.MAX_PLAYERS + ")");
        return true;
    }

    private static String welcomeJson(ClientHandler client) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", "welcome");
        m.put("playerId", client.playerId());
        m.put("name", client.name());
        return Json.write(m);
    }
}
