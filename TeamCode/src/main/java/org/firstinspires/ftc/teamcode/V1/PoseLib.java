package org.firstinspires.ftc.teamcode.V1;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

@SuppressWarnings("CanBeFinal")
public class PoseLib {
    private PoseLib() {}
    private static final PoseFactory field = PoseFactory.degrees();
    private static Pose lastPose = new Pose(70.75,70.75,0);

    //field poses
    public static Pose startNectarSide, startEmptySide, passUnderCTRL, topFlower, topFlowerCTRL,
            bottomFlower, bottomFlowerCTRL, partnerPickup, partnerPickupCTRL, gardenPickup,
            gardenPickupCTRL, park, nectarCell, emptyCell, tipCheck, center, relocalize, closeShoot,
            topShoot;

    static {initPoses();}
    private static void initPoses() {
        startNectarSide = field.of(58, 7, 180);
        startEmptySide = field.of(58, 133.5, 270);
        passUnderCTRL = field.of(71, 70.75, 0);
        topFlower = field.of(47, 130.5, 90);
        topFlowerCTRL = field.of(47, 118.5, 67.238);
        bottomFlower = field.of(11, 47, 180);
        bottomFlowerCTRL = field.of(17, 47.5, 180);
        partnerPickup = field.of(31, 133.5, 90);
        partnerPickupCTRL = field.of(35, 113, 90);
        gardenPickup = field.of(6, 7, 200);
        gardenPickupCTRL = field.of(9, 16, 270);
        park = field.of(9, 118, 180);
        nectarCell = field.of(58, 56, 90);
        emptyCell = field.of(nectarCell.x(), nectarCell.invert().y(), 270);
        tipCheck = field.of(58,25,90);
        center = field.of(70.75, 70.75, 0);
        relocalize = field.of(7, 134.5, 0);
        closeShoot = field.of(47, 22, 0);
        topShoot = field.of(closeShoot.x(), closeShoot.invert().y(), 0);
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
            target = target.mirrorY(70.75);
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
        if (f.pose().y() > 72.75) {
            setActiveCell(Cell.EMPTY);
        } else setActiveCell(Cell.NECTAR);
        lastPose = f.pose();
        initPoses();
    }

}
