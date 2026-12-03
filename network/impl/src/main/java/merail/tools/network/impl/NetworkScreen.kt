package merail.tools.network.impl

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import merail.tools.core.EMPTY_PLACEHOLDER
import merail.tools.core.copyToClipboard
import merail.tools.core.orDash
import merail.tools.network.api.model.DnsRecord
import merail.tools.network.api.model.PingResult
import merail.tools.network.api.model.PortScanResult

@Composable
internal fun NetworkScreen(
    onBack: () -> Unit,
    viewModel: NetworkViewModel = hiltViewModel<NetworkViewModel>(),
) {
    LazyColumn(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding()
            .fillMaxSize(),
    ) {
        item {
            val context = LocalContext.current

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.network_back),
                    )
                }

                Text(
                    text = stringResource(R.string.network_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )

                Box {
                    var exportMenuExpanded by rememberSaveable { mutableStateOf(false) }

                    IconButton(onClick = { exportMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.network_export),
                        )
                    }

                    DropdownMenu(
                        expanded = exportMenuExpanded,
                        onDismissRequest = { exportMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.network_copy_markdown)) },
                            onClick = {
                                exportMenuExpanded = false
                                context.copyToClipboard(buildNetworkReportMarkdown(viewModel))
                            },
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.network_copy_json)) },
                            onClick = {
                                exportMenuExpanded = false
                                context.copyToClipboard(buildNetworkReportJson(viewModel))
                            },
                        )
                    }
                }
            }
        }

        item { CurrentNetworkSection(viewModel) }
        item { PingSection(viewModel) }
        item { DnsSection(viewModel) }
        item { PortScanSection(viewModel) }
        item { WhoisSection(viewModel) }
    }
}

@Composable
private fun CurrentNetworkSection(viewModel: NetworkViewModel) {
    val network by viewModel.currentNetwork.collectAsState()
    val error by viewModel.currentNetworkError.collectAsState()

    ExpandableToolItem(title = stringResource(R.string.network_current_title)) {
        error?.let { ErrorText(it) }

        if (network == null && error == null) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(24.dp),
            )
        }

        network?.let {
            InfoRow(
                label = stringResource(R.string.network_ip),
                value = it.ipAddress,
            )
            InfoRow(
                label = stringResource(R.string.network_gateway),
                value = it.gateway,
            )
            InfoRow(
                label = stringResource(R.string.network_dns),
                value = it.dnsServers.ifEmpty { listOf(EMPTY_PLACEHOLDER) }.joinToString("\n"),
            )
            InfoRow(
                label = stringResource(R.string.network_link_speed),
                value = if (it.linkSpeedMbps > 0) {
                    stringResource(R.string.network_link_speed_value, it.linkSpeedMbps)
                } else {
                    EMPTY_PLACEHOLDER
                },
            )
            InfoRow(
                label = stringResource(R.string.network_wifi_band),
                value = it.wifiBand ?: EMPTY_PLACEHOLDER,
            )
            InfoRow(
                label = stringResource(R.string.network_wifi_channel),
                value = it.wifiChannel?.toString() ?: EMPTY_PLACEHOLDER,
            )
            val dbm = it.wifiSignalDbm
            val percent = it.wifiSignalPercent
            InfoRow(
                label = stringResource(R.string.network_wifi_signal),
                value = if (dbm != null && percent != null) {
                    stringResource(R.string.network_wifi_signal_value, dbm, percent)
                } else {
                    EMPTY_PLACEHOLDER
                },
            )
        }

        OutlinedButton(
            onClick = viewModel::refreshCurrentNetwork,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text(stringResource(R.string.network_current_refresh))
        }
    }
}

@Composable
private fun PingSection(viewModel: NetworkViewModel) {
    val host = rememberSaveable { mutableStateOf("") }
    val port = rememberSaveable { mutableStateOf(DEFAULT_PORT.toString()) }
    val attempts = rememberSaveable { mutableStateOf(DEFAULT_ATTEMPTS.toString()) }
    val results by viewModel.pingResults.collectAsState()
    val error by viewModel.pingError.collectAsState()
    val running by viewModel.pingRunning.collectAsState()

    ExpandableToolItem(title = stringResource(R.string.network_ping_title)) {
        SectionHint(stringResource(R.string.network_ping_note))

        ToolTextField(
            value = host.value,
            onValueChange = { host.value = it },
            placeholder = stringResource(R.string.network_ping_host),
            keyboardType = KeyboardType.Uri,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            ToolTextField(
                value = port.value,
                onValueChange = { port.value = it },
                placeholder = stringResource(R.string.network_ping_port),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
            ToolTextField(
                value = attempts.value,
                onValueChange = { attempts.value = it },
                placeholder = stringResource(R.string.network_ping_attempts),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            onClick = {
                val parsedPort = port.value.toIntOrNull() ?: DEFAULT_PORT
                val parsedAttempts = attempts.value.toIntOrNull()?.coerceIn(1, MAX_ATTEMPTS) ?: DEFAULT_ATTEMPTS
                viewModel.ping(host.value.trim(), parsedPort, parsedAttempts, PING_TIMEOUT_MS)
            },
            enabled = host.value.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.network_ping_start))
        }

        if (running) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(24.dp),
            )
        }

        error?.let { ErrorText(it) }

        results.forEach { result ->
            PingResultRow(result)
        }
    }
}

@Composable
private fun PingResultRow(result: PingResult) {
    val text = if (result.success) {
        stringResource(R.string.network_ping_result_ok, result.attempt, result.timeMs)
    } else {
        stringResource(R.string.network_ping_result_fail, result.attempt)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontFamily = FontFamily.Monospace,
        color = if (result.success) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.error
        },
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun DnsSection(viewModel: NetworkViewModel) {
    val host = rememberSaveable { mutableStateOf("") }
    val records by viewModel.dnsRecords.collectAsState()
    val error by viewModel.dnsError.collectAsState()

    ExpandableToolItem(title = stringResource(R.string.network_dns_title)) {
        SectionHint(stringResource(R.string.network_dns_note))

        ToolTextField(
            value = host.value,
            onValueChange = { host.value = it },
            placeholder = stringResource(R.string.network_dns_host),
            keyboardType = KeyboardType.Uri,
        )

        Button(
            onClick = { viewModel.dnsLookup(host.value.trim()) },
            enabled = host.value.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.network_dns_lookup))
        }

        error?.let { ErrorText(it) }

        if (records.isEmpty() && error == null) {
            Text(
                text = stringResource(R.string.network_dns_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        records.forEach { record ->
            DnsRecordRow(record)
        }
    }
}

@Composable
private fun DnsRecordRow(record: DnsRecord) {
    val ttl = record.ttl?.let { " (TTL ${it}s)" }.orEmpty()
    Text(
        text = "${record.type}\t${record.value}$ttl",
        style = MaterialTheme.typography.bodyMedium,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun PortScanSection(viewModel: NetworkViewModel) {
    val host = rememberSaveable { mutableStateOf("") }
    val startPort = rememberSaveable { mutableStateOf(DEFAULT_START_PORT.toString()) }
    val endPort = rememberSaveable { mutableStateOf(DEFAULT_END_PORT.toString()) }
    val results by viewModel.portScanResults.collectAsState()
    val error by viewModel.portScanError.collectAsState()
    val running by viewModel.portScanRunning.collectAsState()

    ExpandableToolItem(title = stringResource(R.string.network_portscan_title)) {
        SectionHint(stringResource(R.string.network_portscan_note))

        ToolTextField(
            value = host.value,
            onValueChange = { host.value = it },
            placeholder = stringResource(R.string.network_portscan_host),
            keyboardType = KeyboardType.Uri,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            ToolTextField(
                value = startPort.value,
                onValueChange = { startPort.value = it },
                placeholder = stringResource(R.string.network_portscan_start),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
            ToolTextField(
                value = endPort.value,
                onValueChange = { endPort.value = it },
                placeholder = stringResource(R.string.network_portscan_end),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            onClick = {
                val start = startPort.value.toIntOrNull()?.coerceIn(1, MAX_PORT) ?: DEFAULT_START_PORT
                val end = endPort.value.toIntOrNull()?.coerceIn(1, MAX_PORT) ?: DEFAULT_END_PORT
                viewModel.portScan(host.value.trim(), start, end, PORT_SCAN_TIMEOUT_MS)
            },
            enabled = host.value.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.network_portscan_run))
        }

        if (running) {
            Text(
                text = stringResource(R.string.network_portscan_scanning),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        error?.let { ErrorText(it) }

        val openPorts = results.filter { it.open }
        if (results.isNotEmpty()) {
            if (openPorts.isEmpty()) {
                Text(
                    text = stringResource(R.string.network_portscan_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                Text(
                    text = stringResource(R.string.network_portscan_open, openPorts.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
                openPorts.forEach { port ->
                    PortResultRow(port)
                }
            }
        }
    }
}

@Composable
private fun PortResultRow(result: PortScanResult) {
    Text(
        text = result.port.toString(),
        style = MaterialTheme.typography.bodyMedium,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier
            .padding(top = 4.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun WhoisSection(viewModel: NetworkViewModel) {
    val domain = rememberSaveable { mutableStateOf("") }
    val text by viewModel.whoisText.collectAsState()
    val error by viewModel.whoisError.collectAsState()
    val running by viewModel.whoisRunning.collectAsState()

    ExpandableToolItem(title = stringResource(R.string.network_whois_title)) {
        SectionHint(stringResource(R.string.network_whois_note))

        ToolTextField(
            value = domain.value,
            onValueChange = { domain.value = it },
            placeholder = stringResource(R.string.network_whois_domain),
            keyboardType = KeyboardType.Uri,
        )

        Button(
            onClick = { viewModel.whois(domain.value.trim()) },
            enabled = domain.value.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.network_whois_run))
        }

        if (running) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(24.dp),
            )
        }

        error?.let { ErrorText(it) }

        if (text.isNotBlank()) {
            ToolOutput(
                label = stringResource(R.string.network_result),
                value = text,
            )
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun SectionHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.orDash(),
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ExpandableToolItem(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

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
            .clickable { expanded = expanded.not() }
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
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
                    if (expanded) R.string.network_collapse else R.string.network_expand,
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
                modifier = Modifier.fillMaxWidth(),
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

@Composable
private fun ToolTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ToolOutput(
    label: String,
    value: String,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        ) {
            Text(
                text = value.orDash(),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = stringResource(R.string.network_copy),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { context.copyToClipboard(value) }
                    .padding(
                        horizontal = 8.dp,
                        vertical = 4.dp,
                    ),
            )
        }
    }
}

private const val DEFAULT_PORT = 443
private const val DEFAULT_ATTEMPTS = 4
private const val MAX_ATTEMPTS = 100
private const val DEFAULT_START_PORT = 1
private const val DEFAULT_END_PORT = 1024
private const val MAX_PORT = 65535
private const val PING_TIMEOUT_MS = 1000
private const val PORT_SCAN_TIMEOUT_MS = 500
