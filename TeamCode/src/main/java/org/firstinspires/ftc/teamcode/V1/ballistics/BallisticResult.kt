package org.firstinspires.ftc.teamcode.V1.ballistics

data class BallisticResult(var hoodAngle: Double = 0.0,
                           var turretAngleRS: Double = 0.0,
                           var distance: Double = 0.0,
                           var readyToShoot: Boolean = true
)
