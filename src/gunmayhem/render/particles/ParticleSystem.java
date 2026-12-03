package gunmayhem.render.particles;

import gunmayhem.core.GameConfig;
import gunmayhem.core.audio.Sound;
import gunmayhem.core.audio.SoundCue;
import gunmayhem.net.StateSnapshot;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The flyweight's client: keeps the particles on screen, moves and draws them,
 * and starts new bursts when something happens in the match. Every particle it
 * creates gets its type from the {@link ParticleFactory}, so a burst of a
 * hundred sparks shares one spark type and one sprite.
 *
 * <p>Purely visual and client-side: the server knows nothing about particles.
 * Events are read from consecutive snapshots: shots from the sound cues,
 * hits from a player's damage going up, knockouts from lives going down, and
 * pick-ups from a crate disappearing.
 *
 * <p>Snapshots arrive on the network thread and frames are drawn on the Swing
 * thread, so every public method is synchronized.
 */
public final class ParticleSystem {
    /** Upper bound on particles alive at once, so a long fight cannot grow without limit. */
    static final int MAX_PARTICLES = 4000;

    private final ParticleFactory factory;
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private StateSnapshot previous;

    public ParticleSystem() {
        this(new ParticleFactory());
    }

    public ParticleSystem(ParticleFactory factory) {
        this.factory = factory;
    }

    // ---- events from the match --------------------------------------------

    /** Compare a new snapshot with the one before it and start a burst for each event. */
    public synchronized void onSnapshot(StateSnapshot now) {
        for (SoundCue cue : now.sounds) {
            if (cue.sound() == Sound.GUNSHOT_GLOCK_18) {
                muzzleFlash(cue.x(), cue.y());
            }
        }
        if (previous != null) {
            playerEvents(previous, now);
            crateEvents(previous, now);
        }
        previous = now;
    }

    private void playerEvents(StateSnapshot before, StateSnapshot now) {
        Map<Integer, StateSnapshot.PlayerView> was = new HashMap<>();
        for (StateSnapshot.PlayerView p : before.players) {
            was.put(p.id, p);
        }
        for (StateSnapshot.PlayerView p : now.players) {
            StateSnapshot.PlayerView old = was.get(p.id);
            if (old == null) {
                continue;
            }
            if (p.lives < old.lives || (old.alive && !p.alive)) {
                // Knocked out: they have left the screen, so burst where they were last seen.
                knockout(clamp(centerX(old), 12f, GameConfig.WORLD_WIDTH - 12f),
                         clamp(centerY(old), 12f, GameConfig.WORLD_HEIGHT - 12f));
            } else if (p.alive && p.damage > old.damage) {
                hit(centerX(p), centerY(p));
            }
        }
    }

    private void crateEvents(StateSnapshot before, StateSnapshot now) {
        float half = GameConfig.CRATE_SIZE / 2f;
        for (StateSnapshot.CrateView c : before.crates) {
            boolean stillThere = false;
            for (StateSnapshot.CrateView d : now.crates) {
                if (Math.abs(c.x - d.x) < 40f && Math.abs(c.y - d.y) < 40f) {
                    stillThere = true;
                    break;
                }
            }
            if (!stillThere && !now.over) {
                pickup(c.x + half, c.y + half);
            }
        }
    }

    // ---- bursts --------------------------------------------------------------

    public synchronized void muzzleFlash(float x, float y) {
        burst(ParticleKind.FLASH, x, y, 3, 10f, 60f);
        burst(ParticleKind.SMOKE, x, y, 2, 10f, 40f);
    }

    public synchronized void hit(float x, float y) {
        burst(ParticleKind.SPARK, x, y, 14, 120f, 320f);
    }

    public synchronized void knockout(float x, float y) {
        burst(ParticleKind.FIRE, x, y, 30, 60f, 260f);
        burst(ParticleKind.SPARK, x, y, 30, 150f, 420f);
        burst(ParticleKind.SMOKE, x, y, 16, 20f, 120f);
    }

    public synchronized void pickup(float x, float y) {
        burst(ParticleKind.STAR, x, y, 12, 40f, 160f);
    }

    /** {@code count} particles of one kind flying out from {@code (x, y)} in random directions. */
    private void burst(ParticleKind kind, float x, float y, int count, float minSpeed, float maxSpeed) {
        ParticleType type = factory.getParticleType(kind);   // shared, never built per particle
        for (int i = 0; i < count && particles.size() < MAX_PARTICLES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = minSpeed + random.nextFloat() * (maxSpeed - minSpeed);
            particles.add(new Particle(type, x, y,
                (float) Math.cos(angle) * speed, (float) Math.sin(angle) * speed));
        }
    }

    // ---- per frame --------------------------------------------------------------

    /** Move every particle and drop the ones that have faded out. */
    public synchronized void update(float dt) {
        for (Particle p : particles) {
            p.update(dt);
        }
        particles.removeIf(p -> !p.alive());
    }

    public synchronized void draw(Graphics2D g) {
        for (Particle p : particles) {
            p.draw(g);
        }
    }

    public synchronized int count() {
        return particles.size();
    }

    /** Copy of the particles alive now, for the demo. */
    synchronized List<Particle> snapshot() {
        return new ArrayList<>(particles);
    }

    private static float centerX(StateSnapshot.PlayerView p) {
        return p.x + GameConfig.PLAYER_WIDTH / 2f;
    }

    private static float centerY(StateSnapshot.PlayerView p) {
        return p.y + GameConfig.PLAYER_HEIGHT / 2f;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
