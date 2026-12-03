package gunmayhem.render.particles;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

/**
 * Flyweight factory: hands out the one shared {@link ParticleType} for each
 * {@link ParticleKind}. A type (and its sprite) is built the first time it is
 * asked for; every later request returns that same object.
 */
public final class ParticleFactory {
    private final Map<ParticleKind, ParticleType> types = new EnumMap<>(ParticleKind.class);

    public synchronized ParticleType getParticleType(ParticleKind kind) {
        if (!types.containsKey(kind)) {
            types.put(kind, create(kind));
        }
        return types.get(kind);
    }

    /** How many particle types have been built so far. */
    public synchronized int count() {
        return types.size();
    }

    /**
     * Build a brand-new type, sprite included. The factory calls this once per
     * kind; the demo calls it once per particle to show the cost of not sharing.
     */
    static SpriteParticleType create(ParticleKind kind) {
        return switch (kind) {
            case FLASH -> new SpriteParticleType(kind,
                SpriteParticleType.glow(22, new Color(255, 250, 210), new Color(255, 170, 40, 220)),
                0.09f, 0f, 0.80f, 1.4f);
            case SPARK -> new SpriteParticleType(kind,
                SpriteParticleType.glow(8, new Color(255, 255, 220), new Color(255, 190, 60, 230)),
                0.35f, 900f, 0.97f, 0.6f);
            case SMOKE -> new SpriteParticleType(kind,
                SpriteParticleType.glow(28, new Color(190, 192, 205, 170), new Color(120, 122, 135, 90)),
                0.90f, -40f, 0.90f, 2.2f);
            case FIRE -> new SpriteParticleType(kind,
                SpriteParticleType.glow(26, new Color(255, 236, 140), new Color(255, 90, 20, 210)),
                0.45f, -60f, 0.92f, 1.6f);
            case STAR -> new SpriteParticleType(kind,
                SpriteParticleType.star(18, new Color(255, 255, 255), new Color(255, 215, 80, 200)),
                0.60f, 60f, 0.94f, 0.5f);
        };
    }
}
