package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Config;

/**
 * Flower intake lever (Positional Servo Subsystem):
 * Moves a positional servo (e.g., goBILDA Torque Servo) to locked degree angles.
 *
 *   START = Config.FLOWER_LEVER_START_DEGREES  (0 degrees)
 *   DOWN  = Config.FLOWER_LEVER_DOWN_DEGREES   (e.g., 120 degrees)
 *
 * In TeleOp, D-pad right toggles between START and DOWN. The servo holds (locks)
 * whichever position it was last sent to.
 */
public class FlowerIntake {
    private final Servo servo;

    private boolean down = false;
    private boolean lastToggle = false;

    public FlowerIntake(HardwareMap hardwareMap) {
        servo = hardwareMap.tryGet(Servo.class, Config.FLOWER_SERVO_NAME);
        if (servo != null && Config.FLOWER_SERVO_REVERSED) {
            servo.setDirection(Servo.Direction.REVERSE);
        }
    }

    /** True if the servo was found in the Robot Configuration. */
    public boolean isAvailable() {
        return servo != null;
    }

    /** Move to the starting position (0 degrees) and hold there. */
    public void holdStart() {
        down = false;
        setDegrees(Config.FLOWER_LEVER_START_DEGREES);
    }

    /** Move the lever down to the configured target angle and hold there. */
    public void holdDown() {
        down = true;
        setDegrees(Config.FLOWER_LEVER_DOWN_DEGREES);
    }

    /** Switch between start and down positions. */
    public void toggle() {
        if (down) {
            holdStart();
        } else {
            holdDown();
        }
    }

    /**
     * TeleOp control. Call once per loop with the D-pad right button.
     * Each press toggles once, even if the button is held.
     */
    public void handleButton(boolean toggleButton) {
        if (toggleButton && !lastToggle) toggle();
        lastToggle = toggleButton;
    }

    public boolean isDown() {
        return down;
    }

    /** The target angle the lever is being held at, for telemetry. */
    public double getTargetDegrees() {
        return down ? Config.FLOWER_LEVER_DOWN_DEGREES : Config.FLOWER_LEVER_START_DEGREES;
    }

    /** Converts degrees to a servo position (0.0 to 1.0) based on max range degrees. */
    private void setDegrees(double degrees) {
        if (servo == null) return;
        double position = degrees / Config.FLOWER_SERVO_RANGE_DEGREES;
        servo.setPosition(Math.max(0.0, Math.min(1.0, position)));
    }

    /** Optional per-loop update call. */
    public void update() {
        // Positional servo automatically holds its position once set.
    }
}
