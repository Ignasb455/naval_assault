package gunmayhem.net.messages;

/** Guard: a message without a string {@code type} means nothing, so it stops here. */
public final class MalformedMessageFilter extends MessageHandler {
    @Override
    protected boolean process(IncomingMessage msg) {
        return msg.type() == null;
    }
}
