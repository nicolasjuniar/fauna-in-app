package juniar.nicolas.fauna.`in`.app.presentation.components.sprite

import androidx.compose.ui.graphics.Color

/**
 * Character legend for 16x16 retro pixel-art sprite matrices:
 * '.' = transparent
 * 'O' = dark outline
 * 'P' = primary body color
 * 'L' = light highlight (derived automatically or specified)
 * 'S' = secondary color (belly, wings, mane, underside)
 * 'D' = dark marking (stripes, spots, patches, claws)
 * 'A' = accent color (beak, crest, fin edge, lure, rings)
 * 'E' = eye pixel
 * 'W' = pure white specular highlight / sclera
 */
data class SpritePalette(
    val outline: Color,
    val primary: Color,
    val light: Color,
    val secondary: Color,
    val dark: Color,
    val accent: Color,
    val eye: Color = Color(0xFF151817),
    val white: Color = Color(0xFFFAF8F2),
)

internal fun paletteFromHex(
    primaryHex: Long,
    secondaryHex: Long? = null,
    accentHex: Long? = null,
    darkHex: Long? = null,
    outlineHex: Long? = null,
    eyeHex: Long = 0xFF141816,
): SpritePalette {
    val p = Color(primaryHex)
    val l = blend(p, Color.White, 0.28f)
    val o = outlineHex?.let(::Color) ?: blend(p, Color(0xFF141715), 0.72f)
    val s = secondaryHex?.let(::Color) ?: blend(p, Color(0xFFF6F1E3), 0.55f)
    val d = darkHex?.let(::Color) ?: blend(p, Color(0xFF1F2421), 0.48f)
    val a = accentHex?.let(::Color) ?: blend(p, Color(0xFFFFB74D), 0.42f)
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
 * Hand-tuned Pokédex-style species palettes so individual species remain
 * unmistakably recognizable even when sharing a family body silhouette.
 */
internal object SpeciesPalettes {
    val overrides: Map<String, SpritePalette> = mapOf(
        // Big cats & carnivores
        "sumatran-tiger" to paletteFromHex(0xFFE07A28, secondaryHex = 0xFFFFE6C2, accentHex = 0xFFD45222, darkHex = 0xFF1F1B18),
        "bengal-tiger" to paletteFromHex(0xFFEC8A2E, secondaryHex = 0xFFFFF0D4, accentHex = 0xFFD96426, darkHex = 0xFF1B1917),
        "african-lion" to paletteFromHex(0xFFD9A648, secondaryHex = 0xFF8C5320, accentHex = 0xFFF5D89B, darkHex = 0xFF5C3414),
        "snow-leopard" to paletteFromHex(0xFFC5CCD1, secondaryHex = 0xFFF2F4F5, accentHex = 0xFF8F9CA6, darkHex = 0xFF3E464D),
        "jaguar" to paletteFromHex(0xFFD89C3B, secondaryHex = 0xFFF5DEC0, accentHex = 0xFFA6661E, darkHex = 0xFF2B2014),
        "cheetah" to paletteFromHex(0xFFE3B954, secondaryHex = 0xFFFBF2D8, accentHex = 0xFFC78F2A, darkHex = 0xFF2E2314),
        "sunda-clouded-leopard" to paletteFromHex(0xFFA88F68, secondaryHex = 0xFFE8DAC2, accentHex = 0xFF7D6542, darkHex = 0xFF3D2E1D),
        "black-panther" to paletteFromHex(0xFF2E3236, secondaryHex = 0xFF454B52, accentHex = 0xFFD9B83C, darkHex = 0xFF17191C, outlineHex = 0xFF0A0C0D),
        "caracal" to paletteFromHex(0xFFC88C55, secondaryHex = 0xFFF5E3CC, accentHex = 0xFF261E18, darkHex = 0xFF59381C),
        "red-fox" to paletteFromHex(0xFFD95B26, secondaryHex = 0xFFFBF5E8, accentHex = 0xFF2B2320, darkHex = 0xFF752D12),
        "arctic-fox" to paletteFromHex(0xFFEDF2F5, secondaryHex = 0xFFC7D3DB, accentHex = 0xFF9EB0BA, darkHex = 0xFF5A6B75),
        "fennec-fox" to paletteFromHex(0xFFE8C89B, secondaryHex = 0xFFFBF4E6, accentHex = 0xFFD99A73, darkHex = 0xFF8A6842),
        "gray-wolf" to paletteFromHex(0xFF7D8991, secondaryHex = 0xFFDCE2E6, accentHex = 0xFF5A6369, darkHex = 0xFF383F45),
        "giant-panda" to paletteFromHex(0xFFF5F3EC, secondaryHex = 0xFF23272A, accentHex = 0xFF3B4045, darkHex = 0xFF1B1F22, outlineHex = 0xFF101214),
        "polar-bear" to paletteFromHex(0xFFF0F4F5, secondaryHex = 0xFFC8D6DB, accentHex = 0xFF9BB0BA, darkHex = 0xFF6B808A, outlineHex = 0xFF2C3E47),
        "grizzly-bear" to paletteFromHex(0xFF7D5233, secondaryHex = 0xFFB08463, accentHex = 0xFF54351E, darkHex = 0xFF3B2414),
        "sun-bear" to paletteFromHex(0xFF2B2B2D, secondaryHex = 0xFFF0B43C, accentHex = 0xFF9C7B5C, darkHex = 0xFF161618),
        "red-panda" to paletteFromHex(0xFFC84D28, secondaryHex = 0xFFFAF3E3, accentHex = 0xFFE68A47, darkHex = 0xFF2D221D),
        "sea-otter" to paletteFromHex(0xFF6B5342, secondaryHex = 0xFFC8B09A, accentHex = 0xFF8C705A, darkHex = 0xFF3B2B20),
        "wolverine" to paletteFromHex(0xFF4F3828, secondaryHex = 0xFFC89B5E, accentHex = 0xFF8C6638, darkHex = 0xFF241810),
        "binturong" to paletteFromHex(0xFF36383B, secondaryHex = 0xFF787570, accentHex = 0xFFA69E92, darkHex = 0xFF181A1C),
        "meerkat" to paletteFromHex(0xFFC9A675, secondaryHex = 0xFFF2E2C4, accentHex = 0xFF5C4228, darkHex = 0xFF3B2918),
        "spotted-hyena" to paletteFromHex(0xFFB5946B, secondaryHex = 0xFF7A5D3B, accentHex = 0xFF8F704B, darkHex = 0xFF382818),

        // Primates
        "bornean-orangutan" to paletteFromHex(0xFFC95A24, secondaryHex = 0xFFE0884E, accentHex = 0xFF6B321A, darkHex = 0xFF542510),
        "sumatran-orangutan" to paletteFromHex(0xFFD96B28, secondaryHex = 0xFFF2A466, accentHex = 0xFF7D3A1C, darkHex = 0xFF632D14),
        "mountain-gorilla" to paletteFromHex(0xFF34393D, secondaryHex = 0xFFB8C2C7, accentHex = 0xFF5A6266, darkHex = 0xFF171A1C),
        "chimpanzee" to paletteFromHex(0xFF2B2E30, secondaryHex = 0xFFD6A888, accentHex = 0xFF4F5458, darkHex = 0xFF141617),
        "pygmy-tarsier" to paletteFromHex(0xFF8F7D62, secondaryHex = 0xFFE0D2BA, accentHex = 0xFFE6A84C, darkHex = 0xFF4A3E2D),
        "ring-tailed-lemur" to paletteFromHex(0xFFA0A4A6, secondaryHex = 0xFFF5F3EC, accentHex = 0xFFE6B845, darkHex = 0xFF222526),
        "proboscis-monkey" to paletteFromHex(0xFFD97E41, secondaryHex = 0xFFF0D4BA, accentHex = 0xFFBA5A2E, darkHex = 0xFF6B381B),
        "japanese-macaque" to paletteFromHex(0xFFC7BFA8, secondaryHex = 0xFFF2ECE1, accentHex = 0xFFD94C58, darkHex = 0xFF6B6252),
        "mandrill" to paletteFromHex(0xFF4F5447, secondaryHex = 0xFFF2B830, accentHex = 0xFFD93838, darkHex = 0xFF2858B8),
        "slow-loris" to paletteFromHex(0xFFBA9870, secondaryHex = 0xFFF5E6CC, accentHex = 0xFF6B4228, darkHex = 0xFF452916),

        // Marine & large mammals
        "blue-whale" to paletteFromHex(0xFF3A7EA6, secondaryHex = 0xFFBCE0F2, accentHex = 0xFF68A6CC, darkHex = 0xFF1F4B66),
        "humpback-whale" to paletteFromHex(0xFF2E4D6B, secondaryHex = 0xFFDCE6EE, accentHex = 0xFF567D9E, darkHex = 0xFF192B3D),
        "orca" to paletteFromHex(0xFF1E262E, secondaryHex = 0xFFF7F9FA, accentHex = 0xFF687985, darkHex = 0xFF0E1317),
        "beluga-whale" to paletteFromHex(0xFFEAF2F5, secondaryHex = 0xFFCFE0E8, accentHex = 0xFF9EBAC7, darkHex = 0xFF6B8A99, outlineHex = 0xFF2E4B5A),
        "irrawaddy-dolphin" to paletteFromHex(0xFF5C8D9E, secondaryHex = 0xFFD4E6EB, accentHex = 0xFF3A6473, darkHex = 0xFF24404A),
        "pink-river-dolphin" to paletteFromHex(0xFFE89EB0, secondaryHex = 0xFFFBE3E8, accentHex = 0xFFC96B84, darkHex = 0xFF8C4256),
        "narwhal" to paletteFromHex(0xFF6B8CA0, secondaryHex = 0xFFE6EEF2, accentHex = 0xFFD9C07A, darkHex = 0xFF344C5C),
        "walrus" to paletteFromHex(0xFF9E7052, secondaryHex = 0xFFF5F0E1, accentHex = 0xFFC99B7A, darkHex = 0xFF543624),
        "dugong" to paletteFromHex(0xFF7D9396, secondaryHex = 0xFFD4E0E0, accentHex = 0xFF566B6E, darkHex = 0xFF3A494C),
        "giraffe" to paletteFromHex(0xFFE6B44C, secondaryHex = 0xFFFBF0CC, accentHex = 0xFF8C4F20, darkHex = 0xFF6B3A14),
        "okapi" to paletteFromHex(0xFF542820, secondaryHex = 0xFFF5EFE6, accentHex = 0xFF8C4A3A, darkHex = 0xFF2B1410),
        "african-savanna-elephant" to paletteFromHex(0xFF858C91, secondaryHex = 0xFFF5F1E6, accentHex = 0xFFB0B8BD, darkHex = 0xFF474D52),
        "asian-elephant" to paletteFromHex(0xFF75706B, secondaryHex = 0xFFEFE9DC, accentHex = 0xFF9E968E, darkHex = 0xFF3D3936),
        "javan-rhinoceros" to paletteFromHex(0xFF6E756B, secondaryHex = 0xFFC9CFC5, accentHex = 0xFFD9CEB8, darkHex = 0xFF383D36),
        "hippopotamus" to paletteFromHex(0xFF7D6970, secondaryHex = 0xFFD9B0BA, accentHex = 0xFF59484E, darkHex = 0xFF3B2E33),
        "lowland-anoa" to paletteFromHex(0xFF47403B, secondaryHex = 0xFFD6CBB8, accentHex = 0xFF2B2622, darkHex = 0xFF1F1B18),
        "babirusa" to paletteFromHex(0xFF8C7466, secondaryHex = 0xFFE8DAC8, accentHex = 0xFF5E4A3E, darkHex = 0xFF3B2E26),
        "malayan-tapir" to paletteFromHex(0xFF2B2E30, secondaryHex = 0xFFF5F3EC, accentHex = 0xFF54595E, darkHex = 0xFF141617),
        "plains-zebra" to paletteFromHex(0xFFF5F4EE, secondaryHex = 0xFF232526, accentHex = 0xFF5C6063, darkHex = 0xFF17191A),
        "platypus" to paletteFromHex(0xFF6E553E, secondaryHex = 0xFFC9A678, accentHex = 0xFF474A4E, darkHex = 0xFF362619),
        "koala" to paletteFromHex(0xFF8C9496, secondaryHex = 0xFFF0F2F0, accentHex = 0xFF2E3234, darkHex = 0xFF4D5456),
        "red-kangaroo" to paletteFromHex(0xFFC96838, secondaryHex = 0xFFF2D4B0, accentHex = 0xFF8C411E, darkHex = 0xFF542510),
        "quokka" to paletteFromHex(0xFF9E7B54, secondaryHex = 0xFFE6CFA8, accentHex = 0xFF6B4F30, darkHex = 0xFF3D2B18),
        "sunda-pangolin" to paletteFromHex(0xFF8C7254, secondaryHex = 0xFFD9C09E, accentHex = 0xFF5E4A34, darkHex = 0xFF3B2D1E),
        "brown-throated-sloth" to paletteFromHex(0xFF8F7B5E, secondaryHex = 0xFFD9CEB4, accentHex = 0xFF5D8047, darkHex = 0xFF453826),
        "capybara" to paletteFromHex(0xFF9E744E, secondaryHex = 0xFFD4AC82, accentHex = 0xFF6B4B2E, darkHex = 0xFF452E1A),
        "giant-anteater" to paletteFromHex(0xFF6E6254, secondaryHex = 0xFFF0EAE0, accentHex = 0xFF262320, darkHex = 0xFF1A1816),
        "nine-banded-armadillo" to paletteFromHex(0xFF9E9285, secondaryHex = 0xFFD9CFC2, accentHex = 0xFF6E6459, darkHex = 0xFF423C34),

        // Birds
        "king-bird-of-paradise" to paletteFromHex(0xFFD93228, secondaryHex = 0xFFFAF6EE, accentHex = 0xFF28A65E, darkHex = 0xFF7A1A14),
        "wilsons-bird-of-paradise" to paletteFromHex(0xFFD9382E, secondaryHex = 0xFFF2C830, accentHex = 0xFF28A6D9, darkHex = 0xFF1E2226),
        "bali-myna" to paletteFromHex(0xFFF5F4EE, secondaryHex = 0xFFE3E6E8, accentHex = 0xFF2878C9, darkHex = 0xFF262C30),
        "resplendent-quetzal" to paletteFromHex(0xFF1F9E6B, secondaryHex = 0xFFD93232, accentHex = 0xFF4AD996, darkHex = 0xFF0E5236),
        "scarlet-macaw" to paletteFromHex(0xFFD92E28, secondaryHex = 0xFFF2C828, accentHex = 0xFF2166C9, darkHex = 0xFF7A1A14),
        "hyacinth-macaw" to paletteFromHex(0xFF2158C9, secondaryHex = 0xFF4A85F0, accentHex = 0xFFF2C828, darkHex = 0xFF123073),
        "palm-cockatoo" to paletteFromHex(0xFF2E3338, secondaryHex = 0xFF545C63, accentHex = 0xFFD93842, darkHex = 0xFF14171A),
        "kakapo" to paletteFromHex(0xFF68943E, secondaryHex = 0xFFA6C968, accentHex = 0xFFD9C054, darkHex = 0xFF344D1B),
        "emperor-penguin" to paletteFromHex(0xFF23303B, secondaryHex = 0xFFF5F7F7, accentHex = 0xFFF2B438, darkHex = 0xFF11181E),
        "american-flamingo" to paletteFromHex(0xFFED6B85, secondaryHex = 0xFFFAB8C6, accentHex = 0xFF232526, darkHex = 0xFFB83E5A),
        "toco-toucan" to paletteFromHex(0xFF232526, secondaryHex = 0xFFFFF8E8, accentHex = 0xFFF27D16, darkHex = 0xFF121314),
        "rhinoceros-hornbill" to paletteFromHex(0xFF26292B, secondaryHex = 0xFFF5F4EE, accentHex = 0xFFE66B1F, darkHex = 0xFF141617),
        "southern-cassowary" to paletteFromHex(0xFF232526, secondaryHex = 0xFF2882C9, accentHex = 0xFFD93838, darkHex = 0xFF544432),
        "mandarin-duck" to paletteFromHex(0xFFE07A24, secondaryHex = 0xFFF5E8CC, accentHex = 0xFF288C6B, darkHex = 0xFF452C4A),
        "indian-peafowl" to paletteFromHex(0xFF1F66B8, secondaryHex = 0xFF28A678, accentHex = 0xFFE6B830, darkHex = 0xFF0E3463),
        "snowy-owl" to paletteFromHex(0xFFF2F5F5, secondaryHex = 0xFFD4DDE0, accentHex = 0xFFE6B828, darkHex = 0xFF5D6A70),
        "bald-eagle" to paletteFromHex(0xFF4D3828, secondaryHex = 0xFFF5F4EE, accentHex = 0xFFF2BE2E, darkHex = 0xFF261B12),
        "javan-hawk-eagle" to paletteFromHex(0xFF8C5428, secondaryHex = 0xFFE8CFA8, accentHex = 0xFFD9A648, darkHex = 0xFF42240E),
        "bee-hummingbird" to paletteFromHex(0xFF28A6C9, secondaryHex = 0xFFE6F0F5, accentHex = 0xFFD9386B, darkHex = 0xFF124D66),
        "shoebill" to paletteFromHex(0xFF6B7F88, secondaryHex = 0xFFB8C7CE, accentHex = 0xFFC9B07A, darkHex = 0xFF38454A),
        "common-kingfisher" to paletteFromHex(0xFF1F92C9, secondaryHex = 0xFFE67328, accentHex = 0xFF4AC9F0, darkHex = 0xFF0E4966),

        // Reptiles & Amphibians
        "komodo-dragon" to paletteFromHex(0xFF7D6B48, secondaryHex = 0xFFB8A67E, accentHex = 0xFFD9B448, darkHex = 0xFF3B301E),
        "panther-chameleon" to paletteFromHex(0xFF28B89A, secondaryHex = 0xFFED5E38, accentHex = 0xFFF2C828, darkHex = 0xFF125C4D),
        "tokay-gecko" to paletteFromHex(0xFF5492B8, secondaryHex = 0xFFC9E2EE, accentHex = 0xFFED682E, darkHex = 0xFF284D66),
        "green-tree-python" to paletteFromHex(0xFF38A64E, secondaryHex = 0xFFF2E66B, accentHex = 0xFF7AD98A, darkHex = 0xFF1A5425),
        "emerald-tree-boa" to paletteFromHex(0xFF289648, secondaryHex = 0xFFF5F2D6, accentHex = 0xFFD9B82E, darkHex = 0xFF144D24),
        "king-cobra" to paletteFromHex(0xFF6B703E, secondaryHex = 0xFFD9C98E, accentHex = 0xFFD93838, darkHex = 0xFF34381B),
        "coral-snake" to paletteFromHex(0xFFD92828, secondaryHex = 0xFFF5D42E, accentHex = 0xFF1E2022, darkHex = 0xFF141617),
        "gila-monster" to paletteFromHex(0xFF232526, secondaryHex = 0xFFED7A28, accentHex = 0xFFF2A638, darkHex = 0xFF121314),
        "leatherback-sea-turtle" to paletteFromHex(0xFF2E5459, secondaryHex = 0xFF9EBFC2, accentHex = 0xFF47858C, darkHex = 0xFF193033),
        "hawksbill-sea-turtle" to paletteFromHex(0xFFB87028, secondaryHex = 0xFFE8C88E, accentHex = 0xFF5D3A14, darkHex = 0xFF38220A),
        "saltwater-crocodile" to paletteFromHex(0xFF527045, secondaryHex = 0xFFC8D49E, accentHex = 0xFF7A9968, darkHex = 0xFF283822),
        "golden-poison-frog" to paletteFromHex(0xFFF2C81F, secondaryHex = 0xFFFFEA70, accentHex = 0xFFFF9E1F, darkHex = 0xFF1B1E20),
        "blue-poison-dart-frog" to paletteFromHex(0xFF2166D9, secondaryHex = 0xFF4A92F5, accentHex = 0xFF1B2028, darkHex = 0xFF0E1420),
        "red-eyed-tree-frog" to paletteFromHex(0xFF47B838, secondaryHex = 0xFFF2C828, accentHex = 0xFFD92828, darkHex = 0xFF2858B8),
        "axolotl" to paletteFromHex(0xFFF2A6C0, secondaryHex = 0xFFFFD9E6, accentHex = 0xFFD94A7A, darkHex = 0xFF9C2E54),
        "fire-salamander" to paletteFromHex(0xFF232628, secondaryHex = 0xFFF2C41F, accentHex = 0xFFFFDB4A, darkHex = 0xFF111314),

        // Fishes
        "whale-shark" to paletteFromHex(0xFF2D6E96, secondaryHex = 0xFFDCF0FA, accentHex = 0xFFFFFFFF, darkHex = 0xFF163A52),
        "great-white-shark" to paletteFromHex(0xFF607888, secondaryHex = 0xFFF2F6F8, accentHex = 0xFF8CA4B5, darkHex = 0xFF2D3B45),
        "great-hammerhead" to paletteFromHex(0xFF5C7582, secondaryHex = 0xFFE3ECF0, accentHex = 0xFF859EA8, darkHex = 0xFF2D3B42),
        "reef-manta-ray" to paletteFromHex(0xFF2E496E, secondaryHex = 0xFFE8F2FA, accentHex = 0xFF5C82B0, darkHex = 0xFF17263B),
        "blue-spotted-ribbontail-ray" to paletteFromHex(0xFFB5A454, secondaryHex = 0xFFEDE6C2, accentHex = 0xFF2896E6, darkHex = 0xFF5E5424),
        "ocellaris-clownfish" to paletteFromHex(0xFFED6B1F, secondaryHex = 0xFFFAF8F2, accentHex = 0xFFFF9E3D, darkHex = 0xFF1C1E20),
        "regal-blue-tang" to paletteFromHex(0xFF1F66D9, secondaryHex = 0xFFF2D428, accentHex = 0xFF1B2026, darkHex = 0xFF0E3473),
        "mandarin-dragonet" to paletteFromHex(0xFF2178D9, secondaryHex = 0xFFED6B24, accentHex = 0xFF38C98C, darkHex = 0xFF113866),
        "pygmy-seahorse" to paletteFromHex(0xFFE06B92, secondaryHex = 0xFFFFC2D6, accentHex = 0xFFF296B5, darkHex = 0xFF8C2E4E),
        "red-lionfish" to paletteFromHex(0xFFD9382E, secondaryHex = 0xFFFAF4E8, accentHex = 0xFF8C221C, darkHex = 0xFF3D1412),
        "napoleon-wrasse" to paletteFromHex(0xFF289E96, secondaryHex = 0xFF8CE0D9, accentHex = 0xFF1F669E, darkHex = 0xFF114D49),
        "asian-arowana" to paletteFromHex(0xFFD93B28, secondaryHex = 0xFFF2A638, accentHex = 0xFFFF6842, darkHex = 0xFF7A1D12),
        "humpback-anglerfish" to paletteFromHex(0xFF2E3045, secondaryHex = 0xFF5E6285, accentHex = 0xFF68FFF0, darkHex = 0xFF161724),
        "indonesian-coelacanth" to paletteFromHex(0xFF6E5C4E, secondaryHex = 0xFFBFB09E, accentHex = 0xFF9C8A78, darkHex = 0xFF362C24),
        "betta-splendens" to paletteFromHex(0xFF2858D9, secondaryHex = 0xFFD9286B, accentHex = 0xFF5CA6FF, darkHex = 0xFF12286E),
        "leafy-seadragon" to paletteFromHex(0xFFBA9E38, secondaryHex = 0xFFE6D478, accentHex = 0xFF7A9C38, darkHex = 0xFF5E4E14),
        "spotted-pufferfish" to paletteFromHex(0xFFE8B442, secondaryHex = 0xFFFAF2D4, accentHex = 0xFF8C6214, darkHex = 0xFF2D2312),
        "blue-ringed-octopus" to paletteFromHex(0xFFD9B878, secondaryHex = 0xFFF5E6C2, accentHex = 0xFF1F9EFF, darkHex = 0xFF5E4B28),
        "giant-pacific-octopus" to paletteFromHex(0xFFC85238, secondaryHex = 0xFFF2A694, accentHex = 0xFF8C2D1A, darkHex = 0xFF54190E),
        "flamboyant-cuttlefish" to paletteFromHex(0xFFB8287E, secondaryHex = 0xFFF2C828, accentHex = 0xFF6B289E, darkHex = 0xFF1B191E),
        "chambered-nautilus" to paletteFromHex(0xFFF2E8D4, secondaryHex = 0xFFD99E68, accentHex = 0xFFA64B28, darkHex = 0xFF5C2814),
        "blue-dragon-nudibranch" to paletteFromHex(0xFF2885E6, secondaryHex = 0xFFF2F7FA, accentHex = 0xFF113878, darkHex = 0xFF0A1F42),
        "monarch-butterfly" to paletteFromHex(0xFFED7A1F, secondaryHex = 0xFFFFB84A, accentHex = 0xFFFAF8F2, darkHex = 0xFF1A1C1E),
        "blue-morpho-butterfly" to paletteFromHex(0xFF1F85F2, secondaryHex = 0xFF68C2FF, accentHex = 0xFF2B221B, darkHex = 0xFF0E3473),
        "orchid-mantis" to paletteFromHex(0xFFF2B0CC, secondaryHex = 0xFFFAF5F7, accentHex = 0xFFD96B96, darkHex = 0xFF7D3452),
        "asian-honey-bee" to paletteFromHex(0xFFF2B81F, secondaryHex = 0xFF232220, accentHex = 0xFFC9ECFF, darkHex = 0xFF141312),
        "jewel-beetle" to paletteFromHex(0xFF1FB875, secondaryHex = 0xFF68F0AD, accentHex = 0xFFD9386B, darkHex = 0xFF0E5C3A),
        "hercules-beetle" to paletteFromHex(0xFF8C9238, secondaryHex = 0xFFC9CC68, accentHex = 0xFF232524, darkHex = 0xFF141615),
        "peacock-mantis-shrimp" to paletteFromHex(0xFF1FA682, secondaryHex = 0xFFED5E2E, accentHex = 0xFF2885F2, darkHex = 0xFF0E4D3B),
        "peacock-spider" to paletteFromHex(0xFF2885D9, secondaryHex = 0xFFED4A2E, accentHex = 0xFFF2C828, darkHex = 0xFF1A1E24),
        "emperor-scorpion" to paletteFromHex(0xFF2D3642, secondaryHex = 0xFF4F5E73, accentHex = 0xFF38C9C9, darkHex = 0xFF12161C),
        "moon-jellyfish" to paletteFromHex(0xFF9EBBE6, secondaryHex = 0xFFDCE8FA, accentHex = 0xFFED7AB8, darkHex = 0xFF4A6696),
        "portuguese-man-o-war" to paletteFromHex(0xFF6E5CD9, secondaryHex = 0xFFB0A6F5, accentHex = 0xFFED6BA6, darkHex = 0xFF2E2278),
        "giant-tube-worm" to paletteFromHex(0xFFE6E3DA, secondaryHex = 0xFFB8B4AA, accentHex = 0xFFE02E2E, darkHex = 0xFF5C1414),
        "sea-angel" to paletteFromHex(0xFF9ED4F5, secondaryHex = 0xFFE6F5FF, accentHex = 0xFFED7A54, darkHex = 0xFF3A7396),
    )
}
