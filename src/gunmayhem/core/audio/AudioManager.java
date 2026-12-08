package gunmayhem.core.audio;

import java.io.IOException;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class AudioManager implements AudioService {

    private static AudioManager instance;

    /** Volume every gunshot is played at. */
    private static final float EFFECT_VOLUME = 1f;

    /**
     * One already-opened {@link SoundEffect} per sound, instead of decoding the
     * file and opening a new line on every shot.
     */
    private final SoundEffectFactory soundEffects = new SoundEffectFactory();

    /**
     * Effects play on this thread rather than the caller's: the first shot of a
     * sound loads and opens it, which must not block the game.
     */
    private final ExecutorService effects = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "audio");
        t.setDaemon(true); // must never hold the JVM open after the window closes
        return t;
    });

    private Clip musicClip;

    /** Track that should loop while unmuted; kept so unmuting can resume it. */
    private Music currentMusic;

    /** Audio starts off; the player turns it on with the on-screen button. */
    private volatile boolean muted = true;

    /**
     * For singleton constructor should be private so nobody uses "new" and does not
     * create new objects
     */
    private AudioManager() {
    }

    public static synchronized AudioManager getInstance() {
        if (instance == null)
            instance = new AudioManager();

        return instance;
    }

    /**
     * Play a one-shot effect. Returns immediately; the sound starts on the audio
     * thread, from the side of the screen given by {@code pan}.
     */
    @Override
    public void playSound(Sound sound, float pan) {
        if (muted) {
            return;
        }
        effects.execute(() -> soundEffects.getSoundEffect(sound).play(EFFECT_VOLUME, pan));
    }

    /** Start a looping background track, replacing whatever was playing. */
    @Override
    public synchronized void playMusic(Music music) {
        stopMusic();
        currentMusic = music;
        if (muted) {
            return; // remembered, starts once unmuted
        }
        startMusic(music);
    }

    private void startMusic(Music music) {
        String filename = music.getFilename();
        URL url = AudioManager.class.getResource(filename);

        if (url == null) {
            System.err.println("Music not found: " + filename);
            return;
        }

        try (AudioInputStream file = AudioSystem.getAudioInputStream(url);
                AudioInputStream pcm = AudioSystem.getAudioInputStream(
                        AudioFormat.Encoding.PCM_SIGNED, file)) {

            musicClip = AudioSystem.getClip();
            musicClip.open(pcm);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException
                | IllegalArgumentException e) {
            // IllegalArgumentException: no audio device can play this format, e.g.
            // a machine without sound output. The game then simply runs silent.
            System.err.println("Could not play " + music + ": " + e.getMessage());
            musicClip = null;
        }
    }

    @Override
    public synchronized void stopMusic() {
        currentMusic = null;
        closeMusicClip();
    }

    private void closeMusicClip() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
    }

    @Override
    public boolean isMuted() {
        return muted;
    }

    /** Silence everything, or bring back sounds and the current music track. */
    @Override
    public synchronized void setMuted(boolean muted) {
        if (this.muted == muted) {
            return;
        }
        this.muted = muted;
        if (muted) {
            closeMusicClip();
        } else if (currentMusic != null) {
            startMusic(currentMusic);
        }
    }

    @Override
    public void toggleMuted() {
        setMuted(!muted);
    }
}
