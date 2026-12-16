package org.akanework.gramophone.ui.adapters

/**
 * Native modes preserve the provider's sequence (or its exact reverse).
 * Other modes keep virtual entries such as Recently Added above regular items,
 * independent of the selected sort direction.
 */
internal fun <T> MutableList<T>.orderForLibrary(
    type: Sorter.Type,
    comparator: Comparator<T>?,
    isPinned: (T) -> Boolean
) {
    when (type) {
        Sorter.Type.NativeOrder -> return
        Sorter.Type.NativeOrderDescending -> reverse()
        else -> sortWith { left, right ->
            val pinnedOrder = isPinned(right).compareTo(isPinned(left))
            if (pinnedOrder != 0) pinnedOrder else comparator?.compare(left, right) ?: 0
        }
    }
}
