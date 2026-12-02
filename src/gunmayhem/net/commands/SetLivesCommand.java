package gunmayhem.net.commands;

import gunmayhem.core.Player;

/** Set how many lives a player has left; undo restores the old count. */
public final class SetLivesCommand extends UndoableAdminCommand {
    private final Player player;
    private final int lives;
    private int previous;

    public SetLivesCommand(Player player, int lives) {
        this.player = player;
        this.lives = lives;
        check(); // reject a bad count as soon as it is typed, not only when it runs
    }

    @Override
    protected void check() {
        if (lives < 1) {
            throw new IllegalArgumentException("lives must be at least 1");
        }
    }

    @Override
    protected void rememberState() {
        previous = player.lives;
    }

    @Override
    protected void apply() {
        player.lives = lives;
    }

    @Override
    public boolean undo() {
        player.lives = previous;
        return true;
    }

    @Override
    public String describe() {
        return "lives " + player.name + " " + lives;
    }
}
