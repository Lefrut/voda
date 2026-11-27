package com.m.vodovoz.feature.product_catalog.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchScope
import androidx.compose.foundation.lazy.grid.LazyGridPrefetchStrategy
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.layout.LazyLayoutPrefetchState.PrefetchHandle
import androidx.compose.foundation.lazy.layout.NestedPrefetchScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

private const val ProductRowsToPrefetch = 3

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun rememberProductCatalogGridState(prefetchProductRows: Boolean): LazyGridState {
    val prefetchRows by rememberUpdatedState(prefetchProductRows)
    val strategy = remember { ProductCatalogPrefetchStrategy { prefetchRows } }
    DisposableEffect(strategy, prefetchProductRows) {
        onDispose { strategy.reset() }
    }
    return rememberLazyGridState(prefetchStrategy = strategy)
}

@OptIn(ExperimentalFoundationApi::class)
private class ProductCatalogPrefetchStrategy(
    private val prefetchProductRows: () -> Boolean,
) : LazyGridPrefetchStrategy {

    private val defaultStrategy = LazyGridPrefetchStrategy()
    private val scheduledRows = mutableMapOf<Int, List<PrefetchHandle>>()
    private var scrollDirection = 1

    override fun LazyGridPrefetchScope.onVisibleItemsUpdated(layoutInfo: LazyGridLayoutInfo) {
        if (prefetchProductRows()) {
            updatePrefetchedRows(layoutInfo)
        } else {
            with(defaultStrategy) { onVisibleItemsUpdated(layoutInfo) }
        }
    }

    override fun LazyGridPrefetchScope.onScroll(delta: Float, layoutInfo: LazyGridLayoutInfo) {
        if (!prefetchProductRows()) {
            with(defaultStrategy) { onScroll(delta, layoutInfo) }
        } else if (delta != 0f) {
            val direction = if (delta < 0f) 1 else -1
            if (direction != scrollDirection) {
                scrollDirection = direction
                updatePrefetchedRows(layoutInfo)
            }
        }
    }

    override fun NestedPrefetchScope.onNestedPrefetch(firstVisibleItemIndex: Int) {
        with(defaultStrategy) { onNestedPrefetch(firstVisibleItemIndex) }
    }

    fun reset() {
        scheduledRows.values.forEach { handles -> handles.forEach { it.cancel() } }
        scheduledRows.clear()
        scrollDirection = 1
    }

    private fun LazyGridPrefetchScope.updatePrefetchedRows(layoutInfo: LazyGridLayoutInfo) {
        val visibleItems = layoutInfo.visibleItemsInfo
        val itemsFromEdge = if (scrollDirection > 0) visibleItems.asReversed() else visibleItems
        val edgeRow = itemsFromEdge.firstOrNull { it.row != LazyGridItemInfo.UnknownRow }?.row
        val rows = if (edgeRow == null) emptyList() else (1..ProductRowsToPrefetch)
            .map { edgeRow + it * scrollDirection }
            .filter { it >= 0 }

        updateScheduledRows(rows)
    }

    private fun LazyGridPrefetchScope.updateScheduledRows(rows: List<Int>) {
        for (row in scheduledRows.keys - rows.toSet()) {
            scheduledRows.remove(row)?.forEach { it.cancel() }
        }

        for (row in rows) {
            if (row in scheduledRows) continue
            val handles = scheduleLinePrefetch(row)
            if (handles.isEmpty()) break
            scheduledRows[row] = handles
        }
    }
}
