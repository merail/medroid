package merail.tools.devtoolbox.impl.repository

import merail.tools.devtoolbox.api.IRegexTool
import merail.tools.devtoolbox.api.model.RegexMatch
import javax.inject.Inject

internal class RegexTool @Inject constructor() : IRegexTool {

    override fun match(pattern: String, text: String): List<RegexMatch> =
        Regex(pattern)
            .findAll(text)
            .map {
                RegexMatch(
                    start = it.range.first,
                    end = it.range.last + 1,
                    value = it.value,
                )
            }
            .toList()
}
