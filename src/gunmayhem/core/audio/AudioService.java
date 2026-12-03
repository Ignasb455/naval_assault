package gunmayhem.core.audio;

/**
 * Everything the game asks of its audio. Callers only know this interface, so
 * the object behind {@link #SERVICE} can be the real {@link AudioManager} or
 * the {@link AudioProxy} that stands in for it.
 */
public interface AudioService {

    /**
     * The one place the game gets its audio from. Swap to
     * {@code AudioManager.getInstance()} to drop the proxy.
     */
    AudioService SERVICE = new AudioProxy();

    /**
     * Play a one-shot sound.
     *
     * @param pan where it comes from: -1 left, 0 middle, 1 right
     */
    void playSound(Sound sound, float pan);

    /** Play a one-shot sound from the middle. */
    default void playSound(Sound sound) {
        playSound(sound, 0f);
    }

    void playMusic(Music music);

    void stopMusic();

    boolean isMuted();

    void setMuted(boolean muted);

    void toggleMuted();
}
