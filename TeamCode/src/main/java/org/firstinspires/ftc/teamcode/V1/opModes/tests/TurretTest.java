package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V1.Robot;

@TeleOp(group = "tests")
public class TurretTest extends OpMode {
    public Robot r;

    @Override
    public void init() {
        r = new Robot(this); //init robot
    }

    @Override
    public void loop() {
        r.turret.update(gamepad2);

        r.follower.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        r.follower.update();
        telemetry.addData("pose", r.follower.pose().toString());

        if (gamepad1.a) {
            r.follower.setPose(new Pose(70.75,70.75, 0));
        }

    }

}
