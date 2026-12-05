package org.firstinspires.ftc.teamcode.V1.opModes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V1.PoseLib;

@TeleOp(name = "RedTele")
public class BlueTele extends Tele {

    @Override
    public void init() {
        PoseLib.Alliance.set(PoseLib.Alliance.Color.BLUE);
        super.init();
    }

    @Override
    public void loop() {
        super.loop();
        if (gamepad1.right_trigger > 0.3) {
            if (gamepad1.dpad_up) { //relocalize to red flower
                r.follower.setPose(new Pose(6.944347281325183, 57.44, 0));
            } else if (gamepad1.dpad_down) { //relocalize to blue flower
                r.follower.setPose(new Pose(134.5, 84, 180));
            }
        }
    }
}
