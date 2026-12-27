package site.casiopea.cruizer.radar

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** One GPS reading, free of Android types so the detector runs in plain JVM tests. */
data class RideFix(
    val lat: Double,
    val lon: Double,
    val speedMps: Float,
    /** Course over ground, 0 = north; null when the receiver has none. */
    val bearingDeg: Float?,
    val accuracyM: Float,
    val timeMs: Long,
)

/** The camera being approached. [isNew] is true only on the fix that should be announced. */
data class RadarAhead(val limitKmh: Int?, val distanceM: Int, val isNew: Boolean)

/**
 * Decides which fixed camera, if any, lies ahead on the road being ridden.
 * There is no road network here, only geometry, so a camera counts as ahead when it sits
 * inside a corridor around the current course for two fixes in a row.
 */
class RadarDetector(private val radars: RadarList) {

    /** Camera position relative to the rider: metres ahead, metres sideways, degrees off course. */
    private data class Relative(val ahead: Double, val side: Double, val distance: Double, val angle: Double)

    private data class Silenced(val radar: Radar, val passed: Boolean, val untilMs: Long)

    private var active: Radar? = null
    private var activeLimit: Int? = null
    private var candidate: Radar? = null
    private val silenced = mutableListOf<Silenced>()

    fun reset() {
        active = null
        activeLimit = null
        candidate = null
        silenced.clear()
    }

    fun update(fix: RideFix): RadarAhead? {
        // A bad fix neither starts nor ends anything.
        if (fix.accuracyM > MAX_ACCURACY_M) return active?.let { ahead(it, fix, isNew = false) }
        // GPS course is noise when nearly stopped (a red light just before the camera).
        val course = fix.bearingDeg?.takeIf { fix.speedMps >= MIN_SPEED_MPS }
            ?: return active?.let { ahead(it, fix, isNew = false) }

        silenced.removeAll {
            if (it.passed) distance(fix, it.radar) > FORGET_PASSED_M else fix.timeMs >= it.untilMs
        }

        active?.let { radar ->
            val r = relative(fix, course, radar)
            if (r.ahead > 0 && r.angle <= LEFT_ROAD_DEG) return ahead(radar, fix, isNew = false)
            // Off to the side while close is the camera going by; far away, the rider turned off.
            silence(radar, passed = r.distance <= PASSED_WITHIN_M, fix)
        }

        val warnAt = (fix.speedMps * WARN_SECONDS).coerceIn(MIN_WARN_M, MAX_WARN_M)
        val nearby = radars.around(fix.lat, fix.lon)
        val next = nearby
            .map { it to relative(fix, course, it) }
            .filter { (radar, r) -> r.distance <= warnAt && isOnCourse(radar, r, course) }
            .filter { (radar, _) -> silenced.none { distance(it.radar, radar) <= SAME_SITE_M } }
            .minByOrNull { (_, r) -> r.ahead }
            ?.first

        val confirmed = next != null && candidate?.let { distance(it, next) <= SAME_SITE_M } == true
        candidate = next
        if (next == null || !confirmed) return null

        candidate = null
        active = next
        // One pole per lane is common in the map: use the neighbour's limit if this one has none.
        activeLimit = next.limitKmh
            ?: nearby.filter { it.limitKmh != null && distance(it, next) <= SAME_SITE_M }
                .minByOrNull { distance(it, next) }?.limitKmh
        return ahead(next, fix, isNew = true)
    }

    private fun isOnCourse(radar: Radar, r: Relative, course: Float): Boolean {
        if (r.ahead <= 0 || r.angle > MAX_ANGLE_DEG) return false
        // Widens with distance: a road that bends slightly must not hide a camera 400 m away.
        if (abs(r.side) > SIDE_M + SIDE_PER_M * r.ahead) return false
        val axis = radar.directionDeg ?: return true
        val off = angleBetween(axis.toDouble(), course.toDouble())
        return minOf(off, 180 - off) <= MAX_AXIS_DEG
    }

    private fun silence(radar: Radar, passed: Boolean, fix: RideFix) {
        silenced += Silenced(radar, passed, fix.timeMs + LEFT_ROAD_SILENCE_MS)
        active = null
        activeLimit = null
    }

    private fun ahead(radar: Radar, fix: RideFix, isNew: Boolean) =
        RadarAhead(activeLimit, distance(fix, radar).roundToInt(), isNew)

    private fun relative(fix: RideFix, course: Float, radar: Radar): Relative {
        val (east, north) = offset(fix.lat, fix.lon, radar.lat, radar.lon)
        val rad = course * PI / 180
        val ahead = east * sin(rad) + north * cos(rad)
        val side = east * cos(rad) - north * sin(rad)
        return Relative(ahead, side, hypot(east, north), abs(atan2(side, ahead)) * 180 / PI)
    }

    private fun distance(fix: RideFix, radar: Radar) =
        offset(fix.lat, fix.lon, radar.lat, radar.lon).let { (e, n) -> hypot(e, n) }

    private fun distance(a: Radar, b: Radar) =
        offset(a.lat, a.lon, b.lat, b.lon).let { (e, n) -> hypot(e, n) }

    /** Metres east and north; flat-earth is exact enough below a few kilometres. */
    private fun offset(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Pair<Double, Double> =
        (lon2 - lon1) * METERS_PER_DEG * cos(lat1 * PI / 180) to (lat2 - lat1) * METERS_PER_DEG

    private fun angleBetween(a: Double, b: Double): Double {
        val d = abs(a - b) % 360
        return if (d > 180) 360 - d else d
    }

    private companion object {
        const val METERS_PER_DEG = 111_195.0
        const val MAX_ACCURACY_M = 50f
        const val MIN_SPEED_MPS = 4f // ~15 km/h
        const val WARN_SECONDS = 15f
        const val MIN_WARN_M = 200f
        const val MAX_WARN_M = 500f
        const val MAX_ANGLE_DEG = 25.0
        const val SIDE_M = 30.0
        const val SIDE_PER_M = 0.15
        const val MAX_AXIS_DEG = 45.0
        const val LEFT_ROAD_DEG = 60.0
        const val PASSED_WITHIN_M = 80.0
        const val SAME_SITE_M = 80.0
        const val FORGET_PASSED_M = 500.0
        const val LEFT_ROAD_SILENCE_MS = 30_000L
    }
}
