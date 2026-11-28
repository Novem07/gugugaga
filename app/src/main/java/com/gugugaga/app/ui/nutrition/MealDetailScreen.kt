package com.gugugaga.app.ui.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.ui.components.EditorialCard
import com.gugugaga.app.ui.components.ErrorStateCard
import com.gugugaga.app.ui.components.SegmentedOptionRow
import com.gugugaga.app.ui.components.ShimmerBox
import com.gugugaga.app.ui.theme.LocalStrings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailScreen(
    onBack: () -> Unit,
    viewModel: MealDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val lang = strings.language
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedSlot by remember { mutableStateOf(MealSlot.LUNCH) }
    val servingOptions = remember { listOf(0.5, 1.0, 1.5, 2.0) }
    var selectedServing by remember { mutableStateOf(1.0) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val loadedMeal = (uiState as? MealDetailUiState.Success)?.meal

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = loadedMeal?.name(lang) ?: strings.nutritionTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (loadedMeal != null) {
                        IconButton(onClick = viewModel::toggleBookmark) {
                            Icon(
                                imageVector = if (loadedMeal.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (loadedMeal.isSaved) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                MealDetailUiState.Loading -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth().height(210.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth().height(28.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth().height(110.dp))
                    }
                }

                is MealDetailUiState.Error -> {
                    ErrorStateCard(
                        message = state.message,
                        onRetry = viewModel::loadDetail,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                is MealDetailUiState.Success -> {
                    val meal = state.meal
                    val scaledCal = (meal.calories * selectedServing).roundToInt()
                    val scaledP = (meal.proteinG * selectedServing).roundToInt()
                    val scaledC = (meal.carbsG * selectedServing).roundToInt()
                    val scaledF = (meal.fatG * selectedServing).roundToInt()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item(key = "hero") {
                            AsyncImage(
                                model = meal.imageUrl,
                                contentDescription = meal.name(lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(215.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }

                        item(key = "meta") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${meal.tag(lang)} · ${meal.region(lang)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = meal.name(lang),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                        }

                        item(key = "macros") {
                            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    MacroColumn("Calo", "$scaledCal", "kcal")
                                    MacroColumn(strings.proteinLabel, "$scaledP", "g")
                                    MacroColumn(strings.carbsLabel, "$scaledC", "g")
                                    MacroColumn(strings.fatLabel, "$scaledF", "g")
                                }
                            }
                        }

                        item(key = "log_controls") {
                            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = strings.mealSlotTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    SegmentedOptionRow(
                                        options = MealSlot.entries,
                                        selected = selectedSlot,
                                        labelProvider = strings::mealSlotLabel,
                                        onSelect = { selectedSlot = it }
                                    )
                                    Text(
                                        text = strings.servingSizeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    SegmentedOptionRow(
                                        options = servingOptions,
                                        selected = selectedServing,
                                        labelProvider = { "${it}x" },
                                        onSelect = { selectedServing = it }
                                    )
                                    Button(
                                        onClick = { viewModel.logMealToToday(selectedSlot, selectedServing) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("${strings.logMealToday} ($scaledCal kcal)")
                                    }
                                }
                            }
                        }

                        item(key = "ingredients") {
                            Text(
                                text = strings.ingredientsTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    meal.ingredients(lang).forEachIndexed { idx, ing ->
                                        if (idx > 0) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                        }
                                        Text(
                                            text = ing,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "steps") {
                            Text(
                                text = strings.stepsTitleDetail,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = meal.steps(lang),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroColumn(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "$value $unit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
