package gunmayhem.net.messages;

/** {@code restart}: the rematch key. What it does is up to the server state. */
public final class RestartHandler extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        if (!"restart".equals(msg.type())) {
            return false;
        }
        msg.state().onRestartRequested();
        return true;
    }
}
