package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.model.EarthquakeItem
import com.example.data.model.SavedCity
import com.example.ui.UiLoadState
import com.example.ui.WeatherUiState
import com.example.ui.components.BmkgSourceBadge
import com.example.ui.components.DataSourceAttributionCard
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentAlertCoral
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentSafeMint
import com.example.ui.theme.AccentSunGold
import com.example.ui.theme.AccentWarmAmber
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceWhite
import com.example.ui.theme.SkyDeepNavy
import com.example.ui.theme.SkyMidnight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight

fun magnitudeAccentColor(magnitude: Double, tsunamiWarning: Boolean = false): Color {
    return when {
        tsunamiWarning || magnitude >= 6.0 -> AccentAlertCoral
        magnitude >= 5.0 -> AccentWarmAmber
        magnitude >= 4.0 -> AccentSunGold
        else -> AccentSafeMint
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GempaScreen(
    uiState: WeatherUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onOpenSources: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) } // 0 = Dirasakan, 1 = M >= 5.0
    var selectedQuakeDetail by remember { mutableStateOf<EarthquakeItem?>(null) }
    var zoomedShakemapUrl by remember { mutableStateOf<String?>(null) }

    val openMaps: (String) -> Unit = remember(context) {
        { url ->
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .testTag("earthquake_list"),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "quake_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.quake_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = stringResource(R.string.quake_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BmkgSourceBadge(onClick = onOpenSources)
                        }
                        IconButton(
                            onClick = onRefresh,
                            enabled = !uiState.isRefreshing,
                            modifier = Modifier.testTag("refresh_quake_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = TextPrimaryLight
                            )
                        }
                    }
                }

                when (val quakeState = uiState.earthquakeState) {
                    is UiLoadState.Loading -> {
                        item(key = "quake_loading") {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),
                                contentPadding = 28.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = AccentCyanMist,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = stringResource(R.string.quake_loading),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimaryLight
                                    )
                                }
                            }
                        }
                    }

                    is UiLoadState.Error -> {
                        item(key = "quake_error") {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
                                contentPadding = 24.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = AccentSunGold,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.quake_error_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimaryLight
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = quakeState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onRefresh,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AccentCyanMist,
                                            contentColor = SkyMidnight
                                        ),
                                        modifier = Modifier.testTag("retry_quake_button")
                                    ) {
                                        Text(stringResource(R.string.action_retry))
                                    }
                                }
                            }
                        }
                    }

                    is UiLoadState.Success -> {
                        val summary = quakeState.data
                        val latest = summary.latest

                        if (latest != null) {
                            item(key = "latest_quake_hero") {
                                LatestEarthquakeHeroCard(
                                    quake = latest,
                                    selectedCity = uiState.selectedCity,
                                    onZoomShakemap = { url -> zoomedShakemapUrl = url },
                                    onOpenMaps = { url -> openMaps(url) },
                                    onOpenDetail = { selectedQuakeDetail = latest }
                                )
                            }
                        }

                        item(key = "quake_segment_tabs") {
                            QuakeSegmentSelector(
                                selectedSegment = selectedSegment,
                                feltCount = summary.felt.size,
                                recentCount = summary.recent.size,
                                onSelectSegment = { selectedSegment = it }
                            )
                        }

                        val activeList = if (selectedSegment == 0) summary.felt else summary.recent
                        itemsIndexed(
                            items = activeList,
                            key = { idx, item -> "${selectedSegment}_${idx}_${item.stableKey}" }
                        ) { idx, quake ->
                            EarthquakeListCard(
                                quake = quake,
                                selectedCity = uiState.selectedCity,
                                index = idx,
                                onClick = { selectedQuakeDetail = quake }
                            )
                        }

                        item(key = "quake_footer") {
                            DataSourceAttributionCard(
                                onOpenDetails = onOpenSources,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Full seismic detail Bottom Sheet
    selectedQuakeDetail?.let { quake ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedQuakeDetail = null },
            sheetState = sheetState,
            containerColor = SkyDeepNavy,
            contentColor = TextPrimaryLight
        ) {
            EarthquakeDetailSheetContent(
                quake = quake,
                selectedCity = uiState.selectedCity,
                onOpenMaps = { url -> openMaps(url) },
                onZoomShakemap = { url ->
                    selectedQuakeDetail = null
                    zoomedShakemapUrl = url
                }
            )
        }
    }

    // Fullscreen Shakemap Zoom Dialog
    zoomedShakemapUrl?.let { mapUrl ->
        ShakemapZoomDialog(
            shakemapUrl = mapUrl,
            onDismiss = { zoomedShakemapUrl = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LatestEarthquakeHeroCard(
    quake: EarthquakeItem,
    selectedCity: SavedCity,
    onZoomShakemap: (String) -> Unit,
    onOpenMaps: (String) -> Unit,
    onOpenDetail: () -> Unit
) {
    val accent = magnitudeAccentColor(quake.magnitudeValue, quake.tsunamiWarning)
    val distanceKm = remember(quake, selectedCity) {
        quake.distanceKmFrom(selectedCity.latitude, selectedCity.longitude)
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("latest_quake_hero_card"),
        containerColor = if (quake.tsunamiWarning) {
            AccentAlertCoral.copy(alpha = 0.22f)
        } else {
            GlassSurfaceElevated
        },
        borderColor = accent.copy(alpha = 0.65f),
        contentPadding = 18.dp
    ) {
        // Top status badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.quake_latest_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimaryLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            quake.magnitudeMeta?.label?.takeIf { it.isNotBlank() }?.let { metaLabel ->
                Text(
                    text = metaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pulsing seismic epicenter magnitude badge + region headline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenDetail),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulsingMagnitudeBadge(
                magnitudeText = quake.magnitude ?: "-",
                accentColor = accent,
                modifier = Modifier.size(88.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quake.wilayah ?: "Wilayah Indonesia",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = quake.displayWibTime,
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentCyanMist
                )
                if (distanceKm != null) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.quake_distance_from, distanceKm, selectedCity.name),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tsunami / Potential pill
        val tsunamiColor = if (quake.tsunamiWarning) AccentAlertCoral else AccentSafeMint
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tsunamiColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, tsunamiColor.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (quake.tsunamiWarning) Icons.Rounded.WarningAmber else Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = tsunamiColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (quake.tsunamiWarning) {
                        stringResource(R.string.quake_tsunami_warning)
                    } else {
                        quake.potensi?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.quake_tsunami_safe)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Key telemetry strip (Depth & Coordinates)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryMiniTile(
                icon = Icons.Rounded.Layers,
                label = stringResource(R.string.quake_depth),
                value = quake.kedalaman ?: "-",
                subValue = quake.depthCategory,
                modifier = Modifier.weight(1f)
            )
            TelemetryMiniTile(
                icon = Icons.Rounded.Explore,
                label = stringResource(R.string.quake_coordinates),
                value = "${quake.lintang.orEmpty()} · ${quake.bujur.orEmpty()}".trim(' ', '·'),
                subValue = quake.dateTime?.utc.orEmpty(),
                modifier = Modifier.weight(1f)
            )
        }

        // Felt MMI chips
        if (quake.feltChips.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.quake_felt_mmi),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondaryLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quake.feltChips.forEach { chip ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GlassSurfaceWhite,
                        border = BorderStroke(1.dp, GlassBorderSubtle)
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimaryLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Live BMKG Shakemap Image
        val shakemapUrl = quake.resolvedShakemapUrl
        if (!shakemapUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quake_shakemap_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondaryLight
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = null,
                        tint = AccentCyanMist,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.quake_shakemap_tap_zoom),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentCyanMist
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 11f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(SkyMidnight.copy(alpha = 0.65f))
                    .clickable { onZoomShakemap(shakemapUrl) }
                    .testTag("shakemap_preview_image")
            ) {
                SubcomposeAsyncImage(
                    model = shakemapUrl,
                    contentDescription = stringResource(R.string.quake_shakemap_title),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = AccentCyanMist,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Open in Google Maps CTA
        val mapsUrl = quake.mapsUrl
        if (!mapsUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = { onOpenMaps(mapsUrl) },
                border = BorderStroke(1.dp, AccentCyanMist.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimaryLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_quake_maps_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    tint = AccentCyanMist,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.quake_open_maps),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun PulsingMagnitudeBadge(
    magnitudeText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "seismic_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val baseR = maxR * 0.66f

            // Expanding outer pulse ring 1
            val r1 = baseR + (maxR - baseR) * pulse
            drawCircle(
                color = accentColor.copy(alpha = (1f - pulse) * 0.55f),
                radius = r1,
                style = Stroke(width = 2.dp.toPx())
            )

            // Secondary offset pulse ring
            val pulse2 = (pulse + 0.5f) % 1f
            val r2 = baseR + (maxR - baseR) * pulse2
            drawCircle(
                color = accentColor.copy(alpha = (1f - pulse2) * 0.45f),
                radius = r2,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Inner glowing disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.36f), accentColor.copy(alpha = 0.14f))
                ),
                radius = baseR
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = baseR,
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "MAG",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Text(
                text = magnitudeText,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimaryLight,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TelemetryMiniTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassSurfaceWhite,
        border = BorderStroke(1.dp, GlassBorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentCyanMist,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subValue.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuakeSegmentSelector(
    selectedSegment: Int,
    feltCount: Int,
    recentCount: Int,
    onSelectSegment: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GlassSurfaceWhite,
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quake_segment_selector")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to stringResource(R.string.quake_tab_felt, feltCount),
                1 to stringResource(R.string.quake_tab_recent, recentCount)
            ).forEach { (idx, label) ->
                val selected = selectedSegment == idx
                Surface(
                    onClick = { onSelectSegment(idx) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) AccentCyanMist else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quake_segment_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) SkyMidnight else TextPrimaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EarthquakeListCard(
    quake: EarthquakeItem,
    selectedCity: SavedCity,
    index: Int,
    onClick: () -> Unit
) {
    val accent = magnitudeAccentColor(quake.magnitudeValue, quake.tsunamiWarning)
    val distanceKm = remember(quake, selectedCity) {
        quake.distanceKmFrom(selectedCity.latitude, selectedCity.longitude)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = GlassSurfaceWhite,
        border = BorderStroke(1.dp, GlassBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quake_card_$index")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier.width(62.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                ) {
                    Text(
                        text = "M",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = quake.magnitude ?: "-",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimaryLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quake.wilayah ?: "Wilayah Indonesia",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = AccentCyanMist,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = quake.displayWibTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${quake.kedalaman ?: "-"} · ${quake.depthCategory}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedLight
                    )
                    if (distanceKm != null) {
                        Text(
                            text = "± ${"%,d".format(distanceKm)} km",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentCyanMist
                        )
                    }
                }

                if (quake.feltChips.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quake.feltChips.take(3).forEach { chip ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimaryLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EarthquakeDetailSheetContent(
    quake: EarthquakeItem,
    selectedCity: SavedCity,
    onOpenMaps: (String) -> Unit,
    onZoomShakemap: (String) -> Unit
) {
    val accent = magnitudeAccentColor(quake.magnitudeValue, quake.tsunamiWarning)
    val distanceKm = remember(quake, selectedCity) {
        quake.distanceKmFrom(selectedCity.latitude, selectedCity.longitude)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulsingMagnitudeBadge(
                magnitudeText = quake.magnitude ?: "-",
                accentColor = accent,
                modifier = Modifier.size(76.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quake.magnitudeMeta?.label ?: stringResource(R.string.quake_detail_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Text(
                    text = quake.wilayah ?: "Wilayah Indonesia",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryLight
                )
            }
        }

        HorizontalDivider(color = GlassBorderSubtle)

        DetailRow("Waktu (WIB)", quake.displayWibTime)
        quake.dateTime?.utc?.takeIf { it.isNotBlank() }?.let {
            DetailRow("Waktu (UTC)", it)
        }
        DetailRow("Kedalaman", "${quake.kedalaman ?: "-"} (${quake.depthCategory})")
        DetailRow("Koordinat", "${quake.lintang.orEmpty()} · ${quake.bujur.orEmpty()}".trim(' ', '·'))
        if (distanceKm != null) {
            DetailRow("Jarak dari ${selectedCity.name}", "± ${"%,d".format(distanceKm)} km")
        }
        DetailRow(
            "Potensi / Tsunami",
            if (quake.tsunamiWarning) {
                stringResource(R.string.quake_tsunami_warning)
            } else {
                quake.potensi?.takeIf { it.isNotBlank() } ?: stringResource(R.string.quake_tsunami_safe)
            }
        )

        if (quake.feltChips.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.quake_felt_mmi),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondaryLight
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quake.feltChips.forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GlassSurfaceWhite,
                            border = BorderStroke(1.dp, GlassBorderSubtle)
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        val shakemapUrl = quake.resolvedShakemapUrl
        if (!shakemapUrl.isNullOrBlank()) {
            OutlinedButton(
                onClick = { onZoomShakemap(shakemapUrl) },
                border = BorderStroke(1.dp, GlassBorderLight),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimaryLight),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.ZoomIn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.quake_shakemap_title))
            }
        }

        val mapsUrl = quake.mapsUrl
        if (!mapsUrl.isNullOrBlank()) {
            Button(
                onClick = { onOpenMaps(mapsUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyanMist,
                    contentColor = SkyMidnight
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.quake_open_maps),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryLight,
            modifier = Modifier.width(130.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimaryLight,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ShakemapZoomDialog(
    shakemapUrl: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SkyMidnight.copy(alpha = 0.96f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GlassBorderLight),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.quake_shakemap_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryLight
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_shakemap_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.quake_close_dialog),
                            tint = TextPrimaryLight
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SubcomposeAsyncImage(
                    model = shakemapUrl,
                    contentDescription = stringResource(R.string.quake_shakemap_title),
                    contentScale = ContentScale.Fit,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = AccentCyanMist)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}
