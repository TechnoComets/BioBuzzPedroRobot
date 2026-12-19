
package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Config;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Drive;

@TeleOp(name = "Two Controller", group = "TeleOp")
public class TwoController extends LinearOpMode {

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap);
        Drive drive = new Drive(hardwareMap);

        robot.vision.useAprilTags();

        telemetry.addData("Intake found", robot.intake.isAvailable());
        telemetry.addData("Transfer found", robot.transfer.isAvailable());
        telemetry.addData("Limelight found", robot.vision.isAvailable());
        telemetry.addData("Shooter Left found", robot.shooterServos.isLeftAvailable());
        telemetry.addData("Shooter Right found", robot.shooterServos.isRightAvailable());
        telemetry.addData("Flower servo found", robot.flowerIntake.isAvailable());
        telemetry.addLine("Ready. Press START.");
        telemetry.update();

        waitForStart();

        boolean lastA = false;
        boolean lastB = false;

        try {
            while (opModeIsActive()) {

                robot.vision.update();
                robot.shooterServos.update();

                // ---- GAMEPAD 1: Vision pipeline switching ----
                if (gamepad1.a && !lastA) robot.vision.useAprilTags();
                if (gamepad1.b && !lastB) robot.vision.useColor();

                lastA = gamepad1.a;
                lastB = gamepad1.b;

                // ---- GAMEPAD 1: Drive ----
                double forward = -gamepad1.left_stick_y;
                double strafe = gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;

                boolean aiming = gamepad1.x && robot.vision.hasTarget();

                if (aiming) {
                    double aimTurn = Config.AIM_KP * robot.vision.getTx();

                    turn = Math.max(
                            -Config.AIM_MAX_TURN,
                            Math.min(Config.AIM_MAX_TURN, aimTurn)
                    );
                }

                double scale = gamepad1.right_bumper
                        ? Config.SLOW_MODE_SCALE : 1.0;

                drive.drive(forward, strafe, turn, scale);

                // ---- GAMEPAD 1: Regular intake ----
                if (gamepad1.right_trigger > Config.TRIGGER_DEADZONE) {
                    robot.intake.run();
                } else if (gamepad1.left_trigger > Config.TRIGGER_DEADZONE) {
                    robot.intake.reverse();
                } else {
                    robot.intake.stop();
                }

                // ---- GAMEPAD 2: Transfer ----
                if (gamepad2.left_bumper) {
                    robot.transfer.feed();
                } else if (gamepad2.y) {
                    robot.transfer.reverse();
                } else {
                    robot.transfer.stop();
                }

                // ---- GAMEPAD 2: Shooter adjustment servos ----
                robot.shooterServos.handleButtons(
                        gamepad2.dpad_left,
                        gamepad2.dpad_up,
                        gamepad2.dpad_down
                );

                // ---- GAMEPAD 1: Flower intake ----
                robot.flowerIntake.handleButton(gamepad1.dpad_right);

                // ---- GAMEPAD 2: Shooter ----
                robot.shooter.update(gamepad2.circle);

                // ---- Telemetry ----
                telemetry.addData("Drive slow mode", gamepad1.right_bumper);
                telemetry.addData("Intake running", robot.intake.isRunning());
                telemetry.addData("Transfer running", robot.transfer.isRunning());

                telemetry.addData(
                        "Pipeline",
                        robot.vision.getActivePipeline() == Config.PIPELINE_APRILTAG
                                ? "AprilTag" : "Color"
                );

                telemetry.addData("Target seen", robot.vision.hasTarget());
                telemetry.addData("tx", robot.vision.getTx());
                telemetry.addData("Auto-aim active", aiming);

                telemetry.addData("Shooter Left found", robot.shooterServos.isLeftAvailable());
                telemetry.addData("Shooter Right found", robot.shooterServos.isRightAvailable());
                telemetry.addData("Shooter servos locked", robot.shooterServos.isLocked());
                telemetry.addData(
                        "Shooter servo position",
                        "%.2f",
                        robot.shooterServos.getLockPosition()
                );
                telemetry.addData(
                        "Shooter servo last change",
                        robot.shooterServos.getLastChange()
                );

                telemetry.addData(
                        "Shooter speed (tps)",
                        "%.0f / %.0f",
                        robot.shooter.getVelocity(),
                        robot.shooter.getTargetVelocity()
                );

                telemetry.addData("Shooter at speed", robot.shooter.isAtSpeed());
                telemetry.addData(
                        "Flower lever",
                        "%.0f deg",
                        robot.flowerIntake.getTargetDegrees()
                );

                telemetry.update();
            }
        } finally {
            drive.stop();
            robot.stop();
        }
    }
}
