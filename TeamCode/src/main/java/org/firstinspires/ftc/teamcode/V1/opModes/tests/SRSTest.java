package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V1.srs.Hub;
import org.firstinspires.ftc.teamcode.V1.srs.SRS;

@TeleOp(group = "tests")
public class SRSTest extends OpMode {

    private SRS srs;

    @Override
    public void init() {
        srs = new Hub(hardwareMap);
    }

    @Override
    public void loop() {
        srs.update();
        telemetry.addData("number", srs.getNumBalls());
    }
}
