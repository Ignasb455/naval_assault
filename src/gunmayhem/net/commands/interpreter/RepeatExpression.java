package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.CommandGroup;
import java.util.ArrayList;
import java.util.List;

/**
 * Non-terminal: {@code repeat <n> <command>}. The inner expression is
 * interpreted n times, so every copy is a fresh command remembering its own
 * state, and the copies are wrapped in one group that a single undo takes back.
 */
public final class RepeatExpression implements Expression {
    private final int times;
    private final Expression body;

    public RepeatExpression(int times, Expression body) {
        this.times = times;
        this.body = body;
    }

    @Override
    public AdminCommand interpret(Context ctx) {
        List<AdminCommand> copies = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            copies.add(body.interpret(ctx));
        }
        return new CommandGroup("repeat " + times, copies);
    }

    @Override
    public String toString() {
        return "Repeat(" + times + ", " + body + ")";
    }
}
