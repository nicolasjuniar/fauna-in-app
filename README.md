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
│   │   └── seed/                     # Modular English seed files (131 species, 7 phyla, 24 classes)
│   ├── dto/                          # AnimalDto
│   ├── mapper/                       # AnimalMapper (DTO -> Domain)
│   ├── datasource/                   # SqliteFaunaLocalDataSource & SqliteBookmarkLocalDataSource
│   └── repository/                   # FaunaRepositoryImpl & BookmarkRepositoryImpl
└── presentation/
    ├── common/                       # ViewModelFactory helper
    ├── theme/                        # Natural-history palette & serif/sans typography (Light & Dark)
    ├── components/                   # AnimalCard, ConservationBadge, TaxonomyBreadcrumbs, TaxonomyRankChip
    ├── navigation/                   # FaunaDestination, BottomNavTab, FaunaApp (NavHost)
    └── feature/                      # Strict UDF (Contract + ViewModel + Screen)
        ├── home/                     # Full species-first catalog (131 species) with quick class filters & sort
        ├── taxonomy/                 # Interactive taxonomic tree browser with breadcrumbs
        ├── search/                   # Search across common/scientific names, taxa, regions & habitats
        ├── saved/                    # Persistent bookmarked collection with Undo snackbar
        └── detail/                   # Full profile + interactive 7-rank taxonomic classification table
```

## Pre-Seeded SQLite Database

On first launch, `FaunaDatabaseHelper` creates `fauna_encyclopedia.db` with foreign keys and indexes and seeds:
- **`animals`** table with **131 species** spanning **7 Phyla** (`Chordata`, `Arthropoda`, `Mollusca`, `Cnidaria`, `Echinodermata`, `Porifera`, `Annelida`) and **24 Classes**
- **`animal_fun_facts`** relational table linked to `animals(id)` (`ON DELETE CASCADE`)
- **`bookmarks`** table pre-populated with 5 starter favorites (`Komodo Dragon`, `Snow Leopard`, `Blue Whale`, `Peacock Mantis Shrimp`, `Greater Blue-Ringed Octopus`) so every tab has rich content immediately on launch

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
