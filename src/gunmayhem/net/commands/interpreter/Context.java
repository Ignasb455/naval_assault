package gunmayhem.net.commands.interpreter;

import gunmayhem.core.GameWorld;
import gunmayhem.core.Player;
import gunmayhem.core.drops.Weapon;
import gunmayhem.core.drops.WeaponType;

/**
 * What the expressions need to know to become commands: the match they act
 * on, and how a typed word turns into a player, a weapon or a number.
 * A bad word is reported as an {@link IllegalArgumentException}, which the
 * console prints to the admin.
 */
public final class Context {
    private final GameWorld world;

    public Context(GameWorld world) {
        this.world = world;
    }

    public GameWorld world() {
        return world;
    }

    public Player player(String[] arg, int i) {
        Player p = world.playerById(number(arg, i));
        if (p == null) {
            throw new IllegalArgumentException("no player in slot " + arg[i]);
        }
        return p;
    }

    /** The match's shared gun of that name; an unknown name is reported to the admin. */
    public Weapon weapon(String[] arg, int i) {
        String name = i < arg.length ? arg[i] : "";
        return world.weapons().getWeapon(WeaponType.fromCommandName(name));
    }

    public int number(String[] arg, int i) {
        try {
            return Integer.parseInt(arg[i]);
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            throw new IllegalArgumentException("expected a number at position " + (i + 1));
        }
    }
}
