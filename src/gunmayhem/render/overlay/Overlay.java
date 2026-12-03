package gunmayhem.render.overlay;

import gunmayhem.core.GameConfig;
import java.awt.Color;
import java.awt.Font;
import java.util.Objects;

/**
 * Bridge abstraction: overlay layout is independent of its drawing backend.
 *
 * <p>{@link #draw(Object)} is also a template method. Every overlay is drawn
 * in the same four steps, in the same order, and a subclass only says what
 * each step puts on screen:
 * <ol>
 *   <li>{@link #drawBackground} - hook: dim the screen or lay a band behind
 *       the text; draws nothing by default</li>
 *   <li>{@link #drawTitle} - the headline</li>
 *   <li>{@link #drawBody} - hook: anything between the headline and the hint,
 *       such as a countdown; draws nothing by default</li>
 *   <li>{@link #drawHint} - the small line underneath</li>
 * </ol>
 * Because {@code draw} is final, no overlay can change the order - for
 * example paint its background over its own text.
 */
public abstract class Overlay<T> {
    protected final DrawingBackend backend;

    protected Overlay(DrawingBackend backend) {
        this.backend = Objects.requireNonNull(backend);
    }

    /** The template method: the steps every overlay goes through, in order. */
    public final void draw(T view) {
        drawBackground(view);
        drawTitle(view);
        drawBody(view);
        drawHint(view);
    }

    /** Hook: whatever goes behind the text. Most overlays draw straight over the game. */
    protected void drawBackground(T view) { }

    /** The headline. */
    protected abstract void drawTitle(T view);

    /** Hook: anything between the headline and the hint. */
    protected void drawBody(T view) { }

    /** The small line underneath. */
    protected abstract void drawHint(T view);

    protected final void centerText(String text, int baselineY, Font font, Color color) {
        backend.drawCenteredText(text, GameConfig.WORLD_WIDTH / 2, baselineY, font, color);
    }
}
