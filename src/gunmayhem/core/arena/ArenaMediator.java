package gunmayhem.core.arena;

import gunmayhem.core.Bullet;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;

/**
 * Mediator for what happens when things in a match meet. A bullet, a crate
 * and a player never call each other: each one only reports to the arena that
 * something happened to it, and the arena decides what that means for the
 * others - who takes damage, who gets the loot, where a fallen player comes
 * back.
 *
 * <p>So a bullet does not know a player has a damage meter, a crate does not
 * know what its drop does to whoever opens it, and a player does not know
 * where the stage puts them back. Changing any of those rules changes the
 * mediator only.
 */
public interface ArenaMediator {

    /** {@code bullet} has run into {@code target}. */
    void bulletHit(Bullet bullet, Player target);

    /** {@code player} has walked into {@code crate}. */
    void crateTouched(LootCrate crate, Player player);

    /** {@code player} has left the arena - fallen off or been knocked out of it. */
    void playerFellOut(Player player);
}
