package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.Config;

/**
 * Shooter mechanism: one motor that launches game pieces.
 *
 * Uses closed-loop velocity (PIDF) control: instead of a fixed power, the shooter holds a target
 * speed in encoder ticks per second. When a pollen slows the wheel, the Control Hub's PIDF loop
 * pushes more power (up to 100%) until it is back on target, so it recovers faster and shots stay
 * the same as the battery drains.
 *
 * REQUIRES the shooter motor's encoder cable plugged into the hub (same port number as the motor),
 * and the correct motor type selected in the Robot Configuration.
 *
 * Target speed and PIDF gains live in Config. Tune them while watching the MainTeleOp shooter telemetry.
 */
public class Shooter {
    private final DcMotorEx motor;

    private boolean shooterOn = false;
    private boolean previousCircle = false;

    private double targetVelocity = 0;   // ticks per second; 0 = not under velocity control
    private final double runVelocity;    // speed that run() spins to
    private double maxVelocity;          // motor's achievable top speed, from its configured motor type

    public Shooter(HardwareMap hardwareMap) {
        motor = hardwareMap.tryGet(DcMotorEx.class, Config.SHOOTER_MOTOR_NAME);

        if (motor != null) {
            motor.setDirection(Config.SHOOTER_DIRECTION);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            maxVelocity = motor.getMotorType().getAchieveableMaxTicksPerSecond();
        }

        // Target speed: Config value, or (if 0) the same fraction of top speed as the old fixed power.
        runVelocity = Config.SHOOTER_TARGET_VELOCITY > 0
                ? Config.SHOOTER_TARGET_VELOCITY
                : Config.SHOOTER_POWER * maxVelocity;

        // Gains: Config values, or (if F is 0) REV's starting point derived from the motor's top speed:
        //   F = 32767 / max ticks per second,  P = 0.1 * F,  I = 0.1 * P,  D = 0
        if (Config.SHOOTER_KF > 0) {
            setPIDF(Config.SHOOTER_KP, Config.SHOOTER_KI, Config.SHOOTER_KD, Config.SHOOTER_KF);
        } else {
            double f = maxVelocity > 0 ? 32767.0 / maxVelocity : 0;
            setPIDF(0.1 * f, 0.01 * f, 0, f);
        }
    }

    /** True if the shooter motor was found in Robot Configuration. */
    public boolean isAvailable() {
        return motor != null;
    }

    /**
     * Toggle shooter using Circle.
     * Call repeatedly inside the TeleOp loop.
     */
    public void update(boolean circlePressed) {
        if (circlePressed && !previousCircle) {
            shooterOn = !shooterOn;
        }

        previousCircle = circlePressed;

        if (shooterOn) {
            run();
        } else {
            stop();
        }
    }

    /** Start the shooter at the target speed. */
    public void run() {
        setVelocity(runVelocity);
    }

    /** Reverse the shooter. */
    public void reverse() {
        setPower(Config.SHOOTER_OUTTAKE_POWER);
    }

    /** Stop the shooter (coasts down). */
    public void stop() {
        setPower(0);
    }

    /** Spin at a specific speed, in encoder ticks per second. */
    public void setVelocity(double ticksPerSecond) {
        targetVelocity = ticksPerSecond;
        if (motor != null) {
            motor.setVelocity(ticksPerSecond);
        }
    }

    /**
     * Manual control, outside of the target-speed loop. Because the motor runs in RUN_USING_ENCODER,
     * the hub treats this as a fraction of top speed: 0 still stops, -1.0 is still full reverse.
     */
    public void setPower(double power) {
        targetVelocity = 0;
        if (motor != null) {
            motor.setPower(power);
        }
    }

    /** Send new PIDF gains to the hub. */
    public void setPIDF(double p, double i, double d, double f) {
        if (motor != null) {
            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
        }
    }

    /** Top speed (ticks per second) for the motor type selected in the Robot Configuration. */
    public double getMaxVelocity() {
        return maxVelocity;
    }

    public double getPower() {
        return motor != null ? motor.getPower() : 0;
    }

    /** Measured wheel speed, ticks per second. */
    public double getVelocity() {
        return motor != null ? motor.getVelocity() : 0;
    }

    /** Speed currently being held, ticks per second (0 when stopped or in manual power). */
    public double getTargetVelocity() {
        return targetVelocity;
    }

    /** True when the wheel is within Config.SHOOTER_AT_SPEED_TOLERANCE of the target speed. */
    public boolean isAtSpeed() {
        if (targetVelocity <= 0) {
            return false;
        }
        return Math.abs(getVelocity() - targetVelocity) <= targetVelocity * Config.SHOOTER_AT_SPEED_TOLERANCE;
    }

    /**
     * True when it is OK to push pollen into the shooter: either the shooter is spinning at speed,
     * or it is not spinning at all. Used by the autos (Robot.startShootFeed()).
     */
    public boolean isReadyToFeed() {
        return targetVelocity <= 0 || isAtSpeed();
    }

    public boolean isRunning() {
        return targetVelocity > 0 || Math.abs(getPower()) > 0.01;
    }
}
