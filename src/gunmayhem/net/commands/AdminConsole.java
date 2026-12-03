package gunmayhem.net.commands;

import gunmayhem.core.GameWorld;
import gunmayhem.core.visitor.InspectVisitor;
import gunmayhem.core.visitor.MatchStatsVisitor;
import gunmayhem.core.visitor.SvgExportVisitor;
import gunmayhem.net.commands.interpreter.Context;
import gunmayhem.net.commands.interpreter.Expression;
import gunmayhem.net.commands.interpreter.Parser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Admin commands typed into the server console:
 * <pre>
 *   give &lt;slot&gt; pistol|semi|smg|shotgun   hand a player a weapon
 *   lives &lt;slot&gt; &lt;n&gt;                      set a player's remaining lives
 *   crate                                 drop a random crate now
 *   repeat &lt;n&gt; &lt;command&gt;                  run a command n times, undone as one
 *   &lt;command&gt; ; &lt;command&gt; ...             run several commands, undone as one
 *   stage save                            remember where the platforms are
 *   stage rewind                          put them back there
 *   group &lt;label&gt;                         start recording a group
 *   group end                             close it; the group runs as one command
 *   undo                                  take back the last command
 *   history                               list commands that can be undone, groups expanded
 *   stats                                 sum up the match (visitor)
 *   inspect                               one line per object in the match (visitor)
 *   snapshot                              save the match as it is now to an SVG file (visitor)
 * </pre>
 * Everything typed between {@code group} and {@code group end} goes into a
 * {@link CommandGroup} instead of running immediately, and groups nest, so a
 * scenario is assembled here rather than hardcoded.
 * The commands themselves, and {@code repeat} and {@code ;}, are read by the
 * small interpreter in {@link gunmayhem.net.commands.interpreter}.
 * Lines are read on their own thread but only queued there; {@link
 * #runPending} executes them on the game-loop thread, so a command never
 * changes the world halfway through a simulation step.
 */
public final class AdminConsole {
    private final Queue<String> pending = new ConcurrentLinkedQueue<>();
    private final CommandHistory history = new CommandHistory();
    private final PrintStream out;

    // One builder per open group. Pushing a second one while the first is
    // still recording is what nests them.
    private final Deque<CommandGroupBuilder> recording = new ArrayDeque<>();

    // Whether `stage save` has been run on this match. The console decides
    // when to save and rewind, but never holds the snapshot itself - the
    // platforms keep their own, so there is nothing here to hand back.
    private boolean stageSaved;

    // Commands hold references into one match; a new match starts a new history.
    private GameWorld historyWorld;

    public AdminConsole(PrintStream out) {
        this.out = out;
    }

    /** Start reading admin commands from {@code in} on a daemon thread. */
    public void listen(InputStream in) {
        Thread reader = new Thread(() -> {
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (!line.isBlank()) {
                        pending.add(line.trim());
                    }
                }
            } catch (IOException e) {
                // Console closed (e.g. the server runs in the background): no admin input.
            }
        }, "admin-console");
        reader.setDaemon(true);
        reader.start();
    }

    /** Queue a line as if it had been typed. */
    public void submit(String line) {
        pending.add(line.trim());
    }

    /** Run every queued line against the current match. Game-loop thread only. */
    public void runPending(GameWorld world) {
        if (world != historyWorld) {
            // Half-recorded groups hold players from the match that just ended,
            // and a new match brings new platforms with nothing saved yet.
            history.clear();
            recording.clear();
            stageSaved = false;
            historyWorld = world;
        }
        String line;
        while ((line = pending.poll()) != null) {
            if (world == null) {
                out.println("[admin] no match running");
                continue;
            }
            try {
                handle(line, world);
            } catch (IllegalArgumentException e) {
                out.println("[admin] " + e.getMessage());
            }
        }
    }

    private void handle(String line, GameWorld world) {
        String[] arg = line.toLowerCase().split("\\s+");
        // A line with ';' is a sequence for the interpreter, whatever its first word.
        String verb = line.contains(";") ? "" : arg[0];
        switch (verb) {
            // undo and history act on the history itself, so they are never
            // folded into a group being recorded.
            case "undo" -> {
                if (!recording.isEmpty()) {
                    out.println("[admin] finish the group first ('group end')");
                    return;
                }
                CommandHistory.Undone undone = history.undo();
                if (undone == null) {
                    out.println("[admin] nothing to undo");
                } else if (undone.reverted()) {
                    out.println("[admin] undone: " + undone.command().describe());
                } else {
                    out.println("[admin] cannot undo " + undone.command().describe()
                        + " any more");
                }
            }
            case "history" -> {
                if (history.isEmpty()) {
                    out.println("[admin] history is empty");
                }
                // Newest first, and a group shown with everything inside it.
                for (AdminCommand entry : history) {
                    Iterator<CommandTreeIterator.Node> tree = new CommandTreeIterator(entry);
                    while (tree.hasNext()) {
                        CommandTreeIterator.Node node = tree.next();
                        out.println("[admin]   " + "  ".repeat(node.depth())
                            + node.command().describe());
                    }
                }
            }
            // stats, inspect and snapshot only read the world, so like undo and
            // history they run at once and are never recorded into a group.
            // Each is one visitor sent over every object in the match.
            case "stats" -> out.print(prefix(world.accept(new MatchStatsVisitor()).report()));
            case "inspect" -> {
                for (String entry : world.accept(new InspectVisitor()).lines()) {
                    out.println("[admin]   " + entry);
                }
            }
            case "snapshot" -> snapshot(world);
            case "group" -> group(arg);
            case "stage" -> stage(arg, world);
            default -> {
                AdminCommand command = parse(line, world);
                if (command == null) {
                    out.println("[admin] commands: give <slot> pistol|semi|smg|shotgun,"
                        + " lives <slot> <n>, crate, repeat <n> <cmd>, <cmd> ; <cmd>,"
                        + " stage save|rewind, group <label>, group end, undo, history,"
                        + " stats, inspect, snapshot");
                } else {
                    accept(command);
                }
            }
        }
    }

    /** {@code snapshot}: draw the match into an SVG file next to the server. */
    private void snapshot(GameWorld world) {
        SvgExportVisitor svg = world.accept(new SvgExportVisitor());
        Path file = Path.of("snapshot-" + System.currentTimeMillis() + ".svg");
        try {
            Files.writeString(file, svg.toSvg(), StandardCharsets.UTF_8);
            out.println("[admin] saved " + svg.elements() + " shapes to "
                + file.toAbsolutePath());
        } catch (IOException e) {
            out.println("[admin] could not write " + file + ": " + e.getMessage());
        }
    }

    /** Every line of a multi-line report, marked as console output. */
    private static String prefix(String report) {
        return report.lines().map(l -> "[admin] " + l + System.lineSeparator())
            .reduce("", String::concat);
    }

    /** Turn a typed line into a command, or null if a verb is not one. */
    private AdminCommand parse(String line, GameWorld world) {
        Expression expression = Parser.parse(line);
        return expression == null ? null : expression.interpret(new Context(world));
    }

    /** {@code group <label>} opens a level; {@code group end} closes one. */
    private void group(String[] arg) {
        if (arg.length < 2) {
            out.println("[admin] group <label>   or   group end");
            return;
        }
        if (arg[1].equals("end")) {
            if (recording.isEmpty()) {
                out.println("[admin] no group is being recorded");
                return;
            }
            // Closing the outermost level runs it; closing an inner one makes
            // it a child of the level still open underneath.
            accept(recording.pop().build());
        } else {
            recording.push(new CommandGroupBuilder(arg[1]));
            out.println("[admin] recording '" + arg[1] + "' — close it with 'group end'");
        }
    }

    /**
     * {@code stage save} takes a snapshot of where the moving platforms are;
     * {@code stage rewind} puts them back there. This console is the
     * caretaker: it holds the memento and never looks inside it.
     */
    private void stage(String[] arg, GameWorld world) {
        if (arg.length < 2) {
            out.println("[admin] stage save   or   stage rewind");
            return;
        }
        switch (arg[1]) {
            case "save" -> {
                world.stage().save();
                stageSaved = true;
                out.println("[admin] stage saved (" + world.stage().movingPlatformCount()
                    + " of " + world.platforms().size() + " platforms move)");
            }
            case "rewind" -> {
                if (!stageSaved) {
                    out.println("[admin] nothing saved yet - run 'stage save' first");
                    return;
                }
                accept(new StageRewindCommand(world.stage()));
            }
            default -> out.println("[admin] stage save   or   stage rewind");
        }
    }

    /** Run the command, or fold it into the group currently being recorded. */
    private void accept(AdminCommand command) {
        if (recording.isEmpty()) {
            run(command);
        } else {
            recording.peek().add(command);
            out.println("[admin] recorded into '" + recording.peek().label() + "': "
                + command.describe());
        }
    }

    private void run(AdminCommand command) {
        history.run(command);
        out.println("[admin] done: " + command.describe());
    }
}
