package io.github.furkankayam.cleanview

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager
import java.awt.BorderLayout
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.event.ActionEvent
import java.awt.event.KeyEvent
import javax.swing.AbstractAction
import javax.swing.JComponent
import javax.swing.JFrame
import javax.swing.JPanel
import javax.swing.KeyStroke

/** Opens the side panel and the full-screen reader, and loads text into them. */
object CleanViewService {
    private val sidePanels = HashMap<Project, CleanTextView>()
    private val fullScreens = HashMap<Project, FullScreenReader>()

    private const val TOOL_WINDOW_ID = "Clean View"

    fun register(project: Project, view: CleanTextView) {
        sidePanels[project] = view
    }

    fun clipboardText(): String = try {
        val contents = CopyPasteManager.getInstance().contents
        if (contents != null && contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            contents.getTransferData(DataFlavor.stringFlavor) as? String ?: ""
        } else {
            ""
        }
    } catch (_: Exception) {
        ""
    }

    private fun sourceText(project: Project, fromClipboard: Boolean): String =
        if (fromClipboard) {
            clipboardText()
        } else {
            FileEditorManager.getInstance(project).selectedTextEditor?.document?.text ?: ""
        }

    private fun fallback(fromClipboard: Boolean) =
        if (fromClipboard) "// The clipboard is empty." else "// No file is open."

    /** Brings the side panel to the front, loads the text, scrolls to the top and focuses it. */
    fun loadIntoSidePanel(project: Project, fromClipboard: Boolean) {
        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(TOOL_WINDOW_ID) ?: return
        toolWindow.activate({
            val view = sidePanels[project] ?: return@activate
            view.load(sourceText(project, fromClipboard).ifEmpty { fallback(fromClipboard) })
            view.requestFocusInWindow()
        }, true)
    }

    /** Opens the side panel on the active file, or hides it if it is already showing. */
    fun toggleSidePanel(project: Project) {
        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(TOOL_WINDOW_ID) ?: return
        if (toolWindow.isVisible) {
            toolWindow.hide(null)
        } else {
            loadIntoSidePanel(project, fromClipboard = false)
        }
    }

    /** Opens the full-screen reader on the active file, or closes it if already open. */
    fun toggleFullScreen(project: Project) {
        fullScreens.remove(project)?.let {
            it.close()
            return
        }
        val reader = FullScreenReader { fullScreens.remove(project) }
        fullScreens[project] = reader
        reader.show(sourceText(project, fromClipboard = false).ifEmpty { fallback(false) })
    }
}

/** A borderless window that fills the screen with the clean reader and nothing else. */
class FullScreenReader(private val onClose: () -> Unit) {
    val view = CleanTextView()
    private val frame = JFrame()

    init {
        view.onSizeRequest = { CleanViewSettings.setSize(it) }
        CleanViewSettings.registerView(view)
        frame.isUndecorated = true
        frame.contentPane = JPanel(BorderLayout()).apply { add(view, BorderLayout.CENTER) }
        val screen = Toolkit.getDefaultToolkit().screenSize
        frame.setBounds(0, 0, screen.width, screen.height)
        view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close")
        view.actionMap.put("close", object : AbstractAction() {
            override fun actionPerformed(e: ActionEvent) = close()
        })
    }

    fun show(text: String) {
        view.load(text)
        frame.isVisible = true
        frame.toFront()
        view.requestFocusInWindow()
    }

    fun close() {
        CleanViewSettings.unregisterView(view)
        frame.isVisible = false
        frame.dispose()
        onClose()
    }
}

class LoadActiveFileAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        e.project?.let { CleanViewService.toggleSidePanel(it) }
    }
}

class LoadClipboardAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        e.project?.let { CleanViewService.loadIntoSidePanel(it, fromClipboard = true) }
    }
}

class ToggleFullScreenAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        e.project?.let { CleanViewService.toggleFullScreen(it) }
    }
}
