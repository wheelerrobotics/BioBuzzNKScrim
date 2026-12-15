package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp
public class EncoderTest extends ManualTurret {

    private AnalogInput analogInput;
    private AnalogInput enc;
    private CRServo axon;
    private CRServo axon2;


    @Override
    public void init() {
        super.init();
        analogInput = hardwareMap.get(AnalogInput .class, "axon");
        enc = hardwareMap.get(AnalogInput .class, "enc");
        axon = hardwareMap.get(CRServo.class, "s1");
        axon2 = hardwareMap.get(CRServo.class, "s1");
    }

    @Override
    public void loop() {
        super.init();
        analogInput = hardwareMap.get(AnalogInput .class, "axon");
        telemetry.addData("raw (you should compare with turret servo pos, should be the same)",
                analogInput.getVoltage());
        telemetry.addData("/3.3", analogInput.getVoltage()/3.3);
        telemetry.addData("/3.3*360", analogInput.getVoltage()/3.3*360);
        telemetry.addData("getMaxVoltage()", analogInput.getMaxVoltage());
        telemetry.addData("connection info", analogInput.getConnectionInfo());
        telemetry.addData("device name", analogInput.getDeviceName());

        telemetry.addData("enc raw (you should compare with turret servo pos, should be the same)",
                enc.getVoltage());
        telemetry.addData("enc/3.3", enc.getVoltage()/3.3);
        telemetry.addData("enc/3.3*360", enc.getVoltage()/3.3*360);
        telemetry.addData("enc getMaxVoltage()", enc.getMaxVoltage());


        axon.setPower(0.1);
        axon2.setPower(0.1);
    }

}
