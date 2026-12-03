package gunmayhem.render.particles;

import java.awt.Graphics2D;

/**
 * Flyweight: what every particle of one kind has in common. It is shared by
 * all particles of that kind, so it holds nothing that differs between them;
 * where a particle is and how old it is (the extrinsic state) is passed in.
 */
public interface ParticleType {

    /** Draw one particle of this type centred on {@code (x, y)}, {@code age} seconds after it appeared. */
    void draw(Graphics2D g, float x, float y, float age);

    ParticleKind kind();

    /** Seconds a particle of this type lives. */
    float lifetime();

    /** Downward acceleration in px/s² (negative rises). */
    float gravity();

    /** Fraction of its speed a particle keeps per 1/60 s. */
    float drag();
}
