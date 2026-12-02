package gunmayhem.core.audio;

/**
 * Measures what the {@link AudioProxy} saves. Run with
 * {@code java -cp out gunmayhem.Main proxy}.
 *
 * <p>The game starts muted. Through the proxy a muted session never creates
 * the real {@link AudioManager}; only the first unmute pays for it, together
 * with the audio device and the music file. Each step is timed with
 * {@link System#nanoTime()} and its heap growth taken from {@link Runtime}.
 * The proxy steps run first, so the real manager does not exist yet when the
 * proxy is measured. Without an audio device the play steps just report
 * "could not play" and the game would run silent; the timings still show the
 * cost of trying.
 */
public final class ProxyDemo {
    private static final int CALLS = 1_000_000;
    private static final Runtime RUNTIME = Runtime.getRuntime();

    private ProxyDemo() { }

    public static void run() {
        System.out.printf("%-42s %10s %12s  %s%n", "step", "time ms", "memory KB", "proxy holds real");

        // 0. An empty step: warms up the measuring itself and shows the noise floor.
        AudioProxy[] proxy = { null };
        measure("(empty step, baseline)", () -> { }, proxy);

        // 1. A muted session through the proxy: music asked for, shots fired.
        measure("proxy: start muted session", () -> {
            proxy[0] = new AudioProxy();
            proxy[0].playMusic(Music.BACKGROUND);
            proxy[0].playSound(Sound.GUNSHOT_GLOCK_18);
        }, proxy);

        // 2. The same muted session straight on the real manager.
        AudioManager[] real = new AudioManager[1];
        measure("real:  start muted session", () -> {
            real[0] = AudioManager.getInstance();
            real[0].playMusic(Music.BACKGROUND);
            real[0].playSound(Sound.GUNSHOT_GLOCK_18);
        }, proxy);

        // 3. What the extra hop costs on every call, while both are muted.
        measure("proxy: " + CALLS + " muted playSound calls", () -> {
            for (int i = 0; i < CALLS; i++) {
                proxy[0].playSound(Sound.GUNSHOT_GLOCK_18);
            }
        }, proxy);
        measure("real:  " + CALLS + " muted playSound calls", () -> {
            for (int i = 0; i < CALLS; i++) {
                real[0].playSound(Sound.GUNSHOT_GLOCK_18);
            }
        }, proxy);

        // 4. First unmute: now the proxy creates the real manager and starts music.
        measure("proxy: first unmute (device + music file)", () -> proxy[0].setMuted(false), proxy);

        proxy[0].setMuted(true); // stop the music again
        System.out.println();
        System.out.println("A player who never unmutes only ever pays for the proxy steps.");
    }

    /** Runs one step and prints its time and heap growth. */
    private static void measure(String step, Runnable action, AudioProxy[] proxy) {
        System.gc();
        long memoryBefore = RUNTIME.totalMemory() - RUNTIME.freeMemory();
        long start = System.nanoTime();

        action.run();

        long nanos = System.nanoTime() - start;
        long memoryAfter = RUNTIME.totalMemory() - RUNTIME.freeMemory();
        System.out.printf("%-42s %10.3f %12.1f  %s%n", step, nanos / 1_000_000.0,
            (memoryAfter - memoryBefore) / 1024.0, proxy[0] != null && proxy[0].hasReal() ? "yes" : "no");
    }
}
