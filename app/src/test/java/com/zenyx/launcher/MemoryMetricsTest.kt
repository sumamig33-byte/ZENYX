package com.zenyx.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryMetricsTest {
    @Test
    fun formatsWholeMebibytes() {
        assertEquals("256 MB", MemoryMetrics.formatMegabytes(256L * 1024L * 1024L))
    }

    @Test
    fun roundsToNearestMebibyte() {
        assertEquals("2 MB", MemoryMetrics.formatMegabytes(1536L * 1024L))
    }

    @Test
    fun calculatesUsedHeap() {
        assertEquals(64L * 1024L * 1024L, MemoryMetrics.usedHeapBytes(128L * 1024L * 1024L, 64L * 1024L * 1024L))
    }

    @Test
    fun neverReturnsNegativeUsedHeap() {
        assertEquals(0L, MemoryMetrics.usedHeapBytes(32L, 64L))
    }
}
