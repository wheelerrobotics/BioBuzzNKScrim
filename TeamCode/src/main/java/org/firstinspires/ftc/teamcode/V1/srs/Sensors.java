package org.firstinspires.ftc.teamcode.V1.srs;

import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Sensors implements SRS {  //use instead of Hub.java in case of no srs hub
    private final DigitalChannel s1;
    private final DigitalChannel s2;
    private final DigitalChannel s3;
    private final DigitalChannel s4;
    private final DigitalChannel[] sensors;
    private static int numBalls = 0;
    private static int loops = 0;
    private long time;

    public Sensors(HardwareMap hardwareMap) {
        s1 = hardwareMap.get(DigitalChannel.class, "dis1");
        s2 = hardwareMap.get(DigitalChannel.class,"dis1");
        s3 = hardwareMap.get(DigitalChannel.class, "dis1");
        s4 = hardwareMap.get(DigitalChannel.class, "dis1");
        sensors = new DigitalChannel[]{s1, s2, s3, s4};
        time = System.currentTimeMillis();
    }

    @Override
    public int getNumBalls() {
        return numBalls;
    }

    @Override
    public boolean full() {
        return numBalls == 4;
    }

    @Override
    public boolean empty() {
        return numBalls == 0 && System.currentTimeMillis() - time > 250;
    }

    @Override
    public void update() {
        if (loops < 5) {
            loops ++;
            return;
        }
        int counter = 0;
        for (DigitalChannel digitalChannel : sensors) {
            if (digitalChannel.getState()) counter++;
        }
        if (counter > 0) time = System.currentTimeMillis();
        numBalls = counter;
        loops = 0;
    }


}
