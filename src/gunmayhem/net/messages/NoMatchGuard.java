package gunmayhem.net.messages;

/** Guard: in the lobby nobody has a character yet, so nothing past here applies. */
public final class NoMatchGuard extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        return msg.world() == null;
    }
}
