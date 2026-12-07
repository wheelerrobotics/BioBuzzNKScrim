package org.firstinspires.ftc.teamcode.V1;

import android.util.Size;

import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@Configurable
public class Turret {
    private final Servo s1;
    private final Servo s2;
    private final Follower f;
    private final Telemetry t;
    public static double servoRatio = 1/1.8/360;

    //36:75 top
    //servo 90:24
    //ratio 1:1.8

    private static final double minAngleDegrees = -180;
    private static final double maxAngleDegrees = 90;
    private double mPos;
    public static double sensitivity = 3;


    public enum Mode {
        LOCALIZATION,
        CAMERA
    }

    public static String webcamName = "Webcam 1";
    public static int camWidth = 640;
    public static int camHeight = 400;
    public static double camHFovDeg = 81;
    public static boolean streamToPanels = true;
    public static int panelsStreamFps = 10;

    public static double camGain = 0.6;
    public static double camDeadbandDeg = 1.0;
    public static double aimOffsetDeg = 0;

    private static final int RED_MIN_TAG_ID = 30;
    private static final int RED_MAX_TAG_ID = 37;
    private static final int BLUE_MIN_TAG_ID = 38;
    private static final int BLUE_MAX_TAG_ID = 45;
    private static final double PLATE_TAG_SIZE_IN = 3.25;

    private Mode mode = Mode.LOCALIZATION;
    private final AprilTagProcessor tagProc;
    private final VisionPortal portal;
    private double currentDeg = 0;     // last commanded turret angle
    private long lastFrameNanos = 0;   // so each camera frame is only used once

    public Turret(HardwareMap hardwareMap, Follower f, Telemetry t) {
        s1 = hardwareMap.get(Servo.class,"s1");
        s2 = hardwareMap.get(Servo.class,"s2");
        s1.setDirection(Servo.Direction.REVERSE);
        s2.setDirection(Servo.Direction.REVERSE);
        this.f = f;
        this.t = t;
        mPos = 0;


        tagProc = new AprilTagProcessor.Builder()
                .setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11)
                .setTagLibrary(plateTagLibrary())
                .setSuppressCalibrationWarnings(true)
                .build();
        portal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, webcamName))
                .setCameraResolution(new Size(camWidth, camHeight))
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG) // the Swyft only outputs MJPEG
                .addProcessor(tagProc)
                .build();

        if (streamToPanels) {
            PanelsCameraStream.INSTANCE.startStream(portal, panelsStreamFps);
        }
    }

    private static AprilTagLibrary plateTagLibrary() {
        AprilTagLibrary.Builder lib = new AprilTagLibrary.Builder();
        for (int id = RED_MIN_TAG_ID; id <= BLUE_MAX_TAG_ID; id++) {
            lib.addTag(id, "Plate " + id, PLATE_TAG_SIZE_IN, DistanceUnit.INCH);
        }
        return lib.build();
    }

    private double getTurretAngle_rs() {
        double y = PoseLib.targetPose().y() - f.pose().y() ;
        double x = PoseLib.targetPose().x() - f.pose().x();
        double targetAngle_fs = Math.atan2(y,x);
        t.addData("TargetAngle_fs", targetAngle_fs);
        t.addData("heading", f.pose().heading());
        double targetAngle_rs = targetAngle_fs - f.pose().heading() - Math.PI;
        targetAngle_rs = Math.atan2(
                Math.sin(targetAngle_rs),
                Math.cos(targetAngle_rs)
        );
        t.addData("TargetAngle_rs", targetAngle_rs);
        return targetAngle_rs;
    }

    public void update(Gamepad gamepad) {
        t.addData("turret mode", mode);
        if (gamepad.right_trigger > 0.3) {
            mPos += -gamepad.left_stick_x * sensitivity;
            manualUpdate(mPos);
            return;
        }

        if (mode == Mode.CAMERA) {
            Double err = getPlateErrorDeg();
            if (err != null) {
                t.addData("cam err deg", err);
                if (Math.abs(err) > camDeadbandDeg) {
                    manualUpdate(currentDeg + camGain * err);
                }
                return;
            }

            t.addData("cam", "plate not visible, using odometry");
        }

        manualUpdate(Math.toDegrees(getTurretAngle_rs()));
    }

    private Double getPlateErrorDeg() {
        List<AprilTagDetection> detections = tagProc.getDetections();

        double sumX = 0;
        int count = 0;
        long frame = 0;
        StringBuilder seen = new StringBuilder();

        for (AprilTagDetection det : detections) {
            if (!(det instanceof AprilTagSingleDetection)) continue;
            AprilTagSingleDetection d = (AprilTagSingleDetection) det;
            seen.append(d.id).append(' ');
            if (!isAllianceTag(d.id)) continue;

            sumX += d.center.x;
            count++;
            frame = d.frameAcquisitionNanoTime;
        }
        t.addData("cam seen ids", seen.length() == 0 ? "none" : seen.toString());
        if (count == 0) return null;

        if (frame == lastFrameNanos) return null; // already used this frame
        lastFrameNanos = frame;

        double pixelErr = sumX / count - camWidth / 2.0;

        double focalPx = (camWidth / 2.0) / Math.tan(Math.toRadians(camHFovDeg / 2.0));
        double errDeg = Math.toDegrees(Math.atan(pixelErr / focalPx));
        return -errDeg + aimOffsetDeg;
    }

    private static boolean isAllianceTag(int id) {
        PoseLib.Alliance.Color alliance;
        alliance = PoseLib.Alliance.get();

        if (alliance == PoseLib.Alliance.Color.RED) {
            return id >= RED_MIN_TAG_ID && id <= RED_MAX_TAG_ID;
        }
        return id >= BLUE_MIN_TAG_ID && id <= BLUE_MAX_TAG_ID;
    }

    public void setMode(Mode nMode) {
        mode = nMode;
    }

    public Mode getMode() {
        return mode;
    }

    public void toggleMode() {
        mode = mode == Mode.CAMERA ? Mode.LOCALIZATION : Mode.CAMERA;
    }

    public void manualUpdate(double degrees) {
        degrees = Range.clip(
                degrees,
                minAngleDegrees,
                maxAngleDegrees
        );
        currentDeg = degrees;
        t.addData("turret target degrees", degrees);
        t.addData("turret target deg from servo 0", (degrees+180));

        double pos = (degrees+180)*servoRatio;
        t.addData("turret servo pos", pos);

        s1.setPosition(pos);
        s2.setPosition(pos);
    }

}
