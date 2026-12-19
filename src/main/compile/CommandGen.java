package main.compile;

import java.awt.geom.Point2D;
import java.util.List;

import main.Main;
import main.compile.ParsedRepr.*;

/**
 * Builds the final auto command from a list of {@link ParsedRepr.Instruction
 * Instructions}
 */
public class CommandGen {
    /** Used to track the pose the robot will be at over the course of the auto. */
    private Point2D.Double point;

    public CommandGen(Point2D.Double start) {
        point = start;
    }

    /**
     * Runs the actual compilation process, compiling each instruction into a
     * command and adding that to the final command group
     * 
     * @return The final auto command
     */
    public void compile(List<Instruction> instrs) {
        AutoBuilder.addPoint(point);

        // Iterate over each instruction, calling a seperate function that handles the
        // actual compilation logic and handling any errors that arise
        // This design means that the actual compilation logic is seperated from the
        // error handling, and doesn't have to consider them
        for (int pos = 0; pos < instrs.size(); pos++) {
            var instr = instrs.get(pos);

            try {
                compileInstr(instr);
            } catch (TypeMismatchException e) {
                // Example output: "argument `false` of instruction 0 (`intake`) has type Text,
                // expected Bool"
                AutoBuilder.error(
                        "argument `",
                        e.found.value(),
                        "` of instruction ",
                        pos + 1,
                        " (`",
                        instr.type(),
                        "`) has type ",
                        e.found.type(),
                        ", expected ",
                        e.expected);
            } catch (ArgCountException e) {
                // Example output: "instruction 0 (`follow`) has 0 arguments, expected 1"
                AutoBuilder.error(
                        "instruction ",
                        pos + 1,
                        " (`",
                        instr.type(),
                        "`) has ",
                        e.found,
                        " arguments, expected ",
                        e.expected);
            } catch (GeneralException e) {
                AutoBuilder.error((Object[]) e.msg);
            }
        }
    }

    /**
     * Performs the actual compilation logic for each instruction type, seperate
     * from the error handling done in {@link #compile()}
     * <p>
     * 
     * Most of the errors are handled as exceptions, which are thrown by helper
     * methods
     * and implicitly get rethrown by this to be caught in {@link #compile()}
     */
    private void compileInstr(Instruction instr) throws TypeMismatchException, ArgCountException, GeneralException {
        switch (instr.type()) {
            /* Evergreen Instructions */
            // driveto x y r - Go to pose `x`, `y`, `r` (alliance origin relative). `r`
            // optional, maintains current rotation if omitted
            case driveto -> compileDriveTo(instr);
            // driveby x y - Relative drive
            case driveby -> compileDriveBy(instr);
            // follow n - Follow the path with name `n` in Path.autoPaths
            case follow -> compileFollow(instr);
            default -> {
            }
        }
    }

    private void compileDriveTo(Instruction instr) throws TypeMismatchException, ArgCountException {
        // Some extra handling is required due to the optional argument
        if (instr.args().length > 2) {
            instr.assertArgCount(3);
        } else {
            instr.assertArgCount(2);
        }

        // Clamp the target pose to at least half a meter from the field walls and the
        // midline for safety and to handle mis-inputs
        // If either value changes as a result of this clamping, we provide a warning
        // but still continue
        double xArg = instr.arg(0).asNum();
        double x = clamp(xArg, 0.5, (Main.fieldLength / 2) - 0.5);
        if (x != xArg)
            AutoBuilder.warning("x of `", xArg, "` was clamped to `", x, "`");
        double yArg = instr.arg(1).asNum();
        double y = clamp(yArg, 0.5, Main.fieldWidth - 0.5);
        if (y != yArg)
            AutoBuilder.warning("y of `", yArg, "` was clamped to `", y, "`");

        point = new Point2D.Double(x, y);
        AutoBuilder.addPoint(point);
    }

    private void compileDriveBy(Instruction instr) throws TypeMismatchException, ArgCountException {
        instr.assertArgCount(2);

        var xOffset = instr.arg(0).asNum();
        var yOffset = instr.arg(1).asNum();
        point = new Point2D.Double(point.x + xOffset, point.y + yOffset);
        AutoBuilder.addPoint(point);
    }

    private void compileFollow(Instruction instr) throws TypeMismatchException, ArgCountException, GeneralException {
        instr.assertArgCount(1);

        var pathName = instr.arg(0).asText();
        // var path = Path.autoPaths.get(pathName);

        // if (path == null)
        // throw new GeneralException("no path `" + pathName + "`");

        // point = path.targetPose();

        // path.display("Auto Path");
        // TODO
    }

    private static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(value, high));
    }
}
