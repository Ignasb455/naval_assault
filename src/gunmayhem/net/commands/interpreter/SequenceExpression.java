package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.CommandGroup;
import java.util.ArrayList;
import java.util.List;

/**
 * Non-terminal: {@code a ; b ; ...}. Every part is interpreted before any of
 * them runs, so a mistake in the last part stops the whole line, and the
 * parts run in order as one group that a single undo takes back.
 */
public final class SequenceExpression implements Expression {
    private final List<Expression> parts;

    public SequenceExpression(List<Expression> parts) {
        this.parts = List.copyOf(parts);
    }

    @Override
    public AdminCommand interpret(Context ctx) {
        List<AdminCommand> commands = new ArrayList<>();
        for (Expression part : parts) {
            commands.add(part.interpret(ctx));
        }
        return new CommandGroup("sequence", commands);
    }

    @Override
    public String toString() {
        return "Sequence" + parts;
    }
}
