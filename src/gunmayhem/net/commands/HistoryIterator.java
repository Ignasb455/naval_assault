package gunmayhem.net.commands;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iterator over a {@link CommandHistory}: newest command first, following
 * each entry's link to the one run before it until there are none left.
 */
public final class HistoryIterator implements Iterator<AdminCommand> {
    private CommandHistory.Entry current;

    HistoryIterator(CommandHistory.Entry top) {
        this.current = top;
    }

    @Override
    public boolean hasNext() {
        return current != null;
    }

    @Override
    public AdminCommand next() {
        if (current == null) {
            throw new NoSuchElementException();
        }
        AdminCommand command = current.command();
        current = current.below();
        return command;
    }
}
