package com.example.model

enum class FileLanguage(val badge: String) {
    HTML("HTML"),
    CSS("CSS"),
    JS("JS")
}

data class CodeFile(
    val id: String,
    val fileName: String,
    val assetPath: String,
    val language: FileLanguage,
    val roleDescription: String,
    val content: String,
) {
    val lineCount: Int
        get() = if (content.isEmpty()) 0 else content.count { it == '\n' } + 1

    val formattedSize: String
        get() {
            val bytes = content.toByteArray(Charsets.UTF_8).size
            return if (bytes >= 1024) {
                String.format("%.1f KB", bytes / 1024.0)
            } else {
                "$bytes B"
            }
        }
}
