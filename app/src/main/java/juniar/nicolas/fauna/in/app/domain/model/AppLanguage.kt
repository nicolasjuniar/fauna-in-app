package juniar.nicolas.fauna.`in`.app.domain.model

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val badgeCode: String,
) {
    ENGLISH(
        code = "en",
        nativeName = "English",
        badgeCode = "EN",
    ),
    INDONESIAN(
        code = "id",
        nativeName = "Bahasa Indonesia",
        badgeCode = "ID",
    ),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}
