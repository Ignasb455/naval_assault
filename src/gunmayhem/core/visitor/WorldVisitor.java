package gunmayhem.core.visitor;

import gunmayhem.core.Bullet;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.stages.Platform;

/**
 * Something done to every object in a match without adding a method for it to
 * each object's class. The world holds four unrelated kinds of thing - players,
 * bullets, crates and platforms - and an operation over all of them (counting,
 * describing, drawing) lives in one visitor class instead of being spread over
 * four.
 *
 * <p>Each object calls back the method for its own type from
 * {@link Visitable#accept}, so the visitor never asks "what are you?" with
 * {@code instanceof}: that is the double dispatch the pattern is built on.
 */
public interface WorldVisitor {
    void visitPlayer(Player player);

    void visitBullet(Bullet bullet);

    void visitCrate(LootCrate crate);

    void visitPlatform(Platform platform);
}
