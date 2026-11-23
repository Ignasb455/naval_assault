package gunmayhem.core.stages;

import gunmayhem.core.GameConfig;
import gunmayhem.core.Position;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator over the places a player may appear on a stage. There is no list
 * of spawn points anywhere: platforms offer them, a wide platform two and any
 * other one, and this walks platform by platform, place by place, working
 * each one out from where the platform is at the moment it is asked for.
 *
 * <p>It is cyclic. After the last place on the last platform it starts again
 * at the first, so a stage with five places still seats a sixth player and
 * {@link #hasNext()} only says false for a stage with no platforms at all.
 * Callers therefore take as many points as they need rather than looping
 * until it runs out.
 *
 * <p>Because nothing is computed ahead, a point taken after a moving platform
 * has travelled is on top of where that platform is now, not where it was
 * when the iterator was created.
 */
public final class SpawnPointIterator implements Iterator<Position> {
    /** A platform at least this wide starts two players side by side. */
    static final float TWO_PLAYER_WIDTH = 300f;

    /** How far above a platform a player appears, so they drop onto it. */
    static final float SPAWN_DROP = 24f;

    private final List<Platform> platforms;
    private int platform = 0; // index of the platform being offered from
    private int place = 1;    // 1-based place on that platform

    SpawnPointIterator(List<Platform> platforms) {
        this.platforms = platforms;
    }

    /** False only when the stage has no platforms, since the walk never ends otherwise. */
    @Override
    public boolean hasNext() {
        return !platforms.isEmpty();
    }

    /** The next place: the top-left corner of a player standing there. */
    @Override
    public Position next() {
        if (!hasNext()) {
            throw new NoSuchElementException("this stage has no platforms to spawn on");
        }
        Platform plat = platforms.get(platform);
        int count = placesOn(plat);
        float centre = plat.x() + plat.width() * place / (count + 1);
        Position point = new Position(
            centre - GameConfig.PLAYER_WIDTH / 2f,
            plat.y() - GameConfig.PLAYER_HEIGHT - SPAWN_DROP);
        advance(count);
        return point;
    }

    /** Move to the next place: along this platform, then on to the next, then back to the first. */
    private void advance(int placesOnCurrent) {
        place++;
        if (place > placesOnCurrent) {
            place = 1;
            platform = (platform + 1) % platforms.size();
        }
    }

    private static int placesOn(Platform plat) {
        return plat.width() >= TWO_PLAYER_WIDTH ? 2 : 1;
    }
}
