package gunmayhem.core.audio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Keeps one ready-to-play {@link SoundEffect} per {@link Sound}. The first
 * request for a sound loads its file, decodes it and opens its lines; every
 * request after that gets the same object back.
 */
public final class SoundEffectFactory {
    private final Map<Sound, SoundEffect> effects = new EnumMap<>(Sound.class);

    public synchronized SoundEffect getSoundEffect(Sound sound) {
        if (!effects.containsKey(sound)) {
            effects.put(sound, load(sound));
        }
        return effects.get(sound);
    }

    /** How many sound effects have been created so far. */
    public synchronized int count() {
        return effects.size();
    }

    /** Release every audio line held by the shared sounds. */
    public synchronized void close() {
        for (SoundEffect effect : effects.values()) {
            effect.close();
        }
        effects.clear();
    }

    /**
     * Read, decode and open a sound. A sound that fails is still stored, as a
     * silent one, so the problem is reported once rather than on every shot.
     */
    private static SoundEffect load(Sound sound) {
        try {
            byte[] file = read(sound.getFilename());
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(file));
                 AudioInputStream pcm = AudioSystem.getAudioInputStream(AudioFormat.Encoding.PCM_SIGNED, in)) {
                AudioFormat format = pcm.getFormat();
                byte[] samples = pcm.readAllBytes();
                if (format.getChannels() == 1) {
                    // Audio lines only offer a pan control in stereo, so a mono
                    // sound is copied to both channels once, here.
                    samples = toStereo(samples, format.getFrameSize());
                    format = new AudioFormat(format.getEncoding(), format.getSampleRate(),
                        format.getSampleSizeInBits(), 2, format.getFrameSize() * 2,
                        format.getFrameRate(), format.isBigEndian());
                }
                return new SoundEffect(sound, format, samples);
            }
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                 | IllegalArgumentException e) {
            // IllegalArgumentException: no audio device can play this format, e.g.
            // a machine without sound output. The game then simply runs silent.
            System.err.println("Could not load " + sound + ": " + e.getMessage());
            return new SoundEffect(sound);
        }
    }

    /** Each mono frame written twice: once for the left channel, once for the right. */
    private static byte[] toStereo(byte[] mono, int frameSize) {
        byte[] stereo = new byte[mono.length * 2];
        for (int in = 0, out = 0; in + frameSize <= mono.length; in += frameSize) {
            System.arraycopy(mono, in, stereo, out, frameSize);
            out += frameSize;
            System.arraycopy(mono, in, stereo, out, frameSize);
            out += frameSize;
        }
        return stereo;
    }

    /** The file's bytes, read once; the per-shot path used to start from these too. */
    static byte[] read(String filename) throws IOException {
        URL url = SoundEffectFactory.class.getResource(filename);
        if (url == null) {
            throw new IOException("sound not found: " + filename);
        }
        try (InputStream in = url.openStream()) {
            return in.readAllBytes();
        }
    }
}
