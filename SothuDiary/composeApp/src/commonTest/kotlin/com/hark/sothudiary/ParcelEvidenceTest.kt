package com.hark.sothudiary

import com.hark.sothudiary.data.GeoPt
import com.hark.sothudiary.data.LandCheck
import com.hark.sothudiary.domain.land.OsmLayer
import com.hark.sothudiary.domain.land.WaterDistanceBasis
import com.hark.sothudiary.domain.land.WaterEvidenceStatus
import com.hark.sothudiary.domain.land.parcelWaterEvidence
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParcelEvidenceTest {
    private val check = LandCheck(propertyId = "fixture", key = "fixture", lat = 9.0, lng = 77.0, osmOk = true)
    private val outline = listOf(GeoPt(9.0, 77.0), GeoPt(9.01, 77.0), GeoPt(9.0, 77.01))

    @Test fun missingWaterLayerIsNotAnEmptySearch() {
        assertEquals(WaterEvidenceStatus.NOT_RUN, parcelWaterEvidence(null).status)
        assertEquals(WaterEvidenceStatus.NO_MAPPED_MATCH, parcelWaterEvidence(check).status)
        assertEquals(WaterEvidenceStatus.UNAVAILABLE, parcelWaterEvidence(check.copy(osmOk = false)).status)
        assertEquals(WaterEvidenceStatus.UNAVAILABLE,
            parcelWaterEvidence(check.copy(osmFailedLayers = listOf(OsmLayer.WATER))).status)
        assertEquals(WaterEvidenceStatus.UNAVAILABLE,
            parcelWaterEvidence(check.copy(osmKeptLayers = listOf(OsmLayer.WATER))).status)
    }

    @Test fun labelsDrawnEstimatedAndPinMeasurementsDifferently() {
        val found = check.copy(nearestWaterM = 581.6, nearestWaterName = "Example Tank")
        assertEquals(581.6, parcelWaterEvidence(found).distanceM)
        assertEquals(WaterDistanceBasis.PIN, parcelWaterEvidence(found).basis)
        assertEquals(WaterDistanceBasis.ESTIMATED_OUTLINE, parcelWaterEvidence(found.copy(plot = outline)).basis)
        assertEquals(WaterDistanceBasis.DRAWN_OUTLINE,
            parcelWaterEvidence(found.copy(plot = outline, drawn = true)).basis)
    }

    @Test fun previouslyCachedDistanceIsLabeled() {
        val found = check.copy(nearestWaterM = 0.0)
        assertFalse(parcelWaterEvidence(found).earlier)
        val cached = parcelWaterEvidence(found.copy(
            osmFailedLayers = listOf(OsmLayer.WATER), osmKeptLayers = listOf(OsmLayer.WATER)))
        assertEquals(WaterEvidenceStatus.FOUND, cached.status)
        assertEquals(0.0, cached.distanceM)
        assertTrue(cached.earlier)
        assertTrue(cached.partial)
    }
}
