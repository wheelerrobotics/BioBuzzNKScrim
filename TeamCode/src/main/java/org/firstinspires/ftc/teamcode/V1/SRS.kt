package org.firstinspires.ftc.teamcode.V1

import com.bylazar.configurables.annotations.Configurable
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.teamcode.SRSHub


class SRS(hardwareMap: HardwareMap) {
    private val srs: SRSHub
    private var numBalls: Int = 0

    @Configurable
    companion object {
        var port0: Int = 0 //make configurable for wiring changes
        var port1: Int = 1
        var port2: Int = 2
        var port3: Int = 3
    }

    init {
        val config = SRSHub.Config()
        config.setAnalogDigitalDevice(port0, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port1, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port2, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port3, SRSHub.AnalogDigitalDevice.DIGITAL)
        srs = hardwareMap.get<SRSHub>(SRSHub::class.java, "srs")
        srs.init(config)
        while (!srs.ready()); //ignore warning
    }

    fun update() {
        var counter: Int = 0
        for (i in 0 until 4) {
            if (srs.readAnalogDigitalDevice(i) == 1.0) counter++
        }
        numBalls = counter
        return
    }

    fun getNumBalls(): Int {
        return numBalls
    }

    fun full(): Boolean {
        return numBalls == 4;
    }

    fun hasAny(): Boolean {
        return numBalls > 0
    }

}
