package org.firstinspires.ftc.teamcode.V1.opModes;

import static com.pedropathing.ivy.Scheduler.execute;
import static com.pedropathing.ivy.Scheduler.reset;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.V1.V1Commands.shoot;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.CodexTelemetry;
import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;
import org.firstinspires.ftc.teamcode.V1.V1Commands;

@Configurable
@com.qualcomm.robotcore.eventloop.opmode.Autonomous
public class TwoTip extends OpMode {

    public Robot r;
    public static double flowerTime = 500;
    private Command routine;
    private double runtime;
    public Command update;
    public static double settleTime = 200;

    public Path path1() {
        return Paths.line(PoseLib.startNectarSide, PoseLib.gardenPickup).linear(PoseLib.startNectarSide, PoseLib.gardenPickup);
    }

    public Path path2() {
        return Paths.line(PoseLib.gardenPickup, PoseLib.closeShoot).reverseTangent();
    }

    public Path path3() {
        return Paths.curve(PoseLib.closeShoot, PoseLib.bottomFlowerCTRL, PoseLib.bottomFlower).tangent();
    }

    public Path path4() {
        return Paths.line(PoseLib.bottomFlower, PoseLib.bottomFlowerCTRL).reverseTangent();
    }

    public Path path5() {
        return Paths.line(PoseLib.bottomFlowerCTRL, PoseLib.topFlowerCTRL).tangent();
    }

    public Path compound4_5() { // at some point
        return Paths.path(path4(), path5());
    }

    public Path path6() {
        return Paths.line(PoseLib.topFlowerCTRL, PoseLib.topFlower).tangent();
    }

    public Path path7() {
        return Paths.line(PoseLib.topFlower, PoseLib.topShoot).linear(PoseLib.topFlower, PoseLib.topShoot);
    }

    public Path path8() {
        return Paths.line(PoseLib.topShoot, PoseLib.park).reverseTangent();
    }



    public Command routine() {
        return sequential(
                instant(update::schedule),
                instant(() -> {
                    r.transfer.flowerIn();
                    r.transfer.run();
                }),
                follow(r.follower, path1()),
                follow(r.follower, path2()),
                waitMs(settleTime),
                shoot(r),
                instant(() -> {
                    r.transfer.run();
                    r.transfer.flowerOut();
                }),
                follow(r.follower, path3()),
                waitMs(flowerTime),
                follow(r.follower, path4()),
                instant(() -> {
                    r.transfer.off();
                    r.transfer.flowerIn();
                }),
                follow(r.follower, path5()),
                waitMs(settleTime),
                shoot(r),
                instant(() -> {
                    r.transfer.run();
                    r.transfer.flowerOut();
                }),
                follow(r.follower, path6()),
                waitMs(flowerTime),
                follow(r.follower, path7()),
                instant(() -> {
                    r.transfer.off();
                    r.transfer.flowerIn();
                }),
                waitMs(settleTime),
                shoot(r),
                follow(r.follower, path8()),
                instant(update::cancel),
                V1Commands.stop(r)
        );
    }

    @Override
    public void init() {
        reset();
        r = new Robot(this);
        r.follower.setPose(PoseLib.startNectarSide);
        update = V1Commands.update(r);
    }

    @Override
    public void start() {
        routine = routine();
        routine.schedule();
        runtime = getRuntime();
    }

    @Override
    public void loop() {
        execute();
        CodexTelemetry.logTelemetry(this, runtime, routine);
    }

    @Override
    public void stop() {
        r.follower.stop();
        reset();
    }

}
