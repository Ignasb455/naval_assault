package gunmayhem.core.visitor;

import gunmayhem.core.Bullet;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.drops.Rarity;
import gunmayhem.core.stages.Platform;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Concrete visitor 1: adds up the state of a match - who is still in, who has
 * taken the most damage, how much damage is in the air, what lies in crates
 * and what the stage is made of. Admin console: {@code stats}.
 */
public final class MatchStatsVisitor implements WorldVisitor {
    private int players;
    private int playersAlive;
    private int livesLeft;
    private Player mostDamaged;
    private Player topKiller;

    private int bullets;
    private float damageInFlight;

    private int crates;
    private int cratesFalling;
    private final Map<Rarity, Integer> cratesByRarity = new EnumMap<>(Rarity.class);

    private final Map<String, Integer> platformsByKind = new TreeMap<>();

    @Override
    public void visitPlayer(Player player) {
        players++;
        if (!player.isAlive()) {
            return;
        }
        playersAlive++;
        livesLeft += player.lives;
        if (mostDamaged == null || player.damage > mostDamaged.damage) {
            mostDamaged = player;
        }
        if (topKiller == null || player.kills > topKiller.kills) {
            topKiller = player;
        }
    }

    @Override
    public void visitBullet(Bullet bullet) {
        if (!bullet.alive) {
            return;
        }
        bullets++;
        damageInFlight += bullet.spec.damage;
    }

    @Override
    public void visitCrate(LootCrate crate) {
        if (!crate.alive) {
            return;
        }
        crates++;
        if (!crate.landed) {
            cratesFalling++;
        }
        cratesByRarity.merge(crate.drop.rarity(), 1, Integer::sum);
    }

    @Override
    public void visitPlatform(Platform platform) {
        platformsByKind.merge(platform.kind(), 1, Integer::sum);
    }

    public int playersAlive() {
        return playersAlive;
    }

    public int bullets() {
        return bullets;
    }

    public int crates() {
        return crates;
    }

    public int platforms() {
        return platformsByKind.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** What was counted, a few lines of plain text. */
    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("players   ").append(playersAlive).append('/').append(players)
            .append(" still in, ").append(livesLeft).append(" lives left between them\n");
        if (mostDamaged != null) {
            sb.append(String.format(Locale.ROOT, "          most damaged: %s (%.0f%%)%n",
                mostDamaged.name, mostDamaged.damage));
            sb.append("          most kills:   ").append(topKiller.kills == 0
                ? "nobody yet" : topKiller.name + " (" + topKiller.kills + ")").append('\n');
        }
        sb.append(String.format(Locale.ROOT, "bullets   %d in the air, %.0f damage between them%n",
            bullets, damageInFlight));
        sb.append("crates    ").append(crates).append(" (").append(cratesFalling)
            .append(" still falling) ").append(cratesByRarity).append('\n');
        sb.append("platforms ").append(platforms()).append(' ').append(platformsByKind).append('\n');
        return sb.toString();
    }
}
