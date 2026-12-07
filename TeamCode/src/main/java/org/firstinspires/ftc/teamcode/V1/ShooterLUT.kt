package org.firstinspires.ftc.teamcode.V1

import com.bylazar.configurables.annotations.Configurable
import com.seattlesolvers.solverslib.util.InterpLUT
import org.firstinspires.ftc.teamcode.V1.ballistics.Ballistics

data class ShootPoint(val d: Int, val v: Int)

@Configurable
object ShooterLUT {
    @JvmField
    val points = arrayOf(
        ShootPoint(0, 1450),
        ShootPoint(25, 1450),
        ShootPoint(30, 1500),
        ShootPoint(35, 1550),
        ShootPoint(46, 1600),
        ShootPoint(99999999, 1600),
    )

    private lateinit var _lut: InterpLUT

    @JvmStatic
    var lut: InterpLUT
        get() = _lut
        set(value) {
            _lut = value
        }

    @JvmStatic
    fun getSpeed(): Double {
        return _lut.get(Ballistics.result.inches)
    }

    @JvmStatic
    fun init() {
        val listD = points.map { it.d.toDouble() }.toList()
        val listV = points.map { it.v.toDouble() }.toList()
        lut = InterpLUT(listD, listV)
        lut.createLUT()
    }


}