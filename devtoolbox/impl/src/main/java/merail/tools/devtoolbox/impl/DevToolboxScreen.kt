package merail.tools.devtoolbox.impl

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import merail.tools.core.copyToClipboard
import merail.tools.core.orDash
import merail.tools.devtoolbox.api.IColorTool
import merail.tools.devtoolbox.api.IConverterTool
import merail.tools.devtoolbox.api.IEncodingTool
import merail.tools.devtoolbox.api.IGeneratorTool
import merail.tools.devtoolbox.api.IRegexTool
import merail.tools.devtoolbox.api.model.RegexMatch
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalResources

@Composable
internal fun DevToolboxScreen(
    onBack: () -> Unit,
    viewModel: DevToolboxViewModel = hiltViewModel<DevToolboxViewModel>(),
) {
    LazyColumn(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding()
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
                        contentDescription = stringResource(R.string.devtoolbox_back),
                    )
                }

                Text(
                    text = stringResource(R.string.devtoolbox_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        item { ColorToolSection(viewModel.colorTool) }
        item { ConverterToolSection(viewModel.converterTool) }
        item { RegexToolSection(viewModel.regexTool) }
        item { GeneratorToolSection(viewModel.generatorTool) }
        item { EncodingToolSection(viewModel.encodingTool) }
    }
}

@Composable
private fun EncodingToolSection(tool: IEncodingTool) {
    val errorText = stringResource(R.string.devtoolbox_error)
    val input = rememberSaveable { mutableStateOf("") }
    val output = rememberSaveable { mutableStateOf("") }

    ExpandableToolItem(title = stringResource(R.string.devtoolbox_encoding_title)) {
        ToolTextField(
            value = input.value,
            onValueChange = { input.value = it },
            placeholder = stringResource(R.string.devtoolbox_encoding_input),
        )

        Button(
            onClick = {
                output.value = try {
                    tool.encodeBase64(input.value)
                } catch (e: Exception) {
                    errorText
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.devtoolbox_encoding_encode))
        }

        OutlinedButton(
            onClick = {
                output.value = try {
                    tool.decodeBase64(input.value)
                } catch (e: Exception) {
                    errorText
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.devtoolbox_encoding_decode))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            OutlinedButton(
                onClick = { output.value = tool.md5(input.value) },
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_hash_md5), maxLines = 1)
            }
            OutlinedButton(
                onClick = { output.value = tool.sha1(input.value) },
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_hash_sha1), maxLines = 1)
            }
            OutlinedButton(
                onClick = { output.value = tool.sha256(input.value) },
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_hash_sha256), maxLines = 1)
            }
        }

        ToolOutput(
            label = stringResource(R.string.devtoolbox_result),
            value = output.value,
        )
    }
}

@Composable
private fun RegexToolSection(tool: IRegexTool) {
    val errorText = stringResource(R.string.devtoolbox_error)
    val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    val pattern = rememberSaveable { mutableStateOf("") }
    val text = rememberSaveable { mutableStateOf("") }
    val matches = remember { mutableStateOf<List<RegexMatch>>(emptyList()) }
    val hasError = remember { mutableStateOf(false) }

    ExpandableToolItem(title = stringResource(R.string.devtoolbox_regex_title)) {
        ToolTextField(
            value = pattern.value,
            onValueChange = { pattern.value = it },
            placeholder = stringResource(R.string.devtoolbox_regex_pattern),
        )

        ToolTextField(
            value = text.value,
            onValueChange = { text.value = it },
            placeholder = stringResource(R.string.devtoolbox_regex_text),
            singleLine = false,
            modifier = Modifier.padding(top = 8.dp),
        )

        Button(
            onClick = {
                hasError.value = false
                matches.value = try {
                    tool.match(pattern.value, text.value)
                } catch (e: Exception) {
                    hasError.value = true
                    emptyList()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.devtoolbox_regex_test))
        }

        when {
            hasError.value -> {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            matches.value.isNotEmpty() -> {
                Text(
                    text = stringResource(R.string.devtoolbox_regex_count, matches.value.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )

                Text(
                    text = buildHighlighted(text.value, matches.value, highlightColor),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun GeneratorToolSection(tool: IGeneratorTool) {
    val uuid = rememberSaveable { mutableStateOf("") }
    val length = rememberSaveable { mutableStateOf(DEFAULT_RANDOM_LENGTH.toString()) }
    val random = rememberSaveable { mutableStateOf("") }

    ExpandableToolItem(title = stringResource(R.string.devtoolbox_generator_title)) {
        Button(
            onClick = { uuid.value = tool.uuid() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.devtoolbox_generator_uuid))
        }
        ToolOutput(
            label = stringResource(R.string.devtoolbox_generator_uuid),
            value = uuid.value,
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
        )

        ToolTextField(
            value = length.value,
            onValueChange = { length.value = it },
            placeholder = stringResource(R.string.devtoolbox_generator_length),
        )

        Button(
            onClick = {
                val parsed = length.value.toIntOrNull() ?: 32
                random.value = tool.randomString(parsed)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.devtoolbox_generator_generate))
        }
        ToolOutput(
            label = stringResource(R.string.devtoolbox_generator_random),
            value = random.value,
        )
    }
}

@Composable
private fun ColorToolSection(tool: IColorTool) {
    val errorText = stringResource(R.string.devtoolbox_error)
    val hex = rememberSaveable { mutableStateOf("") }
    val rgb = rememberSaveable { mutableStateOf("") }
    val hsl = rememberSaveable { mutableStateOf("") }
    val previewColor = rememberSaveable { mutableLongStateOf(0x00000000L) }

    ExpandableToolItem(title = stringResource(R.string.devtoolbox_color_title)) {
        ToolTextField(
            value = hex.value,
            onValueChange = { hex.value = it },
            placeholder = stringResource(R.string.devtoolbox_color_hex),
        )

        Button(
            onClick = {
                try {
                    val color = tool.hexToRgb(hex.value)
                    rgb.value = "${color.red}, ${color.green}, ${color.blue}"
                    val h = tool.rgbToHsl(color)
                    hsl.value = "${h.hue.roundToInt()}°, " +
                        "${(h.saturation * 100).roundToInt()}%, " +
                        "${(h.lightness * 100).roundToInt()}%"
                    previewColor.value = 0xFF000000L or
                        (color.red.toLong() shl 16) or
                        (color.green.toLong() shl 8) or
                        color.blue.toLong()
                } catch (e: Exception) {
                    rgb.value = errorText
                    hsl.value = ""
                    previewColor.value = 0x00000000L
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.devtoolbox_convert))
        }

        if (previewColor.value != 0x00000000L) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(previewColor.value)),
            )
        }

        ToolOutput(
            label = stringResource(R.string.devtoolbox_color_rgb),
            value = rgb.value,
        )
        ToolOutput(
            label = stringResource(R.string.devtoolbox_color_hsl),
            value = hsl.value,
        )
    }
}

@Composable
private fun ConverterToolSection(tool: IConverterTool) {
    val density = LocalResources.current.displayMetrics.density
    val errorText = stringResource(R.string.devtoolbox_error)

    val pxDpInput = rememberSaveable { mutableStateOf("") }
    val pxDpOutput = rememberSaveable { mutableStateOf("") }

    val epochInput = rememberSaveable { mutableStateOf("") }
    val epochOutput = rememberSaveable { mutableStateOf("") }

    ExpandableToolItem(title = stringResource(R.string.devtoolbox_converter_title)) {
        ToolTextField(
            value = pxDpInput.value,
            onValueChange = { pxDpInput.value = it },
            placeholder = stringResource(R.string.devtoolbox_converter_px),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Button(
                onClick = {
                    val px = pxDpInput.value.toIntOrNull()
                    pxDpOutput.value = if (px != null) {
                        "%.1f dp".format(tool.pxToDp(px, density))
                    } else {
                        errorText
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_px_to_dp))
            }

            OutlinedButton(
                onClick = {
                    val dp = pxDpInput.value.toFloatOrNull()
                    pxDpOutput.value = if (dp != null) {
                        "${tool.dpToPx(dp, density)} px"
                    } else {
                        errorText
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_dp_to_px))
            }
        }
        ToolOutput(
            label = stringResource(R.string.devtoolbox_result),
            value = pxDpOutput.value,
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
        )

        ToolTextField(
            value = epochInput.value,
            onValueChange = { epochInput.value = it },
            placeholder = stringResource(R.string.devtoolbox_converter_epoch),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Button(
                onClick = {
                    val epoch = epochInput.value.toLongOrNull()
                    epochOutput.value = if (epoch != null) {
                        try {
                            tool.epochToIso(epoch)
                        } catch (e: Exception) {
                            errorText
                        }
                    } else {
                        errorText
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_epoch_to_date))
            }

            OutlinedButton(
                onClick = {
                    epochOutput.value = try {
                        tool.isoToEpoch(epochInput.value).toString()
                    } catch (e: Exception) {
                        errorText
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.devtoolbox_date_to_epoch))
            }
        }
        ToolOutput(
            label = stringResource(R.string.devtoolbox_result),
            value = epochOutput.value,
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
                    if (expanded) R.string.devtoolbox_collapse else R.string.devtoolbox_expand,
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
    singleLine: Boolean = true,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 8,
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
                text = stringResource(R.string.devtoolbox_copy),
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

private fun buildHighlighted(
    text: String,
    matches: List<RegexMatch>,
    highlightColor: Color,
): AnnotatedString = buildAnnotatedString {
    var lastEnd = 0
    matches.forEach { match ->
        append(text.substring(lastEnd, match.start))
        withStyle(SpanStyle(background = highlightColor)) {
            append(text.substring(match.start, match.end))
        }
        lastEnd = match.end
    }
    append(text.substring(lastEnd))
}

private const val DEFAULT_RANDOM_LENGTH = 32
