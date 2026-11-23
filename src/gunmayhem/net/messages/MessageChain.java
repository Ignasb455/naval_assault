package gunmayhem.net.messages;

/** Assembles the chain the server passes every client message down. */
public final class MessageChain {
    private MessageChain() { }

    /**
     * The server's chain, first link first:
     * <ol>
     *   <li>{@link MalformedMessageFilter} - no type, nothing to do</li>
     *   <li>{@link JoinHandler} - the one message that works without a match</li>
     *   <li>{@link NoMatchGuard} - still in the lobby</li>
     *   <li>{@link NoPlayerGuard} - no character in this match</li>
     *   <li>{@link MovementHandler} - held direction</li>
     *   <li>{@link ActionHandler} - jump, drop, shoot</li>
     *   <li>{@link RestartHandler} - rematch</li>
     * </ol>
     * Anything still unhandled after the last link is an unknown type and is
     * ignored.
     */
    public static MessageHandler standard() {
        MessageHandler first = new MalformedMessageFilter();
        first.then(new JoinHandler())
            .then(new NoMatchGuard())
            .then(new NoPlayerGuard())
            .then(new MovementHandler())
            .then(new ActionHandler())
            .then(new RestartHandler());
        return first;
    }
}
