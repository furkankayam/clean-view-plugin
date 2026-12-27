package io.github.furkankayam.cleanview

import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.GraphicsEnvironment
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.ActionEvent
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.AbstractAction
import javax.swing.JComponent
import javax.swing.KeyStroke

/**
 * A self-painting, read-only text view that pages by whole lines. A plain [JComponent] rather
 * than a text area, so there is full control over color, background and line height, and no
 * caret or selection artifacts: just even, single-color text on a white background.
 *
 * Paging is clean: a page is exactly the whole lines that fit on screen, the next page carries
 * on from the line after (no line is shown on two pages), and the last page shows only what is
 * left. Long lines stay reachable with a sideways scroll, and the font size can be changed on
 * the fly; the font is IBM Plex Mono, bundled with the plugin, and the size is shared through
 * [CleanViewSettings].
 */
class CleanTextView : JComponent() {
    private var lines: List<String> = listOf("")
    private var longestChars = 1
    private var topLine = 0 // index of the first visible line
    private var left = 0    // the leftmost visible pixel, for long lines

    private var fontSize = DEFAULT_SIZE

    /** When set, zoom gestures ask this instead of changing only this view, so every view and the saved size stay in step. */
    var onSizeRequest: ((Int) -> Unit)? = null

    private val padX = 12
    private val padY = 8

    private fun font() = BASE_FONT.deriveFont(fontSize.toFloat())
    private fun charWidth() = getFontMetrics(font()).charWidth('M').coerceAtLeast(1)
    private fun lineHeight() = getFontMetrics(font()).height

    /** The whole lines that fit on screen: the page size. */
    private fun linesPerPage() = ((height - padY * 2) / lineHeight()).coerceAtLeast(1)

    /** The first line of the last page, so the last page shows only the remainder, top-aligned. */
    private fun lastPageTop(): Int {
        val perPage = linesPerPage()
        return if (lines.size <= perPage) 0 else (lines.size - 1) / perPage * perPage
    }

    private fun maxLine() = (lines.size - 1).coerceAtLeast(0)
    private fun contentWidth() = padX * 2 + longestChars * charWidth()
    private fun maxLeft() = (contentWidth() - width).coerceAtLeast(0)

    init {
        isFocusable = true
        background = BACKGROUND
        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                requestFocusInWindow()
            }
        })
        addMouseWheelListener { e ->
            when {
                e.isControlDown -> requestSize(fontSize + if (e.wheelRotation < 0) 1 else -1) // Ctrl+wheel zooms
                e.isShiftDown -> scrollH(e.unitsToScroll * charWidth())                        // Shift+wheel scrolls sideways
                else -> scrollLines(if (e.wheelRotation < 0) -3 else 3)
            }
        }
        bindKeys()
    }

    /** Replaces the text. Tabs become four spaces and line endings are normalized to LF. */
    fun load(text: String) {
        lines = text.replace("\r\n", "\n").replace("\r", "\n").replace("\t", "    ").split("\n")
        longestChars = (lines.maxOfOrNull { it.length } ?: 1).coerceAtLeast(1)
        topLine = 0
        left = 0
        repaint()
    }

    /** Sets the font size on this view only (used to push the shared size in). */
    fun applyFontSize(size: Int) {
        fontSize = size.coerceIn(MIN_SIZE, MAX_SIZE)
        clamp()
        repaint()
    }

    private fun requestSize(size: Int) {
        val wanted = size.coerceIn(MIN_SIZE, MAX_SIZE)
        val request = onSizeRequest
        if (request != null) request(wanted) else applyFontSize(wanted)
    }

    private fun clamp() {
        topLine = topLine.coerceIn(0, maxLine())
        left = left.coerceIn(0, maxLeft())
    }

    // Paging: whole pages, never overlapping; the last page is the remainder.
    private fun pageDown() {
        topLine = (topLine + linesPerPage()).coerceAtMost(lastPageTop())
        repaint()
    }

    private fun pageUp() {
        topLine = (topLine - linesPerPage()).coerceAtLeast(0)
        repaint()
    }

    private fun scrollLines(delta: Int) {
        topLine = (topLine + delta).coerceIn(0, maxLine())
        repaint()
    }

    private fun scrollH(dx: Int) {
        left = (left + dx).coerceIn(0, maxLeft())
        repaint()
    }

    private fun toTop() {
        topLine = 0
        left = 0
        repaint()
    }

    private fun toEnd() {
        topLine = lastPageTop()
        repaint()
    }

    private fun bindKeys() {
        val inputMap = getInputMap(WHEN_FOCUSED)
        fun bind(name: String, keyStroke: KeyStroke, body: () -> Unit) {
            inputMap.put(keyStroke, name)
            actionMap.put(name, object : AbstractAction() {
                override fun actionPerformed(e: ActionEvent) = body()
            })
        }
        bind("pageDown", KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0)) { pageDown() }
        bind("pageUp", KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0)) { pageUp() }
        bind("spaceDown", KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0)) { pageDown() }
        bind("home", KeyStroke.getKeyStroke(KeyEvent.VK_HOME, InputEvent.CTRL_DOWN_MASK)) { toTop() }
        bind("end", KeyStroke.getKeyStroke(KeyEvent.VK_END, InputEvent.CTRL_DOWN_MASK)) { toEnd() }
        bind("lineDown", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0)) { scrollLines(1) }
        bind("lineUp", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0)) { scrollLines(-1) }
        bind("left", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0)) { scrollH(-charWidth() * 8) }
        bind("right", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0)) { scrollH(charWidth() * 8) }
        // Zoom with +, - and 0, so a long line fits in full screen without the mouse.
        for (plus in intArrayOf(KeyEvent.VK_EQUALS, KeyEvent.VK_PLUS, KeyEvent.VK_ADD)) {
            bind("zoomIn$plus", KeyStroke.getKeyStroke(plus, 0)) { requestSize(fontSize + 1) }
        }
        for (minus in intArrayOf(KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT)) {
            bind("zoomOut$minus", KeyStroke.getKeyStroke(minus, 0)) { requestSize(fontSize - 1) }
        }
        for (zero in intArrayOf(KeyEvent.VK_0, KeyEvent.VK_NUMPAD0)) {
            bind("resetZoom$zero", KeyStroke.getKeyStroke(zero, 0)) { left = 0; requestSize(DEFAULT_SIZE) }
        }
    }

    override fun getPreferredSize(): Dimension = Dimension(640, 480)

    override fun paintComponent(g: Graphics) {
        val g2 = g as Graphics2D
        g2.color = BACKGROUND
        g2.fillRect(0, 0, width, height)
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g2.font = font()
        g2.color = FOREGROUND
        val fontMetrics = g2.fontMetrics
        val lh = fontMetrics.height
        val perPage = linesPerPage()
        val x = padX - left
        for (row in 0 until perPage) {
            val index = topLine + row
            if (index >= lines.size) break
            val y = padY + row * lh + fontMetrics.ascent // whole lines only, aligned to the top
            g2.drawString(lines[index], x, y)
        }
    }

    companion object {
        const val MIN_SIZE = 8
        const val MAX_SIZE = 28
        const val DEFAULT_SIZE = 15

        private val BACKGROUND = Color(0xFFFFFF)
        private val FOREGROUND = Color(0x1E1E1E)

        /** IBM Plex Mono, bundled in the plugin (see fonts/OFL.txt). Falls back to an installed monospace. */
        private val BASE_FONT: Font = loadBundledFont() ?: Font(fallbackFamily(), Font.PLAIN, DEFAULT_SIZE)

        private fun loadBundledFont(): Font? = try {
            CleanTextView::class.java.getResourceAsStream("/fonts/IBMPlexMono-Regular.ttf")?.use { stream ->
                Font.createFont(Font.TRUETYPE_FONT, stream)
            }
        } catch (_: Exception) {
            null
        }

        private fun fallbackFamily(): String {
            val available = GraphicsEnvironment.getLocalGraphicsEnvironment().availableFontFamilyNames.toHashSet()
            return listOf("JetBrains Mono", "Consolas", "DejaVu Sans Mono", "Courier New")
                .firstOrNull { it in available } ?: Font.MONOSPACED
        }
    }
}
