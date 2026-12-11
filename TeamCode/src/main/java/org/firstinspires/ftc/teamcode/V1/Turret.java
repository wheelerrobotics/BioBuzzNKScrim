package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.V1.pid.PID;

import java.util.function.DoubleUnaryOperator;

@Configurable
public class Turret {
    private final CRServo s1;
    private final CRServo s2;
    private final AnalogInput analogInput;
    private final Limelight3A ll;
    private final Follower f;
    private final Telemetry t;
    private final PID pid;
    //gearing:
    //servo -> turret: 1 servo rev = 1.8 turret revs (compound stage)
    //turret -> encoder: 75:23, encoder meshes directly with the turret gear
    private static final double ENC_TO_TURRET = 23.0 / 75.0; //encoder deg -> turret deg

    //turret angle (same frame as getTurretAngle_rs, in degrees) the turret is at when the opmode inits
    public static double startAngleDegrees = 0;

    //encoder wrap tracking, the encoder turns ~3.26x per turret rev so it wraps every ~110.4 turret deg
    private double lastEncDeg;
    private int encTurns;
    private double zeroOffset;
    private double currentDeg;

    private static final double minAngleDegrees = -180;
    private static final double maxAngleDegrees = 90;
    private double mPos;
    private boolean wasManual = false;
    private final ElapsedTime loopTimer = new ElapsedTime();
    public static double sensitivity = 150; //manual turret speed in deg/sec at full stick
    public static double kP1 = 0.01; //power per degree of error, start small and tune up in Panels
    public static double kI1 = 0;
    public static double kD1 = 0;
    //Limelight tracking gains
    public static double kP2;
    public static double kI2 = 0;
    public static double kD2 = 0;


    public Turret(HardwareMap hardwareMap, Follower f, Telemetry t, Limelight3A ll) {
        s1 = hardwareMap.get(CRServo.class,"s1");
        s2 = hardwareMap.get(CRServo.class,"s2");
        analogInput = hardwareMap.get(AnalogInput.class, "enc");
        this.ll = ll;
        s1.setDirection(DcMotorSimple.Direction.REVERSE);
        s2.setDirection(DcMotorSimple.Direction.REVERSE);
        this.f = f;
        this.t = t;
        mPos = 0;
        pid = PID.pid().kP(kP1).kI(kI1).kD(kD1).setHardware(s1, s2).addFilters(PID.Filters.clipBidirectional()).build();

        //zero: assume the turret is at startAngleDegrees right now
        lastEncDeg = readEncoderDegrees();
        encTurns = 0;
        zeroOffset = lastEncDeg * ENC_TO_TURRET - startAngleDegrees;
        currentDeg = startAngleDegrees;
    }

    private double readEncoderDegrees() {
        return analogInput.getVoltage() / analogInput.getMaxVoltage() * 360;
    }

    private double readTurretDegrees() {
        double encDeg = readEncoderDegrees();

        double delta = encDeg - lastEncDeg;
        if (delta < -180) encTurns++;      //359 -> 1: wrapped forward
        else if (delta > 180) encTurns--;  //1 -> 359: wrapped backward
        lastEncDeg = encDeg;

        double turretDeg = (encTurns * 360 + encDeg) * ENC_TO_TURRET - zeroOffset;

        t.addData("turret enc volts", analogInput.getVoltage());
        t.addData("turret enc deg", encDeg);
        t.addData("turret enc turns", encTurns);
        t.addData("turret current deg", turretDeg);
        return turretDeg;
    }

    public double getCurrentDegrees() {
        return currentDeg;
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
        double dt = Math.min(loopTimer.seconds(), 0.1); //cap so the first loop after init doesn't jump
        loopTimer.reset();

        boolean manual = gamepad.right_trigger > 0.3;
        if (manual) {
            if (!wasManual) {
                mPos = currentDeg; //start from where the turret is so it doesn't snap
            }
            mPos += -gamepad.left_stick_x * sensitivity * dt;
            mPos = Range.clip(mPos, minAngleDegrees, maxAngleDegrees); //no wind up past the limits
            wasManual = true;
            manualUpdate(mPos);
            return;
        }
        wasManual = false;
        manualUpdate(deg);
    }

    public void manualUpdate(double degrees) {
        currentDeg = readTurretDegrees();
        pid.setkP(kP1);
        pid.setkI(kI1);
        pid.setkD(kD1);
        degrees = Range.clip(
                degrees,
                minAngleDegrees,
                maxAngleDegrees
        );
        t.addData("turret target deg", degrees);
        t.addData("turret error deg", degrees - currentDeg);

        pid.update(degrees, currentDeg);
    }

    public void llUpdate() {
        currentDeg = readTurretDegrees(); //keep wrap tracking alive
        pid.setkP(kP2);
        pid.setkI(kI2);
        pid.setkD(kD2);
        double x = TargetHelper.getIdealResult(ll.getLatestResult()).getTargetXDegrees();
        pid.update(0, x);
    }

}
