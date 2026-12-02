package gunmayhem.net.commands;

import gunmayhem.core.GameWorld;
import gunmayhem.core.Player;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.drops.WeaponType;
import gunmayhem.core.gamemodes.LastManStanding;
import gunmayhem.core.stages.ClassicStage;
import java.util.List;

/**
 * Runs the admin commands through their shared template,
 * {@link UndoableAdminCommand#execute()}. Run with
 * {@code java -cp out gunmayhem.Main template}.
 *
 * <p>The point to watch: every command goes check -> remember -> apply in
 * that order, because the order is fixed in the base class. The commands
 * only say what each step does.
 */
public final class TemplateMethodDemo {
    private TemplateMethodDemo() { }

    public static void run() {
        GameWorld world = new GameWorld(
            List.of(new PlayerSpec(0, "Ignas"), new PlayerSpec(1, "Nedas")),
            new ClassicStage(), new LastManStanding());
        Player ignas = world.playerById(0);

        System.out.println("=== 1. The step order, printed by a command that announces each step ===");
        new TracedCommand().execute();

        System.out.println();
        System.out.println("=== 2. The real commands, same template ===");
        System.out.println("before:  " + describe(ignas) + " | crates=" + world.crates().size());
        List<AdminCommand> commands = List.of(
            new GiveWeaponCommand(ignas, world.weapons().getWeapon(WeaponType.SMG)),
            new SetLivesCommand(ignas, 7),
            new SpawnCrateCommand(world));
        for (AdminCommand command : commands) {
            command.execute();
            System.out.println("  ran " + command.describe());
        }
        System.out.println("after:   " + describe(ignas) + " | crates=" + world.crates().size());

        // rememberState() ran before apply(), so undo has the old values.
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
        world.update(1f / 60f); // the world drops crates marked dead on its next step
        System.out.println("undone:  " + describe(ignas) + " | crates=" + world.crates().size());

        System.out.println();
        System.out.println("=== 3. check() stops a bad command before anything changes ===");
        try {
            new SetLivesCommand(ignas, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("  refused: " + e.getMessage());
        }
        System.out.println("  still:   " + describe(ignas));
    }

    private static String describe(Player player) {
        return player.name + " " + player.weapon.name() + "/" + player.lives + " lives";
    }

    /** Changes nothing; only prints which step the template is on. */
    private static final class TracedCommand extends UndoableAdminCommand {
        @Override
        protected void check() {
            System.out.println("  1. check()");
        }

        @Override
        protected void rememberState() {
            System.out.println("  2. rememberState()");
        }

        @Override
        protected void apply() {
            System.out.println("  3. apply()");
        }

        @Override
        public boolean undo() {
            return true;
        }

        @Override
        public String describe() {
            return "traced";
        }
    }
}
