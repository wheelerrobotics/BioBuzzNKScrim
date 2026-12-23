package org.firstinspires.ftc.teamcode.V1.srs;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.SRSHub;

@Configurable
public class Hub implements SRS {
    private final SRSHub srs;
    private static int numBalls = 0;
    public static int[] ports = {1,3,4,7};
    private long time;
    public Hub(HardwareMap hardwareMap) {
        this.srs = hardwareMap.get(SRSHub.class, "srs");
        SRSHub.Config config = new SRSHub.Config();
        config.setAnalogDigitalDevice(ports[0], SRSHub.AnalogDigitalDevice.DIGITAL);
        config.setAnalogDigitalDevice(ports[1], SRSHub.AnalogDigitalDevice.DIGITAL);
        config.setAnalogDigitalDevice(ports[2], SRSHub.AnalogDigitalDevice.DIGITAL);
        config.setAnalogDigitalDevice(ports[3], SRSHub.AnalogDigitalDevice.DIGITAL);
        srs.init(config);
        while (!srs.ready()) { // FIXME: 12/21/26 check ts
            break;
        }; //ignore warning
        time = System.currentTimeMillis();
    }

    @Override
    public void update() {
        srs.update();
        int counter = 0;
        for (int port : ports) {
            if (srs.readAnalogDigitalDevice(port) > 0.9) counter++;
        }
        if (counter > 0) time = System.currentTimeMillis();
        numBalls = counter;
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

}
