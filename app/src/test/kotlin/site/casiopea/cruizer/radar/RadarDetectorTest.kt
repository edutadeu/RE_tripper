package site.casiopea.cruizer.radar

import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Simulated rides past cameras placed in metres around a reference point. */
class RadarDetectorTest {

    private val lat0 = -23.5
    private val lon0 = -46.6
    private val mPerDeg = 111_195.0

    private fun lat(north: Double) = lat0 + north / mPerDeg
    private fun lon(east: Double) = lon0 + east / (mPerDeg * cos(lat0 * PI / 180))

    private fun radar(east: Double, north: Double, limit: Int? = 60, direction: Int? = null) =
        Radar(lat(north), lon(east), limit, direction)

    private fun detector(vararg r: Radar) = RadarDetector(RadarList(r.toList()))

    private fun fix(east: Double, north: Double, kmh: Double, course: Double?, second: Int, accuracy: Float = 5f) =
        RideFix(lat(north), lon(east), (kmh / 3.6).toFloat(), course?.toFloat(), accuracy, second * 1000L)

    /** Rides straight for [meters] at 1 Hz and returns what each second reported. */
    private fun RadarDetector.ride(
        meters: Double,
        kmh: Double,
        course: Double = 0.0,
        fromEast: Double = 0.0,
        fromNorth: Double = 0.0,
        startSecond: Int = 0,
    ): List<RadarAhead?> {
        val step = kmh / 3.6
        val rad = course * PI / 180
        return (0..(meters / step).toInt()).map { i ->
            val d = i * step
            update(fix(fromEast + d * sin(rad), fromNorth + d * cos(rad), kmh, course, startSecond + i))
        }
    }

    private fun List<RadarAhead?>.announced() = filterNotNull().filter { it.isNew }

    @Test
    fun announcesOnceAndGoesQuietAfterPassing() {
        val ride = detector(radar(8.0, 1000.0)).ride(1500.0, kmh = 60.0)
        assertEquals(1, ride.announced().size)
        assertEquals(60, ride.announced().single().limitKmh)
        assertNull(ride.last())
        val distances = ride.filterNotNull().map { it.distanceM }
        assertEquals(distances.sortedDescending(), distances)
    }

    @Test
    fun warnsEarlierWhenFaster() {
        fun at(kmh: Double) = detector(radar(0.0, 1000.0)).ride(1100.0, kmh).announced().single().distanceM
        assertTrue("40 km/h: ${at(40.0)}", at(40.0) in 170..200)
        assertTrue("80 km/h: ${at(80.0)}", at(80.0) in 285..334)
        assertTrue("120 km/h: ${at(120.0)}", at(120.0) in 430..500)
    }

    @Test
    fun ignoresCameraBehind() {
        assertTrue(detector(radar(0.0, -100.0)).ride(800.0, 60.0).all { it == null })
    }

    @Test
    fun ignoresParallelStreet() {
        assertTrue(detector(radar(110.0, 1000.0)).ride(1500.0, 60.0).all { it == null })
    }

    @Test
    fun ignoresCameraFacingACrossStreet() {
        assertTrue(detector(radar(10.0, 1000.0, direction = 90)).ride(1500.0, 60.0).all { it == null })
    }

    @Test
    fun acceptsBothReadingsOfTheDirectionTag() {
        assertEquals(1, detector(radar(5.0, 1000.0, direction = 0)).ride(1500.0, 60.0).announced().size)
        assertEquals(1, detector(radar(5.0, 1000.0, direction = 180)).ride(1500.0, 60.0).announced().size)
    }

    @Test
    fun worksAcrossNorth() {
        // 350 degrees of course against a camera tagged 5 degrees: 15 apart, not 345.
        val rad = 350 * PI / 180
        val r = radar(1000 * sin(rad), 1000 * cos(rad), direction = 5)
        assertEquals(1, detector(r).ride(1500.0, 60.0, course = 350.0).announced().size)
    }

    @Test
    fun onePolePerLaneIsOneWarning() {
        val ride = detector(radar(4.0, 1000.0, limit = null), radar(8.0, 1003.0, limit = 80)).ride(1500.0, 60.0)
        assertEquals(1, ride.announced().size)
        assertEquals(80, ride.announced().single().limitKmh)
    }

    @Test
    fun twoCamerasOnTheSameRoadAreTwoWarnings() {
        val ride = detector(radar(5.0, 1000.0, 60), radar(5.0, 1300.0, 40)).ride(2000.0, 60.0)
        assertEquals(listOf(60, 40), ride.announced().map { it.limitKmh })
    }

    @Test
    fun unknownLimitStaysUnknown() {
        assertNull(detector(radar(0.0, 1000.0, limit = null)).ride(1100.0, 60.0).announced().single().limitKmh)
    }

    @Test
    fun stoppedDoesNotStartAWarningButKeepsAnActiveOne() {
        val d = detector(radar(0.0, 300.0))
        repeat(5) { assertNull(d.update(fix(0.0, 150.0, 0.0, 0.0, it))) }
        assertEquals(1, d.ride(100.0, 60.0, fromNorth = 100.0, startSecond = 10).announced().size)
        val waiting = d.update(fix(0.0, 200.0, 0.0, null, 30))
        assertEquals(100, waiting?.distanceM)
        assertEquals(false, waiting?.isNew)
    }

    @Test
    fun aSingleStrayFixDoesNotWarn() {
        val d = detector(radar(0.0, 200.0))
        assertNull(d.update(fix(0.0, 0.0, 40.0, 90.0, 0)))
        assertNull(d.update(fix(10.0, 0.0, 40.0, 0.0, 1))) // mid-turn, points at the camera once
        assertNull(d.update(fix(20.0, 0.0, 40.0, 90.0, 2)))
    }

    @Test
    fun poorAccuracyDoesNotWarn() {
        val d = detector(radar(0.0, 200.0))
        repeat(5) { assertNull(d.update(fix(0.0, it * 10.0, 40.0, 0.0, it, accuracy = 80f))) }
    }

    @Test
    fun turningOffTheRoadClearsTheWarning() {
        val d = detector(radar(0.0, 1000.0))
        assertEquals(1, d.ride(850.0, 60.0).announced().size)
        assertTrue(d.ride(300.0, 60.0, course = 90.0, fromNorth = 850.0, startSecond = 60).all { it == null })
    }

    @Test
    fun warnsAgainOnTheNextPass() {
        val d = detector(radar(0.0, 1000.0))
        assertEquals(1, d.ride(1700.0, 60.0).announced().size)
        val back = d.ride(1700.0, 60.0, course = 180.0, fromNorth = 1700.0, startSecond = 200)
        assertEquals(1, back.announced().size)
    }

    @Test
    fun gentleBendStillWarnsInTime() {
        // 600 m radius curve, camera 500 m along it.
        val radius = 600.0
        fun point(d: Double) = radius * (1 - cos(d / radius)) to radius * sin(d / radius)
        val (e, n) = point(500.0)
        val det = detector(radar(e, n))
        val step = 60 / 3.6
        val first = (0..29).firstNotNullOf { i ->
            val d = i * step
            val (x, y) = point(d)
            det.update(fix(x, y, 60.0, d / radius * 180 / PI, i))?.takeIf { it.isNew }?.let { 500.0 - d }
        }
        assertTrue("warned $first m before", first >= 150)
    }

    @Test
    fun parsesLinesAndSkipsJunk() {
        val list = RadarList.parse(sequenceOf("# note", "", "-23.5,-46.6,60,90", "-23.5,-46.6,,", "oops", "1,x,2,3"))
        assertEquals(2, list.size)
        assertEquals(listOf(60, null), list.around(-23.5, -46.6).map { it.limitKmh })
        assertEquals(listOf(90, null), list.around(-23.5, -46.6).map { it.directionDeg })
    }

    @Test
    fun shippedListIsComplete() {
        val list = File("src/main/assets/${RadarList.ASSET}").useLines { RadarList.parse(it) }
        assertTrue("only ${list.size} cameras", list.size > 9_000)
    }
}
