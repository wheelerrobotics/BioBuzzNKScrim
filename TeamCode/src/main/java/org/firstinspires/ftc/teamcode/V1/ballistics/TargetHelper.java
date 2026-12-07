package org.firstinspires.ftc.teamcode.V1.ballistics;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.V1.PoseLib;

import java.util.HashSet;
import java.util.List;

public class TargetHelper {

    @NonNull
    private static HashSet<Integer> getCurrentIDs() {
        HashSet<Integer> list = new HashSet<>();
        if (PoseLib.Alliance.get() == PoseLib.Alliance.Color.RED) {
            if (PoseLib.getActiveCell() == PoseLib.Cell.NECTAR) {
                list.add(34);
//                list.add(35);
//                list.add(36);
//                list.add(37);
            } else {
                list.add(30);
//                list.add(31);
//                list.add(32);
//                list.add(33);
            }
        } else {
            if (PoseLib.getActiveCell() == PoseLib.Cell.NECTAR) {
                list.add(42);
//                list.add(43);
//                list.add(44);
//                list.add(45);
            } else {
                list.add(38);
//                list.add(39);
//                list.add(40);
//                list.add(41);
            }
        }

        return list;

    }

    public static LLResultTypes.FiducialResult getIdealResult(LLResult r) {
        List<LLResultTypes.FiducialResult> results = r.getFiducialResults();
        LLResultTypes.FiducialResult idealResult = null;
        HashSet<Integer> IDs = getCurrentIDs();
        double lastArea = 0;
        for (LLResultTypes.FiducialResult result : results) {
            if (IDs.contains(result.getFiducialId())) {
                if (result.getTargetArea() > lastArea) { //pick the result of the most visible tag
                    lastArea = result.getTargetArea();
                    idealResult = result;
                }
            }

        }
        return idealResult;
    }

    static double getLLX(LLResult r, Telemetry t) {
        if (!r.isValid()) {
            t.addData("getLLX()", "not valid 65");
            return 0; // returns 0 if things don't work out
        }

        LLResultTypes.FiducialResult idealResult = getIdealResult(r);

        if (idealResult == null) {
            t.addData("getLLX()", "null 72");
            return 0; // returns 0 if things don't work out
        }


        t.addData("getLLX() id", idealResult.getFiducialId());

        Pose3D tPose = idealResult.getTargetPoseRobotSpace(); //Point-of-Interest Tracking for tag offset
        //t.addData("getLLX() x", tPose.getPosition().x);
        double distance = 10*tPose.getPosition().x; // get flat distance


        Pose3D pose = idealResult.getTargetPoseRobotSpace(); //chat for flat distance
        double x = pose.getPosition().x;
        double y = pose.getPosition().y;
        double chatDistance = Math.hypot(x, y);
        t.addData("chatDistance", chatDistance);

        t.addData("getTargetPoseCameraSpace", idealResult.getTargetPoseCameraSpace().toString());
        t.addData("getRobotPoseTargetSpace", idealResult.getRobotPoseTargetSpace().toString());
        t.addData("getTargetPoseRobotSpace", idealResult.getTargetPoseRobotSpace().toString());

        t.addData("getLLX() in use", distance);
        return 0.89; // FIXME: 11/13/26 DISTANCE OVERRIDE

    }

    static double getPinpointX(Follower f, Telemetry t) {
        double x = f.pose().distance(PoseLib.targetPose()) * 0.0254; // convert to meters
        t.addData("getPinpointX()", x);
        return x;
    }

}
