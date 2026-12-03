package gunmayhem.render.particles;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shows the particle flyweight at work and measures what it saves. Run with
 * {@code java -cp out gunmayhem.Main flyweight}.
 *
 * <p>Part 1 plays a busy moment of a match through the real
 * {@link ParticleSystem}: a knockout, four players shooting, a few hits and a
 * crate pick-up. Hundreds of particles end up on screen, each with its own
 * position and speed, but they share one {@link ParticleType} per kind.
 *
 * <p>Part 2 measures it. Without the pattern every particle would carry its
 * own type, sprite included: a few KB of pixels drawn from scratch for each
 * one. With it, a particle is its position, speed and age plus a reference to
 * the shared type. Both ways create the same particles and keep them all (as
 * they stay on screen), so the heap shows what the particles take.
 */
public final class ParticleFlyweightDemo {
    private static final int[] COUNTS = { 500, 5_000, 20_000 };
    private static final int TIMING_RUNS = 5;
    private static final ParticleKind[] KINDS = ParticleKind.values();
    private static final MemoryMXBean MEMORY = ManagementFactory.getMemoryMXBean();

    private ParticleFlyweightDemo() { }

    /** One way of getting the type for the {@code i}-th particle. */
    private interface Source {
        ParticleType type(int i);
    }

    /** Without the pattern: every particle builds its own type and sprite. */
    private static final Source WITHOUT = i -> ParticleFactory.create(KINDS[i % KINDS.length]);

    /** With the pattern: one factory, asked every time. */
    private static final ParticleFactory FACTORY = new ParticleFactory();
    private static final Source WITH = i -> FACTORY.getParticleType(KINDS[i % KINDS.length]);

    public static void run() {
        showSharing();
        System.out.println();
        measure();
    }

    // ---- Part 1: a busy moment of a match -------------------------------------

    private static void showSharing() {
        System.out.println("=== Part 1: one busy moment of a match ===");
        ParticleFactory factory = new ParticleFactory();
        ParticleSystem system = new ParticleSystem(factory);

        system.knockout(30f, 300f);                       // someone flew off the left edge
        float[] guns = { 180f, 420f, 610f, 830f };
        for (int shot = 0; shot < 6; shot++) {             // four players, six shots each
            for (float x : guns) {
                system.muzzleFlash(x, 250f + shot);
            }
        }
        system.hit(450f, 260f);
        system.hit(640f, 255f);
        system.hit(460f, 262f);
        system.pickup(700f, 400f);
        system.update(0.05f);                              // a few frames in: they have spread out

        List<Particle> alive = system.snapshot();
        Map<ParticleKind, Integer> perKind = new EnumMap<>(ParticleKind.class);
        Map<ParticleKind, IdentityHashMap<ParticleType, Boolean>> typesPerKind = new EnumMap<>(ParticleKind.class);
        for (Particle p : alive) {
            ParticleKind k = p.type().kind();
            perKind.merge(k, 1, Integer::sum);
            typesPerKind.computeIfAbsent(k, x -> new IdentityHashMap<>()).put(p.type(), Boolean.TRUE);
        }

        System.out.printf(Locale.ROOT, "%-7s %10s %13s  %s%n", "kind", "particles", "type objects", "shared type");
        for (ParticleKind k : perKind.keySet()) {
            ParticleType t = factory.getParticleType(k);
            System.out.printf(Locale.ROOT, "%-7s %10d %13d  @%x%n", k, perKind.get(k),
                typesPerKind.get(k).size(), System.identityHashCode(t));
        }

        System.out.println();
        System.out.println("A few of the sparks - different position, same type object:");
        int shown = 0;
        for (Particle p : alive) {
            if (p.type().kind() == ParticleKind.SPARK && shown++ < 4) {
                System.out.printf(Locale.ROOT, "  spark at (%6.1f, %6.1f)  type @%x%n",
                    p.x(), p.y(), System.identityHashCode(p.type()));
            }
        }
        System.out.println(alive.size() + " particles on screen, " + factory.count()
            + " particle types (and sprites) in memory.");
    }

    // ---- Part 2: measurements -------------------------------------------------

    private static void measure() {
        System.out.println("=== Part 2: memory and time ===");
        System.out.println("Creating N particles (flash, spark, smoke, fire, star in turn) and keeping them all.");
        System.out.println("'own type' gives each particle its own type and sprite; 'flyweight' asks a ParticleFactory.");
        System.out.println();

        // Let the JIT compile both paths before anything is timed.
        for (int i = 0; i < 3; i++) {
            fill(WITHOUT, 2_000);
            fill(WITH, 2_000);
        }

        System.out.printf(Locale.ROOT, "%-8s %-10s %12s %12s %13s %16s%n",
            "N", "way", "type objects", "heap used", "per particle", "time (median)");
        for (int n : COUNTS) {
            row(n, "own type", WITHOUT);
            row(n, "flyweight", WITH);
            System.out.println();
        }

        int spriteBytes = 0;
        for (ParticleKind k : KINDS) {
            spriteBytes += ((SpriteParticleType) FACTORY.getParticleType(k)).spriteBytes();
        }
        System.out.println("type objects: distinct ParticleType objects among the N particles.");
        System.out.println("heap used:    live heap with the N particles in place, minus the same before.");
        System.out.println("time:         median of " + TIMING_RUNS + " runs of creating all N.");
        System.out.println();
        System.out.println("The factory built " + FACTORY.count() + " types; their sprites hold "
            + bytes(spriteBytes) + " of pixels in total, however many particles share them.");
        System.out.println("In a match a knockout plus four guns firing puts a few hundred particles on screen");
        System.out.println("at once (Part 1); the larger N show how the difference grows with the effects.");
    }

    private static void row(int n, String label, Source source) {
        long memory = memoryOf(source, n);
        long time = medianNanos(source, n);
        Particle[] kept = fill(source, n);
        System.out.printf(Locale.ROOT, "%-8s %-10s %12d %12s %13s %13.2f ms%n",
            String.format(Locale.ROOT, "%,d", n), label, distinct(kept),
            bytes(memory), bytes(memory / n), time / 1e6);
    }

    /** Create {@code n} particles and keep every one. */
    private static Particle[] fill(Source source, int n) {
        Particle[] kept = new Particle[n];
        for (int i = 0; i < n; i++) {
            kept[i] = new Particle(source.type(i), i % 960, i % 600, 50f, -50f);
        }
        return kept;
    }

    /** Live heap the particles account for: after minus before, with the array already allocated. */
    private static long memoryOf(Source source, int n) {
        Particle[] kept = new Particle[n];
        long before = settledHeap();
        for (int i = 0; i < n; i++) {
            kept[i] = new Particle(source.type(i), i % 960, i % 600, 50f, -50f);
        }
        long after = settledHeap();
        if (kept[n - 1] == null) {     // keep the array reachable until after the second measurement
            throw new IllegalStateException();
        }
        return Math.max(0, after - before);
    }

    private static long medianNanos(Source source, int n) {
        long[] runs = new long[TIMING_RUNS];
        for (int r = 0; r < TIMING_RUNS; r++) {
            long start = System.nanoTime();
            Particle[] kept = fill(source, n);
            runs[r] = System.nanoTime() - start;
            if (kept[n - 1] == null) {
                throw new IllegalStateException();
            }
        }
        Arrays.sort(runs);
        return runs[TIMING_RUNS / 2];
    }

    /** Heap in use once garbage has been collected; asked a few times so the number settles. */
    private static long settledHeap() {
        long used = Long.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            System.gc();
            try {
                Thread.sleep(40);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            used = Math.min(used, MEMORY.getHeapMemoryUsage().getUsed());
        }
        return used;
    }

    private static int distinct(Particle[] particles) {
        IdentityHashMap<ParticleType, Boolean> seen = new IdentityHashMap<>();
        for (Particle p : particles) {
            seen.put(p.type(), Boolean.TRUE);
        }
        return seen.size();
    }

    private static String bytes(long b) {
        if (b >= 1024 * 1024) {
            return String.format(Locale.ROOT, "%.1f MB", b / (1024.0 * 1024.0));
        }
        if (b >= 1024) {
            return String.format(Locale.ROOT, "%.1f KB", b / 1024.0);
        }
        return b + " B";
    }
}
