package gunmayhem.core.drops;

/**
 * Concrete factory 1: the crate holds a weapon. The guns themselves come from
 * the match's {@link WeaponFactory}, so a crate shares its gun with every
 * other crate and player that has one of the same kind.
 */
public final class GunDropFactory implements DropFactory {
    private final WeaponFactory weapons;

    public GunDropFactory(WeaponFactory weapons) {
        this.weapons = weapons;
    }

    @Override
    public CommonDrop createCommon() {
        return (SemiAutoPistol) weapons.getWeapon(WeaponType.SEMI_AUTO);
    }

    @Override
    public UncommonDrop createUncommon() {
        return (Smg) weapons.getWeapon(WeaponType.SMG);
    }

    @Override
    public RareDrop createRare() {
        return (Shotgun) weapons.getWeapon(WeaponType.SHOTGUN);
    }

    @Override
    public String kind() {
        return "gun";
    }
}
