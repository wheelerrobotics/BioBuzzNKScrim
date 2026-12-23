package org.firstinspires.ftc.teamcode.V1.opModes.demo;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.V1.Turret;

@TeleOp(group = "demo")
public class TurretDemo extends OpMode {
    Turret turret;
    private ElapsedTime timer;

    @Override
    public void init() {
        turret = new Turret(hardwareMap, null, telemetry);
        timer = new ElapsedTime();
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        if (timer.milliseconds() > 500) {
            turret.toPos(90);
        } else if (timer.milliseconds() > 1000) {
            turret.toPos(0);
        } else if (timer.milliseconds() > 1500) {
            turret.toPos(-180);
        } else if (timer.milliseconds() > 2000) {
            turret.toPos(90);
        } else if (timer.milliseconds() > 2500) {
            requestOpModeStop();
        }
    }
}
