package gunmayhem.core.drops;

import gunmayhem.core.Bullet;
import gunmayhem.core.BulletSpec;
import gunmayhem.core.GameConfig;
import gunmayhem.core.Player;
import java.util.List;

/** A 'ConcreteFlyweight', and the uncommon-tier gun drop: one fast bullet, very short cooldown. */
public final class Smg extends Weapon implements UncommonDrop {
    /** Package-private: get the shared instance from {@link WeaponFactory}. */
    Smg() {
        name = "SMG";
        cooldown = 0.07f;
        bulletSpeed = GameConfig.BULLET_SPEED * 1.25f;
        prototype = new Bullet(0, 0, 0, -1,
            new BulletSpec(GameConfig.SMG_DAMAGE, GameConfig.KNOCKBACK_BASE * 0.8f,
                GameConfig.BULLET_COLOR_SMG, "smg"));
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
