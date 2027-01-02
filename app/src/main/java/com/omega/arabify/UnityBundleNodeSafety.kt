package com.omega.arabify

/**
 * Validates UnityFS node paths and byte ranges before any filesystem extraction.
 * This is deliberately lexical: callers must still resolve the destination under
 * a private staging root and verify its canonical path before creating a file.
 */
internal object UnityBundleNodeSafety {
    fun safeRelativePath(rawPath: String): String? {
        if (rawPath.isBlank() || rawPath.length > 4096 || '\u0000' in rawPath) return null
        val normalized = rawPath.replace('\\', '/')
        if (normalized.startsWith('/') || normalized.startsWith("//")) return null
        if (Regex("^[A-Za-z]:").containsMatchIn(normalized)) return null
        if (normalized.startsWith("\\\\") || normalized.contains("://")) return null

        val segments = normalized.split('/')
        if (segments.isEmpty() || segments.any { it.isEmpty() || it == "." || it == ".." }) return null
        if (segments.any { segment ->
                segment.any { it.code < 0x20 } ||
                    segment.endsWith('.') || segment.endsWith(' ') ||
                    segment.any { it in charArrayOf('<', '>', ':', '"', '|', '?', '*') }
            }
        ) return null
        return segments.joinToString("/")
    }

    fun validateNodeLayout(nodes: List<UnityBundleNode>, totalUncompressedBytes: Long): Boolean {
        if (totalUncompressedBytes < 0L) return false
        val seenPaths = HashSet<String>()
        val filePaths = HashSet<String>()
        val directoryPaths = HashSet<String>()
        val ranges = ArrayList<Pair<Long, Long>>(nodes.size)
        for (node in nodes) {
            if (node.offset < 0L || node.size < 0L ||
                node.offset > totalUncompressedBytes ||
                node.size > totalUncompressedBytes - node.offset
            ) return false
            val path = safeRelativePath(node.path) ?: return false
            // Filesystems differ in how they treat canonically equivalent Unicode
            // names (notably NFC vs NFD). Detect collisions using NFC + locale-
            // independent case folding, while preserving the original node path
            // for the UnityFS directory table and report.
            val normalizedPath = java.text.Normalizer.normalize(
                path,
                java.text.Normalizer.Form.NFC
            ).lowercase(java.util.Locale.ROOT)
            if (!seenPaths.add(normalizedPath)) return false

            // A UnityFS node is a file, never a directory. Reject both
            // parent-before-child and child-before-parent conflicts here,
            // before the extractor creates any staging directories or files.
            if (directoryPaths.contains(normalizedPath)) return false
            var ancestor = ""
            val segments = normalizedPath.split('/')
            for (segment in segments.dropLast(1)) {
                ancestor = if (ancestor.isEmpty()) segment else "$ancestor/$segment"
                if (filePaths.contains(ancestor)) return false
                directoryPaths.add(ancestor)
            }
            filePaths.add(normalizedPath)
            if (node.size > 0L) ranges += node.offset to (node.offset + node.size)
        }
        ranges.sortBy { it.first }
        for (index in 1 until ranges.size) {
            if (ranges[index].first < ranges[index - 1].second) return false
        }
        return true
    }
}
