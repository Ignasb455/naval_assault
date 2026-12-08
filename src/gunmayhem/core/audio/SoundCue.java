package gunmayhem.core.audio;

import gunmayhem.core.GameConfig;

/**
 * Something the server asks every client to hear once, and where in the arena
 * it happened. Clients play it from that side ({@link #pan()}) and draw
 * effects at that spot (a gunshot's muzzle flash).
 */
public record SoundCue(Sound sound, float x, float y) {

    /** Where the sound sits between the speakers: -1 left edge, 0 middle, 1 right edge. */
    public float pan() {
        float pan = x / GameConfig.WORLD_WIDTH * 2f - 1f;
        return Math.max(-1f, Math.min(1f, pan));
    }
}
