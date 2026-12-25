package juniar.nicolas.fauna.`in`.app.presentation.components.sprite

import androidx.compose.ui.graphics.Color

/**
 * Clean Gen-3 Pokémon Box / Party mini-icon palette.
 * Uses a bold dark GBA ink outline + flat readable fill tones:
 * '.' = transparent
 * 'O' = crisp dark outline (GBA charcoal ink)
 * 'P' = primary body fill
 * 'L' = subtle top highlight (optional)
 * 'S' = secondary belly / cream / wing / mane fill
 * 'D' = simple dark marking (stripes, panda ears, tail tip)
 * 'A' = single bright accent (beak, crest, horn, fins, rings)
 * 'E' = single dark eye dot
 * 'W' = pure white eye glint / bright patch
 */
data class SpritePalette(
    val outline: Color,
    val primary: Color,
    val light: Color,
    val secondary: Color,
    val dark: Color,
    val accent: Color,
    val eye: Color = Color(0xFF181818),
    val white: Color = Color(0xFFFFFFFF),
)

private val GbaInk = Color(0xFF232226)

internal fun paletteFromHex(
    primaryHex: Long,
    secondaryHex: Long? = null,
    accentHex: Long? = null,
    darkHex: Long? = null,
    outlineHex: Long? = null,
    eyeHex: Long = 0xFF181818,
): SpritePalette {
    val p = Color(primaryHex)
    val l = blend(p, Color.White, 0.25f)
    val o = outlineHex?.let(::Color) ?: GbaInk
    val s = secondaryHex?.let(::Color) ?: blend(p, Color(0xFFFFF8E8), 0.65f)
    val d = darkHex?.let(::Color) ?: blend(p, GbaInk, 0.55f)
    val a = accentHex?.let(::Color) ?: blend(p, Color(0xFFFFCB47), 0.48f)
    return SpritePalette(
        outline = o,
        primary = p,
        light = l,
        secondary = s,
        dark = d,
        accent = a,
        eye = Color(eyeHex),
    )
}

private fun blend(a: Color, b: Color, ratio: Float): Color {
    val t = ratio.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = 1f,
    )
}

/**
 * Punchy flat GBA-style colors matching each species unmistakably at tiny Box sizes.
 */
internal object SpeciesPalettes {
    val overrides: Map<String, SpritePalette> = mapOf(
        // Big cats & carnivores
        "sumatran-tiger" to paletteFromHex(0xFFF08C32, secondaryHex = 0xFFFFF0D1, accentHex = 0xFFD95826, darkHex = 0xFF2B2420),
        "bengal-tiger" to paletteFromHex(0xFFF59B38, secondaryHex = 0xFFFFF5DC, accentHex = 0xFFE06626, darkHex = 0xFF26211D),
        "african-lion" to paletteFromHex(0xFFF2BE54, secondaryHex = 0xFF9C5E26, accentHex = 0xFFFFE6A8, darkHex = 0xFF6B3E18),
        "snow-leopard" to paletteFromHex(0xFFDCE2E6, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFA6B4BD, darkHex = 0xFF4F5961),
        "jaguar" to paletteFromHex(0xFFE8B048, secondaryHex = 0xFFFFF0CC, accentHex = 0xFFB87824, darkHex = 0xFF3B2B18),
        "cheetah" to paletteFromHex(0xFFF5CA58, secondaryHex = 0xFFFFF8E0, accentHex = 0xFFD9982E, darkHex = 0xFF382A18),
        "sunda-clouded-leopard" to paletteFromHex(0xFFC2A87D, secondaryHex = 0xFFF5EAD6, accentHex = 0xFF8C704A, darkHex = 0xFF4A3822),
        "black-panther" to paletteFromHex(0xFF454A52, secondaryHex = 0xFF6B737D, accentHex = 0xFFF2CB44, darkHex = 0xFF23262B, outlineHex = 0xFF101214),
        "caracal" to paletteFromHex(0xFFDC9D62, secondaryHex = 0xFFFFEFE0, accentHex = 0xFF232020, darkHex = 0xFF704520),
        "red-fox" to paletteFromHex(0xFFEB6B34, secondaryHex = 0xFFFFFAF0, accentHex = 0xFF2B2420, darkHex = 0xFF8C3614),
        "arctic-fox" to paletteFromHex(0xFFF5F8FA, secondaryHex = 0xFFDCE6EB, accentHex = 0xFFA6BCC7, darkHex = 0xFF687B85),
        "fennec-fox" to paletteFromHex(0xFFF2D4A6, secondaryHex = 0xFFFFF9ED, accentHex = 0xFFE6A278, darkHex = 0xFF9C764A),
        "gray-wolf" to paletteFromHex(0xFF94A1AB, secondaryHex = 0xFFE8EEF2, accentHex = 0xFF68757E, darkHex = 0xFF454E54),
        "giant-panda" to paletteFromHex(0xFFFAF9F5, secondaryHex = 0xFF33363B, accentHex = 0xFFE8A6A6, darkHex = 0xFF26292E),
        "polar-bear" to paletteFromHex(0xFFF4F8FA, secondaryHex = 0xFFD4E2E8, accentHex = 0xFF9BB4C2, darkHex = 0xFF708996),
        "grizzly-bear" to paletteFromHex(0xFF96633D, secondaryHex = 0xFFC89870, accentHex = 0xFF633E24, darkHex = 0xFF4A2E1A),
        "sun-bear" to paletteFromHex(0xFF3D3E42, secondaryHex = 0xFFF5C242, accentHex = 0xFFC29B78, darkHex = 0xFF232426),
        "red-panda" to paletteFromHex(0xFFD95B30, secondaryHex = 0xFFFFF7E6, accentHex = 0xFFF09652, darkHex = 0xFF382822),
        "sea-otter" to paletteFromHex(0xFF85664F, secondaryHex = 0xFFE0C8B0, accentHex = 0xFFA68468, darkHex = 0xFF4D3829),
        "binturong" to paletteFromHex(0xFF4D5054, secondaryHex = 0xFF8C8982, accentHex = 0xFFB8B0A4, darkHex = 0xFF282A2E),
        "meerkat" to paletteFromHex(0xFFDBB882, secondaryHex = 0xFFFFF0D4, accentHex = 0xFF704E2C, darkHex = 0xFF4A331C),
        "spotted-hyena" to paletteFromHex(0xFFC9A678, secondaryHex = 0xFF8F6E45, accentHex = 0xFFA68458, darkHex = 0xFF47331E),

        // Primates
        "bornean-orangutan" to paletteFromHex(0xFFE0682E, secondaryHex = 0xFFF5A068, accentHex = 0xFF8C3E1C, darkHex = 0xFF6B2E14),
        "sumatran-orangutan" to paletteFromHex(0xFFED7A34, secondaryHex = 0xFFFFBA78, accentHex = 0xFFA64A20, darkHex = 0xFF7A3616),
        "mountain-gorilla" to paletteFromHex(0xFF474E54, secondaryHex = 0xFFCBD4D9, accentHex = 0xFF707A80, darkHex = 0xFF23272B),
        "chimpanzee" to paletteFromHex(0xFF3D4145, secondaryHex = 0xFFF0BE9A, accentHex = 0xFF636A70, darkHex = 0xFF202224),
        "pygmy-tarsier" to paletteFromHex(0xFFA89474, secondaryHex = 0xFFF0E4CC, accentHex = 0xFFF5B842, darkHex = 0xFF5C4D36),
        "ring-tailed-lemur" to paletteFromHex(0xFFB4B9BD, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFF5C442, darkHex = 0xFF2D3033),
        "proboscis-monkey" to paletteFromHex(0xFFE88C4A, secondaryHex = 0xFFFBE2C8, accentHex = 0xFFD96432, darkHex = 0xFF7D421E),
        "japanese-macaque" to paletteFromHex(0xFFDBD2BE, secondaryHex = 0xFFFAF5EC, accentHex = 0xFFF05B68, darkHex = 0xFF7A705E),
        "mandrill" to paletteFromHex(0xFF636859, secondaryHex = 0xFFF5C838, accentHex = 0xFFEB4242, darkHex = 0xFF2E68D9),
        "slow-loris" to paletteFromHex(0xFFD4B082, secondaryHex = 0xFFFFF2DB, accentHex = 0xFF8C5634, darkHex = 0xFF59341C),

        // Marine & large mammals
        "blue-whale" to paletteFromHex(0xFF4B96C4, secondaryHex = 0xFFD4EEFA, accentHex = 0xFF7AC2EB, darkHex = 0xFF285E80),
        "humpback-whale" to paletteFromHex(0xFF3D658A, secondaryHex = 0xFFE8F0F5, accentHex = 0xFF6E9AC2, darkHex = 0xFF21384D),
        "orca" to paletteFromHex(0xFF2E3842, secondaryHex = 0xFFFFFFFF, accentHex = 0xFF7D909E, darkHex = 0xFF171D24),
        "beluga-whale" to paletteFromHex(0xFFF0F7FA, secondaryHex = 0xFFD6E8F0, accentHex = 0xFFA6C6D4, darkHex = 0xFF7395A6),
        "irrawaddy-dolphin" to paletteFromHex(0xFF72A8BA, secondaryHex = 0xFFE0F0F5, accentHex = 0xFF4B7C8C, darkHex = 0xFF2E4E59),
        "pink-river-dolphin" to paletteFromHex(0xFFF5A8BC, secondaryHex = 0xFFFFEAF0, accentHex = 0xFFD96E8A, darkHex = 0xFFA64B64),
        "narwhal" to paletteFromHex(0xFF80A4BA, secondaryHex = 0xFFF0F5F8, accentHex = 0xFFF2D479, darkHex = 0xFF425E70),
        "walrus" to paletteFromHex(0xFFB58262, secondaryHex = 0xFFFFF8E8, accentHex = 0xFFDEA882, darkHex = 0xFF68422C),
        "dugong" to paletteFromHex(0xFF91A8AB, secondaryHex = 0xFFE0EBEB, accentHex = 0xFF687E82, darkHex = 0xFF45575A),
        "giraffe" to paletteFromHex(0xFFF5C454, secondaryHex = 0xFFFFF5D4, accentHex = 0xFFA65B24, darkHex = 0xFF7A4118),
        "okapi" to paletteFromHex(0xFF6E352A, secondaryHex = 0xFFFAF4EC, accentHex = 0xFFA65846, darkHex = 0xFF381A14),
        "african-savanna-elephant" to paletteFromHex(0xFF99A1A8, secondaryHex = 0xFFFFFAF0, accentHex = 0xFFC2CBD1, darkHex = 0xFF565E63),
        "asian-elephant" to paletteFromHex(0xFF8C857E, secondaryHex = 0xFFFAF2E3, accentHex = 0xFFB8AEA4, darkHex = 0xFF4D4844),
        "javan-rhinoceros" to paletteFromHex(0xFF858C80, secondaryHex = 0xFFDDE3D8, accentHex = 0xFFEBE0C8, darkHex = 0xFF474D44),
        "hippopotamus" to paletteFromHex(0xFF947D85, secondaryHex = 0xFFF0C2CE, accentHex = 0xFF6B565E, darkHex = 0xFF47383E),
        "lowland-anoa" to paletteFromHex(0xFF5E564E, secondaryHex = 0xFFE6DBC8, accentHex = 0xFF38322E, darkHex = 0xFF292420),
        "babirusa" to paletteFromHex(0xFFA68A7A, secondaryHex = 0xFFF5E8D6, accentHex = 0xFF735A4C, darkHex = 0xFF4A3930),
        "malayan-tapir" to paletteFromHex(0xFF3E4245, secondaryHex = 0xFFFAF8F2, accentHex = 0xFF6E757A, darkHex = 0xFF1F2124),
        "plains-zebra" to paletteFromHex(0xFFFAF9F2, secondaryHex = 0xFF333638, accentHex = 0xFF757A7D, darkHex = 0xFF202224),
        "platypus" to paletteFromHex(0xFF85664B, secondaryHex = 0xFFDBB888, accentHex = 0xFF595E63, darkHex = 0xFF453120),
        "koala" to paletteFromHex(0xFFA2ABB0, secondaryHex = 0xFFF5F7F5, accentHex = 0xFF3B4042, darkHex = 0xFF5D6568),
        "red-kangaroo" to paletteFromHex(0xFFE07842, secondaryHex = 0xFFFFE2C2, accentHex = 0xFFA64B22, darkHex = 0xFF682E14),
        "quokka" to paletteFromHex(0xFFB58E62, secondaryHex = 0xFFF5E0BD, accentHex = 0xFF7D5D38, darkHex = 0xFF4A351E),
        "sunda-pangolin" to paletteFromHex(0xFFA68663, secondaryHex = 0xFFEBD4B0, accentHex = 0xFF735A3F, darkHex = 0xFF4A3826),
        "brown-throated-sloth" to paletteFromHex(0xFFA89070, secondaryHex = 0xFFEDE2C8, accentHex = 0xFF729E56, darkHex = 0xFF54442E),
        "capybara" to paletteFromHex(0xFFB5865B, secondaryHex = 0xFFE8C094, accentHex = 0xFF7D5634, darkHex = 0xFF543820),
        "giant-anteater" to paletteFromHex(0xFF857564, secondaryHex = 0xFFFAF4EB, accentHex = 0xFF36322E, darkHex = 0xFF24211E),
        "nine-banded-armadillo" to paletteFromHex(0xFFB5A898, secondaryHex = 0xFFEDE3D6, accentHex = 0xFF807466, darkHex = 0xFF4F473E),

        // Birds
        "king-bird-of-paradise" to paletteFromHex(0xFFEB4034, secondaryHex = 0xFFFFFAF2, accentHex = 0xFF34C272, darkHex = 0xFF942119),
        "wilsons-bird-of-paradise" to paletteFromHex(0xFFEB463B, secondaryHex = 0xFFFFD83B, accentHex = 0xFF38C2F5, darkHex = 0xFF282D33),
        "bali-myna" to paletteFromHex(0xFFFAF9F2, secondaryHex = 0xFFE6EAED, accentHex = 0xFF348FE0, darkHex = 0xFF343C42),
        "resplendent-quetzal" to paletteFromHex(0xFF28BF7F, secondaryHex = 0xFFEB3B3B, accentHex = 0xFF66F0B0, darkHex = 0xFF146644),
        "scarlet-macaw" to paletteFromHex(0xFFEB3B34, secondaryHex = 0xFFFFD834, accentHex = 0xFF2E7BE0, darkHex = 0xFF8C1E18),
        "hyacinth-macaw" to paletteFromHex(0xFF2E6CE0, secondaryHex = 0xFF5E9EFF, accentHex = 0xFFFFD834, darkHex = 0xFF183D8C),
        "palm-cockatoo" to paletteFromHex(0xFF42484F, secondaryHex = 0xFF68727A, accentHex = 0xFFEB4652, darkHex = 0xFF202429),
        "kakapo" to paletteFromHex(0xFF7CB048, secondaryHex = 0xFFBEE37B, accentHex = 0xFFEBCE5C, darkHex = 0xFF426322),
        "emperor-penguin" to paletteFromHex(0xFF344554, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFFFC442, darkHex = 0xFF1B252E),
        "american-flamingo" to paletteFromHex(0xFFFF7A98, secondaryHex = 0xFFFFCBD6, accentHex = 0xFF2E3033, darkHex = 0xFFD94A6B),
        "toco-toucan" to paletteFromHex(0xFF303336, secondaryHex = 0xFFFFF8E8, accentHex = 0xFFFF8F24, darkHex = 0xFF1A1B1C),
        "rhinoceros-hornbill" to paletteFromHex(0xFF363A3E, secondaryHex = 0xFFFAF9F2, accentHex = 0xFFFA7B28, darkHex = 0xFF1E2022),
        "southern-cassowary" to paletteFromHex(0xFF303336, secondaryHex = 0xFF3498E0, accentHex = 0xFFEB4646, darkHex = 0xFF6B563E),
        "mandarin-duck" to paletteFromHex(0xFFF58A2C, secondaryHex = 0xFFFFF0D4, accentHex = 0xFF34A680, darkHex = 0xFF593861),
        "indian-peafowl" to paletteFromHex(0xFF287CD9, secondaryHex = 0xFF34C28C, accentHex = 0xFFFFCC3B, darkHex = 0xFF14447D),
        "snowy-owl" to paletteFromHex(0xFFF5F8F8, secondaryHex = 0xFFD9E3E6, accentHex = 0xFFFFCC34, darkHex = 0xFF6E7D85),
        "bald-eagle" to paletteFromHex(0xFF684A34, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFFFCC38, darkHex = 0xFF362519),
        "javan-hawk-eagle" to paletteFromHex(0xFFA66432, secondaryHex = 0xFFF5DFBB, accentHex = 0xFFF0BA54, darkHex = 0xFF542E12),
        "bee-hummingbird" to paletteFromHex(0xFF34C2E8, secondaryHex = 0xFFF0F8FC, accentHex = 0xFFF0467F, darkHex = 0xFF185E7D),
        "shoebill" to paletteFromHex(0xFF8096A0, secondaryHex = 0xFFCEDCE3, accentHex = 0xFFDBC088, darkHex = 0xFF47575E),
        "common-kingfisher" to paletteFromHex(0xFF28A8E0, secondaryHex = 0xFFFA8534, accentHex = 0xFF66DBFF, darkHex = 0xFF14587A),

        // Reptiles & Amphibians
        "komodo-dragon" to paletteFromHex(0xFF947F56, secondaryHex = 0xFFD4C296, accentHex = 0xFFF0C854, darkHex = 0xFF4A3C24),
        "panther-chameleon" to paletteFromHex(0xFF34D4B4, secondaryHex = 0xFFFF7047, accentHex = 0xFFFFD834, darkHex = 0xFF187361),
        "tokay-gecko" to paletteFromHex(0xFF66ADD9, secondaryHex = 0xFFE0F2FA, accentHex = 0xFFFF7B3B, darkHex = 0xFF346180),
        "green-tree-python" to paletteFromHex(0xFF47C45F, secondaryHex = 0xFFFFF275, accentHex = 0xFF8EF09E, darkHex = 0xFF226630),
        "emerald-tree-boa" to paletteFromHex(0xFF34B358, secondaryHex = 0xFFFFFCE0, accentHex = 0xFFF0CC38, darkHex = 0xFF1A5E2C),
        "king-cobra" to paletteFromHex(0xFF858C4C, secondaryHex = 0xFFEDE0A1, accentHex = 0xFFEB4242, darkHex = 0xFF424722),
        "coral-snake" to paletteFromHex(0xFFEB3434, secondaryHex = 0xFFFFE23B, accentHex = 0xFF282B2E, darkHex = 0xFF1B1D1F),
        "gila-monster" to paletteFromHex(0xFF333638, secondaryHex = 0xFFFF8C34, accentHex = 0xFFFFB842, darkHex = 0xFF1A1B1C),
        "leatherback-sea-turtle" to paletteFromHex(0xFF3B6B70, secondaryHex = 0xFFB8D9DC, accentHex = 0xFF5CA6AD, darkHex = 0xFF203D40),
        "hawksbill-sea-turtle" to paletteFromHex(0xFFD48232, secondaryHex = 0xFFFAF0C8, accentHex = 0xFF734818, darkHex = 0xFF472B0E),
        "saltwater-crocodile" to paletteFromHex(0xFF668C54, secondaryHex = 0xFFE0EBBA, accentHex = 0xFF8EB37A, darkHex = 0xFF344A2B),
        "golden-poison-frog" to paletteFromHex(0xFFFFD629, secondaryHex = 0xFFFFF288, accentHex = 0xFFFFA826, darkHex = 0xFF262A2E),
        "blue-poison-dart-frog" to paletteFromHex(0xFF2E78F0, secondaryHex = 0xFF66ADFF, accentHex = 0xFF232830, darkHex = 0xFF141E30),
        "red-eyed-tree-frog" to paletteFromHex(0xFF58D444, secondaryHex = 0xFFFFDC34, accentHex = 0xFFEB3434, darkHex = 0xFF346BD9),
        "axolotl" to paletteFromHex(0xFFFFB8D0, secondaryHex = 0xFFFFE6EE, accentHex = 0xFFEB588C, darkHex = 0xFFB83864),
        "fire-salamander" to paletteFromHex(0xFF33373B, secondaryHex = 0xFFFFD226, accentHex = 0xFFFFE866, darkHex = 0xFF1B1E20),

        // Fishes & Invertebrates
        "whale-shark" to paletteFromHex(0xFF3B85B5, secondaryHex = 0xFFE6F5FF, accentHex = 0xFFFFFFFF, darkHex = 0xFF1E4A66),
        "great-white-shark" to paletteFromHex(0xFF7590A3, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFA2BACB, darkHex = 0xFF384A57),
        "great-hammerhead" to paletteFromHex(0xFF708C9C, secondaryHex = 0xFFEDF4F7, accentHex = 0xFF9EB5C2, darkHex = 0xFF384952),
        "reef-manta-ray" to paletteFromHex(0xFF3B5E8C, secondaryHex = 0xFFF0F7FC, accentHex = 0xFF729BD0, darkHex = 0xFF1E324D),
        "blue-spotted-ribbontail-ray" to paletteFromHex(0xFFCCBA62, secondaryHex = 0xFFF7F2D4, accentHex = 0xFF34A8FF, darkHex = 0xFF73672E),
        "ocellaris-clownfish" to paletteFromHex(0xFFFF7D26, secondaryHex = 0xFFFFFFFF, accentHex = 0xFFFFB054, darkHex = 0xFF26292B),
        "regal-blue-tang" to paletteFromHex(0xFF2878F5, secondaryHex = 0xFFFFE034, accentHex = 0xFF232930, darkHex = 0xFF14428C),
        "mandarin-dragonet" to paletteFromHex(0xFF2E8EF5, secondaryHex = 0xFFFF7D2E, accentHex = 0xFF47E0A0, darkHex = 0xFF18457D),
        "pygmy-seahorse" to paletteFromHex(0xFFF57EA6, secondaryHex = 0xFFFFD6E4, accentHex = 0xFFFFA6C4, darkHex = 0xFFA63A5E),
        "red-lionfish" to paletteFromHex(0xFFEB463B, secondaryHex = 0xFFFFFAF0, accentHex = 0xFFA62922, darkHex = 0xFF4D1916),
        "napoleon-wrasse" to paletteFromHex(0xFF34B8AE, secondaryHex = 0xFFA1F0E9, accentHex = 0xFF287AB8, darkHex = 0xFF18615C),
        "asian-arowana" to paletteFromHex(0xFFEB4B34, secondaryHex = 0xFFFFBA42, accentHex = 0xFFFF7A52, darkHex = 0xFF8C2416),
        "humpback-anglerfish" to paletteFromHex(0xFF3D4059, secondaryHex = 0xFF7378A1, accentHex = 0xFF7AFFF2, darkHex = 0xFF1E202E),
        "indonesian-coelacanth" to paletteFromHex(0xFF85705E, secondaryHex = 0xFFD9C9B6, accentHex = 0xFFB5A28E, darkHex = 0xFF45392F),
        "betta-splendens" to paletteFromHex(0xFF346BF5, secondaryHex = 0xFFEB347A, accentHex = 0xFF70B8FF, darkHex = 0xFF18348C),
        "leafy-seadragon" to paletteFromHex(0xFFD4B542, secondaryHex = 0xFFF5E68C, accentHex = 0xFF8EB542, darkHex = 0xFF736019),
        "spotted-pufferfish" to paletteFromHex(0xFFFFCA4D, secondaryHex = 0xFFFFF8DF, accentHex = 0xFFA67518, darkHex = 0xFF382C16),
        "blue-ringed-octopus" to paletteFromHex(0xFFF0CC85, secondaryHex = 0xFFFFF0CE, accentHex = 0xFF26A8FF, darkHex = 0xFF735B30),
        "giant-pacific-octopus" to paletteFromHex(0xFFE06246, secondaryHex = 0xFFFFBDB0, accentHex = 0xFFA63822, darkHex = 0xFF682012),
        "flamboyant-cuttlefish" to paletteFromHex(0xFFD43492, secondaryHex = 0xFFFFDC34, accentHex = 0xFF8534C2, darkHex = 0xFF26232B),
        "chambered-nautilus" to paletteFromHex(0xFFFAF0DC, secondaryHex = 0xFFF0B27A, accentHex = 0xFFBF5A32, darkHex = 0xFF703018),
        "blue-dragon-nudibranch" to paletteFromHex(0xFF3498FF, secondaryHex = 0xFFFFFFFF, accentHex = 0xFF184594, darkHex = 0xFF0E2959),
        "monarch-butterfly" to paletteFromHex(0xFFFF8C26, secondaryHex = 0xFFFFCE5C, accentHex = 0xFFFFFFFF, darkHex = 0xFF26292B),
        "blue-morpho-butterfly" to paletteFromHex(0xFF2694FF, secondaryHex = 0xFF7AD0FF, accentHex = 0xFF382D24, darkHex = 0xFF14428C),
        "orchid-mantis" to paletteFromHex(0xFFFFC2DC, secondaryHex = 0xFFFFF7FA, accentHex = 0xFFEB7AA6, darkHex = 0xFF943E61),
        "asian-honey-bee" to paletteFromHex(0xFFFFCC26, secondaryHex = 0xFF2E2C29, accentHex = 0xFFD9F3FF, darkHex = 0xFF1B1917),
        "jewel-beetle" to paletteFromHex(0xFF26D48A, secondaryHex = 0xFF80FFBF, accentHex = 0xFFEB467A, darkHex = 0xFF147048),
        "hercules-beetle" to paletteFromHex(0xFFA2A842, secondaryHex = 0xFFDFE37A, accentHex = 0xFF303331, darkHex = 0xFF1C1F1D),
        "peacock-mantis-shrimp" to paletteFromHex(0xFF26C296, secondaryHex = 0xFFFF7038, accentHex = 0xFF3498FF, darkHex = 0xFF145E48),
        "peacock-spider" to paletteFromHex(0xFF3498F5, secondaryHex = 0xFFFF5938, accentHex = 0xFFFFDC34, darkHex = 0xFF232830),
        "emperor-scorpion" to paletteFromHex(0xFF3D4959, secondaryHex = 0xFF63768F, accentHex = 0xFF42E0E0, darkHex = 0xFF1A1F26),
        "moon-jellyfish" to paletteFromHex(0xFFB4CEF5, secondaryHex = 0xFFEAF2FF, accentHex = 0xFFFF8EC8, darkHex = 0xFF5C7CB5),
        "portuguese-man-o-war" to paletteFromHex(0xFF826EF0, secondaryHex = 0xFFC8C0FF, accentHex = 0xFFFF7DB8, darkHex = 0xFF3A2B94),
        "giant-tube-worm" to paletteFromHex(0xFFF0EDE3, secondaryHex = 0xFFCCC8BD, accentHex = 0xFFF53B3B, darkHex = 0xFF701818),
        "sea-angel" to paletteFromHex(0xFFB0E2FF, secondaryHex = 0xFFEDF8FF, accentHex = 0xFFFF8C62, darkHex = 0xFF478CB5),
    )
}
