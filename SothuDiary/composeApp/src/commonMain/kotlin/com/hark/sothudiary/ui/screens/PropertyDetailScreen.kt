package com.hark.sothudiary.ui.screens

import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import com.hark.sothudiary.i18n.Tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hark.sothudiary.data.AppData
import com.hark.sothudiary.data.DealStatus
import com.hark.sothudiary.data.DocItem
import com.hark.sothudiary.data.Interaction
import com.hark.sothudiary.data.Property
import com.hark.sothudiary.data.SourcePlatform
import com.hark.sothudiary.data.nowMillis
import com.hark.sothudiary.domain.dec
import com.hark.sothudiary.domain.formatDate
import com.hark.sothudiary.domain.formatDateTime
import com.hark.sothudiary.domain.priceShort
import com.hark.sothudiary.domain.pricing.Verdict
import com.hark.sothudiary.domain.pricing.checkAll
import com.hark.sothudiary.domain.pricing.keyDocs
import com.hark.sothudiary.domain.pricing.worthIt
import com.hark.sothudiary.i18n.LocalLang
import com.hark.sothudiary.i18n.S
import com.hark.sothudiary.i18n.f
import com.hark.sothudiary.i18n.s
import com.hark.sothudiary.i18n.tr
import com.hark.sothudiary.ui.AppContext
import com.hark.sothudiary.ui.Route
import com.hark.sothudiary.ui.components.AppTopBar
import com.hark.sothudiary.ui.components.ChoiceChips
import com.hark.sothudiary.ui.components.EmptyState
import com.hark.sothudiary.ui.components.Pill
import com.hark.sothudiary.ui.components.PriceCheckCard
import com.hark.sothudiary.domain.formatDateShort
import com.hark.sothudiary.ui.components.ReviewsSection
import com.hark.sothudiary.ui.components.ClaimChips
import com.hark.sothudiary.ui.components.GeminiKeyDialog
import com.hark.sothudiary.ui.components.AI_STUDIO_URL
import com.hark.sothudiary.ui.reader.PostReaderOverlay
import com.hark.sothudiary.domain.social.fetchComments
import com.hark.sothudiary.domain.social.platformOf
import com.hark.sothudiary.domain.pricing.liveLookup
import com.hark.sothudiary.domain.pricing.freshLookup
import com.hark.sothudiary.domain.pricing.latestLookup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.hark.sothudiary.ui.components.SectionCard
import com.hark.sothudiary.ui.components.WorthItCard
import com.hark.sothudiary.ui.components.locationLine
import com.hark.sothudiary.ui.components.platformColor
import com.hark.sothudiary.ui.components.sizeLine
import com.hark.sothudiary.ui.components.unitPriceLine
import com.hark.sothudiary.ui.theme.statusColor
import com.hark.sothudiary.ui.theme.verdictColor
import com.hark.sothudiary.ui.theme.LocalBrand
import com.hark.sothudiary.ui.components.VoiceNotePlayer
import com.hark.sothudiary.domain.group
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.FilledTonalButton
import com.hark.sothudiary.ui.components.PropertyImage
import com.hark.sothudiary.ui.components.propertyImageModel
import com.hark.sothudiary.ui.components.SourceLogo
import com.hark.sothudiary.domain.social.coverCandidates
import com.hark.sothudiary.domain.social.downloadCover
import com.hark.sothudiary.domain.social.imageExt
import com.hark.sothudiary.domain.social.secondSlide
import com.hark.sothudiary.domain.smartTitle
import com.hark.sothudiary.domain.BROWSER_USER_AGENT
import com.hark.sothudiary.httpBytes
import com.hark.sothudiary.i18n.S4
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import com.hark.sothudiary.ui.theme.adviceColor
import com.hark.sothudiary.ui.theme.statusColor
import com.hark.sothudiary.ui.components.reasonText
import com.hark.sothudiary.domain.pricing.keyDocs

const val TN_REGINET_URL = "https://tnreginet.gov.in/portal/"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailScreen(ctx: AppContext, id: String) {
    val data = ctx.repo.data
    val lang = LocalLang.current
    val p = data.properties.firstOrNull { it.id == id }
    if (p == null) {
        Scaffold(topBar = { AppTopBar(S.propertyDetails.s(), ctx.toggleLang, onBack = { ctx.nav.pop() }) }) { pad ->
            Box(Modifier.padding(pad)) { EmptyState(Icons.Filled.LocationOn, S.notFound.s(), "") }
        }
        return
    }
    val checks = remember(data) { checkAll(data) }
    val check = checks[p.id] ?: return
    val now = nowMillis()
    // 2.2.0: a land check made for the current pin / outline adds its water-risk reason; without one nothing changes.
    val worth = worthIt(p, check, data, checks, now, land = currentLandAssessment(ctx, p)?.second)
    val score = scoreFor(ctx, p, check)
    val broker = p.brokerId?.let { bid -> data.brokers.firstOrNull { it.id == bid } }
    val timeline = data.interactions.filter { it.propertyId == p.id }.sortedByDescending { it.at }
    var confirmDelete by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    var loadingReviews by remember(p.id) { mutableStateOf(false) }
    var readerOpen by remember { mutableStateOf(false) }
    var showReasons by remember { mutableStateOf(false) }
    val msgNoReviews = S.noReviewsFound.of(lang)

    fun refreshReviews() {
        if (p.sourceUrl.isBlank()) return
        loadingReviews = true
        scope.launch {
            val list = runCatching { fetchComments(p.sourceUrl, data.settings.youtubeApiKey) }.getOrDefault(emptyList())
            if (list.isNotEmpty()) ctx.repo.setReviews(p.id, list) else ctx.platform.toast(msgNoReviews)
            loadingReviews = false
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = S.propertyDetails.s(),
                onToggleLang = ctx.toggleLang,
                onBack = { ctx.nav.pop() },
                actions = {
                    // 2.4.0: share sheet (text + link, image card, app file).
                    IconButton(onClick = { sharing = true }) { Icon(Icons.Filled.Share, contentDescription = S.share.s()) }
                    IconButton(onClick = { ctx.nav.push(Route.PropertyEdit(p.id)) }) { Icon(Icons.Filled.Edit, contentDescription = S.edit.s()) }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, contentDescription = S.delete.s()) }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { ctx.nav.push(Route.InteractionEdit(null, p.id, p.brokerId)) },
                icon = { Icon(Icons.Filled.PhoneInTalk, contentDescription = null) },
                text = { Text(S.logInteraction.s()) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            PropertySectionTabs(checks = false) { if (it) ctx.nav.push(Route.PropertyChecks(p.id)) }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // ================= Top: photo, title, price, verdict, score =================
                val image = propertyImageModel(ctx.platform, p)
                PropertyImage(image, p.type, Modifier.fillMaxWidth().height(if (ctx.wide) 230.dp else 190.dp).clip(RoundedCornerShape(20.dp))) {
                    if (image != null) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.6f))))
                    Row(Modifier.align(Alignment.TopEnd).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (p.sourceUrl.isNotBlank()) {
                            FilledTonalButton(onClick = { ctx.platform.openUrl(p.sourceUrl) }) {
                                SourceLogo(p.sourcePlatform, 18.dp); Spacer(Modifier.width(6.dp)); Text(S.openPost.s())
                            }
                        }
                        FilledTonalIconButton(onClick = {
                            ctx.platform.pickImage { name ->
                                if (name != null) {
                                    if (p.imageFile.isNotBlank()) ctx.platform.deleteImage(p.imageFile)
                                    ctx.repo.setPropertyImage(p.id, name, null)
                                }
                            }
                        }) { Icon(Icons.Filled.AddAPhoto, contentDescription = if (p.imageFile.isBlank()) S.addPhoto.s() else S.changePhoto.s()) }
                    }
                    Text(
                        if (p.askingPrice > 0) priceShort(p.askingPrice, lang) else S.priceOnRequest.s(),
                        color = if (image != null) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                    )
                }
                if (p.photos.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (listOfNotNull(p.imageFile.ifBlank { null }) + p.photos).forEach { f ->
                            PropertyImage(ctx.platform.imagePath(f), p.type,
                                Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                                    .border(if (f == p.imageFile) 2.dp else 0.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                    .clickable { ctx.repo.makeCover(p.id, f) })
                        }
                    }
                }

                SectionCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(p.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            val where = listOf(p.land.village.ifBlank { p.locality }, p.land.taluk.ifBlank { p.taluk }, p.land.district.ifBlank { p.district })
                                .filter { it.isNotBlank() }.distinct().joinToString(", ")
                            if (where.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(where, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(listOf(if (p.size > 0) sizeLine(p) else "", unitPriceLine(p)).filter { it.isNotBlank() }.joinToString("  •  "),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                Pill(p.type.tr().s(), MaterialTheme.colorScheme.primary)
                                Pill(p.status.tr().s(), statusColor(p.status))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        ScoreBadge(score.total, 50)
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    // Verdict: Go / Hold / Drop with its main reason; tap for all reasons.
                    val ac = adviceColor(worth.advice)
                    Row(Modifier.fillMaxWidth().clickable { showReasons = !showReasons }, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.background(ac, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 6.dp)) {
                            Text(worth.advice.tr().s().uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(worth.reasons.firstOrNull()?.let { reasonText(it) } ?: S.suggestionOnly.s(), style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Icon(if (showReasons) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    if (showReasons) {
                        Column(Modifier.padding(top = 6.dp)) {
                            worth.reasons.forEach { r ->
                                Row(Modifier.padding(vertical = 2.dp)) {
                                    Box(Modifier.padding(top = 6.dp).size(7.dp).background(adviceColor(r.severity), RoundedCornerShape(50)))
                                    Spacer(Modifier.width(8.dp))
                                    Text(reasonText(r), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Text(S.suggestionOnly.s(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            ScoreCard(score)
                        }
                    }
                }

                CollapsibleSection(S4.brokerCalls.s(), Icons.Filled.Person,
                    listOfNotNull(broker?.name, if (timeline.isNotEmpty()) S.nResults.f(timeline.size) else null).joinToString(" · ")) {
                    if (broker == null) {
                        Text(S.noBrokerLinked.s(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { ctx.nav.push(Route.PropertyEdit(p.id)) }) { Text(S.linkBroker.s()) }
                    } else {
                        Row(Modifier.fillMaxWidth().clickable { ctx.nav.push(Route.BrokerDetail(broker.id)) }, verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(broker.name, fontWeight = FontWeight.SemiBold)
                                Text(broker.phone.ifBlank { "-" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { ctx.platform.call(broker.phone) }, enabled = broker.phone.isNotBlank()) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(S.call.s())
                            }
                            OutlinedButton(
                                onClick = { ctx.platform.whatsapp(broker.whatsapp.ifBlank { broker.phone }, S.waAbout.of(lang).replace("{0}", p.title)) },
                                enabled = (broker.whatsapp.ifBlank { broker.phone }).isNotBlank(),
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(S.whatsapp.s())
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(S.timeline.s(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { ctx.nav.push(Route.InteractionEdit(null, p.id, p.brokerId)) }) { Text(S.add.s()) }
                    }
                    if (timeline.isEmpty()) Text(S.noInteractions.s(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else InteractionTimeline(ctx, timeline, data, showProperty = false)
                }

                CollapsibleSection(S4.notesSource.s(), Icons.Filled.Notes,
                    listOf(p.sourcePlatform.takeIf { it != SourcePlatform.NONE }?.tr()?.s().orEmpty(), p.notes.take(60)).filter { it.isNotBlank() }.joinToString(" · ")) {
                    if (p.notes.isNotBlank()) { Text(p.notes); Spacer(Modifier.height(8.dp)) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (p.sourcePlatform != SourcePlatform.NONE) { SourceLogo(p.sourcePlatform, 20.dp); Spacer(Modifier.width(8.dp)) }
                        Text(p.sourcePlatform.tr().s(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    if (p.sourceUrl.isNotBlank()) {
                        Row(Modifier.padding(top = 4.dp).clickable { ctx.platform.openUrl(p.sourceUrl) }, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(p.sourceUrl, color = MaterialTheme.colorScheme.primary, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (p.sourceCaption.isNotBlank()) Text("“" + p.sourceCaption + "”", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                    if (p.postClaims.isNotEmpty()) {
                        Text(S.postClaims.s(), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                        ClaimChips(p.postClaims)
                    }
                    if (p.sourceUrl.isNotBlank() || p.reviews.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        val plat = platformOf(p.sourceUrl)
                        ReviewsSection(
                            reviews = p.reviews,
                            loading = loadingReviews,
                            fetchedLabel = if (p.reviewsFetchedAt > 0) S.fetchedOn.f(formatDateShort(p.reviewsFetchedAt, lang)) else null,
                            onRefresh = if (plat == SourcePlatform.YOUTUBE || plat == SourcePlatform.INSTAGRAM) ({ refreshReviews() }) else null,
                            onReadInApp = if ((plat == SourcePlatform.INSTAGRAM || plat == SourcePlatform.FACEBOOK) && ctx.platform.hasWebReader) ({ readerOpen = true }) else null,
                        )
                    }
                }

                CollapsibleSection(S4.locationSection.s(), Icons.Filled.Map, p.address.ifBlank { p.locationLine() }) {
                    if (p.address.isNotBlank()) Text(p.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val lat = p.lat
                    val lng = p.lng
                    if (lat != null && lng != null) {
                        Text(S.coordinates.s() + ": " + dec(lat, 5) + ", " + dec(lng, 5), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    } else {
                        Text(S.noPinYet.s(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { ctx.nav.push(Route.LandCheck(p.id)) }) { Text(Tr("Open property map", "சொத்தின் வரைபடம்").s()) }
                    TextButton(onClick = { ctx.platform.openMap(lat, lng, p.locationLine().ifBlank { p.title }) }) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(S.openGoogleMaps.s())
                    }
                }

                CollapsibleSection(S4.moreSection.s(), Icons.Filled.Folder, p.status.tr().s()) {
                    Text(S.status.s(), style = MaterialTheme.typography.labelLarge)
                    ChoiceChips(DealStatus.entries, p.status, { it.tr().s() }) { ctx.repo.setStatus(p.id, it) }
                    Spacer(Modifier.height(8.dp))
                    Text(S.folders.s(), style = MaterialTheme.typography.labelLarge)
                    FolderChips(ctx, p)
                    Text(S.addedUpdated.f(formatDate(p.createdAt, lang), formatDate(p.updatedAt, lang)),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(80.dp))
            }
        }
    }

    if (readerOpen) {
        PostReaderOverlay(
            url = p.sourceUrl,
            onResult = { post ->
                readerOpen = false
                if (post.comments.isNotEmpty()) ctx.repo.setReviews(p.id, (post.comments + p.reviews).distinctBy { it.author + it.text.take(60) }.take(15))
                else ctx.platform.toast(msgNoReviews)
                // The logged-in reader also gives the post's picture and caption: use them for the cover and a real title.
                scope.launch {
                    val cover = if (p.imageFile.isBlank()) downloadCover(coverCandidates(p.sourceUrl, post), post.snapshot) { b, ext -> ctx.platform.saveImage(b, ext) } else null
                    val extra = secondSlide(post)?.let { u -> runCatching { httpBytes(u, BROWSER_USER_AGENT) }.getOrNull()?.let { ctx.platform.saveImage(it, imageExt(u, it)) } }
                    ctx.repo.setCover(p.id, cover?.file, cover?.url, extra, title = smartTitle(post.caption, lang), caption = post.caption)
                }
            },
            onDismiss = { readerOpen = false },
        )
    }

    if (sharing) SharePropertyDialog(ctx, p) { sharing = false }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(S.deletePropertyQ.s()) },
            text = { Text(S.deletePropertyBody.s()) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    data.interactions.filter { it.propertyId == p.id }.flatMap { it.voiceNotes }.forEach { ctx.platform.audio.deleteAudio(it.fileName) }
                    if (p.imageFile.isNotBlank()) ctx.platform.deleteImage(p.imageFile)
                    p.photos.forEach { ctx.platform.deleteImage(it) }
                    p.documents.forEach { ctx.platform.deleteImage(it.fileName) } // 2.9.0: uploaded documents too
                    ctx.repo.deleteProperty(p.id)
                    ctx.nav.pop()
                }) {
                    Text(S.delete.s(), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(S.cancel.s()) } },
        )
    }
}

/**
 * Timeline of interactions (newest first). Price changes between consecutive quotes are highlighted.
 */
@Composable
fun InteractionTimeline(ctx: AppContext, items: List<Interaction>, data: AppData, showProperty: Boolean) {
    val lang = LocalLang.current
    val chronological = items.sortedBy { it.at }
    val now = nowMillis()
    items.forEachIndexed { index, i ->
        val earlier = chronological.filter { it.at < i.at && it.propertyId == i.propertyId && it.quotedPrice != null }.lastOrNull()
        val property: Property? = i.propertyId?.let { pid -> data.properties.firstOrNull { it.id == pid } }
        val broker = i.brokerId?.let { bid -> data.brokers.firstOrNull { it.id == bid } }
        Column(Modifier.fillMaxWidth().clickable { ctx.nav.push(Route.InteractionEdit(i.id, i.propertyId, i.brokerId)) }.padding(vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(i.type.tr().s(), MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(formatDateTime(i.at, lang), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            }
            if (showProperty && property != null) {
                Text(property.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
            if (!showProperty && broker != null) {
                Text(S.withBroker.f(broker.name), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            }
            val q = i.quotedPrice
            if (q != null) {
                val prev = earlier?.quotedPrice
                if (earlier != null && prev != null && prev != q) {
                    val up = q > prev
                    Text(
                        S.quoteChanged.f(priceShort(prev, lang), formatDate(earlier.at, lang), priceShort(q, lang)),
                        color = if (up) verdictColor(Verdict.TOO_HIGH) else verdictColor(Verdict.FAIR),
                        fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp),
                    )
                } else {
                    Text(S.quoted.f(priceShort(q, lang)), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                }
            }
            if (i.summary.isNotBlank()) Text(i.summary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
            if (i.voiceNotes.isNotEmpty()) {
                Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    i.voiceNotes.forEach { vn -> VoiceNotePlayer(ctx, vn, onDelete = null) }
                }
            }
            if (i.promises.isNotBlank()) {
                Text(S.promisesLabel.s() + ": " + i.promises, style = MaterialTheme.typography.bodySmall, color = LocalBrand.current.warnText, modifier = Modifier.padding(top = 2.dp))
            }
            val fu = i.followUpAt
            if (fu != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Event, contentDescription = null, modifier = Modifier.size(16.dp),
                        tint = if (!i.followUpDone && fu < now) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                    Text(
                        " " + S.followUpOn.f(formatDate(fu, lang)) + if (i.followUpDone) " ✓" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!i.followUpDone && fu < now) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    Checkbox(checked = i.followUpDone, onCheckedChange = { ctx.repo.setFollowUpDone(i.id, it) })
                    Text(S.done.s(), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (index < items.size - 1) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun PropertySectionTabs(checks: Boolean, onSelect: (Boolean) -> Unit) {
    TabRow(selectedTabIndex = if (checks) 1 else 0) {
        Tab(selected = !checks, onClick = { onSelect(false) }, text = { Text(Tr("Overview", "சொத்து விவரம்").s()) })
        Tab(selected = checks, onClick = { onSelect(true) }, text = { Text(S4.checks.s()) })
    }
}

@Composable
fun PropertyChecksScreen(ctx: AppContext, id: String) {
    val data = ctx.repo.data
    val p = data.properties.firstOrNull { it.id == id }
    val check = remember(data, id) { checkAll(data)[id] }
    Scaffold(topBar = { AppTopBar(S.propertyDetails.s(), ctx.toggleLang, onBack = { ctx.nav.pop() }, subtitle = p?.title) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            PropertySectionTabs(checks = true) { if (!it) ctx.nav.pop() }
            if (p == null || check == null) {
                EmptyState(Icons.Filled.LocationOn, S.notFound.s(), "")
                return@Column
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CheckTilesRow(ctx, p, check)
                LandRecordLink(ctx, p)
                val required = keyDocs(p.type)
                CollapsibleSection(S4.docsSection.s(), Icons.Filled.Checklist, S.docsCount.f(p.docs.size, DocItem.entries.size)) {
                    DocItem.entries.forEach { d ->
                        Row(Modifier.fillMaxWidth().clickable { ctx.repo.toggleDoc(p.id, d) }, verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = d in p.docs, onCheckedChange = { ctx.repo.toggleDoc(p.id, d) })
                            Text(d.tr().s(), modifier = Modifier.weight(1f))
                            if (d in required && d !in p.docs) Pill(S.keyDoc.s(), MaterialTheme.colorScheme.error)
                        }
                    }
                }

            }
        }
    }
}
