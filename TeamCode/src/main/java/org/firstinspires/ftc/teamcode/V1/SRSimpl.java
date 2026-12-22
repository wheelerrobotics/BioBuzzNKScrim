package org.firstinspires.ftc.teamcode.V1;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.SRSHub;

@Configurable
public class SRSimpl implements SRS {
    private final SRSHub srs;
    private static int numBalls = 0;
    public static int[] ports = {1,3,4,7};
    public SRSimpl(HardwareMap hardwareMap) {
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

    @Override
    public void update() {
        srs.update();
        int counter = 0;
        for (int i = 0; i < ports.length; i++) {
            if (srs.readAnalogDigitalDevice(i) > 0.9) counter++;
        }
        numBalls = counter;
    }

    @Override
    public int getNumBalls() {
        return SRSimpl.numBalls;
    }

    @Override
    public boolean full() {
        return SRSimpl.numBalls == 4;
    }

    @Override
    public boolean empty() {
        return SRSimpl.numBalls == 0;
    }

}
