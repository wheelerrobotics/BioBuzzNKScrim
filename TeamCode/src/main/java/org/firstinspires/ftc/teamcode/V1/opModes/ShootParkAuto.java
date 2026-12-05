package org.firstinspires.ftc.teamcode.V1.opModes;


import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;


@Configurable
public class ShootParkAuto extends OpMode {

    Robot r;
    private ElapsedTime shootTimeMSr;
    private ElapsedTime actionTimer;
    public static int parkMoveTime = 2500;
    public static int parkWaitTime = 16000;
    public static double shootTimeMS = 5000;

    @Override
    public void init() {
        r = new Robot(this);
        shootTimeMSr = new ElapsedTime();
        actionTimer = new ElapsedTime();
        r.shooter.in();
        r.transfer.flowerIn();

    }

    @Override
    public void start() {
        r.shooter.auto();
        r.shooter.in();

        r.follower.update();
        PoseLib.update(r.follower);

        r.shooter.update();

        actionTimer.reset();
        while (actionTimer.milliseconds()<parkWaitTime) {
            r.shooter.update();
            r.follower.update();
            PoseLib.update(r.follower);
        }

        r.shooter.update();
        r.follower.update();
        PoseLib.update(r.follower);
        shootTimeMSr.reset();

        while (shootTimeMSr.milliseconds() < shootTimeMS) {
            r.shooter.update();
            r.shooter.out();
            r.transfer.run();
            r.follower.update();
            PoseLib.update(r.follower);
        }

        r.transfer.off();
        r.shooter.in();

        actionTimer.reset();

        r.follower.update();
        PoseLib.update(r.follower);

        while(actionTimer.milliseconds() < parkMoveTime) {
            r.follower.manual(0.32, -0.5, 0);
            r.follower.update();
            r.follower.update();
            PoseLib.update(r.follower);
        }

        r.follower.manual(0,0,0);
        r.follower.update();
        PoseLib.update(r.follower);
        stop();
    }

    @Override
    public void loop() {
        r.shooter.update();
        r.follower.update();
        PoseLib.update(r.follower);
    }
}
