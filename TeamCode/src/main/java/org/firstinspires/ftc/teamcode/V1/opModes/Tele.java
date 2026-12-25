package org.firstinspires.ftc.teamcode.V1.opModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.CodexTelemetry;
import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;
import org.firstinspires.ftc.teamcode.V1.lighting.Colorable;
import org.firstinspires.ftc.teamcode.V1.lighting.Lights;

@TeleOp()
public class Tele extends OpMode {
    public Robot r;
    private double runtime;

    @Override
    public void init() {
        r = new Robot(this); //init robot
        r.shooter.in();
        r.transfer.flowerIn();
        r.follower.setPose(PoseLib.getLastPose());
    }

    @Override
    public void start() {
        runtime = getRuntime();
    }

    @Override
    public void loop() {
         r.tele(); // main update method, sorry for complexity

        //tele drive
        if (gamepad1.left_trigger < 0.3) {
            r.follower.manual(-gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x *0.8);
        } else {
            r.follower.manual(-gamepad1.left_stick_y * 0.4,
                    -gamepad1.left_stick_x * 0.4,
                    -gamepad1.right_stick_x * 0.3);
        }

        //intake and shoot logic
        if (gamepad2.xWasPressed()) {
            r.shooter.out();//shoot
        } else if (gamepad2.aWasPressed()) { //else if creates priority stack
            r.shooter.in(); //intake
            r.transfer.run();
        } else if (gamepad2.yWasPressed()) {
            r.shooter.out(); //outtake (yes stopper goes out)
            r.transfer.back();
        } else if (gamepad2.bWasPressed()) {
            r.transfer.intakeBack(); //intake out
        } else if (!gamepad2.x && !gamepad2.a && !gamepad2.y && !gamepad2.b){
            r.shooter.in(); //default; I don't care about loop times
            r.transfer.off();
        }

        if (gamepad2.x) r.shooter.shoot(r.transfer::run, r.transfer::off);

        //flower
        if (gamepad2.right_bumper) {
            r.transfer.flowerOut();
        } else if (gamepad2.left_bumper) {
            r.transfer.flowerIn();
        }

        //relocalize
        if (gamepad1.right_trigger > 0.3 && gamepad1.aWasPressed()) {
            r.follower.setPose(PoseLib.center);
            Lights.queueAlert(Colorable::yellow);
        }
        if (gamepad1.right_trigger > 0.3) {
            if (gamepad1.dpad_down) {
                r.follower.setPose(PoseLib.relocalize);
            }
        }

        CodexTelemetry.logTeleOpTelemetry(this, runtime);
    }

    @Override
    public void stop() {
        r.shooter.off();
        r.transfer.off();
    }
}
