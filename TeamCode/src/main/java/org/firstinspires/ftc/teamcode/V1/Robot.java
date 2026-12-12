package org.firstinspires.ftc.teamcode.V1;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.lighting.Lights;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Robot {
    public final Follower follower;
    public final Shooter shooter;
    public final Transfer transfer;
    public final Turret turret;
    public final Limelight3A ll;
    public final Lights lights;

    public Robot(OpMode opMode) { //ts basic
        follower = Constants.create(opMode.hardwareMap);
        ll = opMode.hardwareMap.get(Limelight3A.class, "limelight");
        ll.start();
        transfer = new Transfer(opMode.hardwareMap);
        shooter = new Shooter(opMode.hardwareMap, follower);
        turret = new Turret(opMode.hardwareMap, follower, opMode.telemetry, ll);
        SRS.init(opMode.hardwareMap);
        lights = new Lights(opMode.hardwareMap, follower);
    }

}
