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
    public static double servoRatio =  75.0/23.0/360.0;
    private static final double minAngleDegrees = -180;
    private static final double maxAngleDegrees = 90;
    private double mPos;
    public static double sensitivity = 3;
    public static double kP1 = 0.4;
    public static double kI1 = 0.005;
    public static double kP2 = 0.2;
    public static double kI2 = 0.0;

    private static double l0Min = 0.06;
    public static double l0Max = 0.575;
    public static double l1Min = 0.61;
    public static double l1Max = 1.14;
    public static double l2Min = 1.17;
    public static double min = 0.2;
    public static double thing = 0.8;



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
        pid = PID.pid().kP(kP1).setHardware(s1, s2).build();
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
        if (gamepad.right_trigger > 0.3) {//manual override
            mPos += -gamepad.left_stick_x * sensitivity;
            mPos += -gamepad.left_stick_x * sensitivity;
            mPos = Range.clip(mPos, minAngleDegrees, maxAngleDegrees);
            manualUpdate(mPos, getEncoder());
            return;
        }

        if (TargetHelper.getIdealResult(ll.getLatestResult()) != null) {
            llUpdate();
            t.addData("llcansee", true);
            return;
        }

        t.addData("llcansee", false);
        double deg = Math.toDegrees(getTurretAngle_rs()); //get target
        manualUpdate(deg, getEncoder());
    }

    public double getEncoder() {
        double encoderVoltage = encoder.getVoltage();
        double axonVoltage = axon.getVoltage();

        int loops;
        if (axonVoltage <= l0Min) {
            loops = -1;
        } else if (axonVoltage <= l0Max) {
            loops = encoderVoltage > 3.2 ? -1 : 0;
        } else if (axonVoltage <= l1Min) {
            loops = encoderVoltage > 1.65 ? 0 : 1;
        } else if (axonVoltage <= l1Max) {
            loops = 1;
        } else if (axonVoltage <= l2Min) {
            loops = encoderVoltage > 1.65 ? 1 : 2;
        } else {
            loops = 2;
        }


        t.addData("loops", loops);
        t.addData("v", encoderVoltage);
        t.addData("threshold", "no");

        return loops * 3.3 + encoderVoltage;
    }

    public void manualUpdate(double targetDegrees, double cVal) {
        t.addData("statusofturret", "odo");
        pid.setkP(kP1);
        pid.setkI(kI1);
        targetDegrees = Range.clip(
                targetDegrees,
                minAngleDegrees,
                maxAngleDegrees
        );

        t.addData("turret target degrees", targetDegrees);

        double pos = (targetDegrees+180)*servoRatio;
        t.addData("pos", pos);

        cVal = cVal/3.3;
        t.addData("cVal", cVal);

        pid.update(pos, cVal);
    }

    public void llUpdate() {
        t.addData("statusofturret", "ll");
        pid.setkP(kP2);
        pid.setkI(kI2);
        double x = TargetHelper.getIdealResult(ll.getLatestResult()).getTargetXDegrees();
        double currentDegrees = (getEncoder() / 3.3) / servoRatio - 180;
        if (currentDegrees - x > maxAngleDegrees) {
            manualUpdate(maxAngleDegrees, getEncoder());
            return;
        } else if (currentDegrees - x < minAngleDegrees) {
            manualUpdate(minAngleDegrees, getEncoder());
            return;
        }
        pid.update(0, x);
    }

}
