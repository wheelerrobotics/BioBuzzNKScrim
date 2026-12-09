package org.firstinspires.ftc.teamcode.V1;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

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

}
