package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SavedCity
import com.example.ui.WeatherUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentSunGold
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceWhite
import com.example.ui.theme.SkyMidnight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight

@Composable
fun CitiesScreen(
    uiState: WeatherUiState,
    contentPadding: PaddingValues,
    onSearchQueryChange: (String) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onToggleSaveCity: (SavedCity) -> Unit,
    onRequestGps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val savedIds = uiState.savedCities.map { it.id }.toSet()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .testTag("cities_list"),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "archipelago_hero") {
                CitiesHeroBanner()
            }

            item(key = "search_field") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextMutedLight
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AccentCyanMist
                        )
                    },
                    trailingIcon = {
                        if (uiState.isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = AccentCyanMist
                            )
                        } else if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_clear_search),
                                    tint = TextSecondaryLight
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { keyboardController?.hide() }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedContainerColor = GlassSurfaceElevated,
                        unfocusedContainerColor = GlassSurfaceWhite,
                        focusedBorderColor = AccentCyanMist,
                        unfocusedBorderColor = GlassBorderLight,
                        cursorColor = AccentCyanMist
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input")
                )
            }

            item(key = "gps_card") {
                GpsDetectCard(
                    isLocating = uiState.isLocatingGps,
                    isActive = uiState.selectedCity.isGps,
                    onClick = onRequestGps
                )
            }

            if (uiState.searchQuery.isNotBlank()) {
                item(key = "search_header") {
                    Text(
                        text = stringResource(R.string.section_search_results),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryLight,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                when {
                    uiState.searchQuery.trim().length < 2 -> {
                        item(key = "min_chars_hint") {
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                                Text(
                                    text = stringResource(R.string.hint_min_chars),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                        }
                    }

                    uiState.isSearching -> {
                        item(key = "searching_indicator") {
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 22.dp) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                        color = AccentCyanMist
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Mencari \"${uiState.searchQuery.trim()}\"…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                }
                            }
                        }
                    }

                    uiState.searchResults.isEmpty() -> {
                        item(key = "empty_search") {
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 22.dp) {
                                Text(
                                    text = uiState.searchError
                                        ?: stringResource(R.string.empty_search_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimaryLight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.empty_search_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryLight
                                )
                            }
                        }
                    }

                    else -> {
                        items(
                            items = uiState.searchResults,
                            key = { "search_${it.stableId}" }
                        ) { item ->
                            val cityModel = item.toSavedCity(isPreset = false)
                            CityListItemCard(
                                city = cityModel,
                                isSelected = uiState.selectedCity.id == cityModel.id,
                                isPinned = savedIds.contains(cityModel.id),
                                onSelect = {
                                    keyboardController?.hide()
                                    onSelectCity(cityModel)
                                },
                                onTogglePin = { onToggleSaveCity(cityModel) }
                            )
                        }
                    }
                }
            } else {
                if (uiState.savedCities.isNotEmpty()) {
                    item(key = "saved_header") {
                        Text(
                            text = stringResource(R.string.section_saved_cities),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryLight,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }

                    items(
                        items = uiState.savedCities,
                        key = { "saved_${it.id}" }
                    ) { saved ->
                        CityListItemCard(
                            city = saved,
                            isSelected = uiState.selectedCity.id == saved.id,
                            isPinned = true,
                            onSelect = { onSelectCity(saved) },
                            onTogglePin = { onToggleSaveCity(saved) }
                        )
                    }
                }

                item(key = "preset_header") {
                    Text(
                        text = stringResource(R.string.section_preset_cities),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryLight,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                items(
                    items = uiState.presetCities,
                    key = { "preset_${it.stableId}" }
                ) { preset ->
                    val cityModel = preset.toSavedCity(isPreset = true)
                    CityListItemCard(
                        city = cityModel,
                        isSelected = uiState.selectedCity.id == cityModel.id,
                        isPinned = savedIds.contains(cityModel.id),
                        onSelect = { onSelectCity(cityModel) },
                        onTogglePin = { onToggleSaveCity(cityModel) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CitiesHeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_archipelago_sky_1797749495259),
            contentDescription = stringResource(R.string.cities_subtitle),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SkyMidnight.copy(alpha = 0.25f),
                            SkyMidnight.copy(alpha = 0.80f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
        ) {
            Text(
                text = stringResource(R.string.cities_title),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimaryLight
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.cities_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryLight
            )
        }
    }
}

@Composable
private fun GpsDetectCard(
    isLocating: Boolean,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = !isLocating,
        shape = RoundedCornerShape(22.dp),
        color = if (isActive) AccentCyanMist.copy(alpha = 0.22f) else GlassSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) AccentCyanMist else GlassBorderLight
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gps_detect_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = AccentCyanMist.copy(alpha = 0.22f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = AccentCyanMist
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = AccentCyanMist,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.gps_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight
                )
                Text(
                    text = stringResource(R.string.gps_card_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLight
                )
            }
            if (isActive) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = AccentCyanMist,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun CityListItemCard(
    city: SavedCity,
    isSelected: Boolean,
    isPinned: Boolean,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) GlassSurfaceElevated else GlassSurfaceWhite,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) AccentSunGold.copy(alpha = 0.8f) else GlassBorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("city_item_${city.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = if (isSelected) AccentSunGold else AccentCyanMist,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = city.regionLabel.ifBlank {
                    "${"%.2f".format(city.latitude)}, ${"%.2f".format(city.longitude)}"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.testTag("pin_city_${city.id}")
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(
                        if (isPinned) R.string.action_unpin_city else R.string.action_pin_city
                    ),
                    tint = if (isPinned) AccentSunGold else TextSecondaryLight,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
