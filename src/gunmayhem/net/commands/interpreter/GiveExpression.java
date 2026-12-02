package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.GiveWeaponCommand;
import java.util.Arrays;

/** Terminal: {@code give <slot> <weapon>}. */
public final class GiveExpression implements Expression {
    private final String[] words;

    public GiveExpression(String[] words) {
        this.words = words;
    }

    @Override
    public AdminCommand interpret(Context ctx) {
        return new GiveWeaponCommand(ctx.player(words, 1), ctx.weapon(words, 2));
    }

    @Override
    public String toString() {
        return "Give" + Arrays.toString(words);
    }
}
