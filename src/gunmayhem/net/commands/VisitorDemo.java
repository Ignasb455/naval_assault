package gunmayhem.net.commands;

import gunmayhem.core.GameWorld;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.drops.WeaponType;
import gunmayhem.core.gamemodes.LastManStanding;
import gunmayhem.core.stages.DriftStage;
import java.util.List;

/**
 * Types the three visitor commands into the real admin console, the way an
 * admin would on a running server. Run with
 * {@code java -cp out gunmayhem.Main visitor}.
 *
 * <p>{@code stats}, {@code inspect} and {@code snapshot} are each one visitor
 * ({@link gunmayhem.core.visitor.MatchStatsVisitor},
 * {@link gunmayhem.core.visitor.InspectVisitor},
 * {@link gunmayhem.core.visitor.SvgExportVisitor}) sent over every player,
 * bullet, crate and platform of the match.
 */
public final class VisitorDemo {
    private VisitorDemo() { }

    public static void run() {
        GameWorld world = new GameWorld(
            List.of(new PlayerSpec(0, "Dovydas"), new PlayerSpec(1, "Nedas"),
                new PlayerSpec(2, "Ignas")),
            new DriftStage(), new LastManStanding());

        // A second and a half into a match: a crate has landed and shots are flying.
        world.dropCrate();
        for (int i = 0; i < 90; i++) {
            world.update(1f / 60f);
        }
        world.playerById(0).weapon = world.weapons().getWeapon(WeaponType.SHOTGUN);
        world.playerById(1).damage = 55f;
        world.fire(world.playerById(0));
        world.fire(world.playerById(2));

        AdminConsole console = new AdminConsole(System.out);
        for (String line : List.of("stats", "inspect", "snapshot")) {
            System.out.println("> " + line);
            console.submit(line);
            console.runPending(world);
            System.out.println();
        }
    }
}
