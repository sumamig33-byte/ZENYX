package com.zenyx.launcher

import kotlin.math.roundToInt

internal object MemoryMetrics {
    private const val BYTES_PER_MIB = 1024.0 * 1024.0

    fun formatMegabytes(bytes: Long): String =
        "${(bytes / BYTES_PER_MIB).roundToInt()} MB"

    fun usedHeapBytes(totalBytes: Long, freeBytes: Long): Long =
        (totalBytes - freeBytes).coerceAtLeast(0L)
}
