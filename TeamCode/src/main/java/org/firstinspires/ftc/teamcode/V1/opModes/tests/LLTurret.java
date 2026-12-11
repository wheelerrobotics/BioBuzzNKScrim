package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.V1.Turret;

public class LLTurret extends OpMode {
    Turret turret;

    @Override
    public void init() {
        Limelight3A ll = hardwareMap.get(Limelight3A.class, "limelight");
        ll.start();
        turret = new Turret(hardwareMap, null, telemetry, null);
    }

    @Override
    public void loop() {
        turret.llUpdate();
    }

}
