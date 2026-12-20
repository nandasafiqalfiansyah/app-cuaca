package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@JsonClass(generateAdapter = true)
data class EarthquakeSummaryResponse(
    val ok: Boolean = false,
    val source: String? = null,
    val fetchedAt: String? = null,
    val data: EarthquakeSummaryData? = null
)

@JsonClass(generateAdapter = true)
data class EarthquakeSummaryData(
    val counts: EarthquakeCounts? = null,
    val latest: EarthquakeItem? = null,
    val recent: List<EarthquakeItem> = emptyList(),
    val felt: List<EarthquakeItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EarthquakeCounts(
    val recent: Int = 0,
    val felt: Int = 0
)

@JsonClass(generateAdapter = true)
data class EarthquakeItem(
    @Json(name = "Tanggal") val tanggal: String? = null,
    @Json(name = "Jam") val jam: String? = null,
    @Json(name = "DateTime") val isoDateTime: String? = null,
    @Json(name = "Lintang") val lintang: String? = null,
    @Json(name = "Bujur") val bujur: String? = null,
    @Json(name = "Magnitude") val magnitude: String? = null,
    @Json(name = "Kedalaman") val kedalaman: String? = null,
    @Json(name = "Wilayah") val wilayah: String? = null,
    @Json(name = "Potensi") val potensi: String? = null,
    @Json(name = "Dirasakan") val dirasakan: String? = null,
    @Json(name = "Shakemap") val shakemap: String? = null,
    val magnitudeMeta: MagnitudeMeta? = null,
    val depthDetail: DepthDetail? = null,
    val coordinatesParsed: CoordinatesParsed? = null,
    val dateTime: FormattedDateTime? = null,
    val tsunamiWarning: Boolean = false,
    val shakemapUrl: String? = null,
    val mapsUrl: String? = null
) {
    val magnitudeValue: Double
        get() = magnitude?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

    val depthKm: Double?
        get() = depthDetail?.value?.toDoubleOrNull()
            ?: kedalaman?.filter { it.isDigit() || it == '.' }?.toDoubleOrNull()

    val depthCategory: String
        get() = when (val km = depthKm) {
            null -> "Kedalaman tidak diketahui"
            in 0.0..60.0 -> "Gempa Dangkal"
            in 60.01..300.0 -> "Gempa Menengah"
            else -> "Gempa Dalam"
        }

    val displayWibTime: String
        get() = dateTime?.wib?.takeIf { it.isNotBlank() }
            ?: listOfNotNull(tanggal, jam).joinToString(", ").ifBlank { isoDateTime.orEmpty() }

    val resolvedShakemapUrl: String?
        get() = shakemapUrl?.takeIf { it.isNotBlank() }
            ?: shakemap?.takeIf { it.isNotBlank() }?.let {
                if (it.startsWith("http")) it else "https://data.bmkg.go.id/DataMKG/TEWS/$it"
            }

    val parsedLat: Double?
        get() = coordinatesParsed?.lat?.toDoubleOrNull()

    val parsedLng: Double?
        get() = coordinatesParsed?.lng?.toDoubleOrNull()

    val feltChips: List<String>
        get() = dirasakan
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && it != "-" }
            .orEmpty()

    val stableKey: String
        get() = "${isoDateTime.orEmpty()}_${magnitude.orEmpty()}_${wilayah.orEmpty()}"

    fun distanceKmFrom(originLat: Double, originLon: Double): Int? {
        val targetLat = parsedLat ?: return null
        val targetLon = parsedLng ?: return null
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(targetLat - originLat)
        val dLon = Math.toRadians(targetLon - originLon)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(originLat)) * cos(Math.toRadians(targetLat)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusKm * c).toInt()
    }
}

@JsonClass(generateAdapter = true)
data class MagnitudeMeta(
    val level: String? = null,
    val label: String? = null,
    val shortLabel: String? = null
)

@JsonClass(generateAdapter = true)
data class DepthDetail(
    val value: String? = null,
    val unit: String? = null
)

@JsonClass(generateAdapter = true)
data class CoordinatesParsed(
    val lat: String? = null,
    val lng: String? = null
)

@JsonClass(generateAdapter = true)
data class FormattedDateTime(
    val wib: String? = null,
    val utc: String? = null
)
