package gunmayhem.render.particles;

/** The kinds of particle the game draws; the key the {@link ParticleFactory} shares types by. */
public enum ParticleKind {
    /** Bright, very short flash at the muzzle of a gun. */
    FLASH,
    /** Small hot spark that falls, from a bullet hitting a player. */
    SPARK,
    /** Grey puff that rises and spreads. */
    SMOKE,
    /** Orange fire of a knockout burst. */
    FIRE,
    /** Glittering star when a crate is picked up. */
    STAR
}
