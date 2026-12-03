package org.firstinspires.ftc.teamcode.V1.opModes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class BlueTele extends Tele {
    @Override
    public void loop() {
        super.loop();
        if (gamepad1.right_trigger > 0.3) {
            if (gamepad1.dpad_up) { //relocalize to red flower
                r.follower.setPose(new Pose(6.944347281325183, 57.44));
            } else if (gamepad1.dpad_down) { //relocalize to blue flower
                r.follower.setPose(new Pose(134.5, 84));
            }
        }
    }
}
