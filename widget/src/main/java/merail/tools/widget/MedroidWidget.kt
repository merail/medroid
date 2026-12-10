package merail.tools.widget

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.Button
import androidx.glance.appwidget.Column
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.Row
import androidx.glance.appwidget.Spacer
import androidx.glance.appwidget.Text
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.background
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import androidx.glance.unit.dp
import androidx.glance.unit.sp
import merail.tools.core.copyToClipboard
import merail.tools.core.round
import merail.tools.network.api.model.CurrentNetworkInfo

internal class MedroidWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val config = WidgetPrefs.load(context, id.appWidgetId)
        val device = loadDeviceSummary(context)
        val network = if (config.showNetwork) {
            try {
                loadCurrentNetwork(context)
            } catch (e: Exception) {
                widgetEntryPoint(context).logger.error(TAG, "Failed to read current network", e)
                null
            }
        } else {
            null
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)

        provideContent {
            WidgetContent(
                config = config,
                device = device,
                network = network,
                launchIntent = launchIntent,
            )
        }
    }

    @Composable
    private fun WidgetContent(
        config: WidgetConfig,
        device: DeviceSummary,
        network: CurrentNetworkInfo?,
        launchIntent: Intent?,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(16.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (config.showNetwork) {
                SectionHeader(NETWORK_TITLE)
                if (network != null) {
                    InfoLine("IP: " + network.ipAddress.orDash())
                    InfoLine("Шлюз: " + network.gateway.orDash())
                    InfoLine("DNS: " + (network.dnsServers.firstOrNull()?.orDash() ?: DASH))
                    InfoLine("Сигнал: " + (network.wifiSignalPercent?.let { "$it%" } ?: DASH))
                    ActionButton(COPY_IP_LABEL, copyIpAction())
                } else {
                    InfoLine(NETWORK_UNAVAILABLE)
                }
            }

            if (config.showDevice) {
                Spacer(GlanceModifier.height(12.dp))
                SectionHeader(DEVICE_TITLE)
                InfoLine(device.androidLabel)
                InfoLine("Модель: " + device.model.orDash())
                InfoLine("RAM: " + gb(device.ramAvailableGb) + " / " + gb(device.ramTotalGb) + " ГБ")
                InfoLine("Хранилище: " + gb(device.storageAvailableGb) + " / " + gb(device.storageTotalGb) + " ГБ")
                ActionButton(COPY_LABEL, copyDeviceAction())
            }

            if (config.showGenerator) {
                Spacer(GlanceModifier.height(12.dp))
                SectionHeader(GENERATOR_TITLE)
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    ActionButton(UUID_LABEL, generatorAction(ACTION_GENERATE_UUID))
                    Spacer(GlanceModifier.width(8.dp))
                    ActionButton(RANDOM_LABEL, generatorAction(ACTION_GENERATE_RANDOM))
                    Spacer(GlanceModifier.width(8.dp))
                    ActionButton(EPOCH_LABEL, generatorAction(ACTION_GENERATE_EPOCH))
                }
            }

            if (launchIntent != null) {
                Spacer(GlanceModifier.height(12.dp))
                ActionButton(OPEN_LABEL, actionStartActivity(launchIntent))
            }
        }
    }

    @Composable
    private fun SectionHeader(text: String) {
        Text(
            text = text,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(4.dp))
    }

    @Composable
    private fun InfoLine(text: String) {
        Text(
            text = text,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 13.sp,
            ),
        )
    }

    @Composable
    private fun ActionButton(label: String, action: Action) {
        Button(
            text = label,
            onClick = action,
        )
    }

    private fun copyIpAction(): Action =
        actionRunCallback<WidgetActionCallback>(actionParametersOf(ActionKey to ACTION_COPY_IP))

    private fun copyDeviceAction(): Action =
        actionRunCallback<WidgetActionCallback>(actionParametersOf(ActionKey to ACTION_COPY_DEVICE))

    private fun generatorAction(which: String): Action =
        actionRunCallback<WidgetActionCallback>(actionParametersOf(ActionKey to which))

    private fun gb(value: Float): String = value.round(1).toString()

    private fun String.orDash(): String = ifBlank { DASH }

    private companion object {
        const val TAG = "MedroidWidget"

        const val DASH = "—"

        const val NETWORK_TITLE = "Сеть"
        const val DEVICE_TITLE = "Устройство"
        const val GENERATOR_TITLE = "Инструменты"

        const val NETWORK_UNAVAILABLE = "Сеть недоступна"
        const val COPY_IP_LABEL = "IP"
        const val COPY_LABEL = "Копировать"
        const val UUID_LABEL = "UUID"
        const val RANDOM_LABEL = "Строка"
        const val EPOCH_LABEL = "Unix"
        const val OPEN_LABEL = "Открыть Medroid"

        const val COPIED = "Скопировано"
        const val COPY_IP_FAILED = "Не удалось получить IP"

        const val RANDOM_LENGTH = 16

        val ActionKey = ActionParameters.Key<String>("action")
        const val ACTION_COPY_IP = "copy_ip"
        const val ACTION_COPY_DEVICE = "copy_device"
        const val ACTION_GENERATE_UUID = "uuid"
        const val ACTION_GENERATE_RANDOM = "random"
        const val ACTION_GENERATE_EPOCH = "epoch"
    }
}

internal class WidgetActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        when (parameters[MedroidWidget.ActionKey]) {
            MedroidWidget.ACTION_COPY_IP -> copyIp(context)
            MedroidWidget.ACTION_COPY_DEVICE -> copyDeviceSummary(context)
            MedroidWidget.ACTION_GENERATE_UUID ->
                copyValue(context, widgetEntryPoint(context).generatorTool.uuid())
            MedroidWidget.ACTION_GENERATE_RANDOM ->
                copyValue(context, widgetEntryPoint(context).generatorTool.randomString(MedroidWidget.RANDOM_LENGTH))
            MedroidWidget.ACTION_GENERATE_EPOCH ->
                copyValue(context, (System.currentTimeMillis() / 1000L).toString())
        }
    }

    private suspend fun copyIp(context: Context) {
        val entry = widgetEntryPoint(context)
        try {
            val ip = entry.networkDiagnostics.getCurrentNetwork().ipAddress
            if (ip.isBlank()) {
                toast(context, MedroidWidget.NETWORK_UNAVAILABLE)
            } else {
                copyValue(context, ip)
            }
        } catch (e: Exception) {
            entry.logger.error(MedroidWidget.TAG, "Copy IP failed", e)
            toast(context, MedroidWidget.COPY_IP_FAILED)
        }
    }

    private fun copyDeviceSummary(context: Context) {
        val device = loadDeviceSummary(context)
        val text = buildString {
            appendLine("Android " + device.androidLabel)
            appendLine("Модель: " + (device.manufacturer + " " + device.model).trim())
            appendLine("RAM: " + gb(device.ramAvailableGb) + " / " + gb(device.ramTotalGb) + " ГБ")
            appendLine("Хранилище: " + gb(device.storageAvailableGb) + " / " + gb(device.storageTotalGb) + " ГБ")
        }
        copyValue(context, text)
    }

    private fun copyValue(context: Context, value: String) {
        context.copyToClipboard(value)
        toast(context, MedroidWidget.COPIED)
    }

    private fun toast(context: Context, message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun gb(value: Float): String = value.round(1).toString()
}
