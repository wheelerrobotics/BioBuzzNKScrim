package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.V1.pid.PID;

import java.util.function.DoubleUnaryOperator;

@Configurable
public class Turret {
    private final CRServo s1;
    private final CRServo s2;
    private final AnalogInput encoder;
    private final AnalogInput axon;
    private final Limelight3A ll;
    private final Follower f;
    private final Telemetry t;
    private final PID pid;
    public static double servoRatio = (double) 75 /23/360;

    //36:75 top
    //servo 90:24
    //ratio 1:1.8

    private static final double minAngleDegrees = -180;
    private static final double maxAngleDegrees = 90;
    private double mPos;
    public static double sensitivity = 3;
    public static double kP1;
    public static double kP2;
    private double lastV;
    private int loops = 0;
    private double lastTime = 0;


    public Turret(HardwareMap hardwareMap, Follower f, Telemetry t, Limelight3A ll) {
        s1 = hardwareMap.get(CRServo.class,"s1");
        s2 = hardwareMap.get(CRServo.class,"s2");
        encoder = hardwareMap.get(AnalogInput.class, "enc");
        axon = hardwareMap.get(AnalogInput.class, "axon");
        this.ll = ll;
        s1.setDirection(DcMotorSimple.Direction.REVERSE);
        s2.setDirection(DcMotorSimple.Direction.REVERSE);
        this.f = f;
        this.t = t;
        mPos = 0;
        pid = PID.pid().kP(kP1).setHardware(s1, s2).addFilters(PID.Filters.clip()).build();
        lastV = encoder.getVoltage();
    }

    private DoubleUnaryOperator invert() { //might be needed?
        return v -> -v;
    }

    private double getTurretAngle_rs() {
        double y = PoseLib.targetPose().y() - f.pose().y() ;
        double x = PoseLib.targetPose().x() - f.pose().x();
        double targetAngle_fs = Math.atan2(y,x);
        t.addData("TargetAngle_fs", targetAngle_fs);
        t.addData("heading", f.pose().heading());
        double targetAngle_rs = targetAngle_fs - f.pose().heading() - Math.PI;
        targetAngle_rs = Math.atan2(
                Math.sin(targetAngle_rs),
                Math.cos(targetAngle_rs)
        );
        t.addData("TargetAngle_rs", targetAngle_rs);
        return targetAngle_rs;
    }

    public void update(Gamepad gamepad) {
        double deg = Math.toDegrees(getTurretAngle_rs());
        if (gamepad.right_trigger > 0.3) {
            mPos += -gamepad.left_stick_x * sensitivity;
            manualUpdate(mPos);
            return;
        }
        manualUpdate(deg);
    }

    public static boolean checkPosChange(double old, double n) {
        if (old > 2.75) {
            return n < 0.66;
        } else if (old < 0.66) {
            return n > 2.75;
        }
        return false;
    }

    public double getEncoder() {
        double v = encoder.getVoltage();
        double change = lastV - v;

        if (System.currentTimeMillis() - lastTime > 40) {
            if (Math.abs(change)>0.5){
            loops += (int) Math.signum(change);
            t.addData("threshold", "yes");
            }
        }

        lastV = v;

        t.addData("loops", loops);
        t.addData("v", v);
        t.addData("threshold", "no");

        return loops * 3.3 + v;
    }

    public void manualUpdate(double degrees) {
        pid.setkP(kP1);
        degrees = Range.clip(
                degrees,
                minAngleDegrees,
                maxAngleDegrees
        );

        t.addData("turret target degrees", degrees);

        double pos = (degrees+180)*servoRatio;
        t.addData("pos", pos);

        double cVal = getEncoder()/3.3;
        t.addData("cVal", cVal);

        pid.update(pos, cVal);
    }

    public void llUpdate() {
        pid.setkP(kP2);
        double x = TargetHelper.getIdealResult(ll.getLatestResult()).getTargetXDegrees();
        pid.update(0, x);
    }

}
