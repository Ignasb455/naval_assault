package gunmayhem.core.audio;

/**
 * Proxy with delayed creation for {@link AudioManager}. The game starts muted
 * and may never be unmuted, so there is no reason to set up the real audio
 * (sound thread, audio device, WAV files) until something actually has to be
 * heard. Until then the proxy just remembers the mute flag and which music
 * track should play.
 */
public final class AudioProxy implements AudioService {

    /** Created on first real use; null until then. */
    private AudioManager real;

    /** Audio starts off, same as in the real manager. */
    private boolean muted = true;

    /** Track asked for while there was no real manager yet. */
    private Music pendingMusic;

    /** Creates the real manager the first time it is needed. */
    private AudioManager real() {
        if (real == null) {
            real = AudioManager.getInstance();
        }
        return real;
    }

    /** For the demo: has this proxy created the real manager yet? */
    synchronized boolean hasReal() {
        return real != null;
    }

    @Override
    public synchronized void playSound(Sound sound, float pan) {
        if (muted) {
            return; // nothing to hear, so nothing to create
        }
        real().playSound(sound, pan);
    }

    @Override
    public synchronized void playMusic(Music music) {
        if (real == null && muted) {
            pendingMusic = music; // starts once unmuted
            return;
        }
        real().playMusic(music);
    }

    @Override
    public synchronized void stopMusic() {
        pendingMusic = null;
        if (real != null) {
            real.stopMusic();
        }
    }

    @Override
    public synchronized boolean isMuted() {
        return muted;
    }

    @Override
    public synchronized void setMuted(boolean muted) {
        this.muted = muted;
        if (real == null && muted) {
            return; // still nothing to create
        }
        AudioManager manager = real();
        if (pendingMusic != null) {
            manager.playMusic(pendingMusic); // remembered while muted, starts below
            pendingMusic = null;
        }
        manager.setMuted(muted);
    }

    @Override
    public synchronized void toggleMuted() {
        setMuted(!muted);
    }
}
