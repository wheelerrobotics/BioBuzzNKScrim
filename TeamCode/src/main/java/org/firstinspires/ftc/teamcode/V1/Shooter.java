package org.firstinspires.ftc.teamcode.V1;

import static org.firstinspires.ftc.teamcode.V1.pid.PID.Filters.clip;
import static org.firstinspires.ftc.teamcode.V1.pid.PID.pid;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.util.InterpLUT;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.V1.pid.PID;

import java.util.Arrays;

@Configurable
public class Shooter {
    private final DcMotorEx shooter;
    private final Servo hood;
    private final Servo stopper;
    private final PID pid;
    private final Follower f;

    //Configurables
    public static double closePosTPS = 1390;
    public static double closePosHood = 0.08; //0.37
    public static double farPosTPS = 1480;
    public static double farPosHood = 0.21; //0.5
    public static double inPos = 1;
    public static double outPos = 0.75;
    public static double kP = 0.06; //strength of motor compensation
    public static double kI = 0.0000;
    public static double kD = 0;
    public static double autoTPS = 1470;
    public static Double[] speeds = {1350.0, 1350.0, 1410.0, 1490.0, 1490.0};
    public static Double[] hoods = {0.07, 0.07, 0.12, 0.21, 0.21};
    public static Double[] distances = {0.0, 20.0, 32.0, 49.0, Double.MAX_VALUE};
    private InterpLUT shooterLut; private InterpLUT hoodLut;

    //Variables
    public static double shooterTargetTPS; // current speed for P controller
    public static double maxError = 100;

    public Shooter(HardwareMap hardwareMap, Follower f) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        hood = hardwareMap.get(Servo.class, "hood");
        stopper = hardwareMap.get(Servo.class, "stopper");
        this.f = f;

        shooterTargetTPS = closePosTPS; //reset tps

        assignLut();

        in();
        pid = pid().kP(kP).addFilters(clip()).setHardware(shooter).build();
    }

    public void assignLut() {
        shooterLut = new InterpLUT(Arrays.asList(distances), Arrays.asList(speeds));
        shooterLut.createLUT();
        hoodLut = new InterpLUT(Arrays.asList(distances), Arrays.asList(hoods));
        hoodLut.createLUT();
    }

    public void auto() {
        setSpeed(autoTPS);
        hood.setPosition(farPosHood);
    }

    public void in() {
        stopper.setPosition(inPos); //stopper in
    }

    public void out() {
        stopper.setPosition(outPos); //stopper out
    }

    public void off() {
        shooterTargetTPS = 0;
        shooter.setPower(0);
    }

    public void telemetry(Telemetry t) {
        t.addData("velocity", shooter.getVelocity());
        t.addData("setpoint", shooterTargetTPS);
        t.addData("error", shooterTargetTPS - shooter.getVelocity());
        t.addData("power", shooter.getPower());
        t.addData("current", shooter.getCurrent(CurrentUnit.AMPS));
    }

    private static void setSpeed(double nSpeed) {
        shooterTargetTPS = nSpeed;
    }

    public void update() {
        pid.update(shooterTargetTPS, DcMotorEx::getVelocity);
    }

    public void updateLut() {
        assignLut(); //fixme
        double distance = f.pose().distance(PoseLib.targetPose());
        shooterTargetTPS = shooterLut.get(distance);
        hood.setPosition(hoodLut.get(distance));
        pid.update(shooterTargetTPS, DcMotorEx::getVelocity);
    }

    public void shoot(Runnable transferOn, Runnable transferOff) {
        if (pid.getLastError() < maxError) {
            transferOn.run();
        } else {
            transferOff.run();
        }
    }

    public Servo getHood() {
        return hood;
    }
}
