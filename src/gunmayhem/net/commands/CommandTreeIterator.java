package gunmayhem.net.commands;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator over a tree of admin commands: the command it starts from, then
 * everything under it, depth-first and in the order the group would run them.
 * A plain command is a tree of one.
 *
 * <p>A tree has no order of its own to walk in, so this keeps the commands
 * still to visit on a stack. Taking one off pushes its children, last child
 * first, so the first child is the next to come out. Each command comes with
 * how deep it sits, which is all a caller needs to draw the tree.
 */
public final class CommandTreeIterator implements Iterator<CommandTreeIterator.Node> {

    /** One command in the tree, and how many groups it sits inside. */
    public record Node(AdminCommand command, int depth) { }

    private final Deque<Node> pending = new ArrayDeque<>();

    public CommandTreeIterator(AdminCommand root) {
        pending.push(new Node(root, 0));
    }

    @Override
    public boolean hasNext() {
        return !pending.isEmpty();
    }

    @Override
    public Node next() {
        if (pending.isEmpty()) {
            throw new NoSuchElementException();
        }
        Node current = pending.pop();
        // The one place that needs to know a group has children.
        if (current.command() instanceof CommandGroup group) {
            List<AdminCommand> children = group.children();
            for (int i = children.size() - 1; i >= 0; i--) {
                pending.push(new Node(children.get(i), current.depth() + 1));
            }
        }
        return current;
    }
}
