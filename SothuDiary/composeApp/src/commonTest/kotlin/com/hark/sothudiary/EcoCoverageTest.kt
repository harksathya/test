package com.hark.sothudiary

import com.hark.sothudiary.data.LandCheck
import com.hark.sothudiary.data.LandFeature
import com.hark.sothudiary.domain.land.Cat
import com.hark.sothudiary.domain.land.LandRating
import com.hark.sothudiary.domain.land.LandReason
import com.hark.sothudiary.domain.land.LandRules
import com.hark.sothudiary.domain.land.OsmElement
import com.hark.sothudiary.domain.land.OsmLayer
import com.hark.sothudiary.domain.land.buildLayerQueries
import com.hark.sothudiary.domain.land.classify
import com.hark.sothudiary.domain.land.ecoTile
import com.hark.sothudiary.domain.land.omtExtraTags
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EcoCoverageTest {
    private val complete = LandCheck("example", "key", 0.0, 0.0, osmOk = true, layersVersion = LandRules.LAYERS_VERSION)

    @Test fun oneMissingLayerCannotShowClear() {
        for (layer in listOf(OsmLayer.PROTECTED, OsmLayer.LANDUSE)) {
            val partial = complete.copy(osmFailedLayers = listOf(layer))
            assertEquals(LandRating.UNKNOWN, ecoTile(partial).rating)
            assertEquals(LandReason.LAYER_FAILED, ecoTile(partial).reason)
        }
        assertEquals(LandReason.NO_PROTECTED, ecoTile(complete).reason)
    }

    @Test fun partialCoverageDoesNotHideConfirmedRisk() {
        val partial = complete.copy(osmFailedLayers = listOf(OsmLayer.LANDUSE),
            features = listOf(LandFeature(Cat.PROTECTED, "nature_reserve", "Example reserve", 0.0)))
        assertEquals(LandReason.INSIDE_PROTECTED, ecoTile(partial).reason)
    }

    @Test fun bothMapProvidersCanSupplyFireStations() {
        assertTrue("fire_station" in buildLayerQueries(0.0, 0.0).getValue(OsmLayer.AMENITIES))
        val tags = requireNotNull(omtExtraTags("poi", mapOf("class" to "fire_station"), 1))
        assertEquals(Cat.FIRE_STATION, classify(OsmElement("node", 1, tags, 0.0, 0.0))?.category)
    }
}
