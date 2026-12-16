package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.FlowerIntake;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.ShooterServos;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

/**
 * Owns every part of the robot: the Pedro follower (drivetrain + localizer) and all subsystems.
 * Both Autonomous and TeleOp build one Robot, so they always start from identical setup.
 *
 * To add a mechanism: create a class in subsystems/, add a field here, construct it in the
 * constructor, and (if it needs per-loop work) call its update() inside update().
 */
public class Robot {
    public final Follower follower;
    public final Intake intake;
    public final Transfer transfer;
    public final Shooter shooter;
    public final Vision vision;
    public final ShooterServos shooterServos;
    public final FlowerIntake flowerIntake;

    // While true, update() runs the transfer only when the shooter is at speed (see startShootFeed()).
    private boolean shootFeeding = false;

    public Robot(HardwareMap hardwareMap) {
        follower = Constants.create(hardwareMap);
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap);
        vision = new Vision(hardwareMap);
        shooterServos = new ShooterServos(hardwareMap);
        flowerIntake = new FlowerIntake(hardwareMap);
        vision.start();
    }

    /** Tell Pedro where the robot is sitting at the start of the match. */
    public void setStartPose(Pose pose) {
        follower.setPose(pose);
        follower.update();
    }

    /** Call once per loop. */
    public void update() {
        follower.update();
        vision.update();
        shooterServos.update();
        flowerIntake.update();

        if (shootFeeding) {
            if (shooter.isReadyToFeed()) {
                transfer.feed();
            } else {
                transfer.stop();
            }
        }
    }

    /**
     * Start shooting (used by the autos): runs the intake, and the transfer feeds pollen whenever
     * the shooter is at speed. After each shot slows the wheel, the transfer pauses until it recovers.
     * Needs update() to be called every loop (BaseAuto does this).
     */
    public void startShootFeed() {
        shootFeeding = true;
        intake.run();
    }

    /** Stop shooting: stops the intake and transfer (the shooter keeps whatever it was doing). */
    public void stopShootFeed() {
        shootFeeding = false;
        intake.stop();
        transfer.stop();
    }

    /** Call when the OpMode ends. */
    public void stop() {
        shootFeeding = false;
        intake.stop();
        transfer.stop();
        shooter.stop();
        vision.stop();
    }
}
