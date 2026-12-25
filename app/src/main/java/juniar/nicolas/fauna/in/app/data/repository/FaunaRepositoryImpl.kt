package juniar.nicolas.fauna.`in`.app.data.repository

import juniar.nicolas.fauna.`in`.app.data.datasource.FaunaLocalDataSource
import juniar.nicolas.fauna.`in`.app.data.mapper.toDomain
import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import juniar.nicolas.fauna.`in`.app.domain.model.AnimalSortOrder
import juniar.nicolas.fauna.`in`.app.domain.model.ConservationStatus
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyNode
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomyRank
import juniar.nicolas.fauna.`in`.app.domain.model.TaxonomySelection
import juniar.nicolas.fauna.`in`.app.domain.repository.FaunaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FaunaRepositoryImpl(
    private val localDataSource: FaunaLocalDataSource,
) : FaunaRepository {

    override fun observeAllAnimals(): Flow<List<Animal>> =
        localDataSource.observeAnimals().map { dtos -> dtos.map { it.toDomain() } }

    override fun observeAnimalById(id: String): Flow<Animal?> =
        observeAllAnimals().map { animals -> animals.find { it.id == id } }

    override fun observeTaxonomyNodes(path: List<TaxonomySelection>): Flow<List<TaxonomyNode>> =
        observeAllAnimals().map { animals ->
            val effectivePath = path.ifEmpty {
                listOf(TaxonomySelection(TaxonomyRank.KINGDOM, "Animalia"))
            }
            val currentRank = effectivePath.last().rank
            val targetRank = currentRank.nextRank() ?: return@map emptyList()
            val nextChildRank = targetRank.nextRank()

            animals
                .filter { it.taxonomy.matches(effectivePath) }
                .groupBy { it.taxonomy.valueOf(targetRank) }
                .map { (groupName, members) ->
                    val representative = members.first()
                    val childGroupCount = if (nextChildRank != null) {
                        members.map { it.taxonomy.valueOf(nextChildRank) }.distinct().size
                    } else {
                        0
                    }

                    TaxonomyNode(
                        rank = targetRank,
                        name = groupName,
                        subtitle = taxonSubtitle(targetRank, groupName),
                        speciesCount = members.size,
                        childGroupCount = childGroupCount,
                        accentHex = taxonAccent(targetRank, groupName, representative.accentHex),
                        categoryIconKey = representative.iconKey,
                        sampleCommonNames = members.take(3).map { it.commonName },
                    )
                }
                .sortedWith(
                    compareByDescending<TaxonomyNode> { it.speciesCount }
                        .thenBy { it.name },
                )
        }

    override fun observeAnimalsByTaxonomy(path: List<TaxonomySelection>): Flow<List<Animal>> =
        observeAllAnimals().map { animals ->
            animals
                .filter { it.taxonomy.matches(path) }
                .sortedBy { it.commonName }
        }

    override fun observeFilteredAnimals(
        query: String,
        taxonomyFilter: TaxonomySelection?,
        statusFilter: ConservationStatus?,
        onlyIndonesianEndemic: Boolean,
        sortOrder: AnimalSortOrder,
    ): Flow<List<Animal>> = observeAllAnimals().map { animals ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = animals.filter { animal ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                animal.commonName.lowercase().contains(normalizedQuery) ||
                animal.scientificName.lowercase().contains(normalizedQuery) ||
                animal.region.lowercase().contains(normalizedQuery) ||
                animal.habitat.lowercase().contains(normalizedQuery) ||
                animal.taxonomy.phylum.lowercase().contains(normalizedQuery) ||
                animal.taxonomy.animalClass.lowercase().contains(normalizedQuery) ||
                animal.taxonomy.order.lowercase().contains(normalizedQuery) ||
                animal.taxonomy.family.lowercase().contains(normalizedQuery) ||
                animal.taxonomy.genus.lowercase().contains(normalizedQuery)

            val matchesTaxonomy = taxonomyFilter == null ||
                animal.taxonomy.valueOf(taxonomyFilter.rank).equals(taxonomyFilter.name, ignoreCase = true)

            val matchesStatus = statusFilter == null || animal.conservationStatus == statusFilter
            val matchesEndemic = !onlyIndonesianEndemic || animal.isIndonesianEndemic

            matchesQuery && matchesTaxonomy && matchesStatus && matchesEndemic
        }

        when (sortOrder) {
            AnimalSortOrder.NAME_ASC -> filtered.sortedBy { it.commonName }
            AnimalSortOrder.TAXONOMY -> filtered.sortedWith(
                compareBy(
                    { it.taxonomy.phylum },
                    { it.taxonomy.animalClass },
                    { it.taxonomy.order },
                    { it.taxonomy.family },
                    { it.scientificName },
                ),
            )
            AnimalSortOrder.CONSERVATION_DESC -> filtered.sortedWith(
                compareByDescending<Animal> { it.conservationStatus.severity }
                    .thenBy { it.commonName },
            )
        }
    }

    override fun observeRelatedAnimals(animal: Animal, limit: Int): Flow<List<Animal>> =
        observeAllAnimals().map { animals ->
            animals
                .filter { it.id != animal.id }
                .sortedWith(
                    compareByDescending<Animal> { candidate ->
                        when {
                            candidate.taxonomy.genus == animal.taxonomy.genus -> 4
                            candidate.taxonomy.family == animal.taxonomy.family -> 3
                            candidate.taxonomy.order == animal.taxonomy.order -> 2
                            candidate.taxonomy.animalClass == animal.taxonomy.animalClass -> 1
                            else -> 0
                        }
                    }.thenBy { it.commonName },
                )
                .filter { candidate ->
                    candidate.taxonomy.animalClass == animal.taxonomy.animalClass ||
                        candidate.taxonomy.phylum == animal.taxonomy.phylum
                }
                .take(limit)
        }

    private fun taxonSubtitle(rank: TaxonomyRank, name: String): String = when (rank) {
        TaxonomyRank.PHYLUM -> phylumSubtitles[name] ?: "Major phylum within Animalia"
        TaxonomyRank.CLASS -> classSubtitles[name] ?: "Taxonomic class"
        TaxonomyRank.ORDER -> orderSubtitles[name] ?: "Order within taxonomic hierarchy"
        TaxonomyRank.FAMILY -> "Family $name"
        TaxonomyRank.GENUS -> "Genus $name"
        TaxonomyRank.SPECIES -> "Species"
        TaxonomyRank.KINGDOM -> "Multicellular animal kingdom"
    }

    private fun taxonAccent(rank: TaxonomyRank, name: String, fallback: Long): Long = when (rank) {
        TaxonomyRank.PHYLUM -> when (name) {
            "Chordata" -> 0xFF1B4D3E
            "Arthropoda" -> 0xFFB86B1D
            "Mollusca" -> 0xFF2B5B84
            "Cnidaria" -> 0xFF5D5C99
            "Echinodermata" -> 0xFF7E4A6B
            "Porifera" -> 0xFF9C545E
            "Annelida" -> 0xFF8C4238
            "Ctenophora" -> 0xFF3E9EB8
            "Platyhelminthes" -> 0xFFB84C82
            else -> fallback
        }
        else -> fallback
    }

    private companion object {
        val phylumSubtitles = mapOf(
            "Chordata" to "Animals with a notochord or backbone",
            "Arthropoda" to "Segmented bodies & jointed exoskeletons",
            "Mollusca" to "Soft-bodied marine, freshwater & land fauna",
            "Cnidaria" to "Stinging cells & radial symmetry",
            "Echinodermata" to "Spiny-skinned marine invertebrates",
            "Porifera" to "Pore-bearing filter-feeding sponges",
            "Annelida" to "Segmented worms from reefs to ocean vents",
            "Ctenophora" to "Bioluminescent rainbow comb jellies",
            "Platyhelminthes" to "Delicate patterned marine flatworms",
        )

        val classSubtitles = mapOf(
            "Mammalia" to "Warm-blooded vertebrates that nurse young",
            "Aves" to "Feathered, winged egg-laying vertebrates",
            "Reptilia" to "Scaled ectothermic land & marine reptiles",
            "Amphibia" to "Dual-life vertebrates of water and land",
            "Chondrichthyes" to "Cartilaginous sharks & rays",
            "Actinopterygii" to "Ray-finned bony fishes",
            "Sarcopterygii" to "Ancient lobe-finned fishes",
            "Insecta" to "Six-legged terrestrial & flying arthropods",
            "Arachnida" to "Eight-legged spiders & scorpions",
            "Malacostraca" to "Crabs, lobsters & mantis shrimps",
            "Merostomata" to "Ancient armored horseshoe crabs",
            "Chilopoda" to "Swift venomous predatory centipedes",
            "Cephalopoda" to "Intelligent octopuses, squids & nautiluses",
            "Gastropoda" to "Slugs, nudibranchs & snails",
            "Bivalvia" to "Two-shelled filter-feeding clams",
            "Scyphozoa" to "True bell-shaped swimming jellyfish",
            "Cubozoa" to "Agile cube-shaped box jellyfish",
            "Hydrozoa" to "Colonial siphonophores & hydroids",
            "Anthozoa" to "Reef-building corals & sea anemones",
            "Asteroidea" to "Star-shaped marine sea stars",
            "Echinoidea" to "Spiny spherical sea urchins",
            "Holothuroidea" to "Seafloor-cleaning sea cucumbers",
            "Demospongiae" to "Structural reef sponges",
            "Hexactinellida" to "Deep-sea silica glass sponges",
            "Polychaeta" to "Bristled marine tube & reef worms",
            "Diplopoda" to "Multi-legged forest millipedes",
            "Crinoidea" to "Swimming & perched feather stars",
            "Tentaculata" to "Rainbow-pulsing comb jellies",
            "Rhabditophora" to "Ornate coral-reef flatworms",
        )

        val orderSubtitles = mapOf(
            "Carnivora" to "Fanged predatory mammals",
            "Primates" to "Large-brained arboreal & social mammals",
            "Artiodactyla" to "Even-toed ungulates & cetaceans",
            "Perissodactyla" to "Odd-toed hoofed mammals",
            "Proboscidea" to "Trunked & tusked elephants",
            "Sirenia" to "Herbivorous marine dugongs & manatees",
            "Monotremata" to "Egg-laying mammals",
            "Diprotodontia" to "Marsupials including koalas & kangaroos",
            "Pilosa" to "Sloths & anteaters",
            "Pholidota" to "Keratin-scaled pangolins",
            "Rodentia" to "Gnawing mammals with growing incisors",
            "Chiroptera" to "True powered-flight bats",
            "Passeriformes" to "Perching & songbirds",
            "Accipitriformes" to "Diurnal birds of prey",
            "Falconiformes" to "High-speed falcons",
            "Strigiformes" to "Silent-flying owls",
            "Psittaciformes" to "Intelligent curved-bill parrots",
            "Sphenisciformes" to "Flightless diving penguins",
            "Phoenicopteriformes" to "Filter-feeding flamingos",
            "Pelecaniformes" to "Large wading waterbirds",
            "Bucerotiformes" to "Casqued hornbills",
            "Trogoniformes" to "Iridescent forest trogons & quetzals",
            "Apodiformes" to "Hovering hummingbirds & swifts",
            "Anseriformes" to "Waterfowl, ducks & geese",
            "Casuariiformes" to "Large flightless cassowaries & emus",
            "Procellariiformes" to "Ocean-soaring albatrosses & petrels",
            "Piciformes" to "Woodpeckers & toucans",
            "Galliformes" to "Megapodes & ground gamebirds",
            "Squamata" to "Scaled lizards & snakes",
            "Testudines" to "Shelled turtles & tortoises",
            "Crocodilia" to "Armored semi-aquatic crocodilians",
            "Rhynchocephalia" to "Ancient tuatara lineage",
            "Anura" to "Tailless leaping frogs & toads",
            "Urodela" to "Tailed salamanders & newts",
            "Gymnophiona" to "Legless burrowing caecilians",
            "Orectolobiformes" to "Carpet & whale sharks",
            "Lamniformes" to "Mackerel sharks",
            "Carcharhiniformes" to "Ground & hammerhead sharks",
            "Myliobatiformes" to "Stingrays & manta rays",
            "Labriformes" to "Colorful reef wrasses",
            "Ovalentaria" to "Damselfishes & clownfishes",
            "Callionymiformes" to "Dragonets",
            "Syngnathiformes" to "Seahorses & seadragons",
            "Tetraodontiformes" to "Ocean sunfish & puffers",
            "Osteoglossiformes" to "Ancient bony-tongued fishes",
            "Scombriformes" to "Tunas & mackerels",
            "Lophiiformes" to "Lure-bearing anglerfishes",
            "Gymnotiformes" to "Electric knifefishes",
            "Anabantiformes" to "Air-breathing labyrinth fishes",
            "Coelacanthiformes" to "Living-fossil coelacanths",
            "Ceratodontiformes" to "Lungfishes",
            "Lepidoptera" to "Butterflies & moths",
            "Hymenoptera" to "Bees, ants & wasps",
            "Mantodea" to "Ambush praying mantises",
            "Coleoptera" to "Armored beetles",
            "Odonata" to "Dragonflies & damselflies",
            "Araneae" to "Silk-spinning spiders",
            "Scorpiones" to "Pincered venomous scorpions",
            "Stomatopoda" to "Mantis shrimps",
            "Decapoda" to "Ten-legged crabs & lobsters",
            "Xiphosura" to "Horseshoe crabs",
            "Scolopendromorpha" to "Giant tropical centipedes",
            "Octopoda" to "Eight-armed octopuses",
            "Oegopsida" to "Open-ocean & deep-sea squids",
            "Nautilida" to "Chambered nautiluses",
            "Sepiida" to "Cuttlefishes",
            "Nudibranchia" to "Shell-less sea slugs",
            "Cardiida" to "Giant & cockle clams",
            "Semaeostomeae" to "Frilled true jellyfish",
            "Chirodropida" to "Box jellyfish",
            "Siphonophorae" to "Colonial drifting siphonophores",
            "Scleractinia" to "Reef-building stony corals",
            "Actiniaria" to "Sea anemones",
            "Valvatida" to "Reef sea stars",
            "Camarodonta" to "Regular sea urchins",
            "Holothuriida" to "Sea cucumbers",
            "Haplosclerida" to "Barrel & tube sponges",
            "Lyssacinosida" to "Silica glass lattice sponges",
            "Sabellida" to "Feather & hydrothermal tube worms",
            "Cingulata" to "Armored armadillos",
            "Coraciiformes" to "Kingfishers & bee-eaters",
            "Struthioniformes" to "Towering flightless ostriches",
            "Charadriiformes" to "Seabirds, puffins & shorebirds",
            "Acanthuriformes" to "Surgeonfishes & tangs",
            "Scorpaeniformes" to "Lionfishes & scorpionfishes",
            "Istiophoriformes" to "Swordfish, sailfish & barracudas",
            "Lampriformes" to "Deep-sea oarfish & opahs",
            "Anguilliformes" to "Moray & true eels",
            "Rhinopristiformes" to "Sawfishes & guitarfishes",
            "Orthoptera" to "Crickets, wētā & grasshoppers",
            "Thelyphonida" to "Vinegaroons & whip scorpions",
            "Isopoda" to "Giant & armored isopods",
            "Sphaerotheriida" to "Giant pill millipedes",
            "Vampyromorphida" to "Deep-sea vampire squids",
            "Pteropoda" to "Swimming sea angels & butterflies",
            "Littorinimorpha" to "Conches & giant tritons",
            "Anthoathecata" to "Immortal & colonial hydroids",
            "Comatulida" to "Feather stars",
            "Lobata" to "Lobed bioluminescent comb jellies",
            "Polycladida" to "Colorful marine flatworms",
        )
    }
}
