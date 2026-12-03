package gunmayhem.core.visitor;

import gunmayhem.core.Aabb;
import gunmayhem.core.Bullet;
import gunmayhem.core.GameConfig;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.drops.Rarity;
import gunmayhem.core.stages.Platform;
import java.awt.Color;
import java.util.Locale;

/**
 * Concrete visitor 3: draws the match as it is right now into an SVG picture,
 * so a moment of a match can be saved and opened in a browser. Admin
 * console: {@code snapshot}.
 */
public final class SvgExportVisitor implements WorldVisitor {
    private final StringBuilder body = new StringBuilder();
    private int elements;

    @Override
    public void visitPlayer(Player player) {
        if (!player.isAlive()) {
            return;
        }
        rect(player.bounds(), hex(player.color), 1.0);
        text(player.name, player.bounds().centerX(), player.bounds().top() - 6);
    }

    @Override
    public void visitBullet(Bullet bullet) {
        if (bullet.alive) {
            rect(bullet.bounds(), hex(new Color(bullet.spec.colorRgb)), 1.0);
        }
    }

    @Override
    public void visitCrate(LootCrate crate) {
        if (crate.alive) {
            rect(crate.bounds(), crateColour(crate.drop.rarity()), 1.0);
        }
    }

    @Override
    public void visitPlatform(Platform platform) {
        String colour = switch (platform.kind()) {
            case "ice" -> "#9fd8ef";
            case "moving" -> "#c9a24a";
            default -> "#6b7088";
        };
        rect(platform.bounds(), colour, 1.0);
    }

    /** How many shapes and labels were drawn. */
    public int elements() {
        return elements;
    }

    /** The finished picture, background included. */
    public String toSvg() {
        int w = GameConfig.WORLD_WIDTH;
        int h = GameConfig.WORLD_HEIGHT;
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" + w + "\" height=\"" + h
            + "\" viewBox=\"0 0 " + w + " " + h + "\">\n"
            + "<rect width=\"" + w + "\" height=\"" + h + "\" fill=\"#181a26\"/>\n"
            + body + "</svg>\n";
    }

    private void rect(Aabb b, String fill, double opacity) {
        body.append(String.format(Locale.ROOT,
            "<rect x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" fill=\"%s\" fill-opacity=\"%.2f\"/>%n",
            b.x, b.y, b.width, b.height, fill, opacity));
        elements++;
    }

    private void text(String s, float centreX, float baselineY) {
        body.append(String.format(Locale.ROOT,
            "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\" font-family=\"monospace\""
                + " font-size=\"12\" fill=\"#ffffff\">%s</text>%n",
            centreX, baselineY, escape(s)));
        elements++;
    }

    private static String crateColour(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> "#b0b0b0";
            case UNCOMMON -> "#4caf50";
            case RARE -> "#ffb300";
        };
    }

    private static String hex(Color c) {
        return String.format(Locale.ROOT, "#%06x", c.getRGB() & 0xffffff);
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
