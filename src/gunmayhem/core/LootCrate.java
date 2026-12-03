package gunmayhem.core;

import gunmayhem.core.drops.Drop;
import gunmayhem.core.arena.ArenaMediator;
import gunmayhem.core.stages.Platform;
import gunmayhem.core.visitor.Visitable;
import gunmayhem.core.visitor.WorldVisitor;

/**
 * A crate that falls from the sky, settles on the first platform it meets and
 * waits there. The player who touches it gets whatever {@link Drop} it holds.
 */
public final class LootCrate implements Visitable {
    public final Drop drop;

    public float x;
    public float y;
    public float vy;
    public boolean landed;
    public boolean alive = true;

    // The platform it settled on, so a moving one takes the crate with it.
    public Platform ground;

    /**
     * Mediator: the arena this object reports to. It never calls another
     * object of the match itself; set when it joins a match.
     */
    private ArenaMediator arena;

    public LootCrate(Drop drop, float x, float y) {
        this.drop = drop;
        this.x = x;
        this.y = y;
    }

    public Aabb bounds() {
        return new Aabb(x, y, GameConfig.CRATE_SIZE, GameConfig.CRATE_SIZE);
    }

    /** Fall until a platform stops us; {@link GameWorld} does the landing test. */
    public void update(float dt) {
        if (landed) {
            return;
        }
        vy += GameConfig.GRAVITY * dt;
        if (vy > GameConfig.CRATE_FALL_SPEED) {
            vy = GameConfig.CRATE_FALL_SPEED;
        }
        y += vy * dt;
    }

    /** Visitor: hand this crate to the visitor's method for crates. */
    @Override
    public void accept(WorldVisitor visitor) {
        visitor.visitCrate(this);
    }

    /** Report to {@code arena} from now on. */
    public void joinArena(ArenaMediator arena) {
        this.arena = arena;
    }

    /** {@code player} has walked into this crate; the arena hands out the drop. */
    public void touchedBy(Player player) {
        if (arena != null) {
            arena.crateTouched(this, player);
        }
    }
}
