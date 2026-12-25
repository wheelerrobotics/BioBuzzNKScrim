package org.firstinspires.ftc.teamcode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.algorithm.Algorithm;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.localization.MotionState;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Twist;
import com.pedropathing.math.Vector2D;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathSegment;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.utils.Angle;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;

import org.firstinspires.ftc.teamcode.V1.PoseLib;
import org.firstinspires.ftc.teamcode.V1.Robot;
import org.firstinspires.ftc.teamcode.V1.Shooter;
import org.firstinspires.ftc.teamcode.V1.Transfer;
import org.firstinspires.ftc.teamcode.V1.Turret;
import org.firstinspires.ftc.teamcode.V1.V1Commands;
import org.firstinspires.ftc.teamcode.V1.opModes.Tele;
import org.firstinspires.ftc.teamcode.V1.opModes.TwoTip;
import org.firstinspires.ftc.teamcode.V1.srs.Hub;
import org.firstinspires.ftc.teamcode.V1.srs.SRS;
import org.firstinspires.ftc.teamcode.V1.srs.SRSImpl;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.hardware.HardwareNames;

import java.util.List;

/** One space-delimited key=value line per Panels sample. Call once at the end of each loop. */
public final class CodexTelemetry {
    // FTC runs each iterative OpMode on its own thread. Reuse its buffer and device references
    // without keeping the robot alive in a static field after the OpMode thread exits.
    private static final ThreadLocal<CodexTelemetry> CURRENT = new ThreadLocal<>();

    private final OpMode opMode;
    private final Robot robot;
    private final boolean teleOp;
    private final double startRuntimeS;
    private final TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();
    private final StringBuilder line = new StringBuilder(6144);

    private final DcMotorEx shooter, intake, transferLeft, transferRight;
    private final Servo turret, hood, stopper, flower;
    private final SRSHub hub;
    private final Limelight3A camera;
    private final List<VoltageSensor> voltageSensors;

    private long loopIndex;
    private double lastLoopS = Double.NaN;
    private double maxWorkMs, maxPeriodMs;
    private double previousSendMs = Double.NaN;
    private double nextConfigMs, nextBatteryMs;
    private String routineState, previousRoutineState;
    private int routineChanges;
    private double routineChangedAtMs;
    private boolean shootHeld, intakeHeld, outtakeHeld, reverseHeld, centerHeld;
    private double shootPressMs = Double.NaN, intakePressMs = Double.NaN;
    private double outtakePressMs = Double.NaN, reversePressMs = Double.NaN, centerPressMs = Double.NaN;

    /** Pass the START runtime in seconds and the same routine instance that TwoTip scheduled. */
    public static void logTelemetry(TwoTip auto, double startRuntimeS, Command scheduledRoutine) {
        log(auto, auto.r, startRuntimeS, scheduledRoutine);
    }

    /** Pass getRuntime() captured in Tele.start(). Sample after drive, mechanisms and pose resets. */
    public static void logTeleOpTelemetry(Tele tele, double startRuntimeS) {
        log(tele, tele.r, startRuntimeS, null);
    }

    private static void log(OpMode opMode, Robot robot, double startRuntimeS, Command routine) {
        if (robot == null) return;
        double nowS = opMode.getRuntime();
        CodexTelemetry logger = CURRENT.get();
        if (logger == null || logger.opMode != opMode || logger.robot != robot || logger.startRuntimeS != startRuntimeS) {
            logger = new CodexTelemetry(opMode, robot, startRuntimeS);
            CURRENT.set(logger);
        }
        logger.sample(nowS, routine);
    }

    private CodexTelemetry(OpMode opMode, Robot robot, double startRuntimeS) {
        this.opMode = opMode;
        this.robot = robot;
        this.startRuntimeS = startRuntimeS;
        teleOp = opMode instanceof Tele;

        HardwareMap hardware = opMode.hardwareMap;
        shooter = hardware.tryGet(DcMotorEx.class, "shooter");
        intake = hardware.tryGet(DcMotorEx.class, "intake");
        transferLeft = hardware.tryGet(DcMotorEx.class, "transferl");
        transferRight = hardware.tryGet(DcMotorEx.class, "transferr");
        turret = hardware.tryGet(Servo.class, "s1");
        hood = robot.shooter.getHood();
        stopper = hardware.tryGet(Servo.class, "stopper");
        flower = hardware.tryGet(Servo.class, "flower");
        hub = robot.srsInstance instanceof Hub ? hardware.tryGet(SRSHub.class, "srs") : null;
        camera = hardware.tryGet(Limelight3A.class, HardwareNames.LIMELIGHT);
        voltageSensors = hardware.getAll(VoltageSensor.class);
    }

    private void sample(double nowS, Command routine) {
        // The SDK takes opMode.time at loop entry. Keep peaks even on loops skipped by Panels.
        double elapsedMs = (nowS - startRuntimeS) * 1000;
        double loopS = opMode.time;
        double workMs = (nowS - loopS) * 1000;
        double periodMs = (loopS - lastLoopS) * 1000;
        lastLoopS = loopS;
        loopIndex++;
        maxWorkMs = Math.max(maxWorkMs, workMs);
        if (periodMs > maxPeriodMs) maxPeriodMs = periodMs;
        if (routine != null) observeRoutine(routine, elapsedMs);
        if (teleOp) observeButtons(opMode.gamepad1, opMode.gamepad2, elapsedMs);
        if (!panels.getShouldUpdateLines()) return;

        line.setLength(0);
        // The terminal recorder filters on this exact prefix.
        line.append("timestamp_unix_ms=").append(System.currentTimeMillis());
        field("opmode").append(teleOp ? "teleop" : "autonomous");
        timing(elapsedMs, workMs, periodMs);
        if (routine != null) writeRoutine();

        Follower follower = robot.follower;
        MotionState motion = follower.localizer.state();
        Algorithm algorithm = follower.algorithm();
        Foresight foresight = algorithm instanceof Foresight ? (Foresight) algorithm : null;
        localization(motion);
        drivetrain(follower, motion, foresight);
        if (teleOp) teleOpInputs(opMode.gamepad1, opMode.gamepad2);
        boolean includeConfig = elapsedMs >= nextConfigMs;
        mechanisms(motion.pose(), includeConfig);
        sensors(elapsedMs);
        if (includeConfig) {
            configuration(follower, foresight);
            nextConfigMs = elapsedMs + 1000;
        }
        transmit(nowS);
    }

    private StringBuilder field(String key) {
        return field("", key);
    }

    private StringBuilder field(String prefix, String key) {
        return line.append(' ').append(prefix).append(key).append('=');
    }

    private void number(String key, double value) {
        if (Double.isFinite(value)) field(key).append(value);
    }

    private void indexedNumber(String prefix, int index, String suffix, double value) {
        if (Double.isFinite(value)) {
            line.append(' ').append(prefix).append(index).append(suffix).append('=').append(value);
        }
    }

    private void timing(double elapsedMs, double workMs, double periodMs) {
        number(teleOp ? "teleop_elapsed_ms" : "auto_elapsed_ms", elapsedMs);
        field("loop_index").append(loopIndex);
        number("loop_work_ms", workMs);
        number("loop_work_max_ms", maxWorkMs);
        number("loop_period_ms", periodMs);
        if (maxPeriodMs > 0) number("loop_period_max_ms", maxPeriodMs);
        number("telemetry_prev_send_ms", previousSendMs);
        maxWorkMs = maxPeriodMs = 0;
    }

    private void transmit(double collectionStartS) {
        double sendStartS = opMode.getRuntime();
        number("telemetry_collect_ms", (sendStartS - collectionStartS) * 1000);
        panels.addLine(line.toString());
        panels.update();
        previousSendMs = (opMode.getRuntime() - sendStartS) * 1000;
    }

    // Ivy exposes state only for a known command. Observe the scheduled routine each loop
    // without calling lifecycle methods or assuming which child of a group is running.
    private void observeRoutine(Command routine, double elapsedMs) {
        String next = Scheduler.isRunning(routine) ? "running"
                : Scheduler.isScheduled(routine) ? "scheduled" : "inactive";
        if (routineState != null && !routineState.equals(next)) {
            previousRoutineState = routineState;
            routineChangedAtMs = elapsedMs;
            routineChanges++;
        }
        routineState = next;
    }

    private void writeRoutine() {
        field("ivy_routine").append(routineState);
        if (routineChanges > 0) {
            field("ivy_routine_previous").append(previousRoutineState);
            field("ivy_routine_changes").append(routineChanges);
            number("ivy_routine_changed_at_ms", routineChangedAtMs);
            routineChanges = 0;
        }
    }

    private void localization(MotionState motion) {
        Pose pose = motion.pose();
        Velocity velocity = motion.velocity();
        Twist body = motion.twist();
        number("pose_x_in", pose.x());
        number("pose_y_in", pose.y());
        number("heading_rad", pose.heading());
        number("vx_in_per_s", velocity.vx);
        number("vy_in_per_s", velocity.vy);
        number("omega_rad_per_s", velocity.omega);
        number("drive_forward_in_per_s", body.vx);
        number("drive_strafe_in_per_s", body.vy);
    }

    private void drivetrain(Follower follower, MotionState motion, Foresight foresight) {
        field("follower_mode").append(follower.mode());
        field("follower_busy").append(follower.isBusy());
        Path path = follower.currentPath();
        Pose target = null;
        if (path != null) {
            target = pathTracking(follower, path, motion.velocity(), foresight);
        } else if (follower.holding()) {
            target = follower.poseAt(1);
        }
        if (target != null) {
            Pose pose = motion.pose();
            number("target_x_in", target.x());
            number("target_y_in", target.y());
            number("target_heading_rad", target.heading());
            number("error_x_in", target.x() - pose.x());
            number("error_y_in", target.y() - pose.y());
            number("error_heading_rad", Angle.error(pose.heading(), target.heading()));
        }

        // These are the most recent normalized wheel commands before the motor write threshold.
        if (!follower.idle() && follower.drivetrain instanceof Mecanum) {
            double[] wheels = ((Mecanum) follower.drivetrain).wheelPowers;
            number("drive_fl_power_cmd_norm", wheels[0]);
            number("drive_fr_power_cmd_norm", wheels[1]);
            number("drive_bl_power_cmd_norm", wheels[2]);
            number("drive_br_power_cmd_norm", wheels[3]);
        }
    }

    private Pose pathTracking(Follower follower, Path path, Velocity velocity, Foresight foresight) {
        Pose end = path.endPose();
        String id = pathId(end);
        if (id != null) field("path_id").append(id);
        number("path_end_x_in", end.x());
        number("path_end_y_in", end.y());
        number("path_end_heading_rad", end.heading());

        // Foresight reports t=0 and completion=1 before the first update. Its cached pose
        // and controller outputs can still belong to the previous path at that point.
        PathSegment segment = follower.currentSegment();
        double t = segment == null ? 1 : follower.parametricCompletion();
        double progress = follower.completion();
        boolean starting = t == 0 && progress == 1;
        if (starting) progress = 0;
        number("path_t_ratio", t);
        number("path_progress_ratio", progress);
        number("path_remaining_in", (1 - progress) * path.curve.length());
        field("path_at_parametric_end").append(follower.atParametricEnd());
        if (segment == null) return end;
        if (starting) return segment.get(0);

        if (foresight != null) {
            Vector2D tangent = follower.closestTangent();
            double speed = velocity.vx * tangent.x() + velocity.vy * tangent.y();
            double targetSpeed = foresight.targetVelocity();
            number("path_speed_in_per_s", speed);
            number("path_target_speed_in_per_s", targetSpeed);
            number("path_speed_error_in_per_s", targetSpeed - speed);
            number("path_curvature_per_in", follower.curvature());
            field("path_braking").append(foresight.isBraking());
            Vector2D correction = foresight.allocator.getTranslationalVector();
            number("correction_x_power_norm", correction.x());
            number("correction_y_power_norm", correction.y());
            number("heading_power_norm", foresight.allocator.getHeadingPower());
        }
        return follower.closestPose();
    }

    private static String pathId(Pose end) {
        // Pedro's segment index restarts with each follow(). Paths 5 and 7 share XY.
        if (end.distance(PoseLib.gardenPickup) < 1e-6) return "path1";
        if (end.distance(PoseLib.closeShoot) < 1e-6) return "path2";
        if (end.distance(PoseLib.bottomFlower) < 1e-6) return "path3";
        if (end.distance(PoseLib.bottomFlowerCTRL) < 1e-6) return "path4";
        if (end.distance(PoseLib.topShoot) < 1e-6
                && Math.abs(Angle.error(end.heading(), PoseLib.topShoot.heading())) < 1e-6) return "path7";
        if (end.distance(PoseLib.topFlowerCTRL) < 1e-6) return "path5";
        if (end.distance(PoseLib.topFlower) < 1e-6) return "path6";
        if (end.distance(PoseLib.park) < 1e-6) return "path8";
        return null;
    }

    // Retain the latest rising edge per control between Panels frames. These are observed
    // inputs, since Tele's priority rules can suppress an action when several buttons change.
    private void observeButtons(Gamepad driver, Gamepad operator, double elapsedMs) {
        if (operator.x && !shootHeld) shootPressMs = elapsedMs;
        if (operator.a && !intakeHeld) intakePressMs = elapsedMs;
        if (operator.y && !outtakeHeld) outtakePressMs = elapsedMs;
        if (operator.b && !reverseHeld) reversePressMs = elapsedMs;
        if (driver.a && !centerHeld && driver.right_trigger > 0.3) centerPressMs = elapsedMs;
        shootHeld = operator.x;
        intakeHeld = operator.a;
        outtakeHeld = operator.y;
        reverseHeld = operator.b;
        centerHeld = driver.a;
    }

    private void teleOpInputs(Gamepad driver, Gamepad operator) {
        gamepad("driver_", driver);
        gamepad("operator_", operator);
        number("shoot_button_press_ms", shootPressMs);
        number("intake_button_press_ms", intakePressMs);
        number("outtake_button_press_ms", outtakePressMs);
        number("intake_reverse_button_press_ms", reversePressMs);
        number("center_reset_button_press_ms", centerPressMs);
        shootPressMs = intakePressMs = outtakePressMs = reversePressMs = centerPressMs = Double.NaN;

        // Mirror Tele.loop's robot-relative power request. manual() queues this for the
        // next follower update, so wheel commands above may reflect the previous loop.
        boolean slow = driver.left_trigger >= 0.3;
        double scale = slow ? 0.4 : 1.0;
        field("drive_mode").append(slow ? "slow" : "normal");
        number("drive_forward_request_norm", -driver.left_stick_y * scale);
        number("drive_strafe_request_norm", -driver.left_stick_x * scale);
        number("drive_turn_request_norm", -driver.right_stick_x * (slow ? 0.3 : 0.8));
        field("pose_reset_enabled").append(driver.right_trigger > 0.3);
        field("relocalize_requested").append(driver.right_trigger > 0.3 && driver.dpad_down);

        boolean manual = operator.right_trigger > 0.3;
        field("turret_mode").append(manual ? "manual" : "auto");
        if (manual) number("turret_manual_request_deg_per_loop", -operator.left_stick_x * Turret.sensitivity);
        field("shoot_requested").append(operator.x);
        if (operator.right_bumper || operator.left_bumper) {
            field("flower_request").append(operator.right_bumper ? "out" : "in");
        }
    }

    private void gamepad(String prefix, Gamepad pad) {
        // The SDK's WasPressed/WasReleased methods consume edges. Read raw levels only.
        axis(prefix, "left_stick_x_norm", pad.left_stick_x);
        axis(prefix, "left_stick_y_norm", pad.left_stick_y);
        axis(prefix, "right_stick_x_norm", pad.right_stick_x);
        axis(prefix, "right_stick_y_norm", pad.right_stick_y);
        axis(prefix, "left_trigger_norm", pad.left_trigger);
        axis(prefix, "right_trigger_norm", pad.right_trigger);
        field(prefix, "a").append(pad.a);
        field(prefix, "b").append(pad.b);
        field(prefix, "x").append(pad.x);
        field(prefix, "y").append(pad.y);
        field(prefix, "dpad_up").append(pad.dpad_up);
        field(prefix, "dpad_down").append(pad.dpad_down);
        field(prefix, "dpad_left").append(pad.dpad_left);
        field(prefix, "dpad_right").append(pad.dpad_right);
        field(prefix, "left_bumper").append(pad.left_bumper);
        field(prefix, "right_bumper").append(pad.right_bumper);
        field(prefix, "left_stick_button").append(pad.left_stick_button);
        field(prefix, "right_stick_button").append(pad.right_stick_button);
        field(prefix, "start").append(pad.start);
        field(prefix, "back").append(pad.back);
        field(prefix, "guide").append(pad.guide);
        field(prefix, "touchpad").append(pad.touchpad);
        if (pad.timestamp > 0) field(prefix, "event_uptime_ms").append(pad.timestamp);
    }

    private void axis(String prefix, String key, float value) {
        if (Float.isFinite(value)) field(prefix, key).append(value);
    }

    private void mechanisms(Pose pose, boolean includeConfig) {
        targeting(pose);
        shooterVelocity(includeConfig);
        if (hood != null) number("hood_cmd_norm", hood.getPosition());
        if (stopper != null) number("stopper_cmd_norm", stopper.getPosition());
        if (flower != null) number("flower_cmd_norm", flower.getPosition());
        if (intake != null) number("intake_power_norm", intake.getPower());
        if (transferLeft != null) number("transfer_left_power_norm", transferLeft.getPower());
        if (transferRight != null) number("transfer_right_power_norm", transferRight.getPower());
    }

    private void targeting(Pose pose) {
        Pose aim = PoseLib.targetPose();
        field("aim_cell").append(PoseLib.getActiveCell());
        number("aim_x_in", aim.x());
        number("aim_y_in", aim.y());
        double distance = pose.distance(aim);
        number("aim_distance_in", distance);

        // Recompute the geometric bearing at the sampled pose. Turret.update() runs before
        // localization, so the difference from the servo command can include a loop of motion.
        double bearing = distance > 0 ? Math.atan2(aim.y() - pose.y(), aim.x() - pose.x()) : Double.NaN;
        double relative = Angle.error(pose.heading(), bearing);
        number("aim_bearing_rad", bearing);
        number("aim_relative_deg", Math.toDegrees(relative));
        if (turret == null) return;
        double position = turret.getPosition();
        number("turret_cmd_norm", position);
        double ratio = Turret.servoRatio;
        if (Double.isFinite(ratio) && ratio > 0) {
            double commandedDeg = position / ratio - 180;
            number("turret_target_deg", commandedDeg);
            number("aim_minus_turret_cmd_deg", Math.toDegrees(Angle.error(Math.toRadians(commandedDeg), relative)));
        }
    }

    private void shooterVelocity(boolean includeConfig) {
        double target = Shooter.shooterTargetTPS;
        number("shooter_target_ticks_per_s", target);
        if (shooter == null) return;
        double measured = shooter.getVelocity();
        double error = target - measured;
        number("shooter_measured_ticks_per_s", measured);
        number("shooter_error_ticks_per_s", error);
        number("shooter_power_norm", shooter.getPower());

        // The SDK's unspecified "Motor" uses a placeholder encoder resolution.
        MotorConfigurationType type = shooter.getMotorType();
        if (type == null || "Motor".equals(type.getXmlTag())) return;
        double ticksPerRev = type.getTicksPerRev();
        if (!Double.isFinite(ticksPerRev) || ticksPerRev <= 0) return;
        double rpmPerTps = 60 / ticksPerRev;
        number("shooter_target_rpm", target * rpmPerTps);
        number("shooter_measured_rpm", measured * rpmPerTps);
        number("shooter_error_rpm", error * rpmPerTps);
        if (includeConfig) number("cfg_shooter_ticks_per_rev", ticksPerRev);
    }

    private void sensors(double elapsedMs) {
        ballSensors(robot.srsInstance);
        limelight();
        if (elapsedMs >= nextBatteryMs) {
            for (int i = 0; i < voltageSensors.size(); i++) {
                double volts = voltageSensors.get(i).getVoltage();
                if (volts > 0 && Double.isFinite(volts)) {
                    number("battery_v", volts);
                    break;
                }
            }
            nextBatteryMs = elapsedMs + 250;
        }
    }

    private void ballSensors(SRS srs) {
        // SRSImpl is a placeholder. Read only the cache maintained by the real Hub.
        boolean available = srs != null && !(srs instanceof SRSImpl);
        if (srs instanceof Hub) available = hub != null && hub.ready() && !hub.disconnected();
        field("srs_available").append(available);
        if (!available) return;
        field("ball_count").append(srs.getNumBalls());
        field("srs_empty").append(srs.empty());
        field("srs_full").append(srs.full());
        if (hub != null) {
            for (int pin : Hub.ports) {
                indexedNumber("srs_pin_", pin, "_digital", hub.readAnalogDigitalDevice(pin));
            }
        }
    }

    private void limelight() {
        if (camera == null || !camera.isRunning()) return;
        boolean connected = camera.isConnected();
        field("limelight_connected").append(connected);
        if (!connected) return;
        LLResult result = camera.getLatestResult();
        if (result == null) return;
        boolean valid = result.isValid();
        field("limelight_valid").append(valid);
        field("limelight_pipeline").append(result.getPipelineIndex());
        field("limelight_age_ms").append(result.getStaleness());
        number("limelight_capture_ms", result.getCaptureLatency());
        number("limelight_pipeline_ms", result.getTargetingLatency());
        if (valid) {
            number("limelight_tx_deg", result.getTx());
            number("limelight_ty_deg", result.getTy());
            number("limelight_area_pct", result.getTa());
        }
    }

    private void configuration(Follower follower, Foresight foresight) {
        if (teleOp) {
            number("cfg_turret_sensitivity_deg_per_loop", Turret.sensitivity);
        } else {
            number("cfg_flower_wait_ms", TwoTip.flowerTime);
            number("cfg_settle_ms", TwoTip.settleTime);
            number("cfg_shoot_max_ms", V1Commands.shootMaxTime);
        }
        PinpointConfig pinpoint = Constants.localizerConfig;
        number("cfg_pinpoint_x_offset_in", pinpoint.xPodOffset.get());
        number("cfg_pinpoint_y_offset_in", pinpoint.yPodOffset.get());
        if (follower.drivetrain instanceof Mecanum) {
            number("cfg_drive_power_threshold_norm", ((Mecanum) follower.drivetrain).config.powerThreshold.get());
        }
        if (foresight != null) foresightConfiguration(foresight.config);
        number("cfg_transfer_power_norm", Transfer.power);
        number("cfg_flower_in_norm", Transfer.flowerIn);
        number("cfg_flower_out_norm", Transfer.flowerOut);
        number("cfg_stopper_in_norm", Shooter.inPos);
        number("cfg_stopper_out_norm", Shooter.outPos);
        number("cfg_turret_norm_per_deg", Turret.servoRatio);
        number("cfg_shooter_kp_norm_s_per_tick", Shooter.kP);
        number("cfg_shooter_max_error_ticks_per_s", Shooter.maxError);
        Double[] distances = Shooter.distances;
        Double[] speeds = Shooter.speeds;
        Double[] hoods = Shooter.hoods;
        for (int i = 0; i < distances.length && i < speeds.length && i < hoods.length; i++) {
            indexedNumber("cfg_lut_", i, "_in", distances[i]);
            indexedNumber("cfg_lut_", i, "_ticks_per_s", speeds[i]);
            indexedNumber("cfg_lut_", i, "_hood_norm", hoods[i]);
        }
    }

    private void foresightConfiguration(ForesightConfig cfg) {
        Matrix linear = cfg.linearBrakeCoefficients.get();
        Matrix quadratic = cfg.quadraticBrakeCoefficients.get();
        Vector2D heading = cfg.headingBrakeCoefficients.get();
        number("cfg_max_forward_in_per_s", cfg.maxAchievableForwardVelocity.get());
        number("cfg_max_strafe_in_per_s", cfg.maxAchievableStrafeVelocity.get());
        number("cfg_forward_decel_in_per_s2", cfg.naturalForwardDeceleration.get());
        number("cfg_strafe_decel_in_per_s2", cfg.naturalStrafeDeceleration.get());
        number("cfg_brake_forward_linear_s", linear.get(0, 0));
        number("cfg_brake_strafe_linear_s", linear.get(1, 1));
        number("cfg_brake_forward_quadratic_s2_per_in", quadratic.get(0, 0));
        number("cfg_brake_strafe_quadratic_s2_per_in", quadratic.get(1, 1));
        number("cfg_brake_heading_linear_s", heading.x());
        number("cfg_brake_heading_quadratic_s2_per_rad", heading.y());
        number("cfg_end_t_tolerance_ratio", cfg.parametricTConstraint.get());
        number("cfg_end_position_tol_in", cfg.translationalConstraint.get());
        number("cfg_end_heading_tol_rad", cfg.headingConstraint.get());
        number("cfg_end_speed_tol_in_per_s", cfg.velocityConstraint.get());
        number("cfg_end_timeout_ms", cfg.timeoutConstraint.get());
    }
}
