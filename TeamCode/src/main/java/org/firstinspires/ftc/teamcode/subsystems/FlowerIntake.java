package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Config;

/**
 * Flower intake lever: one servo that moves a lever between two locked angles.
 *
 *   START = Config.FLOWER_LEVER_START_DEGREES  (0 degrees)
 *   DOWN  = Config.FLOWER_LEVER_DOWN_DEGREES   (120 degrees)
 *
 * Auto and TeleOp call holdStart() right after START so the lever begins locked at 0 degrees.
 * In TeleOp, D-pad right toggles between START and DOWN. The servo holds (locks) whichever
 * position it was last sent to.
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
        // Intentionally NO setPosition() here: the servo stays still during INIT and only
        // moves once holdStart() is called after START.
    }

    /** True if the servo was found in the Robot Configuration. */
    public boolean isAvailable() {
        return servo != null;
    }

    /** Move to the starting position (0 degrees) and lock there. */
    public void holdStart() {
        down = false;
        setDegrees(Config.FLOWER_LEVER_START_DEGREES);
    }

    /** Move the lever down to 120 degrees and lock there. */
    public void holdDown() {
        down = true;
        setDegrees(Config.FLOWER_LEVER_DOWN_DEGREES);
    }

    /** Switch between start (0) and down (120). */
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

    /** The angle the lever is being held at, for telemetry. */
    public double getTargetDegrees() {
        return down ? Config.FLOWER_LEVER_DOWN_DEGREES : Config.FLOWER_LEVER_START_DEGREES;
    }

    /** Converts degrees to a servo position (0.0 to 1.0) using the servo's full range. */
    private void setDegrees(double degrees) {
        if (servo == null) return;
        double position = degrees / Config.FLOWER_SERVO_RANGE_DEGREES;
        servo.setPosition(Math.max(0.0, Math.min(1.0, position)));
    }
}
