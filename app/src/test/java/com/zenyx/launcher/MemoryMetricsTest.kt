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

    @Test
    fun calculatesDeviceRamUsagePercent() {
        assertEquals(75, MemoryMetrics.usagePercent(1024L, 256L))
    }

    @Test
    fun clampsAvailableMemoryToValidRange() {
        assertEquals(100, MemoryMetrics.usagePercent(1024L, -1L))
        assertEquals(0, MemoryMetrics.usagePercent(1024L, 2048L))
    }

    @Test
    fun returnsZeroPercentWhenTotalMemoryIsNotPositive() {
        assertEquals(0, MemoryMetrics.usagePercent(0L, 0L))
        assertEquals(0, MemoryMetrics.usagePercent(-1L, 0L))
    }
}
