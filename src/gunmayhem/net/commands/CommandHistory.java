package gunmayhem.net.commands;

import java.util.Iterator;

/**
 * Runs commands and remembers them, newest first, so they can be undone.
 *
 * <p>Only the newest command is ever taken off, so the history is a stack,
 * kept as a chain of entries each linking to the one below it. Running a
 * command puts a new entry on top; undoing takes the top one off. Walking it
 * is {@link HistoryIterator}'s job.
 */
public final class CommandHistory implements Iterable<AdminCommand> {

    /** One remembered command, and the entry for the command run before it. */
    record Entry(AdminCommand command, Entry below) { }

    private Entry top; // newest, or null when empty
    private int size;

    /** What {@link #undo()} took off the history and whether it could revert it. */
    public record Undone(AdminCommand command, boolean reverted) { }

    public void run(AdminCommand command) {
        command.execute();
        top = new Entry(command, top);
        size++;
    }

    /** Take back the newest command, or return null if the history is empty. */
    public Undone undo() {
        if (top == null) {
            return null;
        }
        AdminCommand last = top.command();
        top = top.below();
        size--;
        return new Undone(last, last.undo());
    }

    /** The commands still undoable, newest first. */
    @Override
    public Iterator<AdminCommand> iterator() {
        return new HistoryIterator(top);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public void clear() {
        top = null;
        size = 0;
    }
}
