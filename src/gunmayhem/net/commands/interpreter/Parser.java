package gunmayhem.net.commands.interpreter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Turns a console line into an {@link Expression} tree. The grammar:
 * <pre>
 *   line    := command { ";" command }
 *   command := "give" slot weapon
 *            | "lives" slot n
 *            | "crate"
 *            | "repeat" n command
 * </pre>
 * {@code ;} binds loosest, so {@code repeat 2 crate ; lives 0 5} repeats
 * only the crate. Words are only split here; the expressions check them
 * when they are interpreted.
 */
public final class Parser {
    // Enough to fill the stage with crates; more is almost surely a typo.
    private static final int MAX_REPEAT = 20;

    private Parser() { }

    /** The expression for {@code line}, or null if a verb is not one the interpreter knows. */
    public static Expression parse(String line) {
        String[] pieces = line.toLowerCase().split(";");
        if (pieces.length == 1) {
            return command(words(pieces[0]));
        }
        List<Expression> parts = new ArrayList<>();
        for (String piece : pieces) {
            Expression part = command(words(piece));
            if (part == null) {
                return null;
            }
            parts.add(part);
        }
        return new SequenceExpression(parts);
    }

    private static Expression command(String[] w) {
        return switch (w[0]) {
            case "give" -> new GiveExpression(w);
            case "lives" -> new LivesExpression(w);
            case "crate" -> new CrateExpression();
            case "repeat" -> repeat(w);
            case "" -> throw new IllegalArgumentException("empty command around ';'");
            default -> null;
        };
    }

    /** {@code repeat <n> <command>}: the rest of the words are the command repeated. */
    private static Expression repeat(String[] w) {
        int times;
        try {
            times = Integer.parseInt(w[1]);
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            throw new IllegalArgumentException("repeat <n> <command>, e.g. 'repeat 3 crate'");
        }
        if (times < 1 || times > MAX_REPEAT) {
            throw new IllegalArgumentException("repeat count must be 1.." + MAX_REPEAT);
        }
        if (w.length < 3) {
            throw new IllegalArgumentException("repeat " + times + " what?");
        }
        Expression body = command(Arrays.copyOfRange(w, 2, w.length));
        return body == null ? null : new RepeatExpression(times, body);
    }

    private static String[] words(String text) {
        return text.trim().split("\\s+");
    }
}
