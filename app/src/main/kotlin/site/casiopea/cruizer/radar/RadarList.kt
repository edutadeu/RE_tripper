package site.casiopea.cruizer.radar

import kotlin.math.floor

/**
 * A fixed speed camera. [limitKmh] and [directionDeg] are null when the map does not say.
 * [directionDeg] is only trusted as an axis: contributors disagree on whether it is the
 * way the camera looks or the way the traffic flows.
 */
data class Radar(
    val lat: Double,
    val lon: Double,
    val limitKmh: Int? = null,
    val directionDeg: Int? = null,
)

/** Fixed cameras bucketed in ~1 km cells, so a 1 Hz lookup never scans the whole country. */
class RadarList(radars: List<Radar>) {

    val size = radars.size
    private val cells: Map<Long, List<Radar>> = radars.groupBy { key(cell(it.lat), cell(it.lon)) }

    /** Every camera in the 3x3 cells around a point: a superset of those within 700 m in Brazil. */
    fun around(lat: Double, lon: Double): List<Radar> {
        val row = cell(lat)
        val col = cell(lon)
        return (-1..1).flatMap { r -> (-1..1).flatMap { c -> cells[key(row + r, col + c)].orEmpty() } }
    }

    companion object {
        const val ASSET = "radares-br.csv"
        private const val CELL_DEG = 0.01

        private fun cell(deg: Double) = floor(deg / CELL_DEG).toInt()
        private fun key(row: Int, col: Int) = (row.toLong() shl 32) or (col.toLong() and 0xFFFFFFFFL)

        /** Lines of `lat,lon,limit,direction` (last two may be empty); `#` starts a comment. */
        fun parse(lines: Sequence<String>): RadarList = RadarList(
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull(::parseLine).toList()
        )

        private fun parseLine(line: String): Radar? {
            val f = line.trim().split(',')
            val lat = f.getOrNull(0)?.toDoubleOrNull() ?: return null
            val lon = f.getOrNull(1)?.toDoubleOrNull() ?: return null
            return Radar(lat, lon, f.getOrNull(2)?.toIntOrNull(), f.getOrNull(3)?.toIntOrNull())
        }
    }
}
