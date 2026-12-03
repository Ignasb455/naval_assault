package gunmayhem.core.arena;

import gunmayhem.core.Bullet;
import gunmayhem.core.GameWorld;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.Position;
import gunmayhem.core.events.GameObserver;
import java.util.Iterator;

/**
 * The match's concrete mediator: the one place that knows how a bullet, a
 * crate and a player affect each other.
 *
 * <p>Once it has decided what happened it tells the world's observers. That is
 * the line between the two patterns: the mediator <em>makes</em> things happen
 * between objects that know nothing of each other, the observers only
 * <em>hear</em> afterwards that they did.
 */
public final class CombatMediator implements ArenaMediator {
    private final GameWorld world;

    /** The stage's spawn walk; respawns carry on from where the match start left it. */
    private final Iterator<Position> spawns;

    public CombatMediator(GameWorld world, Iterator<Position> spawns) {
        this.world = world;
        this.spawns = spawns;
    }

    /** The target is knocked back by the bullet's spec and remembers who hit them. */
    @Override
    public void bulletHit(Bullet bullet, Player target) {
        if (!bullet.alive || !target.isAlive() || target.id == bullet.ownerId) {
            return;
        }
        target.lastHitBy = bullet.ownerId;
        target.takeHit(bullet.directionX(), bullet.spec);
        bullet.alive = false;
    }

    /** The drop goes to the player, the crate is gone, and everybody is told. */
    @Override
    public void crateTouched(LootCrate crate, Player player) {
        if (!crate.alive || !player.isAlive()) {
            return;
        }
        crate.drop.applyTo(player);
        crate.alive = false;
        for (GameObserver o : world.observers()) {
            o.onCratePicked(player, crate.drop);
        }
    }

    /**
     * The player loses a life and comes back at the next spawn place; whoever
     * hit them last gets the credit.
     */
    @Override
    public void playerFellOut(Player player) {
        // Read before the respawn, which forgets who hit them last.
        Player killer = player.lastHitBy >= 0 ? world.playerById(player.lastHitBy) : null;
        // The next place in the rotation, worked out now: the platform it sits
        // on may have moved since the match began.
        Position spawn = spawns.next();
        player.loseLifeAndRespawn(spawn.x(), spawn.y());
        for (GameObserver o : world.observers()) {
            o.onKnockout(player, killer);
        }
    }
}
