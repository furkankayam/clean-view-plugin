package io.github.furkankayam.cleanview

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import javax.swing.JButton
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel

class CleanViewToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val view = CleanTextView()
        CleanViewService.register(project, view)
        view.onSizeRequest = { CleanViewSettings.setSize(it) }
        CleanViewSettings.registerView(view) // brings it to the shared size at once

        val loadFile = JButton("Load active file")
        val loadClip = JButton("Load from clipboard")
        val sizeSpinner = JSpinner(
            SpinnerNumberModel(CleanViewSettings.size, CleanTextView.MIN_SIZE, CleanTextView.MAX_SIZE, 1)
        )

        loadFile.addActionListener {
            val editor = FileEditorManager.getInstance(project).selectedTextEditor
            view.load(editor?.document?.text ?: "// No file is open.")
            view.requestFocusInWindow()
        }
        loadClip.addActionListener {
            view.load(CleanViewService.clipboardText().ifEmpty { "// The clipboard is empty." })
            view.requestFocusInWindow()
        }
        // The spinner drives the shared size; the shared size drives the spinner back (e.g. after a zoom key).
        sizeSpinner.addChangeListener { CleanViewSettings.setSize(sizeSpinner.value as Int) }
        val sizeListener: (Int) -> Unit = { size -> if (sizeSpinner.value != size) sizeSpinner.value = size }
        CleanViewSettings.addListener(sizeListener)

        val toolbar = JPanel()
        toolbar.add(loadFile)
        toolbar.add(loadClip)
        toolbar.add(JLabel("Size:"))
        toolbar.add(sizeSpinner)

        val panel = JPanel(BorderLayout())
        panel.add(toolbar, BorderLayout.NORTH)
        panel.add(view, BorderLayout.CENTER) // the view scrolls itself, so no scroll pane

        val content = ContentFactory.getInstance().createContent(panel, "", false)
        Disposer.register(content) {
            CleanViewSettings.removeListener(sizeListener)
            CleanViewSettings.unregisterView(view)
        }
        toolWindow.contentManager.addContent(content)
    }
}
