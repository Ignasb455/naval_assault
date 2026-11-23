package gunmayhem.net.messages;

/** Guard: this client's slot has nothing to drive in the current match. */
public final class NoPlayerGuard extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        return msg.player() == null;
    }
}
