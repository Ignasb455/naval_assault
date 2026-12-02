package gunmayhem.core.drops;

import gunmayhem.core.Bullet;
import gunmayhem.core.BulletSpec;
import gunmayhem.core.GameConfig;
import gunmayhem.core.Player;
import java.util.List;

/**
 * A 'ConcreteFlyweight': the gun everybody starts (and respawns) with. It is
 * deliberately not a {@link Drop}: crates hand out something better.
 */
public final class Pistol extends Weapon {
    /** Package-private: get the shared instance from {@link WeaponFactory}. */
    Pistol() {
        name = "Pistol";
        cooldown = 0.18f;
        bulletSpeed = GameConfig.BULLET_SPEED;
        prototype = new Bullet(0, 0, 0, -1,
            new BulletSpec(GameConfig.PISTOL_DAMAGE, GameConfig.KNOCKBACK_BASE,
                GameConfig.BULLET_COLOR_PISTOL, "pistol"));
    }

    @Override
    public List<Bullet> fire(Player owner) {
        return List.of(aimedShot(owner, 0f));
    }
}
