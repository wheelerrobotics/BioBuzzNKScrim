package org.firstinspires.ftc.teamcode.V1.opModes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous
public class ShootParkBlue extends ShootParkAuto{
    @Override
    public void init() {
        super.init();
        super.r.follower.setPose(new Pose(83.5,7,90));
    }
}
