package gunmayhem.net.commands.interpreter;

import gunmayhem.net.commands.AdminCommand;

/**
 * One node of a parsed admin console line. Interpreting it against a
 * {@link Context} turns it into the {@link AdminCommand} it stands for.
 *
 * <p>Terminal expressions ({@link GiveExpression}, {@link LivesExpression},
 * {@link CrateExpression}) are the single commands; non-terminal ones
 * ({@link RepeatExpression}, {@link SequenceExpression}) are built out of
 * other expressions.
 */
public interface Expression {

    /** The command this expression means in the current match. */
    AdminCommand interpret(Context ctx);
}
