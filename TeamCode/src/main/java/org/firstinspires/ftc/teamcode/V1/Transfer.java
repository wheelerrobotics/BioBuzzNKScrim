package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Configurable
public class Transfer {
    private final DcMotorEx transferL;
    private final DcMotorEx transferR;
    private final DcMotorEx intake;
    private final Servo flower;
    private final Servo flower2;
    public static double flowerIn = 0.63;
    public static double power = 0.73;
    public static double flowerOut = 0.08;
    public Transfer(HardwareMap hardwareMap) {
        //init hardware
        transferL = hardwareMap.get(DcMotorEx.class, "transferl");
        transferR = hardwareMap.get(DcMotorEx.class, "transferr");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        flower = hardwareMap.get(Servo.class, "flower");
        flower2 = hardwareMap.get(Servo.class, "flower2");
        flower2.setDirection(Servo.Direction.REVERSE);


        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transferR.setDirection(DcMotorSimple.Direction.REVERSE);
        transferL.setDirection(DcMotorSimple.Direction.FORWARD);
        off(); //make sure ts is off at init
    }

    public void run() { //go brr
        transferL.setPower(power);
        transferR.setPower(power);
        intake.setPower(1);
    }


    public void runSlow() {
        transferL.setPower(0.4);
        transferR.setPower(0.4);
        intake.setPower(1);
    }

    public void off() { //stop
        transferL.setPower(0);
        transferR.setPower(0);
        intake.setPower(0);
    }

    public void back() { //go brr but backwards
        transferL.setPower(-1);
        transferR.setPower(-1);
        intake.setPower(-1);
    }

    public void intakeBack() { //intake out
        intake.setPower(-1);
    }

    //flower
    public void flowerOut() {
        flower.setPosition(flowerOut);
        flower2.setPosition(flowerOut);
    }

    public void flowerIn() {
        flower.setPosition(flowerIn);
        flower2.setPosition(flowerIn);
    }
}
