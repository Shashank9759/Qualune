package io.qualune.manifest

internal object SimpleXmlParser {

    fun parseAttributes(tagOpen: String): Map<String, String> {
        val attributes = mutableMapOf<String, String>()
        val pattern = Regex("""([\w:.-]+)="([^"]*)"""")
        pattern.findAll(tagOpen).forEach { match ->
            attributes[match.groupValues[1]] = match.groupValues[2]
        }
        return attributes
    }

    fun findTags(xml: String, tagName: String): List<String> {
        val pattern = Regex(
            """<$tagName\b([^>]*)>([\s\S]*?)</$tagName>""",
            RegexOption.IGNORE_CASE,
        )
        return pattern.findAll(xml).map { it.groupValues[2] }.toList()
    }

    fun findSelfClosingTags(xml: String, tagName: String): List<String> {
        val pattern = Regex(
            """<$tagName\b([^>]*)/>""",
            RegexOption.IGNORE_CASE,
        )
        return pattern.findAll(xml).map { it.groupValues[1] }.toList()
    }

    fun findOpeningTags(xml: String, tagName: String): List<String> {
        val selfClosing = findSelfClosingTags(xml, tagName)
        val pattern = Regex(
            """<$tagName\b([^>]*)>""",
            RegexOption.IGNORE_CASE,
        )
        val all = pattern.findAll(xml).map { it.groupValues[1] }.toList()
        return all
    }

    fun mpdRootAttributes(xml: String): Map<String, String> {
        val mpdOpen = Regex("""<MPD\b([^>]*)>""", RegexOption.IGNORE_CASE)
            .find(xml)?.groupValues?.get(1).orEmpty()
        return parseAttributes(mpdOpen)
    }
}
