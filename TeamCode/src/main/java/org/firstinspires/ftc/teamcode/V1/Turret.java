package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Configurable
public class Turret {
    private final Servo s1;
    private final Servo s2;
    private final Follower f;
    private final Telemetry t;
    public static double servoRatio = 1/1.8/360;

    //36:75 top
    //servo 90:24
    //ratio 1:1.8

    private static final double minAngleDegrees = -180;
    private static final double maxAngleDegrees = 90;
    private double mPos;
    public static double sensitivity = 3;

    public Turret(HardwareMap hardwareMap, Follower f, Telemetry t) {
        s1 = hardwareMap.get(Servo.class,"s1");
        s2 = hardwareMap.get(Servo.class,"s2");
        s1.setDirection(Servo.Direction.REVERSE);
        s2.setDirection(Servo.Direction.REVERSE);
        this.f = f;
        this.t = t;
        mPos = 0;
    }

    private double getTurretAngle_rs() {
        double y = PoseLib.targetPose().y() - f.pose().y() ;
        double x = PoseLib.targetPose().x() - f.pose().x();
        double targetAngle_fs = Math.atan2(y,x);
        t.addData("TargetAngle_fs", targetAngle_fs);
        t.addData("heading", f.pose().heading());
        double targetAngle_rs = targetAngle_fs - f.pose().heading();// - Math.PI;
        targetAngle_rs = Math.atan2(
                Math.sin(targetAngle_rs),
                Math.cos(targetAngle_rs)
        );
        t.addData("TargetAngle_rs", targetAngle_rs);
        return targetAngle_rs;
    }



    public void update(Gamepad gamepad) {
        if (gamepad.right_trigger > 0.3) {
            mPos += -gamepad.left_stick_x * sensitivity;
            toPos(mPos);
            return;
        }
        update();
    }

    public void update() {
        double deg = Math.toDegrees(getTurretAngle_rs());
        toPos(deg);
    }

    public void toPos(double degrees) {
        degrees = Range.clip(
                degrees,
                minAngleDegrees,
                maxAngleDegrees
        );
        t.addData("turret target degrees", degrees);
        t.addData("turret target deg from servo 0", (degrees+180));

        double pos = (degrees+180)*servoRatio;
        t.addData("turret servo pos", pos);

        s1.setPosition(pos);
        s2.setPosition(pos);
    }

}
