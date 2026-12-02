package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.SetLivesCommand;
import java.util.Arrays;

/** Terminal: {@code lives <slot> <n>}. */
public final class LivesExpression implements Expression {
    private final String[] words;

    public LivesExpression(String[] words) {
        this.words = words;
    }

    @Override
    public AdminCommand interpret(Context ctx) {
        return new SetLivesCommand(ctx.player(words, 1), ctx.number(words, 2));
    }

    @Override
    public String toString() {
        return "Lives" + Arrays.toString(words);
    }
}
