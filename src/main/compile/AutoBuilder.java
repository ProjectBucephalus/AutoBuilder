package main.compile;

import java.awt.geom.Point2D;
import java.util.function.Consumer;

/**
 * Dynamically creates an autonomous Command from an input string of
 * instructions
 * 
 * @author 5985
 */
public abstract class AutoBuilder {
    private static Consumer<String> writeError;
    private static Consumer<Point2D.Double> addPoint;

    /**
     * Compiles an auto string into a command
     * 
     * @param commandInput The auto string, comprised of instructions seperated by
     *                     commas.
     *                     Each instruction is a name followed by arguments.
     *                     Whitespace is ignored.
     *                     For example,
     *                     {@code driveto 1 2, waitfor 3, driveto 4 5 6}
     * @return A command that executes the auto string's instructions in sequence
     */
    public static void compile(Consumer<String> writeError, Consumer<Point2D.Double> addPoint, Point2D.Double start,
            String source) {
        AutoBuilder.writeError = writeError;
        AutoBuilder.addPoint = addPoint;
        // driveto 1 2 becomes [Instruction(driveto, [Value(Num, 1), Value(Num, 1)])]
        var instrs = new Parser(source).parse();
        new CommandGen(start).compile(instrs);
    }

    /**
     * Displays the provided error message on the dashboard.
     */
    protected static void error(Object... message) {
        alert("error: ", message);
    }

    /**
     * Displays the provided warning message on the dashboard.
     */
    protected static void warning(Object... message) {
        alert("warning: ", message);
    }

    /**
     * Displays the provided message on the dashboard with the specified type.
     */
    protected static void alert(String prefix, Object... message) {
        // StringBuilder used to optimise long, multi-part error messages.
        var builder = new StringBuilder();
        builder.append(prefix);
        for (var msgPart : message)
            builder.append(msgPart);
        builder.append("\n");

        writeError.accept(builder.toString());
    }

    protected static void addPoint(Point2D.Double point) {
        addPoint.accept(point);
    }
}
