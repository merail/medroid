package merail.tools.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import merail.tools.design.MedroidTheme

internal class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val activity = this
        enableEdgeToEdge()
        setContent {
            MedroidTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    ConfigContent(
                        initialConfig = WidgetPrefs.load(activity, appWidgetId),
                        onSave = { config ->
                            WidgetPrefs.save(activity, appWidgetId, config)
                            setResult(
                                RESULT_OK,
                                Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                            )
                            CoroutineScope(Dispatchers.Default).launch {
                                MedroidWidget().updateAll(applicationContext)
                            }
                            finish()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfigContent(
    initialConfig: WidgetConfig,
    onSave: (WidgetConfig) -> Unit,
) {
    var showNetwork by remember { mutableStateOf(initialConfig.showNetwork) }
    var showDevice by remember { mutableStateOf(initialConfig.showDevice) }
    var showGenerator by remember { mutableStateOf(initialConfig.showGenerator) }

    Column(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.config_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        ConfigSwitch(
            title = stringResource(R.string.config_network),
            checked = showNetwork,
            onCheckedChange = { showNetwork = it },
        )
        ConfigSwitch(
            title = stringResource(R.string.config_device),
            checked = showDevice,
            onCheckedChange = { showDevice = it },
        )
        ConfigSwitch(
            title = stringResource(R.string.config_generator),
            checked = showGenerator,
            onCheckedChange = { showGenerator = it },
        )

        Button(
            onClick = { onSave(WidgetConfig(showNetwork, showDevice, showGenerator)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.config_save))
        }
    }
}

@Composable
private fun ConfigSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
