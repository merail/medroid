package merail.tools.info.impl

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import merail.tools.core.copyToClipboard
import merail.tools.info.api.model.NetworkConnectionType

@Composable
internal fun InfoScreen(
    onBack: () -> Unit,
    viewModel: InfoViewModel = hiltViewModel<InfoViewModel>(),
) {
    val context = LocalContext.current
    val isConnected by viewModel.isConnected.collectAsState()
    val networkConnection by viewModel.networkConnection.collectAsState()
    val ipAddress by viewModel.ipAddress.collectAsState()
    val windowInfo = currentWindowInfo()

    LazyColumn(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize(),
    ) {
        item {
            var exportMenuExpanded by remember { mutableStateOf(false) }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.info_back),
                    )
                }

                Text(
                    text = stringResource(R.string.info_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )

                Box(
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    IconButton(onClick = { exportMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.info_export),
                        )
                    }

                    DropdownMenu(
                        expanded = exportMenuExpanded,
                        onDismissRequest = { exportMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.info_copy_text)) },
                            onClick = {
                                exportMenuExpanded = false
                                val report = buildReport(
                                    context = context,
                                    viewModel = viewModel,
                                    isConnected = isConnected,
                                    networkConnection = networkConnection,
                                    ipAddress = ipAddress,
                                    windowInfo = windowInfo,
                                )
                                context.copyToClipboard(report)
                            },
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.info_copy_markdown)) },
                            onClick = {
                                exportMenuExpanded = false
                                val report = buildDeviceReportMarkdown(
                                    viewModel = viewModel,
                                    isConnected = isConnected,
                                    networkConnection = networkConnection,
                                    ipAddress = ipAddress,
                                    windowInfo = windowInfo,
                                )
                                context.copyToClipboard(report)
                            },
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.info_copy_json)) },
                            onClick = {
                                exportMenuExpanded = false
                                val report = buildDeviceReportJson(
                                    viewModel = viewModel,
                                    isConnected = isConnected,
                                    networkConnection = networkConnection,
                                    ipAddress = ipAddress,
                                    windowInfo = windowInfo,
                                )
                                context.copyToClipboard(report)
                            },
                        )
                    }
                }
            }
        }

        item {
            DisplayInfoBlock(viewModel, windowInfo)
        }

        item {
            AndroidInfoBlock(viewModel)
        }

        item {
            DeviceInfoBlock(viewModel)
        }

        item {
            NetworkInfoBlock(
                isConnected = isConnected,
                networkConnection = networkConnection,
                ipAddress = ipAddress,
            )
        }

        item {
            SystemInfoBlock(viewModel)
        }

        item {
            HardwareInfoBlock(viewModel)
        }
    }
}

@Composable
private fun DisplayInfoBlock(
    viewModel: InfoViewModel,
    windowInfo: WindowInfo,
) {
    val sizeClassLabel = stringResource(windowInfo.sizeClass.labelRes())
    val cutoutLabel = if (windowInfo.hasCutout()) {
        windowInfo.cutoutText()
    } else {
        stringResource(R.string.info_cutout_none)
    }

    ExpandableItem(
        title = stringResource(R.string.info_display_title),
    ) {
        Text(
            text = stringResource(
                R.string.info_resolution_px,
                viewModel.displayWidth,
                viewModel.displayHeight,
            ),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(
                R.string.info_resolution_dp,
                viewModel.displayWidthDpi,
                viewModel.displayHeightDpi,
            ),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.Info_density, viewModel.displayDpi),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(
                R.string.info_density_qualifier,
                viewModel.displayDensityQualifier,
                viewModel.displayDensityQualifier.humanValue,
            ),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_refresh_rate, viewModel.displayRefreshRate),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_window_size_class, sizeClassLabel),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_window_size, windowInfo.widthDp, windowInfo.heightDp),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_status_bar_height, windowInfo.statusBarPx),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_navigation_bar_height, windowInfo.navigationBarPx),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_display_cutout, cutoutLabel),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun AndroidInfoBlock(
    viewModel: InfoViewModel,
) {
    ExpandableItem(
        title = stringResource(R.string.info_os_title),
    ) {
        Text(
            text = stringResource(
                R.string.info_android_version,
                viewModel.androidVersion.releaseValue,
                viewModel.androidVersion.humanValue,
                viewModel.androidVersion.sdkValue,
            ),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_security_patch, viewModel.patchLevel),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_build_id, viewModel.buildId),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun DeviceInfoBlock(
    viewModel: InfoViewModel,
) {
    ExpandableItem(
        title = stringResource(R.string.info_device_title),
    ) {
        Text(
            text = stringResource(R.string.info_manufacturer, viewModel.manufacturer),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_model, viewModel.model),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_brand, viewModel.brand),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_abis, viewModel.abis),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_cores_count, viewModel.coresCount),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_ram, viewModel.availableRam.toString(), viewModel.totalRam.toString()),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(
                R.string.info_storage,
                viewModel.availableStorage.toString(),
                viewModel.totalStorage.toString(),
            ),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun NetworkInfoBlock(
    isConnected: Boolean,
    networkConnection: NetworkConnectionType,
    ipAddress: String,
) {
    ExpandableItem(
        title = stringResource(R.string.info_network_title),
    ) {
        Text(
            text = stringResource(
                R.string.info_network_state,
                if (isConnected) {
                    stringResource(R.string.info_network_is_connected)
                } else {
                    stringResource(R.string.info_network_is_not_connected)
                },
            ),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(
                R.string.info_network_type,
                networkConnection.humanValue,
            ),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(
                R.string.info_ip_address,
                ipAddress,
            ),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun SystemInfoBlock(
    viewModel: InfoViewModel,
) {
    val unavailable = stringResource(R.string.info_value_unavailable)
    val webView = viewModel.webViewVersion.ifBlank { unavailable }
    val playServices = viewModel.googlePlayServicesVersion.ifBlank { unavailable }

    ExpandableItem(
        title = stringResource(R.string.info_system_title),
    ) {
        Text(
            text = stringResource(R.string.info_webview_version, webView),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_play_services_version, playServices),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun HardwareInfoBlock(
    viewModel: InfoViewModel,
) {
    val unavailable = stringResource(R.string.info_value_unavailable)
    val hardwareFeatures = viewModel.hardwareFeatures.ifBlank { unavailable }
    val sensors = viewModel.sensors.ifBlank { unavailable }
    val mediaCodecs = viewModel.mediaCodecs.ifBlank { unavailable }
    val openglEsVersion = viewModel.openglEsVersion.ifBlank { unavailable }
    val openglEsVendor = viewModel.openglEsVendor.ifBlank { unavailable }
    val openglEsRenderer = viewModel.openglEsRenderer.ifBlank { unavailable }
    val vulkanVersion = viewModel.vulkanVersion.ifBlank { unavailable }
    val vulkanLevel = viewModel.vulkanLevel.ifBlank { unavailable }

    ExpandableItem(
        title = stringResource(R.string.info_hardware_title),
    ) {
        Text(
            text = stringResource(R.string.info_hardware_features, hardwareFeatures),
            modifier = Modifier
                .padding(
                    bottom = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_sensors, sensors),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_media_codecs, mediaCodecs),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_opengl_version, openglEsVersion),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_opengl_vendor, openglEsVendor),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_opengl_renderer, openglEsRenderer),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_vulkan_version, vulkanVersion),
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                )
                .fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.info_vulkan_level, vulkanLevel),
            modifier = Modifier
                .padding(
                    top = 8.dp,
                )
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun ExpandableItem(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 4.dp,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .animateContentSize()
            .clickable {
                expanded = expanded.not()
            }
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth(),

        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector = if (expanded) {
                    Icons.Default.ExpandLess
                } else {
                    Icons.Default.ExpandMore
                },
                contentDescription = stringResource(
                    if (expanded) R.string.info_collapse else R.string.info_expand
                ),
            )
        }

        if (expanded) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
            )

            HorizontalDivider(
                thickness = 2.dp,
                modifier = Modifier
                    .fillMaxWidth(),
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
            )

            content()
        }
    }
}

private fun buildReport(
    context: Context,
    viewModel: InfoViewModel,
    isConnected: Boolean,
    networkConnection: NetworkConnectionType,
    ipAddress: String,
    windowInfo: WindowInfo,
): String {
    val unavailable = context.getString(R.string.info_value_unavailable)
    val networkState = context.getString(
        if (isConnected) R.string.info_network_is_connected else R.string.info_network_is_not_connected
    )
    val sizeClassLabel = context.getString(windowInfo.sizeClass.labelRes())
    val cutoutLabel = if (windowInfo.hasCutout()) {
        windowInfo.cutoutText()
    } else {
        context.getString(R.string.info_cutout_none)
    }

    val sections = listOf(
        context.getString(R.string.info_display_title) to listOf(
            context.getString(R.string.info_resolution_px, viewModel.displayWidth, viewModel.displayHeight),
            context.getString(R.string.info_resolution_dp, viewModel.displayWidthDpi, viewModel.displayHeightDpi),
            context.getString(R.string.Info_density, viewModel.displayDpi),
            context.getString(
                R.string.info_density_qualifier,
                viewModel.displayDensityQualifier,
                viewModel.displayDensityQualifier.humanValue,
            ),
            context.getString(R.string.info_refresh_rate, viewModel.displayRefreshRate),
            context.getString(R.string.info_window_size_class, sizeClassLabel),
            context.getString(R.string.info_window_size, windowInfo.widthDp, windowInfo.heightDp),
            context.getString(R.string.info_status_bar_height, windowInfo.statusBarPx),
            context.getString(R.string.info_navigation_bar_height, windowInfo.navigationBarPx),
            context.getString(R.string.info_display_cutout, cutoutLabel),
        ),
        context.getString(R.string.info_os_title) to listOf(
            context.getString(
                R.string.info_android_version,
                viewModel.androidVersion.releaseValue,
                viewModel.androidVersion.humanValue,
                viewModel.androidVersion.sdkValue,
            ),
            context.getString(R.string.info_security_patch, viewModel.patchLevel),
            context.getString(R.string.info_build_id, viewModel.buildId),
        ),
        context.getString(R.string.info_device_title) to listOf(
            context.getString(R.string.info_manufacturer, viewModel.manufacturer),
            context.getString(R.string.info_model, viewModel.model),
            context.getString(R.string.info_brand, viewModel.brand),
            context.getString(R.string.info_abis, viewModel.abis),
            context.getString(R.string.info_cores_count, viewModel.coresCount),
            context.getString(R.string.info_ram, viewModel.availableRam.toString(), viewModel.totalRam.toString()),
            context.getString(R.string.info_storage, viewModel.availableStorage.toString(), viewModel.totalStorage.toString()),
        ),
        context.getString(R.string.info_network_title) to listOf(
            context.getString(R.string.info_network_state, networkState),
            context.getString(R.string.info_network_type, networkConnection.humanValue),
            context.getString(R.string.info_ip_address, ipAddress),
        ),
        context.getString(R.string.info_system_title) to listOf(
            context.getString(R.string.info_webview_version, viewModel.webViewVersion.ifBlank { unavailable }),
            context.getString(R.string.info_play_services_version, viewModel.googlePlayServicesVersion.ifBlank { unavailable }),
        ),
        context.getString(R.string.info_hardware_title) to listOf(
            context.getString(R.string.info_hardware_features, viewModel.hardwareFeatures.ifBlank { unavailable }),
            context.getString(R.string.info_sensors, viewModel.sensors.ifBlank { unavailable }),
            context.getString(R.string.info_media_codecs, viewModel.mediaCodecs.ifBlank { unavailable }),
            context.getString(R.string.info_opengl_version, viewModel.openglEsVersion.ifBlank { unavailable }),
            context.getString(R.string.info_opengl_vendor, viewModel.openglEsVendor.ifBlank { unavailable }),
            context.getString(R.string.info_opengl_renderer, viewModel.openglEsRenderer.ifBlank { unavailable }),
            context.getString(R.string.info_vulkan_version, viewModel.vulkanVersion.ifBlank { unavailable }),
            context.getString(R.string.info_vulkan_level, viewModel.vulkanLevel.ifBlank { unavailable }),
        ),
    )

    return sections.joinToString(SECTION_SEPARATOR) { (title, lines) ->
        title + "\n" + lines.joinToString("\n")
    }
}

@Composable
private fun currentWindowInfo(): WindowInfo {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val widthDp = (containerSize.width / density.density).toInt()
    val heightDp = (containerSize.height / density.density).toInt()

    val sizeClass = when {
        widthDp < WINDOW_MEDIUM_MIN_DP -> WindowSizeClass.COMPACT
        widthDp < WINDOW_EXPANDED_MIN_DP -> WindowSizeClass.MEDIUM
        else -> WindowSizeClass.EXPANDED
    }

    val cutout = WindowInsets.displayCutout

    return WindowInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        sizeClass = sizeClass,
        statusBarPx = WindowInsets.systemBars.getTop(density),
        navigationBarPx = WindowInsets.systemBars.getBottom(density),
        cutoutLeftPx = cutout.getLeft(density, layoutDirection),
        cutoutTopPx = cutout.getTop(density),
        cutoutRightPx = cutout.getRight(density, layoutDirection),
        cutoutBottomPx = cutout.getBottom(density),
    )
}

internal data class WindowInfo(
    val widthDp: Int,
    val heightDp: Int,
    val sizeClass: WindowSizeClass,
    val statusBarPx: Int,
    val navigationBarPx: Int,
    val cutoutLeftPx: Int,
    val cutoutTopPx: Int,
    val cutoutRightPx: Int,
    val cutoutBottomPx: Int,
) {
    fun hasCutout(): Boolean =
        cutoutLeftPx > 0 || cutoutTopPx > 0 || cutoutRightPx > 0 || cutoutBottomPx > 0

    fun cutoutText(): String =
        "left=$cutoutLeftPx, top=$cutoutTopPx, right=$cutoutRightPx, bottom=$cutoutBottomPx"
}

internal enum class WindowSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
    ;

    @StringRes
    fun labelRes(): Int = when (this) {
        COMPACT -> R.string.info_size_class_compact
        MEDIUM -> R.string.info_size_class_medium
        EXPANDED -> R.string.info_size_class_expanded
    }
}

private const val WINDOW_MEDIUM_MIN_DP = 600
private const val WINDOW_EXPANDED_MIN_DP = 840
private const val SECTION_SEPARATOR = "\n\n"
