package com.hark.sothudiary.domain.land

import com.hark.sothudiary.data.LandCheck

enum class WaterEvidenceStatus { FOUND, NO_MAPPED_MATCH, UNAVAILABLE, NOT_RUN }

enum class WaterDistanceBasis { PIN, ESTIMATED_OUTLINE, DRAWN_OUTLINE }

data class WaterEvidence(
    val status: WaterEvidenceStatus,
    val distanceM: Double? = null,
    val name: String = "",
    val basis: WaterDistanceBasis? = null,
    val earlier: Boolean = false,
    val partial: Boolean = false,
)

/** Interpret only the mapped-water check. Neither a match nor an empty response confirms flood zoning. */
fun parcelWaterEvidence(check: LandCheck?): WaterEvidence {
    if (check == null) return WaterEvidence(WaterEvidenceStatus.NOT_RUN)
    val unavailable = !check.osmOk || OsmLayer.WATER in check.osmFailedLayers
    val earlier = OsmLayer.WATER in check.osmKeptLayers
    val distance = check.nearestWaterM?.takeIf { it.isFinite() && it >= 0.0 }
    if (distance != null && (check.osmOk || earlier)) {
        val basis = when {
            check.plot.size < 3 -> WaterDistanceBasis.PIN
            check.drawn -> WaterDistanceBasis.DRAWN_OUTLINE
            else -> WaterDistanceBasis.ESTIMATED_OUTLINE
        }
        return WaterEvidence(WaterEvidenceStatus.FOUND, distance, check.nearestWaterName, basis, earlier, unavailable)
    }
    if (unavailable || earlier) return WaterEvidence(WaterEvidenceStatus.UNAVAILABLE)
    return WaterEvidence(WaterEvidenceStatus.NO_MAPPED_MATCH)
}
