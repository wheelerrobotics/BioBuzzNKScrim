package org.firstinspires.ftc.teamcode.V1.opModes.demo;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.V1.Shooter;

@TeleOp(group = "demo")
public class HoodDemo extends OpMode {
    Shooter shooter;
    private ElapsedTime timer;

    @Override
    public void init() {
        shooter = new Shooter(hardwareMap, null);
        timer = new ElapsedTime();
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        if (timer.milliseconds() > 500) {
            shooter.getHood().setPosition(0.07);
        } else if (timer.milliseconds() > 1200) {
            shooter.getHood().setPosition(0.16);
        } else if (timer.milliseconds() > 2000) {
            shooter.getHood().setPosition(0.07);
        } else if (timer.milliseconds() > 2700) {
            shooter.getHood().setPosition(0.21);
        } else if (timer.milliseconds() > 4000) {
            requestOpModeStop();
        }
    }
}
