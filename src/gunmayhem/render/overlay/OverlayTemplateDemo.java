package gunmayhem.render.overlay;

import gunmayhem.core.GameConfig;
import gunmayhem.core.GameWorld;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.gamemodes.LastManStanding;
import gunmayhem.core.stages.ClassicStage;
import gunmayhem.net.LobbyView;
import gunmayhem.net.StateSnapshot;
import gunmayhem.render.Java2DRenderer;
import gunmayhem.render.Renderer;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * Renders the three screens that use an overlay exactly as a client window
 * would, and saves each as a PNG. Run with
 * {@code java -cp out gunmayhem.Main overlay-template}.
 *
 * <p>Every overlay on them is drawn by the same {@link Overlay#draw} template:
 * background, title, body, hint.
 */
public final class OverlayTemplateDemo {
    private OverlayTemplateDemo() { }

    public static void run() throws IOException {
        Renderer renderer = new Java2DRenderer();

        LobbyView lobby = new LobbyView(
            List.of(new LobbyView.Seat(0, "Dovydas"), new LobbyView.Seat(1, "Nedas")),
            true, 4.2f, GameConfig.MIN_PLAYERS, GameConfig.MAX_PLAYERS);
        save("overlay-lobby.png", g -> renderer.drawLobby(g, lobby, 0),
            "LobbyStatusOverlay: no background, title, body (countdown), hint");

        GameWorld world = new GameWorld(
            List.of(new PlayerSpec(0, "Dovydas"), new PlayerSpec(1, "Nedas")),
            new ClassicStage(), new LastManStanding());
        world.update(0.5f);
        StateSnapshot lastStand = StateSnapshot.fromWorld(world, true);
        save("overlay-last-stand.png", g -> renderer.draw(g, lastStand),
            "LastStandOverlay:   background (band), title, hint");

        world.eliminate(1);
        StateSnapshot over = StateSnapshot.fromWorld(world);
        save("overlay-game-over.png", g -> renderer.draw(g, over),
            "GameOverOverlay:    background (dim), title, hint");
    }

    private static void save(String file, Consumer<Graphics2D> paint, String what)
            throws IOException {
        BufferedImage image = new BufferedImage(GameConfig.WORLD_WIDTH,
            GameConfig.WORLD_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            paint.accept(g);
        } finally {
            g.dispose();
        }
        File out = new File(file);
        ImageIO.write(image, "png", out);
        System.out.println(what + "  ->  " + out.getAbsolutePath());
    }
}
