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

    void playSound(Sound sound);

    void playMusic(Music music);

    void stopMusic();

    boolean isMuted();

    void setMuted(boolean muted);

    void toggleMuted();
}
