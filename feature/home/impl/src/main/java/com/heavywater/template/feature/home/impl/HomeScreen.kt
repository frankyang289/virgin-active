package com.virginactive.feature.home.impl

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.virginactive.feature.settings.impl.SettingsDialog
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.virginactive.core.model.CarouselItem
import com.virginactive.core.ui.R as CoreUiR
import com.virginactive.core.model.GoalItem
import com.virginactive.core.model.ManifestBlock
import com.virginactive.core.model.RewardItem
import com.virginactive.core.ui.ScreenError
import com.virginactive.core.ui.ScreenLoading
import com.virginactive.feature.home.impl.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenClass: (clubId: String, classId: String) -> Unit,
    onOpenTimetable: (clubId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.retry() }

    if (showSettings) {
        SettingsDialog(onDismiss = { showSettings = false })
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                IconButton(onClick = { showSettings = true }) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.home_settings_content_description),
                    )
                }
            }
        },
    ) { paddingValues ->
        when (val state = uiState) {
            is HomeUiState.Loading -> ScreenLoading(
                modifier = Modifier.padding(paddingValues),
            )

            is HomeUiState.Error -> ScreenError(
                message = stringResource(R.string.home_error_loading),
                onRetry = viewModel::retry,
                modifier = Modifier.padding(paddingValues),
            )

            is HomeUiState.Success -> ManifestContent(
                blocks = state.blocks,
                onOpenClass = onOpenClass,
                onOpenTimetable = onOpenTimetable,
                contentPadding = paddingValues,
            )
        }
    }
}

@Composable
private fun ManifestContent(
    blocks: List<ManifestBlock>,
    onOpenClass: (clubId: String, classId: String) -> Unit,
    onOpenTimetable: (clubId: String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(blocks) { block ->
            when (block) {
                is ManifestBlock.Greeting -> GreetingBlock(block)
                is ManifestBlock.Hero -> HeroBlock(block)
                is ManifestBlock.MyClub -> MyClubBlock(block)
                is ManifestBlock.ClassCarousel -> ClassCarouselBlock(
                    block = block,
                    onOpenClass = onOpenClass,
                    onOpenTimetable = onOpenTimetable,
                )
                is ManifestBlock.MyRewards -> MyRewardsBlock(block)
                is ManifestBlock.MyGoals -> MyGoalsBlock(block)
                is ManifestBlock.Promotion -> PromotionBlock(block)
                is ManifestBlock.Unknown -> Unit
            }
        }
    }
}

@Composable
private fun GreetingBlock(block: ManifestBlock.Greeting, modifier: Modifier = Modifier) {
    Text(
        text = block.title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun HeroBlock(block: ManifestBlock.Hero, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = block.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = block.subtitle,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun MyClubBlock(block: ManifestBlock.MyClub, modifier: Modifier = Modifier) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = block.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(text = block.addressLine, style = MaterialTheme.typography.bodySmall)
            Text(
                text = stringResource(R.string.home_club_open_today, block.openingHoursToday),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = block.phoneNumber, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ClassCarouselBlock(
    block: ManifestBlock.ClassCarousel,
    onOpenClass: (clubId: String, classId: String) -> Unit,
    onOpenTimetable: (clubId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = block.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            block.viewAllAction?.let { action ->
                TextButton(onClick = { onOpenTimetable(action.clubId) }) {
                    Text(stringResource(R.string.home_carousel_view_all))
                }
            }
        }
        if (block.items.isEmpty()) {
            Text(
                text = stringResource(R.string.home_carousel_no_classes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(block.items) { item ->
                    CarouselCard(
                        item = item,
                        onClick = {
                            val ref = item.actionRef
                            val classId = ref.classId
                            if (classId != null) onOpenClass(ref.clubId, classId)
                            else onOpenTimetable(ref.clubId)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CarouselCard(
    item: CarouselItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.width(160.dp),
        onClick = onClick,
    ) {
        Column {
            AsyncImage(
                model = item.imageRef?.let { imageRefToUrl(it) },
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(CoreUiR.drawable.ic_image_placeholder),
                error = painterResource(CoreUiR.drawable.ic_image_placeholder),
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = item.title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}

@Composable
private fun MyRewardsBlock(block: ManifestBlock.MyRewards, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(
            text = block.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        block.items.forEach { item ->
            RewardRow(item = item)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RewardRow(item: RewardItem, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = item.imageRef?.let { imageRefToUrl(it) },
                contentDescription = item.title,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(CoreUiR.drawable.ic_image_placeholder),
                error = painterResource(CoreUiR.drawable.ic_image_placeholder),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall)
                item.badge?.let { badge ->
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MyGoalsBlock(block: ManifestBlock.MyGoals, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(
            text = block.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        block.items.forEach { item ->
            GoalRow(item = item)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun GoalRow(item: GoalItem, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = item.imageRef?.let { imageRefToUrl(it) },
                contentDescription = item.title,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(CoreUiR.drawable.ic_image_placeholder),
                error = painterResource(CoreUiR.drawable.ic_image_placeholder),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                item.subtitle?.let { Text(text = it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
private fun PromotionBlock(block: ManifestBlock.Promotion, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = block.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(text = block.subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun imageRefToUrl(imageRef: String): String =
    "file:///android_asset/images/$imageRef.png"
