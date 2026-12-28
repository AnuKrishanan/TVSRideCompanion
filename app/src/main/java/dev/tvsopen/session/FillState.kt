// Full-tank fuel economy, worked out on the phone.
//
// The Ntorq 150 hybrid console sent zero for average and instant economy
// through a logged ride (2026-12-21), so this uses the odometer and the litres
// the rider pumps.

package dev.tvsopen.session

/** The last full fill, and the economy measured up to it. */
data class FillState(
    val odometerKm: Double? = null,
    val kmpl: Double? = null,
)

/**
 * The state after filling the tank to full at [odometerKm] with [litres].
 *
 * The first fill only sets the starting point, so its litres are ignored.
 * Returns null for an entry that cannot be right.
 */
fun FillState.afterFill(odometerKm: Double, litres: Double?): FillState? {
    val last = this.odometerKm
    val validLitres = litres?.takeIf { it.isFinite() && it > 0 }
    return when {
        !odometerKm.isFinite() || odometerKm < 0 -> null
        last == null -> FillState(odometerKm)
        validLitres == null || odometerKm <= last -> null
        else -> FillState(odometerKm, (odometerKm - last) / validLitres)
    }
}
