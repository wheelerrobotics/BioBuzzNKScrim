package org.firstinspires.ftc.teamcode.V1;

import static com.pedropathing.ivy.Scheduler.execute;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.lighting.Lights;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.jetbrains.annotations.NotNull;

public class Robot {
    public final Follower follower;
    public final Shooter shooter;
    public final Transfer transfer;
    public final Turret turret;
    public final Lights lights;
    @NotNull
    private final OpMode opMode;
    public final SRS srsInstance;

    public Robot(OpMode opMode) { //ts basic
        follower = Constants.create(opMode.hardwareMap);
        transfer = new Transfer(opMode.hardwareMap);
        shooter = new Shooter(opMode.hardwareMap, follower);
        turret = new Turret(opMode.hardwareMap, follower, opMode.telemetry);
        srsInstance = new SRSimpl(opMode.hardwareMap);
        lights = new Lights(srsInstance, opMode.hardwareMap, follower);
        this.opMode = opMode;
    }
    
    private void update() { // shared upate method
        PoseLib.update(follower);
        execute(); //ivy
        follower.update();
        opMode.telemetry.addData("pose", follower.pose().toString());
        shooter.telemetry(opMode.telemetry);
        srsInstance.update();
        lights.update();
        shooter.updateLut();
    }

    public void tele() { //tele specific update
        turret.update(opMode.gamepad2); //update turret w/ manual functions
        update();
    }

    public void auto() { //auto specific update
        turret.update();
        update();
    }

}
