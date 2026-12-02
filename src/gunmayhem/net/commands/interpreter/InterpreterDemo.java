package gunmayhem.net.commands.interpreter;

import gunmayhem.core.GameWorld;
import gunmayhem.core.Player;
import gunmayhem.core.PlayerSpec;
import gunmayhem.core.gamemodes.LastManStanding;
import gunmayhem.core.stages.ClassicStage;
import gunmayhem.net.commands.AdminCommand;
import gunmayhem.net.commands.CommandGroup;
import java.util.List;

/**
 * Reads admin console lines with the interpreter. Run with
 * {@code java -cp out gunmayhem.Main interpreter}.
 *
 * <p>For each line: the {@link Parser} builds an expression tree, the tree
 * is interpreted against the match into one command, the command runs, and
 * one undo takes the whole line back.
 */
public final class InterpreterDemo {
    private InterpreterDemo() { }

    public static void run() {
        GameWorld world = new GameWorld(
            List.of(new PlayerSpec(0, "Ignas"), new PlayerSpec(1, "Nedas")),
            new ClassicStage(), new LastManStanding());
        Context ctx = new Context(world);

        List<String> lines = List.of(
            "give 0 smg",
            "repeat 3 crate",
            "give 0 shotgun ; lives 1 7 ; repeat 2 crate");
        for (String line : lines) {
            System.out.println("=== " + line + " ===");
            Expression expression = Parser.parse(line);
            System.out.println("tree:    " + expression);

            AdminCommand command = expression.interpret(ctx);
            if (command instanceof CommandGroup group) {
                System.out.println("command: one group, undone as one");
                System.out.print(group.tree().indent(9));
            } else {
                System.out.println("command: " + command.describe());
            }

            System.out.println("before:  " + describe(world));
            command.execute();
            System.out.println("ran:     " + describe(world));
            command.undo();
            world.update(1f / 60f); // the world drops crates marked dead on its next step
            System.out.println("undone:  " + describe(world));
            System.out.println();
        }

        System.out.println("=== lines the interpreter refuses ===");
        for (String line : List.of("dance", "give 0 smg ; dance", "repeat x crate",
                "lives 9 3", "crate ; ; crate")) {
            try {
                Expression expression = Parser.parse(line);
                if (expression == null) {
                    System.out.println("  " + line + "  ->  unknown command");
                } else {
                    expression.interpret(ctx);
                    System.out.println("  " + line + "  ->  accepted?");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("  " + line + "  ->  " + e.getMessage());
            }
        }
    }

    private static String describe(GameWorld world) {
        StringBuilder sb = new StringBuilder();
        for (Player p : world.players()) {
            sb.append(p.name).append(' ').append(p.weapon.name()).append('/')
                .append(p.lives).append(" lives | ");
        }
        return sb.append("crates=").append(world.crates().size()).toString();
    }
}
