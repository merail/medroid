package merail.tools.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun WidgetsScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val widgetIds = remember { placedWidgetIds(context) }

    LazyColumn(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize(),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.widgets_back),
                    )
                }
                Text(
                    text = stringResource(R.string.widgets_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (widgetIds.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.widgets_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.widgets_add_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(widgetIds, key = { it }) { appWidgetId ->
                WidgetCard(
                    context = context,
                    appWidgetId = appWidgetId,
                    index = widgetIds.indexOf(appWidgetId),
                )
            }
        }
    }
}

@Composable
private fun WidgetCard(
    context: Context,
    appWidgetId: Int,
    index: Int,
) {
    val config = remember(appWidgetId) { WidgetPrefs.load(context, appWidgetId) }
    val summary = blockSummary(config)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.widgets_item_title, index + 1),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val intent = Intent(context, WidgetConfigActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                context.startActivity(intent)
            },
        ) {
            Text(stringResource(R.string.widgets_configure))
        }
    }
}

@Composable
private fun blockSummary(config: WidgetConfig): String {
    val network = stringResource(R.string.widgets_block_network)
    val device = stringResource(R.string.widgets_block_device)
    val generator = stringResource(R.string.widgets_block_generator)
    val blocks = buildList {
        if (config.showNetwork) add(network)
        if (config.showDevice) add(device)
        if (config.showGenerator) add(generator)
    }
    return if (blocks.isEmpty()) {
        stringResource(R.string.widgets_none_enabled)
    } else {
        stringResource(R.string.widgets_item_summary, blocks.joinToString(", "))
    }
}

private fun placedWidgetIds(context: Context): List<Int> {
    val manager = AppWidgetManager.getInstance(context)
    val component = ComponentName(context, MedroidWidgetReceiver::class.java)
    return manager.getAppWidgetIds(component).toList()
}
