package juniar.nicolas.fauna.`in`.app.presentation.components.sprite

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import juniar.nicolas.fauna.`in`.app.domain.model.Animal
import kotlin.math.floor

object SpriteResolver {
    private val allMatrices: Map<String, List<String>> by lazy {
        SpriteTemplatesMammals.matrices +
            SpriteTemplatesBirdsReptiles.matrices +
            SpriteTemplatesInvertebrates.matrices
    }

    fun availableTemplates(): Set<String> = allMatrices.keys

    fun resolveTemplateKey(animal: Animal): String {
        val id = animal.id.lowercase()
        val name = animal.commonName.lowercase()
        val family = animal.taxonomy.family.lowercase()
        val order = animal.taxonomy.order.lowercase()
        val animalClass = animal.taxonomy.animalClass.lowercase()

        return when {
            // Exact distinctive species / archetypes
            "lion" in id && "sea" !in id -> "lion"
            "tiger" in id || "leopard" in id || "jaguar" in id || "cheetah" in id ||
                "panther" in id || "caracal" in id || "ocelot" in id || "lynx" in id ||
                "puma" in id || "cougar" in id || "serval" in id || "tiger" in name -> "cat"
            "wolf" in id || "dhole" in id || "jackal" in id || "hyena" in id -> "wolf"
            "fox" in id || "coyote" in id || "fennec" in id -> "fox"
            "panda" in id && "red" !in id -> "panda"
            "red-panda" in id -> "fox"
            "bear" in id || "wolverine" in id || "badger" in id -> "bear"
            "otter" in id || "binturong" in id || "meerkat" in id || "weasel" in id ||
                "mink" in id || "ferret" in id || "stoat" in id || "civet" in id -> "wolf"
            "tarsier" in id || "loris" in id || "bushbaby" in id -> "tarsier"
            "lemur" in id || "aye-aye" in id -> "lemur"
            "orangutan" in id || "gorilla" in id || "chimp" in id || "bonobo" in id ||
                "gibbon" in id || "macaque" in id || "mandrill" in id || "monkey" in id ||
                "baboon" in id || "capuchin" in id || "marmoset" in id || "tamarin" in id -> "ape"
            "orca" in id -> "orca"
            "narwhal" in id -> "narwhal"
            "dolphin" in id || "porpoise" in id || "beluga" in id -> "dolphin"
            "whale" in id || "dugong" in id || "manatee" in id || "walrus" in id || "seal" in id -> "whale"
            "giraffe" in id || "okapi" in id -> "giraffe"
            "elephant" in id || "mammoth" in id -> "elephant"
            "rhino" in id -> "rhino"
            "hippo" in id -> "hippo"
            "anoa" in id || "buffalo" in id || "bison" in id || "yak" in id || "ox" in id ||
                "gaur" in id || "ibex" in id || "goat" in id || "antelope" in id || "oryx" in id -> "buffalo"
            "zebra" in id || "horse" in id || "tapir" in id || "deer" in id || "moose" in id ||
                "elk" in id || "reindeer" in id || "gazelle" in id || "impala" in id || "alpaca" in id || "llama" in id -> "horse"
            "babirusa" in id || "boar" in id || "pig" in id || "warthog" in id || "peccary" in id -> "boar"
            "kangaroo" in id || "wallaby" in id || "quokka" in id -> "kangaroo"
            "koala" in id || "wombat" in id -> "koala"
            "sloth" in id -> "sloth"
            "pangolin" in id || "armadillo" in id || "echidna" in id || "hedgehog" in id -> "pangolin"
            "platypus" in id || "anteater" in id -> "platypus"
            "capybara" in id || "beaver" in id || "squirrel" in id || "chinchilla" in id ||
                "hamster" in id || "marmot" in id || "porcupine" in id -> "capybara"
            "bat" in id || "flying-fox" in id || "flying" in name -> "bat"

            // Birds
            "penguin" in id -> "penguin"
            "flamingo" in id -> "flamingo"
            "toucan" in id || "hornbill" in id || "puffin" in id -> "toucan"
            "hummingbird" in id || "kingfisher" in id || "bee-eater" in id -> "hummingbird"
            "owl" in id -> "owl"
            "cockatoo" in id || "hoopoe" in id -> "cockatoo"
            "macaw" in id || "parrot" in id || "kakapo" in id || "keas" in id || "kea" in id || "lorikeet" in id -> "parrot"
            "bird-of-paradise" in id || "peafowl" in id || "peacock" in id || "lyrebird" in id || "quetzal" in id -> "bird_paradise"
            "duck" in id || "swan" in id || "goose" in id || "loons" in id -> "duck"
            "eagle" in id || "hawk" in id || "falcon" in id || "vulture" in id || "condor" in id ||
                "osprey" in id || "harrier" in id || "kite" in id || "albatross" in id || "pelican" in id -> "raptor"
            "cassowary" in id || "ostrich" in id || "emu" in id || "kiwi" in id || "shoebill" in id ||
                "crane" in id || "stork" in id || "heron" in id -> "flamingo"
            animalClass == "aves" -> "songbird"

            // Reptiles & Amphibians
            "chameleon" in id -> "chameleon"
            "cobra" in id || "mamba" in id || "viper" in id -> "cobra"
            "python" in id || "boa" in id || "anaconda" in id || "snake" in id || "krait" in id -> "python"
            "turtle" in id || "tortoise" in id || "terrapin" in id -> "sea_turtle"
            "crocodile" in id || "alligator" in id || "caiman" in id || "gharial" in id -> "crocodile"
            "axolotl" in id -> "axolotl"
            "salamander" in id || "newt" in id || "caecilian" in id -> "salamander"
            "frog" in id || "toad" in id -> "frog"
            animalClass == "reptilia" -> "lizard"
            animalClass == "amphibia" -> "frog"

            // Fishes
            "hammerhead" in id -> "hammerhead"
            "manta" in id || "stingray" in id || "ray" in id || "sawfish" in id -> "manta"
            "shark" in id -> "shark"
            "clownfish" in id || "anemonefish" in id -> "clownfish"
            "seahorse" in id || "seadragon" in id || "pipefish" in id -> "seahorse"
            "sunfish" in id || "mola" in id || "puffer" in id || "boxfish" in id -> "sunfish"
            "anglerfish" in id -> "anglerfish"
            "eel" in id || "oarfish" in id || "moray" in id -> "eel"
            animalClass == "chondrichthyes" -> "shark"
            animalClass == "actinopterygii" || animalClass == "sarcopterygii" -> "reef_fish"

            // Arthropods
            "butterfly" in id || "birdwing" in id || "moth" in id -> "butterfly"
            "bee" in id || "wasp" in id || "hornet" in id || "bumblebee" in id -> "bee"
            "mantis-shrimp" in id -> "mantis_shrimp"
            "mantis" in id -> "mantis"
            "dragonfly" in id || "damselfly" in id -> "dragonfly"
            "beetle" in id || "weevil" in id || "ladybug" in id || "firefly" in id -> "beetle"
            "ant" in id || "termite" in id -> "ant"
            "scorpion" in id -> "scorpion"
            "centipede" in id || "millipede" in id -> "centipede"
            "crab" in id || "lobster" in id || "shrimp" in id || "krill" in id || "crayfish" in id -> "crab"
            "spider" in id || "tarantula" in id || "birdeater" in id || "tick" in id || "mite" in id -> "spider"
            animalClass == "insecta" -> "beetle"
            animalClass == "arachnida" -> "spider"
            animalClass == "malacostraca" -> "crab"

            // Mollusks, Cnidarians, Echinoderms, Sponges, Annelids
            "nautilus" in id -> "nautilus"
            "cuttlefish" in id -> "cuttlefish"
            "squid" in id -> "squid"
            "octopus" in id -> "octopus"
            "slug" in id || "nudibranch" in id || "snail" in id || "sea-angel" in id -> "nudibranch"
            "clam" in id || "oyster" in id || "mussel" in id || "scallop" in id -> "clam"
            "jellyfish" in id || "man-o-war" in id || "comb" in id -> "jellyfish"
            "coral" in id || "anemone" in id || "sponge" in id -> "coral"
            "starfish" in id || "sea-star" in id -> "starfish"
            "urchin" in id -> "sea_urchin"
            "cucumber" in id -> "nudibranch"
            "worm" in id || "leech" in id -> "tube_worm"

            // Order / family fallbacks
            "carnivora" == order -> "cat"
            "primates" == order -> "ape"
            "cetacea" == order -> "whale"
            "felidae" == family -> "cat"
            "canidae" == family -> "wolf"
            else -> when (animal.iconKey) {
                "mammal_cat" -> "cat"
                "mammal_primate" -> "ape"
                "mammal_marine" -> "whale"
                "mammal_herbivore" -> "horse"
                "bird" -> "songbird"
                "reptile" -> "lizard"
                "amphibian" -> "frog"
                "fish" -> "reef_fish"
                "insect" -> "beetle"
                "arachnid" -> "spider"
                "mollusc" -> "octopus"
                "cnidaria" -> "jellyfish"
                else -> "cat"
            }
        }
    }

    fun resolveMatrix(animal: Animal): List<String> =
        allMatrices[resolveTemplateKey(animal)] ?: allMatrices.getValue("cat")

    fun resolvePalette(animal: Animal): SpritePalette =
        SpeciesPalettes.overrides[animal.id] ?: paletteFromHex(animal.accentHex)
}

/**
 * Computes tight non-empty bounds inside a 16x16 pixel matrix so every sprite
 * renders sharply centered regardless of silhouette aspect ratio.
 */
private data class TrimmedSprite(
    val rows: List<String>,
    val width: Int,
    val height: Int,
)

private fun trimMatrix(raw: List<String>): TrimmedSprite {
    var minRow = raw.size
    var maxRow = -1
    var minCol = Int.MAX_VALUE
    var maxCol = -1

    raw.forEachIndexed { r, line ->
        line.forEachIndexed { c, ch ->
            if (ch != '.') {
                if (r < minRow) minRow = r
                if (r > maxRow) maxRow = r
                if (c < minCol) minCol = c
                if (c > maxCol) maxCol = c
            }
        }
    }

    if (maxRow < minRow || maxCol < minCol) {
        return TrimmedSprite(raw, raw.firstOrNull()?.length ?: 16, raw.size)
    }

    val cropped = (minRow..maxRow).map { r ->
        raw[r].substring(minCol, (maxCol + 1).coerceAtMost(raw[r].length))
    }
    return TrimmedSprite(
        rows = cropped,
        width = maxCol - minCol + 1,
        height = maxRow - minRow + 1,
    )
}

@Composable
fun AnimalSpriteBadge(
    animal: Animal,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    cornerRadius: Dp = 14.dp,
    animateIdle: Boolean = false,
) {
    val accent = Color(animal.accentHex)
    val matrix = remember(animal.id, animal.iconKey) {
        trimMatrix(SpriteResolver.resolveMatrix(animal))
    }
    val palette = remember(animal.id, animal.accentHex) {
        SpriteResolver.resolvePalette(animal)
    }

    // Gentle classic Pokédex 2-frame vertical idle bob (optional, used on Detail hero).
    val bobOffsetFraction = if (animateIdle) {
        val transition = rememberInfiniteTransition(label = "sprite_bob")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bob_y",
        )
        if (value > 0.5f) -0.045f else 0.015f
    } else {
        0f
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.18f),
                            accent.copy(alpha = 0.06f),
                        ),
                    ),
                )
                .padding((size * 0.08f).coerceAtLeast(3.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxDim = maxOf(matrix.width, matrix.height).coerceAtLeast(1)
                val pixelSize = floor(minOf(this.size.width, this.size.height) / maxDim.toFloat())
                    .coerceAtLeast(1f)

                val drawWidth = matrix.width * pixelSize
                val drawHeight = matrix.height * pixelSize
                val offsetX = (this.size.width - drawWidth) / 2f
                val offsetY = (this.size.height - drawHeight) / 2f + (this.size.height * bobOffsetFraction)

                // Soft grounding shadow oval (classic Dex card touch)
                drawOval(
                    color = palette.outline.copy(alpha = 0.14f),
                    topLeft = Offset(
                        x = offsetX + drawWidth * 0.14f,
                        y = (this.size.height - drawHeight) / 2f + drawHeight - pixelSize * 0.8f,
                    ),
                    size = Size(
                        width = drawWidth * 0.72f,
                        height = pixelSize * 1.4f,
                    ),
                )

                matrix.rows.forEachIndexed { rowIndex, row ->
                    row.forEachIndexed { colIndex, ch ->
                        val color = when (ch) {
                            'O' -> palette.outline
                            'P' -> palette.primary
                            'L' -> palette.light
                            'S' -> palette.secondary
                            'D' -> palette.dark
                            'A' -> palette.accent
                            'E' -> palette.eye
                            'W' -> palette.white
                            else -> null
                        }
                        if (color != null) {
                            drawRect(
                                color = color,
                                topLeft = Offset(
                                    x = offsetX + colIndex * pixelSize,
                                    y = offsetY + rowIndex * pixelSize,
                                ),
                                // +0.35f overlap eliminates hairline anti-aliasing seams between pixels
                                size = Size(pixelSize + 0.35f, pixelSize + 0.35f),
                            )
                        }
                    }
                }
            }
        }
    }
}
