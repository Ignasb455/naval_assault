package gunmayhem.core.arena;

import gunmayhem.core.GameWorld;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.drops.Smg;
import gunmayhem.core.drops.WeaponType;
import gunmayhem.core.events.MatchLog;
import gunmayhem.core.gamemodes.LastManStanding;
import gunmayhem.core.stages.ClassicStage;
import java.util.List;
import java.util.Locale;

/**
 * A short stretch of a real match, run without a window. Run with
 * {@code java -cp out gunmayhem.Main mediator}.
 *
 * <p>Lines starting with {@code mediator:} are what {@link CombatMediator}
 * changed. Lines without it are printed by {@link MatchLog}, an observer that
 * only hears about it afterwards.
 */
public final class MediatorDemo {
    private static final float STEP = 1f / 60f;

    private MediatorDemo() { }

    public static void run() {
        GameWorld world = new GameWorld(
            List.of(new PlayerSpec(0, "Dovydas"), new PlayerSpec(1, "Nedas")),
            new ClassicStage(), new LastManStanding());
        world.addObserver(new MatchLog(System.out));
        Player dovydas = world.playerById(0);
        Player nedas = world.playerById(1);
        run(world, 1f); // let both land

        System.out.println("1. Bullet -> mediator -> Player");
        dovydas.facing = nedas.x > dovydas.x ? 1 : -1;
        world.fire(dovydas);
        run(world, 1f);
        System.out.println(String.format(Locale.ROOT,
            "   mediator: Nedas damage %.0f%%, last hit by #%d", nedas.damage, nedas.lastHitBy));

        System.out.println();
        System.out.println("2. LootCrate -> mediator -> Player");
        world.crates().add(new LootCrate((Smg) world.weapons().getWeapon(WeaponType.SMG),
            dovydas.x, dovydas.y - 150));
        run(world, 1.5f);
        System.out.println("   mediator: Dovydas now holds " + dovydas.weapon.name()
            + ", crates left: " + world.crates().size());

        System.out.println();
        System.out.println("3. Player -> mediator -> Player (Dovydas keeps shooting until Nedas falls)");
        int livesBefore = nedas.lives;
        for (int i = 0; i < 60 * 30 && nedas.lives == livesBefore; i++) {
            dovydas.facing = nedas.x > dovydas.x ? 1 : -1;
            world.fire(dovydas);
            world.update(STEP);
        }
        System.out.println(String.format(Locale.ROOT,
            "   mediator: Nedas respawned at (%.0f, %.0f) with %.0f%% damage and %d lives",
            nedas.x, nedas.y, nedas.damage, nedas.lives));
        System.out.println("   Dovydas kills = " + dovydas.kills
            + " (counted by the KillTracker observer, not the mediator)");
    }

    private static void run(GameWorld world, float seconds) {
        for (int i = 0; i < Math.round(seconds / STEP); i++) {
            world.update(STEP);
        }
    }
}
