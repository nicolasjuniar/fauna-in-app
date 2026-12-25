# Fauna in App

An English-language animal encyclopedia organized by **scientific taxonomy** (`Kingdom → Phylum → Class → Order → Family → Genus → Species`), built with **Jetpack Compose**, **Clean Architecture**, **Unidirectional Data Flow (UDF)**, **Repository Pattern**, **UseCases**, and a **pre-seeded local SQLite database**.

- **Project Name:** `Fauna in App`
- **Package / Application ID:** `juniar.nicolas.fauna.in.app`
- **Location:** `~/project/compose/fauna-in-app`

## Architecture

```text
app/src/main/java/juniar/nicolas/fauna/in/app/
├── di/
│   └── AppContainer.kt               # Manual DI container
├── domain/                           # Pure Kotlin (zero Android imports)
│   ├── model/                        # Animal, TaxonomyInfo, TaxonomyNode, ConservationStatus, EncyclopediaStats
│   ├── repository/                   # FaunaRepository & BookmarkRepository interfaces
│   └── usecase/                      # Single-responsibility UseCases
├── data/
│   ├── database/
│   │   ├── FaunaDatabaseContract.kt  # Normalized SQLite schema (animals, animal_fun_facts, bookmarks)
│   │   ├── FaunaDatabaseHelper.kt    # SQLiteOpenHelper that auto-seeds on first launch
│   │   └── seed/                     # Modular English seed files (213 species, 9 phyla, 29 classes)
│   ├── dto/                          # AnimalDto
│   ├── mapper/                       # AnimalMapper (DTO -> Domain)
│   ├── datasource/                   # SqliteFaunaLocalDataSource & SqliteBookmarkLocalDataSource
│   └── repository/                   # FaunaRepositoryImpl & BookmarkRepositoryImpl
└── presentation/
    ├── common/                       # ViewModelFactory helper
    ├── theme/                        # Natural-history palette & serif/sans typography (Light & Dark)
    ├── components/                   # AnimalCard, AnimalSpriteBadge (16x16 pixel art), ConservationBadge, TaxonomyBreadcrumbs
    ├── navigation/                   # FaunaDestination, BottomNavTab, FaunaApp (NavHost)
    └── feature/                      # Strict UDF (Contract + ViewModel + Screen)
        ├── home/                     # Full species-first catalog (213 species) with quick class filters & sort
        ├── taxonomy/                 # Interactive taxonomic tree browser with breadcrumbs
        ├── search/                   # Search across common/scientific names, taxa, regions & habitats
        ├── saved/                    # Persistent bookmarked collection with Undo snackbar
        ├── stats/                    # Reading progress, IUCN breakdown & phylum insights
        ├── settings/                 # Language switcher (EN / ID), data summary & progress reset
        ├── onboarding/               # First-launch language picker (English / Bahasa Indonesia)
        └── detail/                   # Full profile + interactive 7-rank taxonomic classification table
```

## Pre-Seeded SQLite Database

On first launch, `FaunaDatabaseHelper` (`DATABASE_VERSION = 3`) creates `fauna_encyclopedia.db` with foreign keys, indexes, and **non-destructive upgrades** (`UPDATE` + `INSERT IGNORE` so user `bookmarks` and `discovered_species` are never wiped on catalog updates):
- **`animals`** table with **213 species** spanning **9 Phyla** (`Chordata`, `Arthropoda`, `Mollusca`, `Cnidaria`, `Echinodermata`, `Porifera`, `Annelida`, `Ctenophora`, `Platyhelminthes`), **29 Classes**, **100 Orders**, and **171 Families**
- **`animal_fun_facts`** relational table linked to `animals(id)` (`ON DELETE CASCADE`)
- **`bookmarks`** table pre-populated with 6 starter favorites on fresh install only
- **`discovered_species`** table tracking species whose profile has been opened for the **Stats & Progress** tab

## Pixel-Art Species Sprites

Every species card and detail header renders a crisp **16×16 retro Pokémon-style pixel-art sprite** via Jetpack Compose `Canvas` (`AnimalSpriteBadge`), matching each species silhouette and custom color palette—with a gentle 2-frame idle bounce on the detail screen.

## Package Name Note

Because `in` is a Kotlin keyword, Kotlin source files escape it with backticks:

```kotlin
package juniar.nicolas.fauna.`in`.app
```

Directory paths, `build.gradle.kts`, and `AndroidManifest.xml` remain `juniar.nicolas.fauna.in.app`.

## Build & Test

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
