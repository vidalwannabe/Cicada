package org.akanework.gramophone.logic.utils

import org.akanework.gramophone.logic.utils.LrcUtils.Label
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.roundToLong

/** Timed paragraphs and word spans, including the minute:second clocks used in music TTML. */
internal object TtmlLyrics {
    private val offset = Regex("""(\d+(?:\.\d+)?)(ms|s|m|h)""")
    private val whitespace = Regex("""\s+""")

    private fun time(value: String): Long? {
        if (value.isBlank()) return null
        offset.matchEntire(value)?.let {
            val scale = when (it.groupValues[2]) {
                "h" -> 3600000
                "m" -> 60000
                "s" -> 1000
                else -> 1
            }
            return (it.groupValues[1].toDouble() * scale).roundToLong()
        }
        val parts = value.split(':')
        if (parts.size !in 2..3) return null
        var seconds = 0.0
        for (part in parts) seconds = seconds * 60 + (part.toDoubleOrNull() ?: return null)
        return (seconds * 1000).takeIf { it.isFinite() && it >= 0 }?.roundToLong()
    }

    private fun Element.attribute(key: String): String {
        for (i in 0 until attributes.length) {
            val attr = attributes.item(i)
            if (attr.localName == key || attr.nodeName == key) return attr.nodeValue
        }
        return ""
    }

    private fun Element.start() = time(getAttribute("begin"))
    private fun Element.end(start: Long?) = time(getAttribute("end"))
        ?: start?.let { time(getAttribute("dur"))?.plus(it) }

    fun parse(xml: String, trim: Boolean): MutableList<Lyric> {
        // Only local text is allowed. Never resolve a DTD or an external entity.
        require(!xml.contains("<!DOCTYPE", ignoreCase = true))
        val builder = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> InputSource(StringReader("")) }
        val document = builder.parse(InputSource(StringReader(xml.removePrefix("\uFEFF"))))
        val body = document.getElementsByTagNameNS("*", "body").item(0) as? Element
            ?: return mutableListOf()
        val paragraphs = body.getElementsByTagNameNS("*", "p")
        val lines = mutableListOf<Lyric>()
        var firstAgent: String? = null
        for (index in 0 until paragraphs.length) {
            val paragraph = paragraphs.item(index) as Element
            val agent = paragraph.attribute("agent")
            if (agent.isNotBlank() && firstAgent == null) firstAgent = agent
            val label = when {
                agent.isBlank() -> Label.None
                agent == firstAgent -> Label.Voice1
                else -> Label.Voice2
            }
            val start = paragraph.start()
            val background = mutableListOf<Element>()
            val line = readLine(paragraph, label, trim, background)
            if (line != null) lines.add(line)
            for (voice in background) {
                readLine(voice, Label.Background, trim, null, start)?.let { lines.add(it) }
            }
        }
        lines.sortBy { it.startTimestamp }
        var position = -1
        lines.forEachIndexed { index, line ->
            if (line.label != Label.Background || position < 0) position++
            line.absolutePosition = position
            if (line.startTimestamp != null && line.endTimestamp == null) {
                line.endTimestamp = lines.getOrNull(index + 1)?.startTimestamp ?: Long.MAX_VALUE
            }
        }
        return lines
    }

    private fun readLine(
        element: Element,
        label: Label,
        trim: Boolean,
        background: MutableList<Element>?,
        fallbackStart: Long? = null
    ): Lyric? {
        val text = StringBuilder()
        val words = mutableListOf<Triple<Int, Long, Long>>()
        var translation = ""
        var firstWord: Long? = null
        fun append(node: Node, depth: Int) {
            require(depth <= 64)
            if (node.nodeType == Node.TEXT_NODE || node.nodeType == Node.CDATA_SECTION_NODE) {
                val chunk = node.nodeValue.replace(whitespace, " ")
                text.append(if (text.endsWith(' ')) chunk.trimStart() else chunk)
                return
            }
            if (node !is Element) return
            if (node.localName == "br") {
                text.append('\n')
                return
            }
            if (node !== element) {
                when (node.attribute("role")) {
                    "x-bg" -> if (background != null) {
                        background.add(node)
                        return
                    }
                    "x-translation" -> {
                        translation = node.textContent.trim()
                        return
                    }
                    "x-roman" -> return
                }
            }
            val startIndex = text.length
            val previousWords = words.size
            for (i in 0 until node.childNodes.length) append(node.childNodes.item(i), depth + 1)
            if (node.localName != "span" || words.size != previousWords || text.length == startIndex) return
            val begin = node.start() ?: return
            if (firstWord == null) firstWord = begin
            val end = node.end(begin) ?: return
            if (end > begin) words.add(Triple(text.length, begin, end))
        }
        append(element, 0)
        if (text.isBlank()) return null
        // Pretty-printed XML often indents timed spans on separate lines.
        val stripEdges = trim || words.isNotEmpty()
        val content = if (stripEdges) text.toString().trim() else text.toString()
        val shift = if (stripEdges) text.indexOfFirst { !it.isWhitespace() } else 0
        val timings = words.mapNotNull { (index, begin, end) ->
            val limit = (index - shift).coerceAtMost(content.length)
            if (limit > 0) Triple(limit, begin, end) else null
        }
        // A partial set of word spans must never truncate the displayed line.
        val complete = timings.takeIf {
            it.isNotEmpty() && it.last().first == content.length && it.zipWithNext().all { (a, b) -> a.first < b.first }
        }.orEmpty()
        val begin = element.start() ?: firstWord ?: fallbackStart
        return Lyric(
            startTimestamp = begin,
            endTimestamp = element.end(begin) ?: timings.lastOrNull()?.third,
            content = content,
            translationContent = translation,
            wordTimestamps = complete,
            label = label
        )
    }
}
