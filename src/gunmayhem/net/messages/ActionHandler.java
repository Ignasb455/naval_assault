package gunmayhem.net.messages;

import gunmayhem.core.Player;

/**
 * {@code jump}, {@code drop} and {@code shoot}. Whether an action still counts
 * is the server state's call: once a match is decided they are taken here and
 * quietly do nothing, rather than travelling on down the chain.
 */
public final class ActionHandler extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        String type = msg.type();
        if (!type.equals("jump") && !type.equals("drop") && !type.equals("shoot")) {
            return false;
        }
        if (msg.state().acceptsPlayerActions()) {
            Player player = msg.player();
            switch (type) {
                case "jump" -> player.jump();
                case "drop" -> player.dropThrough();
                // The world tells its observers; SoundEffects queues the gunshot.
                default -> msg.world().fire(player);
            }
        }
        return true;
    }
}
