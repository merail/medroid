package merail.tools.devtoolbox.api

import merail.tools.devtoolbox.api.model.RegexMatch

interface IRegexTool {
    fun match(pattern: String, text: String): List<RegexMatch>
}
