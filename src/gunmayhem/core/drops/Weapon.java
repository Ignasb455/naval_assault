package gunmayhem.core.drops;

import gunmayhem.core.Aabb;
import gunmayhem.core.Bullet;
import gunmayhem.core.GameConfig;
import gunmayhem.core.Player;
import java.util.List;

/**
 * The 'Flyweight' abstract class. A gun holds only its intrinsic state - what
 * is the same for everybody carrying it - so one instance per kind, handed out
 * by {@link WeaponFactory}, serves every player of a match.
 *
 * <p>The extrinsic state - which player is firing, where they stand and which
 * way they face - is passed in to {@link #fire(Player)} on every shot and
 * never stored here. How long until that player may fire again is counted in
 * {@link Player}, for the same reason.
 */
public abstract class Weapon {
    // Intrinsic state, set once by each concrete gun's constructor.
    protected String name;
    protected float cooldown;      // seconds between shots
    protected float bulletSpeed;
    protected Bullet prototype;    // the bullet every shot is cloned from

    public final String name() {
        return name;
    }

    public final float cooldown() {
        return cooldown;
    }

    /**
     * Bullets produced by one trigger pull. {@code owner} is the extrinsic
     * state: the shared gun learns who is holding it only for this call.
     */
    public abstract List<Bullet> fire(Player owner);

    /** Where a bullet leaves the barrel: just in front of the player. */
    protected final float muzzleX(Player owner) {
        Aabb b = owner.bounds();
        return owner.facing > 0
            ? b.right() + 2f
            : b.left() - GameConfig.BULLET_WIDTH - 2f;
    }

    protected final float muzzleY(Player owner) {
        return owner.bounds().centerY() - GameConfig.BULLET_HEIGHT / 2f;
    }

    /**
     * Clone the template and point it at whatever the owner is facing.
     * Everything else - damage, knockback, colour - comes from the template.
     */
    protected final Bullet aimedShot(Player owner, float yOffset) {
        Bullet clone = prototype.copy();
        clone.x = muzzleX(owner);
        clone.y = muzzleY(owner) + yOffset;
        clone.vx = bulletSpeed * owner.facing;
        clone.ownerId = owner.id;
        return clone;
    }
}
