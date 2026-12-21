package org.firstinspires.ftc.teamcode.V1

import com.bylazar.configurables.annotations.Configurable
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap
import org.firstinspires.ftc.teamcode.SRSHub

@Configurable
object SRS {
    private lateinit var srs: SRSHub
    private var initialized: Boolean = false
    private var numBalls: Int = 0
    var port0: Int = 1 //make configurable for wiring changes
    var port1: Int = 3
    var port2: Int = 5
    var port3: Int = 7

    @JvmStatic
    fun init(hardwareMap: HardwareMap) {
        val config = SRSHub.Config()
        config.setAnalogDigitalDevice(port0, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port1, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port2, SRSHub.AnalogDigitalDevice.DIGITAL)
        config.setAnalogDigitalDevice(port3, SRSHub.AnalogDigitalDevice.DIGITAL)
        srs = hardwareMap.get<SRSHub>(SRSHub::class.java, "srs")
        srs.init(config)
        while (!srs.ready()); //ignore warning
        initialized = true
    }

    private fun checkInit() {
        if (initialized) return
        else throw NullPointerException("SRS HUB USED BEFORE INIT")
    }

    @JvmStatic
    fun update() {
        checkInit()
        var counter: Int = 0
        for (i in intArrayOf(port0, port1, port2, port3)) {
            if (srs.readAnalogDigitalDevice(i) == 1.0) counter++
        }
        numBalls = counter
        return
    }

    @JvmStatic
    fun getNumBalls(): Int {
        checkInit()
        return numBalls
    }

    @JvmStatic
    fun full(): Boolean {
        checkInit()
        return numBalls == 4;
    }

    @JvmStatic
    fun hasAny(): Boolean {
        checkInit()
        return numBalls > 0
    }

}
