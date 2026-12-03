package gunmayhem.core.visitor;

import gunmayhem.core.Bullet;
import gunmayhem.core.LootCrate;
import gunmayhem.core.Player;
import gunmayhem.core.stages.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Concrete visitor 2: one readable line for every object in the match, with
 * the fields that matter for that kind of object. Admin console:
 * {@code inspect}.
 */
public final class InspectVisitor implements WorldVisitor {
    private final List<String> lines = new ArrayList<>();

    @Override
    public void visitPlayer(Player player) {
        lines.add(String.format(Locale.ROOT,
            "player   #%d %-12s at (%4.0f,%4.0f) lives=%d damage=%3.0f%% kills=%d weapon=%s%s",
            player.id, player.name, player.x, player.y, player.lives, player.damage,
            player.kills, player.weapon.name(), player.isAlive() ? "" : " [out]"));
    }

    @Override
    public void visitBullet(Bullet bullet) {
        lines.add(String.format(Locale.ROOT,
            "bullet   %-6s from #%d at (%4.0f,%4.0f) heading %s, %.0f damage",
            bullet.spec.label, bullet.ownerId, bullet.x, bullet.y,
            bullet.vx >= 0 ? "right" : "left", bullet.spec.damage));
    }

    @Override
    public void visitCrate(LootCrate crate) {
        lines.add(String.format(Locale.ROOT,
            "crate    %-14s %-8s at (%4.0f,%4.0f) %s",
            crate.drop.name(), crate.drop.rarity().wireName(), crate.x, crate.y,
            crate.landed ? "landed" : "falling"));
    }

    @Override
    public void visitPlatform(Platform platform) {
        lines.add(String.format(Locale.ROOT,
            "platform %-6s at (%4.0f,%4.0f) %4.0f wide%s",
            platform.kind(), platform.x(), platform.y(), platform.width(),
            platform.travels() ? ", moving" : ""));
    }

    public List<String> lines() {
        return List.copyOf(lines);
    }
}
