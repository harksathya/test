package com.hark.sothudiary.domain.land

import com.hark.sothudiary.data.Property
import com.hark.sothudiary.domain.GeoPlace
import com.hark.sothudiary.domain.ListingParser
import com.hark.sothudiary.ui.map.isValidCoord

internal data class LandLocationHint(val village: String, val taluk: String, val district: String) {
    val query: String
        get() = if (village.isBlank()) "" else listOf(village, taluk, district).filter(String::isNotBlank)
            .distinctBy { it.lowercase() }.joinToString(", ")
}

internal fun landLocationHint(p: Property): LandLocationHint {
    // Do not send the listing's full caption, URL, address, survey or contact details to the geocoder.
    val listing = if (p.land.village.isBlank() && p.locality.isBlank()) ListingParser.parse(p.sourceCaption) else null
    return LandLocationHint(
        p.land.village.ifBlank { p.locality }.ifBlank { listing?.placeText.orEmpty() },
        p.land.taluk.ifBlank { p.taluk },
        p.land.district.ifBlank { p.district }.ifBlank { listing?.district.orEmpty() },
    )
}

internal fun selectVillagePreview(hint: LandLocationHint, results: List<GeoPlace>): GeoPlace? {
    fun words(s: String): String = s.trim().lowercase().split(Regex("[ ,.-]+")).filter(String::isNotBlank).joinToString(" ")
    fun same(a: String, b: String): Boolean = words(a) == words(b)
    fun districtName(s: String): String = s.trim().lowercase().removeSuffix(" district")
    val village = hint.village.substringBefore(',').trim()
    if (village.isBlank()) return null
    return results.filter { place ->
        val names = place.names + place.locality + place.displayName.substringBefore(',')
        isValidCoord(place.lat, place.lng) && names.any { same(it, village) } &&
            (hint.district.isBlank() || districtName(hint.district) == districtName(place.district) ||
                place.displayName.split(',').any { districtName(it) == districtName(hint.district) }) &&
            // Nominatim sometimes displays the taluk only in the full place name.
            (hint.taluk.isBlank() || same(place.taluk, hint.taluk) ||
                place.displayName.split(',').any { same(it.trim().removeSuffix(" Taluk").removeSuffix(" taluk"), hint.taluk) })
    }.distinctBy { it.lat to it.lng }.singleOrNull()
}

internal fun hasConfirmedLandPin(p: Property) = !p.pinFromPlaceSearch && isValidCoord(p.lat, p.lng)
