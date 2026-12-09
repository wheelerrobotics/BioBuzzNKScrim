package org.firstinspires.ftc.teamcode.V1;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import java.util.Objects;

@SuppressWarnings("CanBeFinal")
public class PoseLib {
    private PoseLib() {}
    private static PoseFactory field = PoseFactory.degrees();
    private static Alliance.Color cFactoryAlliance = Alliance.Color.RED;
    private static Pose lastPose = new Pose(70.75,70.75,0);

    public static void setField(Alliance.Color nAlliance) {
        if (cFactoryAlliance != nAlliance) {
            field = field.mirrorX(72);
            field = field.mirrorY(72);
            target = target.mirrorX(72);
            cFactoryAlliance = nAlliance;
            initPoses();
        }
    }

    //field poses
    public static Pose startNectarSide, startEmptySide, passUnderCTRL, sideFlower, sideFlowerCTRL,
            bottomFlower, bottomFlowerCTRL, partnerPickup, partnerPickupCTRL, gardenPickup,
            gardenPickupCTRL, park, nectarCell, emptyCell, park2, tipCheck;

    static {
        initPoses();
    }
    private static void initPoses() {
        startNectarSide = field.of(58, 8, 180);
        startEmptySide = field.of(58, 133.5, 270);
        passUnderCTRL = field.of(71, 70.75, 0);
        sideFlower = field.of(47.5, 133.5, 90);
        sideFlowerCTRL = field.of(47.5, 124.5, 90);
        bottomFlower = field.of(8, 47.5, 180);
        bottomFlowerCTRL = field.of(17, 47.5, 180);
        partnerPickup = field.of(31, 133.5, 90);
        partnerPickupCTRL = field.of(35, 113, 90);
        gardenPickup = field.of(9, 8.5, 270);
        gardenPickupCTRL = field.of(9, 16, 270);
        park = field.of(10, 95, 90);
        park2 = field.of(9, 118, 180);
        nectarCell = field.of(58, 56, 90);
        emptyCell = field.of(nectarCell.x(), nectarCell.invert().y(), 270);
        tipCheck = field.of(58,25,90);
    }

    public static Pose getLastPose() {
        return lastPose;
    }

    public enum Cell {
        NECTAR,
        EMPTY
    }
    private static Cell cFactoryCell = Cell.NECTAR;
    private static PoseFactory target = PoseFactory.degrees();
    public static void setActiveCell(Cell nCell) {
        if (cFactoryCell != nCell) {
            target = target.mirrorY(72);
            cFactoryCell = nCell;
        }
    }
    public static Cell getActiveCell() {
        return cFactoryCell;
    }

    public static Pose targetPose() {
        return target.of(58, 60, 90);
    }

    public static void update(Follower f) { //fixme loop times
        if (f.pose().y() > 72) {
            setActiveCell(Cell.EMPTY);
        } else setActiveCell(Cell.NECTAR);
        lastPose = f.pose();
        initPoses();
    }

    public static class Alliance {
        public enum Color {
            BLUE,
            RED
        }

        private static Color currentAlliance = null;

        public static Color get()  {
            return Objects.requireNonNull(currentAlliance);
        }

        public static void set(Color nAlliance) {
            PoseLib.setField(nAlliance);
            currentAlliance = nAlliance;
        }

    }

}
