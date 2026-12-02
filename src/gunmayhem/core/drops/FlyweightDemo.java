package gunmayhem.core.drops;

import gunmayhem.core.Bullet;
import gunmayhem.core.Player;
import java.awt.Color;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Locale;

/**
 * Shows the flyweight at work and measures what it saves. Run with
 * {@code java -cp out gunmayhem.Main flyweight}.
 *
 * <p>Part 1 hands out guns the way a match does and fires each one for a
 * different player: the gun object is shared, the player (extrinsic state)
 * changes with every call.
 *
 * <p>Part 2 measures it. Every time a gun is handed out - a respawn, a crate,
 * an admin {@code give} - the game used to build a new one, and a new gun is
 * three objects: the gun, its bullet template and that bullet's spec. With the
 * {@link WeaponFactory} it is a lookup that returns one of four shared guns.
 *
 * <p>Both ways are run with the same number of hand-outs, and every gun handed
 * out is kept (as players and crates keep theirs), so the heap shows how much
 * the guns themselves take. A real match only ever has a handful of guns at
 * once; the counts are scaled up until the difference is large enough to
 * measure above the noise of the JVM.
 */
public final class FlyweightDemo {
    private static final int[] COUNTS = { 10_000, 100_000, 1_000_000 };
    private static final int TIMING_RUNS = 7;
    private static final WeaponType[] KEYS = WeaponType.values();
    private static final MemoryMXBean MEMORY = ManagementFactory.getMemoryMXBean();

    private FlyweightDemo() { }

    /** One way of getting the gun for the {@code i}-th hand-out. */
    private interface Source {
        Weapon weapon(int i);
    }

    /** Without the pattern: a new gun for every hand-out. */
    private static final Source WITHOUT = i -> build(KEYS[i % KEYS.length]);

    /** With the pattern: one factory, asked every time. */
    private static final WeaponFactory FACTORY = new WeaponFactory();
    private static final Source WITH = i -> FACTORY.getWeapon(KEYS[i % KEYS.length]);

    public static void run() {
        showSharing();
        System.out.println();
        measure();
    }

    // ---- Part 1: one shared gun, a different player every call ------------

    private static void showSharing() {
        System.out.println("=== Part 1: guns handed out during a match ===");
        // The order guns are handed out in: starts, crates, an admin give.
        WeaponType[] handOuts = {
            WeaponType.PISTOL, WeaponType.PISTOL, WeaponType.SHOTGUN, WeaponType.SMG,
            WeaponType.PISTOL, WeaponType.SHOTGUN, WeaponType.SMG,
        };

        WeaponFactory factory = new WeaponFactory();

        // Extrinsic state: who is holding the gun when it fires.
        Player[] holders = {
            player(0, "Ignas", 100f, 1), player(1, "Nedas", 500f, -1),
            player(2, "Paulius", 300f, 1), player(3, "Tomas", 700f, -1),
        };

        System.out.printf(Locale.ROOT, "%-9s %-10s %-10s %-9s %s%n",
            "hand-out", "gun", "object", "holder", "first bullet (x, vx)");
        for (int i = 0; i < handOuts.length; i++) {
            Weapon gun = factory.getWeapon(handOuts[i]);
            Player holder = holders[i % holders.length];
            Bullet shot = gun.fire(holder).get(0);
            System.out.printf(Locale.ROOT, "%-9d %-10s @%-9s %-9s (%.0f, %.0f)%n",
                i + 1, gun.name(), Integer.toHexString(System.identityHashCode(gun)),
                holder.name, shot.x, shot.vx);
        }
        System.out.println(handOuts.length + " hand-outs, " + factory.count()
            + " gun objects: the same @address comes back for the same gun,");
        System.out.println("and the bullet still leaves from whoever was passed to fire().");
    }

    private static Player player(int id, String name, float x, int facing) {
        Player p = new Player(id, name, Color.WHITE, x, 300f, null);
        p.facing = facing;
        return p;
    }

    /** What the game did before the factory: a brand-new gun every time. */
    private static Weapon build(WeaponType key) {
        return switch (key) {
            case PISTOL -> new Pistol();
            case SEMI_AUTO -> new SemiAutoPistol();
            case SMG -> new Smg();
            case SHOTGUN -> new Shotgun();
        };
    }

    // ---- Part 2: measurements ---------------------------------------------

    private static void measure() {
        System.out.println("=== Part 2: memory and time ===");
        System.out.println("Handing out N guns (pistol, semi, smg, shotgun in turn) and keeping them all.");
        System.out.println("'new' builds each one; 'flyweight' asks a WeaponFactory.");
        System.out.println();

        // Let the JIT compile both paths before anything is timed.
        for (int i = 0; i < 5; i++) {
            fill(WITHOUT, 200_000);
            fill(WITH, 200_000);
        }

        System.out.printf(Locale.ROOT, "%-10s %-10s %12s %14s %12s %14s%n",
            "N", "way", "gun objects", "heap used", "per gun", "time (median)");
        for (int n : COUNTS) {
            row(n, "new", WITHOUT);
            row(n, "flyweight", WITH);
            System.out.println();
        }

        System.out.println("gun objects: distinct guns among the N handed out (each one is 3 objects:");
        System.out.println("             the gun, its bullet template and the template's spec).");
        System.out.println("heap used:   live heap after the N guns are in place, minus the same");
        System.out.println("             measurement before; the array holding them is in both.");
        System.out.println("time:        median of " + TIMING_RUNS + " runs of handing out all N.");
        System.out.println();
        System.out.println("The factory built " + FACTORY.count()
            + " guns, however many it handed out.");
    }

    private static void row(int n, String label, Source source) {
        long memory = memoryOf(source, n);
        long time = medianNanos(source, n);
        Weapon[] kept = fill(source, n);
        System.out.printf(Locale.ROOT, "%-10s %-10s %12d %14s %12s %11.2f ms%n",
            String.format(Locale.ROOT, "%,d", n), label, distinct(kept),
            bytes(memory), bytes(memory / n), time / 1e6);
    }

    /** Hand out {@code n} guns and keep every one. */
    private static Weapon[] fill(Source source, int n) {
        Weapon[] kept = new Weapon[n];
        for (int i = 0; i < n; i++) {
            kept[i] = source.weapon(i);
        }
        return kept;
    }

    /** Live heap the guns account for: after minus before, with the array already allocated. */
    private static long memoryOf(Source source, int n) {
        Weapon[] kept = new Weapon[n];
        long before = settledHeap();
        for (int i = 0; i < n; i++) {
            kept[i] = source.weapon(i);
        }
        long after = settledHeap();
        // Keep the array reachable until after the second measurement.
        if (kept[n - 1] == null) {
            throw new IllegalStateException();
        }
        return Math.max(0, after - before);
    }

    private static long medianNanos(Source source, int n) {
        long[] runs = new long[TIMING_RUNS];
        for (int r = 0; r < TIMING_RUNS; r++) {
            long start = System.nanoTime();
            Weapon[] kept = fill(source, n);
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

    private static int distinct(Weapon[] guns) {
        IdentityHashMap<Weapon, Boolean> seen = new IdentityHashMap<>();
        for (Weapon gun : guns) {
            seen.put(gun, Boolean.TRUE);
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
