package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.V1.opModes.Autonomous.flowerTime;

import com.pedropathing.ivy.Command;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;
import org.firstinspires.ftc.teamcode.V1.opModes.Autonomous;

public class CodexTelemetry {
    /**
     * Sample after execute(). Pass getRuntime() captured at START and the scheduled routine
     * instance (or null). Each Panels line is one space-delimited key=value record.
     */
    public static void logTelemetry(Autonomous auto, double startRuntimeS, Command scheduledRoutine) {
        Robot robot = auto.r;
        com.bylazar.telemetry.TelemetryManager panels = com.bylazar.telemetry.PanelsTelemetry.INSTANCE.getTelemetry();
        if (robot == null || !panels.getShouldUpdateLines()) return;

        double nowS = auto.getRuntime();
        double elapsedMs = (nowS - startRuntimeS) * 1000;
        long unixMs = System.currentTimeMillis();
        long lastMs = panels.getLastUpdate();
        boolean firstSample = unixMs - lastMs >= elapsedMs;
        boolean includeConfig = firstSample || unixMs / 1000 != lastMs / 1000;
        com.qualcomm.robotcore.hardware.HardwareMap hardware = auto.hardwareMap;
        com.pedropathing.follower.Follower follower = robot.follower;
        com.pedropathing.math.Pose pose = follower.pose();
        com.pedropathing.math.Velocity velocity = follower.velocity();
        com.pedropathing.algorithm.Foresight foresight = follower.algorithm() instanceof com.pedropathing.algorithm.Foresight
                ? (com.pedropathing.algorithm.Foresight) follower.algorithm() : null;

        // The SDK snapshots time at loop entry. Exclude the cost of this sample from loop work.
        StringBuilder line = new StringBuilder(includeConfig ? 4096 : 2048);
        line.append("timestamp_unix_ms=").append(unixMs)
                .append(" auto_elapsed_ms=").append(elapsedMs)
                .append(" loop_work_ms=").append((nowS - auto.time) * 1000)
                .append(" pose_x_in=").append(pose.x())
                .append(" pose_y_in=").append(pose.y())
                .append(" heading_rad=").append(pose.heading())
                .append(" vx_in_per_s=").append(velocity.vx)
                .append(" vy_in_per_s=").append(velocity.vy)
                .append(" omega_rad_per_s=").append(velocity.omega)
                .append(" follower_mode=").append(follower.mode())
                .append(" follower_busy=").append(follower.isBusy());

        // Ivy exposes state by command reference. Compare consecutive samples for transitions.
        line.append(" ivy_update=").append(com.pedropathing.ivy.Scheduler.isRunning(auto.update)
                ? "running" : auto.update.isScheduled() ? "scheduled" : "inactive");
        if (scheduledRoutine != null) {
            line.append(" ivy_routine=").append(com.pedropathing.ivy.Scheduler.isRunning(scheduledRoutine)
                    ? "running" : scheduledRoutine.isScheduled() ? "scheduled" : "inactive");
        }

        Path path = follower.currentPath();
        com.pedropathing.math.Pose target = null;
        if (path != null) {
            // Each follow() restarts the segment index. Paths 5 and 7 end at the same XY
            // but only path 7 ends at topShoot's heading.
            com.pedropathing.math.Pose end = path.endPose();
            if (end.distance(PoseLib.gardenPickup) < 1e-6) line.append(" path_id=path1");
            else if (end.distance(PoseLib.closeShoot) < 1e-6) line.append(" path_id=path2");
            else if (end.distance(PoseLib.bottomFlower) < 1e-6) line.append(" path_id=path3");
            else if (end.distance(PoseLib.bottomFlowerCTRL) < 1e-6) line.append(" path_id=path4");
            else if (end.distance(PoseLib.topShoot) < 1e-6
                    && Math.abs(com.pedropathing.utils.Angle.error(end.heading(), PoseLib.topShoot.heading())) < 1e-6) {
                line.append(" path_id=path7");
            } else if (end.distance(PoseLib.topFlowerCTRL) < 1e-6) line.append(" path_id=path5");
            else if (end.distance(PoseLib.topFlower) < 1e-6) line.append(" path_id=path6");
            else if (end.distance(PoseLib.park) < 1e-6) line.append(" path_id=path8");

            // Before the first update Foresight reports t=0, completion=1 and a stale closest pose.
            com.pedropathing.paths.PathSegment segment = follower.currentSegment();
            double t = segment == null ? 1 : follower.parametricCompletion();
            double progress = follower.completion();
            boolean starting = t == 0 && progress == 1;
            if (starting) {
                progress = 0;
                target = segment.get(0);
            } else {
                target = segment == null ? end : follower.closestPose();
            }
            line.append(" path_end_x_in=").append(end.x())
                    .append(" path_end_y_in=").append(end.y())
                    .append(" path_end_heading_rad=").append(end.heading())
                    .append(" path_t_ratio=").append(t)
                    .append(" path_progress_ratio=").append(progress)
                    .append(" path_remaining_in=").append((1 - progress) * path.curve.length())
                    .append(" path_at_parametric_end=").append(follower.atParametricEnd());
            if (foresight != null && segment != null && !starting) {
                com.pedropathing.math.Vector2D tangent = follower.closestTangent();
                com.pedropathing.math.Vector2D correction = foresight.allocator.getTranslationalVector();
                double speed = velocity.vx * tangent.x() + velocity.vy * tangent.y();
                double targetSpeed = foresight.targetVelocity();
                line.append(" path_speed_in_per_s=").append(speed)
                        .append(" path_target_speed_in_per_s=").append(targetSpeed)
                        .append(" path_speed_error_in_per_s=").append(targetSpeed - speed)
                        .append(" path_curvature_per_in=").append(follower.curvature())
                        .append(" path_braking=").append(foresight.isBraking())
                        .append(" correction_x_power_norm=").append(correction.x())
                        .append(" correction_y_power_norm=").append(correction.y())
                        .append(" heading_power_norm=").append(foresight.allocator.getHeadingPower());
            }
        } else if (follower.holding()) {
            target = follower.poseAt(1);
        }
        if (target != null) {
            line.append(" target_x_in=").append(target.x())
                    .append(" target_y_in=").append(target.y())
                    .append(" target_heading_rad=").append(target.heading())
                    .append(" error_x_in=").append(target.x() - pose.x())
                    .append(" error_y_in=").append(target.y() - pose.y())
                    .append(" error_heading_rad=").append(com.pedropathing.utils.Angle.error(pose.heading(), target.heading()));
        }
        if (!follower.idle() && follower.drivetrain instanceof com.pedropathing.revhub.drivetrains.Mecanum) {
            // Pedro's normalized commands precede the motor write threshold.
            com.pedropathing.revhub.drivetrains.Mecanum drive = (com.pedropathing.revhub.drivetrains.Mecanum) follower.drivetrain;
            double[] wheels = drive.wheelPowers;
            line.append(" drive_fl_power_cmd_norm=").append(wheels[0])
                    .append(" drive_fr_power_cmd_norm=").append(wheels[1])
                    .append(" drive_bl_power_cmd_norm=").append(wheels[2])
                    .append(" drive_br_power_cmd_norm=").append(wheels[3]);
            if (includeConfig) line.append(" cfg_drive_power_threshold_norm=").append(drive.config.powerThreshold.get());
        }

        // Robot already mapped these devices during init. Read the shooter encoder just once.
        com.qualcomm.robotcore.hardware.DcMotorEx shooter = hardware.get(
                com.qualcomm.robotcore.hardware.DcMotorEx.class, "shooter");
        com.pedropathing.math.Pose aim = PoseLib.targetPose();
        double targetTps = org.firstinspires.ftc.teamcode.V1.Shooter.shooterTargetTPS;
        double measuredTps = shooter.getVelocity();
        double errorTps = targetTps - measuredTps;
        line.append(" aim_cell=").append(PoseLib.getActiveCell())
                .append(" aim_x_in=").append(aim.x())
                .append(" aim_y_in=").append(aim.y())
                .append(" aim_distance_in=").append(pose.distance(aim))
                .append(" shooter_target_ticks_per_s=").append(targetTps)
                .append(" shooter_measured_ticks_per_s=").append(measuredTps)
                .append(" shooter_error_ticks_per_s=").append(errorTps)
                .append(" shooter_power_norm=").append(shooter.getPower());
        com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType motorType = shooter.getMotorType();
        // The SDK's unspecified "Motor" uses a placeholder encoder resolution.
        if (motorType != null && !"Motor".equals(motorType.getXmlTag())) {
            double ticksPerRev = motorType.getTicksPerRev();
            if (ticksPerRev > 0 && Double.isFinite(ticksPerRev)) {
                double rpmPerTps = 60 / ticksPerRev;
                line.append(" shooter_target_rpm=").append(targetTps * rpmPerTps)
                        .append(" shooter_measured_rpm=").append(measuredTps * rpmPerTps)
                        .append(" shooter_error_rpm=").append(errorTps * rpmPerTps);
                if (includeConfig) line.append(" cfg_shooter_ticks_per_rev=").append(ticksPerRev);
            }
        }

        // Servo.getPosition() reports a command. Invert Turret.toPos() for its clipped target.
        double ratio = org.firstinspires.ftc.teamcode.V1.Turret.servoRatio;
        double turret = hardware.servo.get("s1").getPosition();
        double hood = robot.shooter.getHood().getPosition();
        double stopper = hardware.servo.get("stopper").getPosition();
        double flower = hardware.servo.get("flower").getPosition();
        if (Double.isFinite(turret) && Double.isFinite(ratio) && ratio > 0) {
            line.append(" turret_target_deg=").append(turret / ratio - 180);
        }
        if (Double.isFinite(hood)) line.append(" hood_cmd_norm=").append(hood);
        if (Double.isFinite(stopper)) line.append(" stopper_cmd_norm=").append(stopper);
        if (Double.isFinite(flower)) line.append(" flower_cmd_norm=").append(flower);
        line.append(" intake_power_norm=").append(hardware.dcMotor.get("intake").getPower())
                .append(" transfer_left_power_norm=").append(hardware.dcMotor.get("transferl").getPower())
                .append(" transfer_right_power_norm=").append(hardware.dcMotor.get("transferr").getPower());

        // SRSImpl is a placeholder. Only inspect cached pins when Hub owns an initialized SRS.
        boolean hasSrs = !(robot.srsInstance instanceof org.firstinspires.ftc.teamcode.V1.SRSImpl);
        if (robot.srsInstance instanceof org.firstinspires.ftc.teamcode.V1.Hub) {
            org.firstinspires.ftc.teamcode.SRSHub hub = hardware.tryGet(org.firstinspires.ftc.teamcode.SRSHub.class, "srs");
            hasSrs = hub != null && hub.ready() && !hub.disconnected();
            if (hasSrs) {
                for (int pin : org.firstinspires.ftc.teamcode.V1.Hub.ports) {
                    line.append(" srs_pin_").append(pin).append("_digital=").append(hub.readAnalogDigitalDevice(pin));
                }
            }
        }
        line.append(" srs_available=").append(hasSrs);
        if (hasSrs) {
            line.append(" ball_count=").append(robot.srsInstance.getNumBalls())
                    .append(" srs_empty=").append(robot.srsInstance.empty())
                    .append(" srs_full=").append(robot.srsInstance.full());
        }

        com.qualcomm.hardware.limelightvision.Limelight3A camera = hardware.tryGet(
                com.qualcomm.hardware.limelightvision.Limelight3A.class,
                org.firstinspires.ftc.teamcode.robot.hardware.HardwareNames.LIMELIGHT);
        if (camera != null && camera.isRunning()) {
            boolean connected = camera.isConnected();
            line.append(" limelight_connected=").append(connected);
            com.qualcomm.hardware.limelightvision.LLResult result = connected ? camera.getLatestResult() : null;
            if (result != null) {
                boolean valid = result.isValid();
                line.append(" limelight_valid=").append(valid)
                        .append(" limelight_pipeline=").append(result.getPipelineIndex())
                        .append(" limelight_age_ms=").append(result.getStaleness())
                        .append(" limelight_capture_ms=").append(result.getCaptureLatency())
                        .append(" limelight_pipeline_ms=").append(result.getTargetingLatency());
                if (valid) {
                    line.append(" limelight_tx_deg=").append(result.getTx())
                            .append(" limelight_ty_deg=").append(result.getTy())
                            .append(" limelight_area_pct=").append(result.getTa());
                }
            }
        }

        if (firstSample || unixMs / 250 != lastMs / 250) {
            for (com.qualcomm.robotcore.hardware.VoltageSensor sensor : hardware.voltageSensor) {
                double volts = sensor.getVoltage();
                if (volts > 0 && Double.isFinite(volts)) {
                    line.append(" battery_v=").append(volts);
                    break;
                }
            }
        }
        if (includeConfig) {
            com.pedropathing.revhub.localizers.PinpointConfig pinpoint =
                    org.firstinspires.ftc.teamcode.pedro.Constants.localizerConfig;
            line.append(" cfg_flower_wait_ms=").append(flowerTime)
                    .append(" cfg_pinpoint_x_offset_in=").append(pinpoint.xPodOffset.get())
                    .append(" cfg_pinpoint_y_offset_in=").append(pinpoint.yPodOffset.get())
                    .append(" cfg_transfer_power_norm=").append(org.firstinspires.ftc.teamcode.V1.Transfer.power)
                    .append(" cfg_flower_in_norm=").append(org.firstinspires.ftc.teamcode.V1.Transfer.flowerIn)
                    .append(" cfg_flower_out_norm=").append(org.firstinspires.ftc.teamcode.V1.Transfer.flowerOut)
                    .append(" cfg_stopper_in_norm=").append(org.firstinspires.ftc.teamcode.V1.Shooter.inPos)
                    .append(" cfg_stopper_out_norm=").append(org.firstinspires.ftc.teamcode.V1.Shooter.outPos)
                    .append(" cfg_turret_norm_per_deg=").append(ratio)
                    .append(" cfg_shooter_kp_norm_s_per_tick=").append(org.firstinspires.ftc.teamcode.V1.Shooter.kP)
                    .append(" cfg_shooter_max_error_ticks_per_s=").append(org.firstinspires.ftc.teamcode.V1.Shooter.maxError);
            Double[] distances = org.firstinspires.ftc.teamcode.V1.Shooter.distances;
            Double[] speeds = org.firstinspires.ftc.teamcode.V1.Shooter.speeds;
            Double[] hoods = org.firstinspires.ftc.teamcode.V1.Shooter.hoods;
            for (int i = 0; i < distances.length && i < speeds.length && i < hoods.length; i++) {
                line.append(" cfg_lut_").append(i).append("_in=").append(distances[i])
                        .append(" cfg_lut_").append(i).append("_ticks_per_s=").append(speeds[i])
                        .append(" cfg_lut_").append(i).append("_hood_norm=").append(hoods[i]);
            }
            if (foresight != null) {
                com.pedropathing.algorithm.ForesightConfig cfg = foresight.config;
                com.pedropathing.math.Matrix linear = cfg.linearBrakeCoefficients.get();
                com.pedropathing.math.Matrix quadratic = cfg.quadraticBrakeCoefficients.get();
                com.pedropathing.math.Vector2D heading = cfg.headingBrakeCoefficients.get();
                line.append(" cfg_max_forward_in_per_s=").append(cfg.maxAchievableForwardVelocity.get())
                        .append(" cfg_max_strafe_in_per_s=").append(cfg.maxAchievableStrafeVelocity.get())
                        .append(" cfg_forward_decel_in_per_s2=").append(cfg.naturalForwardDeceleration.get())
                        .append(" cfg_strafe_decel_in_per_s2=").append(cfg.naturalStrafeDeceleration.get())
                        .append(" cfg_brake_forward_linear_s=").append(linear.get(0, 0))
                        .append(" cfg_brake_strafe_linear_s=").append(linear.get(1, 1))
                        .append(" cfg_brake_forward_quadratic_s2_per_in=").append(quadratic.get(0, 0))
                        .append(" cfg_brake_strafe_quadratic_s2_per_in=").append(quadratic.get(1, 1))
                        .append(" cfg_brake_heading_linear_s=").append(heading.x())
                        .append(" cfg_brake_heading_quadratic_s2_per_rad=").append(heading.y())
                        .append(" cfg_end_t_tolerance_ratio=").append(cfg.parametricTConstraint.get())
                        .append(" cfg_end_position_tol_in=").append(cfg.translationalConstraint.get())
                        .append(" cfg_end_heading_tol_rad=").append(cfg.headingConstraint.get())
                        .append(" cfg_end_speed_tol_in_per_s=").append(cfg.velocityConstraint.get())
                        .append(" cfg_end_timeout_ms=").append(cfg.timeoutConstraint.get());
            }
        }
        line.append(" telemetry_collect_ms=").append((auto.getRuntime() - nowS) * 1000);
        panels.addLine(line.toString());
        panels.update();
    }

}
