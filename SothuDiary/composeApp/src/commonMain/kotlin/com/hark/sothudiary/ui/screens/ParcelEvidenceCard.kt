package com.hark.sothudiary.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hark.sothudiary.data.LandCheck
import com.hark.sothudiary.data.Lang
import com.hark.sothudiary.data.Property
import com.hark.sothudiary.domain.land.WaterDistanceBasis
import com.hark.sothudiary.domain.land.WaterEvidenceStatus
import com.hark.sothudiary.domain.land.parcelWaterEvidence
import com.hark.sothudiary.i18n.LocalLang
import com.hark.sothudiary.ui.components.SectionCard
import kotlin.math.roundToLong

@Composable
internal fun ParcelEvidenceCard(p: Property, check: LandCheck?, running: Boolean, wide: Boolean, openUrl: (String) -> Unit) {
    val lang = LocalLang.current
    fun tr(en: String, ta: String) = if (lang == Lang.EN) en else ta
    val water = parcelWaterEvidence(check)
    val survey = p.land.surveyFull.ifBlank { p.surveyNumber }
    val locality = listOf(p.land.village.ifBlank { p.locality }, p.land.taluk.ifBlank { p.taluk },
        p.land.district.ifBlank { p.district }).filter { it.isNotBlank() }.distinct().joinToString(" · ")
    val waterResult = when (water.status) {
        WaterEvidenceStatus.FOUND -> {
            val basis = when (water.basis) {
                WaterDistanceBasis.DRAWN_OUTLINE -> tr("from the drawn plot to mapped water", "வரைந்த நில எல்லையிலிருந்து வரைபட நீர்நிலை வரை")
                WaterDistanceBasis.ESTIMATED_OUTLINE -> tr("from the estimated outline", "தோராயமான நில எல்லையிலிருந்து")
                else -> tr("from the map pin", "வரைபடப் புள்ளியிலிருந்து")
            }
            val distance = water.distanceM?.roundToLong()?.let { tr("About $it m", "சுமார் $it மீ") }.orEmpty()
            listOf(water.name, "$distance · $basis",
                if (water.earlier) tr("Earlier result; recheck unavailable.", "முந்தைய முடிவு; புதிய தரவு கிடைக்கவில்லை.")
                else if (water.partial) tr("Map coverage incomplete.", "வரைபடத் தகவல் முழுமையாக இல்லை.") else "")
                .filter { it.isNotBlank() }.joinToString("\n")
        }
        WaterEvidenceStatus.NO_MAPPED_MATCH -> tr("No mapped water found in the area searched.", "தேடிய பகுதியில் வரைபடத்தில் நீர்நிலை கிடைக்கவில்லை.")
        WaterEvidenceStatus.UNAVAILABLE -> tr("Water layer unavailable; no conclusion.", "நீர்நிலைத் தரவு கிடைக்கவில்லை; முடிவு சொல்ல முடியாது.")
        WaterEvidenceStatus.NOT_RUN -> if (running) tr("Checking…", "சோதிக்கிறது…") else tr("Not checked yet.", "இன்னும் சோதிக்கவில்லை.")
    }
    SectionCard(title = tr("Plot verification", "நிலச் சரிபார்ப்பு")) {
        Text(if (survey.isBlank()) tr("Survey number not entered", "புல எண் சேர்க்கப்படவில்லை")
            else tr("Survey $survey · saved in Sothu Diary", "புல எண் $survey · செயலியில் சேமித்தது"),
            fontWeight = FontWeight.SemiBold)
        if (locality.isNotBlank()) Text(locality, style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { openUrl("https://play.google.com/store/apps/details?id=org.tnega.tamil.nilam") }) {
            Text(tr("Official survey map · TamilNilam Geo-Info", "அரசு நில வரைபடம் · TamilNilam Geo-Info"))
        }
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EvidenceTile(tr("Water body distance", "நீர்நிலைத் தூரம்"), "$waterResult\nOpenStreetMap",
                tr("Open state GIS", "அரசு GIS திற"), { openUrl(TNGIS_VIEWER_URL) })
            Text(tr("Official layers · not checked in this app", "அரசுத் தரவுகள் · செயலியில் சரிபார்க்கப்படவில்லை"),
                style = MaterialTheme.typography.titleSmall)
            val titles = listOf(
                tr("Flood zone", "வெள்ள அபாய மண்டலம்"),
                tr("Master plan use", "முழுமைத் திட்ட நிலப் பயன்பாடு"),
                tr("Coastal regulation", "கடற்கரை ஒழுங்குமுறை மண்டலம்"),
                tr("Continuous building area", "தொடர் கட்டிடப் பகுதி"),
                tr("Aquifer zone", "நிலத்தடி நீர்ப்படுகை"),
                tr("Swamp protection", "சதுப்பு நிலப் பாதுகாப்பு"),
                tr("Red Hills catchment", "ரெட் ஹில்ஸ் நீர்ப்பிடிப்புப் பகுதி"),
                tr("Road widening", "சாலை விரிவாக்கம்"),
                tr("Soil classification", "மண் வகைப்பாடு"),
            )
            titles.chunked(if (wide) 2 else 1).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { title ->
                        EvidenceTile(title, tr("Needs official verification", "அரசுத் தரவில் சரிபார்க்க வேண்டும்"),
                            modifier = Modifier.weight(1f))
                    }
                    if (wide && row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            TextButton(onClick = { openUrl("https://tnsczma.tn.gov.in/faq.php") }) {
                Text(tr("Official coastal maps · TNSCZMA", "அரசு கடற்கரை வரைபடங்கள் · TNSCZMA"))
            }
            Text(tr("Mapped results and a drawn outline are not official plot boundaries or approvals.",
                "வரைபட முடிவுகளும் வரைந்த எல்லையும் அதிகாரப்பூர்வ நில எல்லையோ அனுமதியோ அல்ல."),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EvidenceTile(title: String, result: String, action: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)).padding(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(result, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }
}
