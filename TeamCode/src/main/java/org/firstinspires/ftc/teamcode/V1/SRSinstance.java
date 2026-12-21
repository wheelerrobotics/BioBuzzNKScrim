package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.SRSHub;

@Configurable
public class SRSinstance {
    private final SRSHub srs;
    private static int numBalls = 0;
    public static int[] ports = {1,3,4,7};
    public SRSinstance(HardwareMap hardwareMap) {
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
    }

    public void update() {
        int counter = 0;
        for (int i = 0; i < ports.length; i++) {
            if (srs.readAnalogDigitalDevice(i) > 0.9) counter++;
        }
        numBalls = counter;
    }

    public static int getNumBalls() {
        return numBalls;
    }

    public static boolean full() {
        return numBalls == 4;
    }

    public static boolean empty() {
        return numBalls == 0;
    }
}
