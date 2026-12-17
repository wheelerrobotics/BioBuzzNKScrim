//package org.firstinspires.ftc.teamcode.V1.opModes;
//
//import static com.pedropathing.api.Paths.curve;
//import static com.pedropathing.api.Paths.line;
//import static com.pedropathing.ivy.Scheduler.schedule;
//import static com.pedropathing.ivy.groups.Groups.deadline;
//import static com.pedropathing.ivy.groups.Groups.parallel;
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//
//
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.bottomFlower;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.bottomFlowerCTRL;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.gardenPickup;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.gardenPickupCTRL;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.park;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.partnerPickup;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.partnerPickupCTRL;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.passUnderCTRL;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.sideFlower;
//import static org.firstinspires.ftc.teamcode.V1.PoseLib.startNectarSide;
//
//import com.pedropathing.ivy.Command;
//import com.pedropathing.paths.Path;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//
//import org.firstinspires.ftc.teamcode.V1.PoseLib;
//import org.firstinspires.ftc.teamcode.V1.Robot;
//
//
//public abstract class BaseAuto extends OpMode {
//    public Robot r;
//
//    private static Path ab() {
//        return curve(startNectarSide, passUnderCTRL, sideFlower, partnerPickup).constant(90);
//    }
//
//    private static Path bc() {
//        return line(partnerPickup, sideFlower).linear(90,270);
//    }
//
//    private static Path cd() {
//        return curve(sideFlower, partnerPickupCTRL, gardenPickupCTRL, gardenPickup).linear(270, 0);
//    }
//
//    private static Path de() {
//        return curve(gardenPickup,startNectarSide,bottomFlowerCTRL,bottomFlower).constant(0);
//    }
//
//    private static Path ef() {
//        return line(bottomFlower, bottomFlowerCTRL).linear(0, 180);
//    }
//
//    private static Path fg() {
//        return line(bottomFlowerCTRL, park).tangent();
//    }
//
//    private Command shootWhileFollowing(Path path) { //method to shoot while following a path
//        return deadline(follow(r.follower, path), r.commands.shootCommand());
//    }
//
//    private Command auto() {
//        return sequential(
//                r.commands.shootCommand(),
//                follow(r.follower,ab()),
//                follow(r.follower,bc()),
//                parallel( //Flower intake while shooting
//                        r.commands.intakeOn(),
//                        r.commands.shootCommand()
//                ),
//                parallel(
//                        follow(r.follower,cd()),
//                        r.commands.extendOut()
//                ),
//                shootWhileFollowing(de()),
//                r.commands.intakeOn(),
//                parallel(
//                        follow(r.follower,ef()),
//                        r.commands.extendIn()
//                ),
//                follow(r.follower,fg())
//        );
//    }
//
//    @Override
//    public void init() {
//        r = new Robot(this); //init robot
//        r.shooter.in();
//        r.transfer.flowerIn();
//        r.follower.setPose(startNectarSide);
//    }
//
//    @Override
//    public void start() {
//        r.shooter.in();
//        schedule(auto());
//    }
//
//    @Override
//    public void loop() {
//        PoseLib.update(r.follower);
//
//        r.turret.update(gamepad2);
//        r.follower.update();
//        telemetry.addData("pose", r.follower.pose().toString());
//        r.shooter.telemetry(telemetry);
//
//        r.shooter.updateLut();
//    }
//
//    @Override
//    public void stop() {
//        r.shooter.off();
//        r.transfer.off();
//    }
//
//}
