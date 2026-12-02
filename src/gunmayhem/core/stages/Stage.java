package gunmayhem.core.stages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Creator in the factory-method pattern, and the owner of what it creates. A
 * stage builds its platforms, keeps them for the length of a match, moves them
 * each tick and decides where a player may appear on them. The one thing it
 * leaves to its subclasses is which material a platform is made of.
 *
 * <p>Adding a stage therefore means adding one {@code Stage} subclass and, if
 * it needs a new surface, one {@link Platform} implementation. Nothing in
 * {@code GameWorld}, the server or the renderer has to change.
 *
 * <p>A stage holds live platform state (a moving platform's position), so one
 * instance belongs to exactly one match. Never reuse a stage across matches.
 */
public abstract class Stage {
    private List<Platform> platforms;

    /**
     * This stage's platforms, built on first use. Not in a constructor: that
     * would call the subclass's factory method before the subclass is set up.
     */
    public final List<Platform> platforms() {
        if (platforms == null) {
            List<Platform> built = new ArrayList<>();
            for (float[] r : layout()) {
                built.add(createPlatform(r[0], r[1], r[2], r[3]));
            }
            platforms = Collections.unmodifiableList(built);
        }
        return platforms;
    }

    /**
     * The factory method: one platform of this stage's material at the given
     * rectangle. The arguments say where it goes, never which class to build.
     */
    protected abstract Platform createPlatform(float x, float y, float width, float height);

    /** The rectangles making up this stage, each as {x, y, width, height}. */
    protected abstract float[][] layout();

    /** Stable identifier, used in logs and when picking a stage by name. */
    public abstract String id();

    /** Human-readable name for the server log. */
    public abstract String displayName();

    /** Advance every platform by one step. Call once per tick, before anything reads them. */
    public final void update(float dt) {
        for (Platform plat : platforms()) {
            plat.update(dt);
        }
    }

    /**
     * Tell every platform to remember where it is. Nothing comes back: each
     * one keeps its own snapshot, so there is no bundle for a caller to hold,
     * inspect, or swap for a different one.
     */
    public final void save() {
        for (Platform plat : platforms()) {
            plat.save();
        }
    }

    /** Tell every platform to go back to what it last remembered. */
    public final void restore() {
        for (Platform plat : platforms()) {
            plat.restore();
        }
    }

    /** How many platforms here actually travel, for the admin console's reply. */
    public final int movingPlatformCount() {
        int moving = 0;
        for (Platform plat : platforms()) {
            if (plat.travels()) {
                moving++;
            }
        }
        return moving;
    }

    /**
     * A fresh walk over this stage's spawn places, starting at the first.
     * Platforms offer places in layout order and a wide one offers two, so a
     * two-player match starts on the first (main) platform and a four-player
     * match spreads onto the next ones. The walk wraps around, so it never
     * runs out on a stage that has platforms, and each place is worked out
     * when it is taken, so it is on top of wherever its platform is by then.
     */
    public final SpawnPointIterator spawnPoints() {
        return new SpawnPointIterator(platforms());
    }
}
