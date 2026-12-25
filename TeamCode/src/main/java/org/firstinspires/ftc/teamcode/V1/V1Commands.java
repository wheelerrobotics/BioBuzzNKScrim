package org.firstinspires.ftc.teamcode.V1;

import static com.pedropathing.ivy.Command.build;
import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

@Configurable
public class V1Commands {
    public static double shootMaxTime = 3500;
    public static Command shoot(Robot r) {
        ElapsedTime timer = new ElapsedTime();
        return build()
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
                        () -> r.srsInstance.empty() || timer.milliseconds() >= shootMaxTime
                ).requiring(
                        r.shooter, r.transfer
                );
    }

    private static Command update;

    public static Command start(Robot r) {
        update = infinite(r::auto);
        return instant(() -> update.schedule());
    }

    public static Command stop(Robot r) {
        return instant(() -> {
            update.cancel();
            r.follower.hold(PoseLib.park);
            r.shooter.off();
            r.transfer.off();
            r.shooter.in();
            r.transfer.flowerIn();
            infinite(() -> {
                r.follower.update();
                PoseLib.update(r.follower);
            }).schedule();
        });
    }


}
