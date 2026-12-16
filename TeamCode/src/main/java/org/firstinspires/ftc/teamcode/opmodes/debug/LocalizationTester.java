package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.bylazar.field.Style;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Angle;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayDeque;
import java.util.Deque;

/** Drive the robot by hand and compare its Pinpoint pose with its motion on the field. */
@TeleOp(name = "Pedro Localization Tester", group = "Debug")
public class LocalizationTester extends OpMode {
    private static final Pose START_POSE = new Pose(72, 72, 0);
    private static final double ROBOT_RADIUS_IN = 9.0;
    private static final double TRAIL_SPACING_IN = 1.0;
    private static final int MAX_TRAIL_POINTS = 100;
    private static final Style ROBOT_STYLE = new Style("transparent", "#29B6F6", 1.0);
    private static final Style TRAIL_STYLE = new Style("transparent", "#66BB6A", 0.75);

    private final Deque<Pose> trail = new ArrayDeque<>();
    private Follower follower;
    private FieldManager field;
    private TelemetryManager panelsTelemetry;
    private double previousHeading;
    private double totalHeading;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(START_POSE);
        previousHeading = START_POSE.heading();
        totalHeading = 0;
        trail.clear();
        trail.addFirst(START_POSE);

        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        field = PanelsField.INSTANCE.getField();
        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());
    }

    @Override
    public void init_loop() {
        panelsTelemetry.addLine("Starting pose is field center, facing Pedro +X.");
        panelsTelemetry.addLine("Gamepad 1 left stick drives and strafes. Right stick turns.");
        updateLocalization();
    }

    @Override
    public void loop() {
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );
        updateLocalization();
    }

    private void updateLocalization() {
        follower.update();
        Pose pose = follower.pose();
        if (!Double.isFinite(pose.x()) || !Double.isFinite(pose.y()) || !Double.isFinite(pose.heading())) {
            panelsTelemetry.addLine("Waiting for a valid Pinpoint pose.");
            panelsTelemetry.update(telemetry);
            return;
        }

        // Sum the shortest turn each loop so a full rotation is visible on the graph.
        totalHeading += Angle.normalizeSigned(pose.heading() - previousHeading);
        previousHeading = pose.heading();
        panelsTelemetry.addData("xIn", pose.x());
        panelsTelemetry.addData("yIn", pose.y());
        panelsTelemetry.addData("headingDeg", Math.toDegrees(pose.heading()));
        panelsTelemetry.addData("totalHeadingDeg", Math.toDegrees(totalHeading));
        panelsTelemetry.update(telemetry);

        if (field.getShouldUpdateCanvas()) {
            drawField(pose);
        }
    }

    private void drawField(Pose pose) {
        field.setStyle(TRAIL_STYLE);
        field.moveCursor(pose.x(), pose.y());
        for (Pose past : trail) {
            field.line(past.x(), past.y());
            field.moveCursor(past.x(), past.y());
        }
        if (pose.distance(trail.getFirst()) >= TRAIL_SPACING_IN) {
            trail.addFirst(pose);
            if (trail.size() > MAX_TRAIL_POINTS) {
                trail.removeLast();
            }
        }

        field.setStyle(ROBOT_STYLE);
        field.moveCursor(pose.x(), pose.y());
        field.circle(ROBOT_RADIUS_IN);
        field.line(
                pose.x() + ROBOT_RADIUS_IN * Math.cos(pose.heading()),
                pose.y() + ROBOT_RADIUS_IN * Math.sin(pose.heading())
        );
        field.update();
    }

    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
            follower.drivetrain.stop();
        }
    }
}
