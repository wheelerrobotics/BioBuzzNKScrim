package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;

@TeleOp
public class EncoderTest extends ManualTurret {

    private AnalogInput analogInput;

    @Override
    public void init() {
        super.init();
        analogInput = hardwareMap.get(AnalogInput .class, "enc");
    }

    @Override
    public void loop() {
        super.init();
        telemetry.addData("raw (you should compare with turret servo pos, should be the same)",
                analogInput.getVoltage());
        telemetry.addData("/3.3", analogInput.getVoltage()/3.3);
        telemetry.addData("/3.3*360", analogInput.getVoltage()/3.3*360);
        telemetry.addData("getMaxVoltage()", analogInput.getMaxVoltage());
        telemetry.addData("connection info", analogInput.getConnectionInfo());
        telemetry.addData("device name", analogInput.getDeviceName());
    }

}
