package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V1.SRS;

@TeleOp
public class SRSTest extends OpMode {

    @Override
    public void init() {
        SRS.init(hardwareMap);
    }

    @Override
    public void loop() {
        SRS.update();
        telemetry.addData("number", SRS.getNumBalls());
    }
}
