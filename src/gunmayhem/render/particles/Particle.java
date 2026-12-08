package gunmayhem.render.particles;

import java.awt.Graphics2D;

/**
 * One particle on screen: the context of the flyweight. It holds only what is
 * different for every particle (the extrinsic state: position, speed, age)
 * and a reference to its shared {@link ParticleType}, which it passes that
 * state to when it is drawn.
 */
public final class Particle {
    private final ParticleType type;
    private float x;
    private float y;
    private float vx;
    private float vy;
    private float age;

    Particle(ParticleType type, float x, float y, float vx, float vy) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    /** Move for {@code dt} seconds, using the type's gravity and drag. */
    void update(float dt) {
        float keep = (float) Math.pow(type.drag(), dt * 60f);
        vx *= keep;
        vy = vy * keep + type.gravity() * dt;
        x += vx * dt;
        y += vy * dt;
        age += dt;
    }

    boolean alive() {
        return age < type.lifetime();
    }

    void draw(Graphics2D g) {
        type.draw(g, x, y, age);
    }

    public ParticleType type() { return type; }
    public float x()           { return x; }
    public float y()           { return y; }
}
