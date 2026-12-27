package io.github.furkankayam.cleanview

import com.intellij.ide.util.PropertiesComponent
import java.util.Collections
import java.util.WeakHashMap

/**
 * The one font size, shared by every Clean View (side panels and the full-screen reader) and
 * remembered between sessions. Change it anywhere — the spinner, zoom keys or Ctrl+wheel — and
 * every open view updates and the next one opens at the same size.
 */
object CleanViewSettings {
    private const val KEY = "io.github.furkankayam.cleanview.fontSize"

    private val views: MutableSet<CleanTextView> =
        Collections.newSetFromMap(WeakHashMap<CleanTextView, Boolean>())
    private val listeners = mutableListOf<(Int) -> Unit>()

    var size: Int = PropertiesComponent.getInstance().getInt(KEY, CleanTextView.DEFAULT_SIZE)
        .coerceIn(CleanTextView.MIN_SIZE, CleanTextView.MAX_SIZE)
        private set

    fun setSize(value: Int) {
        val wanted = value.coerceIn(CleanTextView.MIN_SIZE, CleanTextView.MAX_SIZE)
        if (wanted == size) return
        size = wanted
        PropertiesComponent.getInstance().setValue(KEY, wanted, CleanTextView.DEFAULT_SIZE)
        views.forEach { it.applyFontSize(wanted) }
        listeners.toList().forEach { it(wanted) }
    }

    /** Adds a view and brings it to the shared size at once. */
    fun registerView(view: CleanTextView) {
        views.add(view)
        view.applyFontSize(size)
    }

    fun unregisterView(view: CleanTextView) {
        views.remove(view)
    }

    fun addListener(listener: (Int) -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: (Int) -> Unit) {
        listeners.remove(listener)
    }
}
