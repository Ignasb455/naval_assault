package gunmayhem.core.drops;

import gunmayhem.core.Bullet;
import gunmayhem.core.BulletSpec;
import gunmayhem.core.GameConfig;
import gunmayhem.core.Player;
import java.util.List;

/**
 * A 'ConcreteFlyweight', and the common-tier gun drop: a faster-firing
 * sidearm. Slower than the SMG, but a clear step up from the pistol.
 */
public final class SemiAutoPistol extends Weapon implements CommonDrop {
    /** Package-private: get the shared instance from {@link WeaponFactory}. */
    SemiAutoPistol() {
        name = "Semi-auto";
        cooldown = 0.11f;
        bulletSpeed = GameConfig.BULLET_SPEED * 1.1f;
        prototype = new Bullet(0, 0, 0, -1,
            new BulletSpec(GameConfig.SEMI_DAMAGE, GameConfig.KNOCKBACK_BASE * 0.95f,
                GameConfig.BULLET_COLOR_SEMI, "semi-auto"));
    }

    @Override
    public String kind() {
        return "gun";
    }

    @Override
    public void applyTo(Player player) {
        player.weapon = this;
    }

    @Override
    public List<Bullet> fire(Player owner) {
        return List.of(aimedShot(owner, 0f));
    }
}
