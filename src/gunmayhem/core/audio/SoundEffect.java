package gunmayhem.core.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;

/**
 * One sound, loaded once and kept open on a few audio lines, so playing it is
 * a rewind instead of decoding the file and opening a new line every time
 * (which took 14-36 ms and ~76 KB per gunshot). Only {@link SoundEffectFactory}
 * creates these.
 *
 * <p>It keeps {@value #VOICES} open lines ("voices") and uses them in turn,
 * so shots that overlap do not cut each other off. This is a plain resource
 * cache, not the game's Flyweight: the voices change as they play. The
 * Flyweight is in {@code gunmayhem.render.particles}.
 */
public final class SoundEffect {
    static final int VOICES = 4;

    private final Sound sound;
    private final Clip[] voices;
    private int next;

    /** A sound that could not be loaded or opened: playing it does nothing. */
    SoundEffect(Sound sound) {
        this.sound = sound;
        this.voices = new Clip[0];
    }

    SoundEffect(Sound sound, AudioFormat format, byte[] pcm) throws LineUnavailableException {
        this.sound = sound;
        this.voices = new Clip[VOICES];
        try {
            for (int i = 0; i < VOICES; i++) {
                voices[i] = AudioSystem.getClip();
                voices[i].open(format, pcm, 0, pcm.length);
            }
        } catch (LineUnavailableException | RuntimeException e) {
            close();
            throw e;
        }
    }

    /**
     * Play the sound once.
     *
     * @param volume 0 (silent) to 1 (full volume)
     * @param pan    -1 (left) to 1 (right), 0 is the middle
     */
    public synchronized void play(float volume, float pan) {
        if (voices.length == 0) {
            return;
        }
        Clip clip = voices[next];
        next = (next + 1) % voices.length;

        clip.stop();
        clip.setFramePosition(0);
        setGain(clip, volume);
        setPan(clip, pan);
        clip.start();
    }

    public Sound sound() {
        return sound;
    }

    /** Number of open audio lines this sound holds (0 if it could not be opened). */
    public int voiceCount() {
        return voices.length;
    }

    /** Whether this machine's audio lines let a shot be placed left or right. */
    public boolean canPan() {
        return voices.length > 0 && (voices[0].isControlSupported(FloatControl.Type.PAN)
            || voices[0].isControlSupported(FloatControl.Type.BALANCE));
    }

    /** Release the audio lines. */
    synchronized void close() {
        for (Clip clip : voices) {
            if (clip != null) {
                clip.close();
            }
        }
    }

    private static void setGain(Clip clip, float volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = volume <= 0f ? gain.getMinimum() : (float) (20.0 * Math.log10(volume));
        gain.setValue(clamp(db, gain.getMinimum(), gain.getMaximum()));
    }

    private static void setPan(Clip clip, float pan) {
        // Mono lines offer PAN, stereo ones BALANCE; both take -1..1.
        FloatControl.Type type = clip.isControlSupported(FloatControl.Type.PAN)
            ? FloatControl.Type.PAN
            : clip.isControlSupported(FloatControl.Type.BALANCE) ? FloatControl.Type.BALANCE : null;
        if (type == null) {
            return;
        }
        FloatControl control = (FloatControl) clip.getControl(type);
        control.setValue(clamp(pan, control.getMinimum(), control.getMaximum()));
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
