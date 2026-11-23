package gunmayhem.net.messages;

/**
 * One link in the chain every client message is passed down. A link either
 * deals with the message itself - which ends its trip - or hands it to the
 * next link. A message that reaches the end without being dealt with is
 * ignored.
 *
 * <p>Some links do the work a message asks for (a jump, a join); others are
 * guards that stop it because it cannot mean anything right now (no type, no
 * match running, no character to move). Either way the decision is local to
 * the link, so the order of the chain is the whole policy, and changing the
 * policy means adding, removing or reordering links rather than editing a
 * switch.
 */
public abstract class MessageHandler {
    private MessageHandler next;

    /**
     * Put {@code next} after this link and return it, so a chain reads in
     * order: {@code a.then(b).then(c)}.
     */
    public final MessageHandler then(MessageHandler next) {
        this.next = next;
        return next;
    }

    /**
     * Deal with the message here or pass it on.
     *
     * @return the link that dealt with it, or null if it fell off the end
     */
    public final MessageHandler handle(IncomingMessage msg) {
        if (process(msg)) {
            return this;
        }
        return next == null ? null : next.handle(msg);
    }

    /**
     * This link's own decision.
     *
     * @return true if the message was dealt with here and goes no further
     */
    protected abstract boolean process(IncomingMessage msg);

    /** The link after this one, or null at the end of the chain. */
    public final MessageHandler next() {
        return next;
    }

    /** Short name for logs and the demo. */
    public String name() {
        return getClass().getSimpleName();
    }
}
