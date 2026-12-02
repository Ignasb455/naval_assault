package gunmayhem.net.messages;

import gunmayhem.core.Player;

/**
 * {@code input}: which way the player is holding. Not gated by the server
 * state like the actions are - releasing a key must always register, or a
 * player could be left running after the match is decided.
 */
public final class MovementHandler extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        if (!"input".equals(msg.type())) {
            return false;
        }
        Player player = msg.player();
        player.wantLeft = Boolean.TRUE.equals(msg.body().get("left"));
        player.wantRight = Boolean.TRUE.equals(msg.body().get("right"));
        return true;
    }
}
