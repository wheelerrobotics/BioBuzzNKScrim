package org.firstinspires.ftc.teamcode.V1.opModes.demo;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.V1.srs.SRS;
import org.firstinspires.ftc.teamcode.V1.lighting.Lights;

@TeleOp(group = "demo")
public class LightDemo extends OpMode {
    public static int count = 1;
    private Lights lights;
    private ElapsedTime timer;

    @Override
    public void init() {
        lights = new Lights(new SRS() {
            @Override
            public int getNumBalls() {
                return LightDemo.count;
            }

            @Override
            public boolean full() {
                return false;
            }

            @Override
            public boolean empty() {
                return false;
            }

            @Override
            public void update() {

            }
        }, hardwareMap);
        timer = new ElapsedTime();
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        lights.update();
        if (timer.milliseconds() > 500) {
            count = 1;
        } else if (timer.milliseconds() > 1000) {
            count = 2;
        } else if (timer.milliseconds() > 1500) {
            count = 3;
        } else if (timer.milliseconds() > 2000) {
            count = 4;
        } else if (timer.milliseconds() > 2500) {
            count = 1;
        } else if (timer.milliseconds() > 3500) {
            count = 2;
        } else if (timer.milliseconds() > 4000) {
            count = 3;
        } else if (timer.milliseconds() > 4500) {
            count = 4;
        } else if (timer.milliseconds() > 5000) {
            requestOpModeStop();
        }
    }
}
