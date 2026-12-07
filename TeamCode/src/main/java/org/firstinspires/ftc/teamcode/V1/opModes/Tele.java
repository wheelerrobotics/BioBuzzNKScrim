package org.firstinspires.ftc.teamcode.V1.opModes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;

public class Tele extends OpMode {
    public Robot r;
    private boolean shooterOn = true;  //flywheel spinning
    private boolean shooterFar = true; //remembered range, used when the flywheel is turned back on

    @Override
    public void init() {
        r = new Robot(this); //init robot
        r.shooter.in();
        r.transfer.flowerIn();
        r.follower.setPose(PoseLib.getLastPose());
    }

    @Override
    public void start() {
        r.shooter.far();
        r.shooter.in();
    }

    @Override
    public void loop() {
        PoseLib.update(r.follower);

        if (gamepad2.backWasPressed()) { //switch turret between odometry and camera aiming
            r.turret.toggleMode();
        }
        r.turret.update(gamepad2); //update turret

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


        r.follower.update();
        telemetry.addData("pose", r.follower.pose().toString());
        r.shooter.telemetry(telemetry);

        r.shooter.update(); //update the shooter PID controller

        //intake and shoot logic
        if (gamepad2.xWasPressed()) {
            r.shooter.out();//shoot
            r.transfer.run();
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

        if (gamepad2.dpadRightWasPressed()) { //toggle flywheel on/off
            shooterOn = !shooterOn;
            setShooter();
        }
        if (gamepad2.dpadUpWasPressed()) { //set shooter and hood to close or far
            shooterFar = false;
            setShooter();
        } else if(gamepad2.dpadDownWasPressed()) {
            shooterFar = true;
            setShooter();
        }
        telemetry.addData("shooter", (shooterOn ? "ON " : "OFF ") + (shooterFar ? "far" : "close"));

        //flower
        if (gamepad2.right_bumper) {
            r.transfer.flowerOut();
        } else if (gamepad2.left_bumper) {
            r.transfer.flowerIn();
        }

        if (gamepad1.right_trigger > 0.3 && gamepad1.a) {
            r.follower.setPose(new Pose(70.75,70.75,0));
        }


    }

    //applies shooterOn/shooterFar; the hood still moves to the selected range while the flywheel is off
    private void setShooter() {
        if (shooterFar) {
            r.shooter.far();
        } else {
            r.shooter.close();
        }
        if (!shooterOn) {
            r.shooter.off();
        }
    }

    @Override
    public void stop() {
        r.shooter.off();
        r.transfer.off();
    }
}
