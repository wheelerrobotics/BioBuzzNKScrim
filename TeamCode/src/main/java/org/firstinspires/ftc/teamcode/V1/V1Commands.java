package org.firstinspires.ftc.teamcode.V1;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

public class V1Commands {
    public static Command shoot(Robot r) {
        ElapsedTime timer = new ElapsedTime();
        return Command.build()
                .setStart(() -> {
                    timer.reset();
                    r.shooter.out();
                    r.transfer.off();
                }).setExecute(
                        () -> r.shooter.shoot(r.transfer::run, r.transfer::off)
                ).setEnd(endCondition -> {
                    r.shooter.in();
                    r.transfer.off();
                }).setDone(
                        () -> r.srsInstance.empty() || timer.milliseconds() >= 3500
                ).requiring(
                        r.shooter, r.transfer
                );
    }


}
