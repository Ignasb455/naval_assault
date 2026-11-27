package gunmayhem.net.commands;

import gunmayhem.core.GameWorld;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.Position;
import gunmayhem.core.drops.WeaponType;
import gunmayhem.core.stages.ClassicStage;
import gunmayhem.core.stages.DriftStage;
import gunmayhem.core.stages.Stage;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Walks three different data structures through the same interface,
 * {@link java.util.Iterator}. Run with {@code java -cp out gunmayhem.Main iterator}.
 *
 * <ol>
 *   <li>spawn places - a list of platforms offering one or two places each,
 *       walked in a circle ({@link gunmayhem.core.stages.SpawnPointIterator})</li>
 *   <li>a command group - a tree, walked depth-first ({@link CommandTreeIterator})</li>
 *   <li>the command history - a linked stack, walked newest first ({@link HistoryIterator})</li>
 * </ol>
 *
 * <p>Every loop below asks only {@code hasNext()} and {@code next()}; none of
 * them knows how the elements are stored.
 */
public final class IteratorDemo {
    private static final float STEP = 1f / 60f;

    private IteratorDemo() { }

    public static void run() {
        spawnPoints();
        System.out.println();
        commandTree();
        System.out.println();
        history();
    }

    // ---- 1. List of platforms, cyclic ---------------------------------------

    private static void spawnPoints() {
        System.out.println("=== 1. Spawn places: platforms offering 1-2 places each, walked in a circle ===");
        Stage classic = new ClassicStage();
        Iterator<Position> places = classic.spawnPoints();
        for (int i = 0; i < 7 && places.hasNext(); i++) {
            Position p = places.next();
            String note = i == 5 ? "   <- back to the first place: the walk wrapped" : "";
            System.out.println("  next() #" + (i + 1) + "  " + format(p) + note);
        }

        Stage drift = new DriftStage();
        Position early = drift.spawnPoints().next();
        for (int i = 0; i < Math.round(1.5f / STEP); i++) {
            drift.update(STEP);
        }
        Position later = drift.spawnPoints().next();
        System.out.println("  Drift, first place now        " + format(early));
        System.out.println("  Drift, first place 1.5s later " + format(later)
            + "   <- worked out when asked for");
    }

    // ---- 2. Tree, depth-first -----------------------------------------------

    private static void commandTree() {
        System.out.println("=== 2. A command group: a tree, walked depth-first ===");
        GameWorld world = world();
        CommandGroup scenario = scenario(world);
        Iterator<CommandTreeIterator.Node> nodes = scenario.iterator();
        int leaves = 0;
        while (nodes.hasNext()) {
            CommandTreeIterator.Node node = nodes.next();
            System.out.println("  depth " + node.depth() + "  " + "  ".repeat(node.depth())
                + node.command().describe());
            if (!(node.command() instanceof CommandGroup)) {
                leaves++;
            }
        }
        System.out.println("  " + leaves + " commands actually change the match, though the"
            + " top group only has " + scenario.children().size() + " children.");
    }

    // ---- 3. Linked stack, newest first --------------------------------------

    private static void history() {
        System.out.println("=== 3. The command history: a linked stack, walked newest first ===");
        GameWorld world = world();
        CommandHistory history = new CommandHistory();
        history.run(new SetLivesCommand(world.playerById(0), 9));
        history.run(scenario(world));
        history.run(new SpawnCrateCommand(world));

        Iterator<AdminCommand> entries = history.iterator();
        int position = 1;
        while (entries.hasNext()) {
            System.out.println("  " + (position++) + ". " + entries.next().describe());
        }
        history.undo();
        System.out.println("  after one undo, the walk starts at: "
            + history.iterator().next().describe());
    }

    // ---- helpers ------------------------------------------------------------

    private static GameWorld world() {
        return new GameWorld(
            List.of(new PlayerSpec(0, "Ignas"), new PlayerSpec(1, "Nedas")), new ClassicStage());
    }

    /** A group with a group inside it, as the console records it. */
    private static CommandGroup scenario(GameWorld world) {
        CommandGroup duel = new CommandGroup("duel", List.of(
            new GiveWeaponCommand(world.playerById(0), world.weapons().getWeapon(WeaponType.SHOTGUN)),
            new GiveWeaponCommand(world.playerById(1), world.weapons().getWeapon(WeaponType.SHOTGUN))));
        return new CommandGroup("tournament", List.of(
            duel,
            new SetLivesCommand(world.playerById(0), 5),
            new SetLivesCommand(world.playerById(1), 5)));
    }

    private static String format(Position p) {
        return String.format(Locale.ROOT, "(x=%7.2f, y=%7.2f)", p.x(), p.y());
    }
}
