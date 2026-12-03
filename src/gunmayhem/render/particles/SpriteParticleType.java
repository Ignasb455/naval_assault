package gunmayhem.render.particles;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * Concrete flyweight: a particle type drawn from a small pre-rendered sprite.
 *
 * <p>Intrinsic state, set once in the constructor and never changed: the
 * sprite (the heavy part, a few KB of pixels), how long the particle lives,
 * how it falls and slows down, and how much it grows while fading out.
 * Only {@link ParticleFactory} creates these.
 */
final class SpriteParticleType implements ParticleType {
    private final ParticleKind kind;
    private final BufferedImage sprite;
    private final float lifetime;
    private final float gravity;
    private final float drag;
    private final float endScale;

    SpriteParticleType(ParticleKind kind, BufferedImage sprite, float lifetime,
                       float gravity, float drag, float endScale) {
        this.kind = kind;
        this.sprite = sprite;
        this.lifetime = lifetime;
        this.gravity = gravity;
        this.drag = drag;
        this.endScale = endScale;
    }

    @Override
    public void draw(Graphics2D g, float x, float y, float age) {
        float t = Math.min(1f, age / lifetime);
        float alpha = 1f - t;
        if (alpha <= 0f) {
            return;
        }
        float scale = 1f + (endScale - 1f) * t;
        int w = Math.max(1, Math.round(sprite.getWidth() * scale));
        int h = Math.max(1, Math.round(sprite.getHeight() * scale));

        Composite before = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.drawImage(sprite, Math.round(x - w / 2f), Math.round(y - h / 2f), w, h, null);
        g.setComposite(before);
    }

    @Override public ParticleKind kind() { return kind; }
    @Override public float lifetime()    { return lifetime; }
    @Override public float gravity()     { return gravity; }
    @Override public float drag()        { return drag; }

    /** Bytes of pixel data in the sprite, for the demo's measurements. */
    int spriteBytes() {
        return sprite.getWidth() * sprite.getHeight() * 4;
    }

    // ---- sprite painting -----------------------------------------------------

    /** A round glow: {@code core} in the middle fading to {@code edge}, then to transparent. */
    static BufferedImage glow(int size, Color core, Color edge) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float r = size / 2f;
        Color clear = new Color(edge.getRed(), edge.getGreen(), edge.getBlue(), 0);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(r, r), r,
            new float[] { 0f, 0.45f, 1f }, new Color[] { core, edge, clear },
            MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g.fillOval(0, 0, size, size);
        g.dispose();
        return img;
    }

    /** A glow with a thin cross through it, for glitter. */
    static BufferedImage star(int size, Color core, Color edge) {
        BufferedImage img = glow(size, core, edge);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(core);
        int mid = size / 2;
        g.drawLine(mid, 0, mid, size - 1);
        g.drawLine(0, mid, size - 1, mid);
        g.dispose();
        return img;
    }
}
