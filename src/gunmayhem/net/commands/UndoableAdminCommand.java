package gunmayhem.net.commands;

/**
 * Base for the one-line admin commands. {@link #execute()} is the template
 * method: it always runs the same three steps in the same order, and the
 * concrete command only fills in what each step does.
 * <ol>
 *   <li>{@link #check()} - refuse a change that cannot be made (optional)</li>
 *   <li>{@link #rememberState()} - keep what is about to be replaced, for undo</li>
 *   <li>{@link #apply()} - make the change</li>
 * </ol>
 * Because the order lives here, no command can change the world before it
 * has saved what undo needs.
 */
public abstract class UndoableAdminCommand implements AdminCommand {

    @Override
    public final void execute() {
        check();
        rememberState();
        apply();
    }

    /**
     * Hook: throw {@link IllegalArgumentException} if the command cannot run.
     * Most commands have nothing to check, so the default does nothing.
     */
    protected void check() { }

    /** Save whatever {@link #apply()} is about to overwrite. */
    protected abstract void rememberState();

    /** Make the change. */
    protected abstract void apply();
}
