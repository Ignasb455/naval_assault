package gunmayhem.core.stages;

import gunmayhem.core.Position;
import java.util.Locale;

/**
 * Walks the spawn places of two stages. Run with
 * {@code java -cp out gunmayhem.Main iterator}.
 *
 * <p>Two things to watch: the walk wraps back to the first place instead of
 * running out, and on a stage whose platforms move, each place is worked out
 * when it is asked for, so it follows the platform.
 */
public final class IteratorDemo {
    private static final float STEP = 1f / 60f;

    private IteratorDemo() { }

    public static void run() {
        Stage classic = new ClassicStage();
        System.out.println("Classic: the wide main platform offers two places, each ledge one.");
        SpawnPointIterator places = classic.spawnPoints();
        for (int i = 0; i < 7; i++) {
            Position p = places.next();
            String note = i == 5 ? "   <- back to the first place: the walk wrapped" : "";
            System.out.println("  next() #" + (i + 1) + "  " + format(p) + note);
        }

        System.out.println();
        System.out.println("Drift: every platform moves, and a place is computed when asked for.");
        Stage drift = new DriftStage();
        Position early = drift.spawnPoints().next();
        tick(drift, 1.5f);
        Position later = drift.spawnPoints().next();
        System.out.println("  first place now          " + format(early));
        System.out.println("  first place 1.5s later   " + format(later)
            + "   <- moved with its platform");

        System.out.println();
        System.out.println("A stage without platforms has nowhere to spawn:");
        SpawnPointIterator none = new SpawnPointIterator(java.util.List.of());
        System.out.println("  hasNext() = " + none.hasNext());
    }

    private static void tick(Stage stage, float seconds) {
        for (int i = 0; i < Math.round(seconds / STEP); i++) {
            stage.update(STEP);
        }
    }

    private static String format(Position p) {
        return String.format(Locale.ROOT, "(x=%7.2f, y=%7.2f)", p.x(), p.y());
    }
}
