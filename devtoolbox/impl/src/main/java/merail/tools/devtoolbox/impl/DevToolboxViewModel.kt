package merail.tools.devtoolbox.impl

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import merail.tools.devtoolbox.api.IColorTool
import merail.tools.devtoolbox.api.IConverterTool
import merail.tools.devtoolbox.api.IEncodingTool
import merail.tools.devtoolbox.api.IGeneratorTool
import merail.tools.devtoolbox.api.IRegexTool
import javax.inject.Inject

@HiltViewModel
internal class DevToolboxViewModel @Inject constructor(
    val encodingTool: IEncodingTool,
    val regexTool: IRegexTool,
    val generatorTool: IGeneratorTool,
    val colorTool: IColorTool,
    val converterTool: IConverterTool,
) : ViewModel()
