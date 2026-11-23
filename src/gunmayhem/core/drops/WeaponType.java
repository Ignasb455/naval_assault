package gunmayhem.core.drops;

/** The guns in the game: the keys {@link WeaponFactory} hands them out by. */
public enum WeaponType {
    PISTOL("pistol"),
    SEMI_AUTO("semi"),
    SMG("smg"),
    SHOTGUN("shotgun");

    private final String commandName;

    WeaponType(String commandName) {
        this.commandName = commandName;
    }

    /** What an admin types to mean this gun, e.g. {@code give 0 shotgun}. */
    public String commandName() {
        return commandName;
    }

    /**
     * The gun an admin typed.
     *
     * @throws IllegalArgumentException if {@code name} is not one of them
     */
    public static WeaponType fromCommandName(String name) {
        for (WeaponType type : values()) {
            if (type.commandName.equals(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException(
            "unknown weapon '" + name + "' (pistol, semi, smg, shotgun)");
    }
}
