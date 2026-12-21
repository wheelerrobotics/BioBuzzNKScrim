package org.firstinspires.ftc.teamcode.V1;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.lighting.Lights;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Robot {
    public final Follower follower;
    public final Shooter shooter;
    public final Transfer transfer;
    public final Turret turret;
    public final Lights lights;
    public final SRS srsinstance;

    public Robot(OpMode opMode) { //ts basic
        follower = Constants.create(opMode.hardwareMap);
        transfer = new Transfer(opMode.hardwareMap);
        shooter = new Shooter(opMode.hardwareMap, follower);
        turret = new Turret(opMode.hardwareMap, follower, opMode.telemetry);
        srsinstance = new SRS(opMode.hardwareMap);
        lights = new Lights(opMode.hardwareMap, follower);
    }

}
