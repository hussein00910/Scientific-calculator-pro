package com.hussein.scicalc.feature.history.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hussein.scicalc.R
import com.hussein.scicalc.core.ui.icons.AppIcons
import com.hussein.scicalc.core.ui.theme.LocalSurfaces
import com.hussein.scicalc.feature.history.data.HistoryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryRoute(
    viewModel: HistoryViewModel,
    onBack: () -> Unit,
    onPick: (HistoryEntity) -> Unit,
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    HistoryScreen(
        entries = entries,
        onBack = onBack,
        onPick = onPick,
        onDelete = viewModel::delete,
        onClearAll = viewModel::clearAll,
    )
}

@Composable
fun HistoryScreen(
    entries: List<HistoryEntity>,
    onBack: () -> Unit,
    onPick: (HistoryEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit,
) {
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val dim = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 12.dp),
    ) {
        // Top bar (right-to-left: back arrow on the right, clear on the left).
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(AppIcons.Back, contentDescription = stringResource(R.string.cd_back), tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (entries.isNotEmpty()) {
                IconButton(onClick = { confirmClear = true }) {
                    Icon(AppIcons.Delete, contentDescription = stringResource(R.string.history_clear), tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.history_empty),
                    color = dim,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else {
            Text(
                text = stringResource(R.string.history_hint),
                color = dim,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(entries, key = { it.id }) { entry ->
                    HistoryCard(entry, onPick = { onPick(entry) }, onDelete = { onDelete(entry.id) })
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.history_clear_confirm_title)) },
            text = { Text(stringResource(R.string.history_clear_confirm_text)) },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearAll() }) {
                    Text(stringResource(R.string.action_clear), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun HistoryCard(entry: HistoryEntity, onPick: () -> Unit, onDelete: () -> Unit) {
    val surfaces = LocalSurfaces.current
    val shape = RoundedCornerShape(20.dp)
    val dim = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
    val time = remember(entry.createdAt) {
        SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.US).format(Date(entry.createdAt))
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(surfaces.panel)
            .border(1.dp, surfaces.panelBorder, shape)
            .clickable(onClick = onPick)
            .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The maths reads left-to-right; date and unit sit under it.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(
                    text = entry.expression.replace('-', '−'),
                    color = dim, fontSize = 17.sp, maxLines = 2, textAlign = TextAlign.End,
                )
                Text(
                    text = "= " + entry.result.replace('-', '−'),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                )
                Text(text = "${entry.angleMode}  ·  $time", color = dim, fontSize = 12.sp)
            }
        }
        IconButton(onClick = onDelete) {
            Icon(AppIcons.Delete, contentDescription = stringResource(R.string.cd_delete_entry), tint = dim)
        }
    }
}
