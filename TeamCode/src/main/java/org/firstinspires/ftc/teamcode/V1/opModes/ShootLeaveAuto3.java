package org.firstinspires.ftc.teamcode.V1.opModes;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;


@Configurable
public class ShootLeaveAuto3 extends OpMode {

    Robot r;
    private ElapsedTime shootTimer;
    public int shootTime = 3000;
    private ElapsedTime actionTimer;
    public static int leaveMoveTime = 300;
    public static int leaveWaitTime = 2000;

    @Override
    public void init() {
        r = new Robot(this);
        shootTimer = new ElapsedTime();
        actionTimer = new ElapsedTime();
        r.shooter.in();
        r.transfer.flowerIn();

    }

    @Override
    public void start() {
        r.shooter.auto();
        r.shooter.in();

        r.shooter.update();

        r.follower.update();
        PoseLib.update(r.follower);

        actionTimer.reset();
        while (actionTimer.milliseconds()<leaveWaitTime) {
            r.shooter.update();
            r.follower.update();
            PoseLib.update(r.follower);
        }

        r.follower.update();
        PoseLib.update(r.follower);
        r.shooter.update();
        shootTimer.reset();

        while (shootTimer.milliseconds() < shootTime) {
            r.shooter.update();
            r.shooter.out();
            r.transfer.runSlow();
            r.follower.update();
            PoseLib.update(r.follower);
        }

        r.transfer.off();
        r.shooter.in();

        r.follower.update();
        PoseLib.update(r.follower);

        actionTimer.reset();

        while(actionTimer.milliseconds() < leaveMoveTime) {
            r.follower.manual(.4, 0, 0);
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
