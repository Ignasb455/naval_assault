package gunmayhem.core.drops;

import java.util.EnumMap;
import java.util.Map;

/**
 * The 'FlyweightFactory' class. Hands out guns by {@link WeaponType}, building each kind
 * the first time it is asked for (lazy initialisation) and returning that same
 * instance every time after. A match owns one factory, so however many
 * respawns, crates and admin {@code give}s it has, it never holds more than
 * four gun objects.
 */
public final class WeaponFactory {
    private final Map<WeaponType, Weapon> weapons = new EnumMap<>(WeaponType.class);

    /** The shared gun of this type, built the first time it is asked for. */
    public Weapon getWeapon(WeaponType key) {
        // Uses "lazy initialization"
        Weapon weapon;
        if (weapons.containsKey(key)) {
            weapon = weapons.get(key);
        } else {
            // No default: the compiler checks every type is covered.
            weapon = switch (key) {
                case PISTOL -> new Pistol();
                case SEMI_AUTO -> new SemiAutoPistol();
                case SMG -> new Smg();
                case SHOTGUN -> new Shotgun();
            };
            weapons.put(key, weapon);
        }
        return weapon;
    }

    /** How many gun objects this factory has built, however often it handed them out. */
    public int count() {
        return weapons.size();
    }
}
