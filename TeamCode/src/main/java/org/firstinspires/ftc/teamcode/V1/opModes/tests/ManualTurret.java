package org.firstinspires.ftc.teamcode.V1.opModes.tests;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.V1.Turret;

@Configurable
@TeleOp
public class ManualTurret extends OpMode {
    public static double degrees;
    Follower follower;
    Turret turret;
    @Override
    public void init() {
        turret = new Turret(hardwareMap, follower, telemetry, null);
    }

    @Override
    public void loop() {
        turret.manualUpdate(degrees, turret.getEncoder());
    }
}
