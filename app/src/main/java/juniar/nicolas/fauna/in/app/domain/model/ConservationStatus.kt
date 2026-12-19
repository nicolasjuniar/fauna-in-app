package juniar.nicolas.fauna.`in`.app.domain.model

enum class ConservationStatus(
    val code: String,
    val label: String,
    val description: String,
    val severity: Int,
    val isThreatened: Boolean,
) {
    LEAST_CONCERN(
        code = "LC",
        label = "Least Concern",
        description = "Population is relatively stable and does not currently face a high risk of extinction.",
        severity = 0,
        isThreatened = false,
    ),
    NEAR_THREATENED(
        code = "NT",
        label = "Near Threatened",
        description = "Likely to qualify for a threatened category in the near future if habitat pressures continue.",
        severity = 1,
        isThreatened = false,
    ),
    VULNERABLE(
        code = "VU",
        label = "Vulnerable",
        description = "Faces a high risk of extinction in the wild.",
        severity = 2,
        isThreatened = true,
    ),
    ENDANGERED(
        code = "EN",
        label = "Endangered",
        description = "Faces a very high risk of extinction in the wild.",
        severity = 3,
        isThreatened = true,
    ),
    CRITICALLY_ENDANGERED(
        code = "CR",
        label = "Critically Endangered",
        description = "Faces an extremely high risk of extinction in the wild and requires urgent conservation.",
        severity = 4,
        isThreatened = true,
    ),
}
