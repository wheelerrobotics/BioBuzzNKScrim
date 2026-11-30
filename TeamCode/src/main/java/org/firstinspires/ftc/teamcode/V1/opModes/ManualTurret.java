package org.firstinspires.ftc.teamcode.V1.opModes;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.opMode;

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
        turret = new Turret(opMode.hardwareMap, follower, opMode.telemetry);
    }

    @Override
    public void loop() {
        turret.manualUpdate(degrees);
    }
}
