package com.hark.sothudiary

import com.hark.sothudiary.data.GeoPt
import com.hark.sothudiary.data.JsonRepository
import com.hark.sothudiary.data.LandRecord
import com.hark.sothudiary.data.MemoryFileStore
import com.hark.sothudiary.data.Property
import com.hark.sothudiary.domain.GeoPlace
import com.hark.sothudiary.domain.land.LandLocationHint
import com.hark.sothudiary.domain.land.hasConfirmedLandPin
import com.hark.sothudiary.domain.land.landLocationHint
import com.hark.sothudiary.domain.land.selectVillagePreview
import com.hark.sothudiary.ui.Nav
import com.hark.sothudiary.ui.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PropertyChecksNavigationTest {
    @Test fun landCheckBackReturnsToChecksThenOverview() {
        val nav = Nav()
        nav.select(Route.PropertyDetail("one"))
        nav.push(Route.PropertyChecks("one"))
        nav.push(Route.LandCheck("one"))
        assertEquals(Route.LandCheck("one"), nav.top)
        assertTrue(nav.back())
        assertEquals(Route.PropertyChecks("one"), nav.top)
        assertTrue(nav.back())
        assertEquals(Route.PropertyDetail("one"), nav.top)
    }

    @Test fun villagePreviewPrefersSharedLandRecordAndMatchesTamilAlias() {
        val property = Property("one", "Listing", locality = "Other", land = LandRecord(
            village = "பண்பொழி", taluk = "Shenkottai", district = "Tenkasi"))
        val hint = landLocationHint(property)
        assertEquals("பண்பொழி, Shenkottai, Tenkasi", hint.query)
        val place = GeoPlace("Panpoli, Shenkottai, Tenkasi District", 9.04, 77.25,
            locality = "Panpoli", taluk = "Shenkottai", district = "Tenkasi", names = setOf("பண்பொழி"))
        val wrongDistrict = place.copy(displayName = "Panpoli, Madurai", district = "Madurai")
        assertEquals(place, selectVillagePreview(hint, listOf(wrongDistrict, place)))
    }

    @Test fun guessingAnAmbiguousOrInvalidPinIsNotAllowed() {
        val hint = LandLocationHint("Panpoli", "", "")
        val first = GeoPlace("Panpoli", 9.04, 77.25)
        assertNull(selectVillagePreview(hint, listOf(first, first.copy(lat = 10.0))))
        assertNull(selectVillagePreview(hint, listOf(first.copy(lat = 0.0, lng = 0.0))))
        assertNull(selectVillagePreview(hint.copy(district = "Madurai"), listOf(first)))
    }

    @Test fun confirmedPinKeepsTheExistingPropertyData() {
        val repo = JsonRepository(MemoryFileStore())
        val p = Property("one", "Listing", locality = "Panpoli", lat = 9.04, lng = 77.25,
            pinFromPlaceSearch = true, notes = "Keep", land = LandRecord(village = "Panpoli", surveyNo = "136"),
            boundary = listOf(GeoPt(9.0401, 77.25), GeoPt(9.041, 77.25), GeoPt(9.04, 77.252)))
        repo.upsertProperty(p)
        assertFalse(hasConfirmedLandPin(p))
        repo.setPropertyLocation("one", 0.0, 0.0, "", "", "", "")
        assertEquals(9.04, repo.data.properties.first { it.id == p.id }.lat)
        repo.setPropertyLocation("one", 9.045, 77.254, "", "", "", "")
        val updated = repo.data.properties.first { it.id == p.id }
        assertTrue(hasConfirmedLandPin(updated))
        assertEquals(9.045, updated.lat)
        assertEquals(p.notes, updated.notes)
        assertEquals(p.boundary, updated.boundary)
        assertEquals(p.land.surveyNo, updated.land.surveyNo)
    }
}
