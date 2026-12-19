package juniar.nicolas.fauna.`in`.app.data.mapper

import juniar.nicolas.fauna.`in`.app.data.dto.AnimalDto
import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyInfo

fun AnimalDto.toDomain(): Animal = Animal(
    id = id,
    commonName = commonName,
    scientificName = scientificName,
    taxonomy = TaxonomyInfo(
        kingdom = kingdom,
        phylum = phylum,
        animalClass = animalClass,
        order = order,
        family = family,
        genus = genus,
        species = species,
    ),
    conservationStatus = ConservationStatus.entries
        .firstOrNull { it.code.equals(conservationCode, ignoreCase = true) }
        ?: ConservationStatus.LEAST_CONCERN,
    habitat = habitat,
    diet = diet,
    lifespan = lifespan,
    averageWeight = averageWeight,
    region = region,
    isIndonesianEndemic = isIndonesianEndemic,
    summary = summary,
    description = description,
    funFacts = funFacts,
    accentHex = accentHex,
    iconKey = iconKey,
)
