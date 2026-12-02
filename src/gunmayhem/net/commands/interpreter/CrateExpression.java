package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.SpawnCrateCommand;

/** Terminal: {@code crate}. */
public final class CrateExpression implements Expression {

    @Override
    public AdminCommand interpret(Context ctx) {
        return new SpawnCrateCommand(ctx.world());
    }

    @Override
    public String toString() {
        return "Crate";
    }
}
