# PlayVerse

A modern, dark-themed Android game-store frontend built with Jetpack Compose and Material 3, pixel-matched against `design-reference/design-mockup-design.webp`.

---

## Screenshots

| Home | Game detail | Store |
|------|-------------|-------|
| _add screenshot_ | _add screenshot_ | _add screenshot_ |

> Screenshots are not yet committed. Run the app on an emulator (Pixel 7, API 34, dark mode) and drop the captures into `docs/screenshots/`.

---

## Run instructions

### Prerequisites

- **Android Studio Ladybug (2024.2.1)** or newer
- **JDK 17** (Studio bundles one)
- **Android SDK 35** + a Pixel-class emulator on API 34/35

### First-time setup

This repository is checked in without the Gradle wrapper JAR (binary files don't round-trip cleanly through generated commits). Generate it once:

```bash
# From the project root, with Gradle 8.9+ on PATH:
gradle wrapper --gradle-version 8.9
```

…or simply open the project in Android Studio — the IDE detects the missing wrapper and offers to fetch it on first sync.

### Build & run

```bash
./gradlew :app:assembleDebug         # debug APK
./gradlew :app:installDebug          # install on connected device
./gradlew :app:connectedAndroidTest  # (no tests yet)
```

In Android Studio: pick **app** in the run config dropdown, choose an emulator, hit **Run**.

The debug APK forces dark mode regardless of system setting — toggling system theme will not affect the app.

---

## Architecture

```
ui  ──► screens   each screen owns a ViewModel (StateFlow) and a @Composable
        components small, preview-able building blocks
        theme      Color / Type / Shape / Theme — single source of design tokens

data ─► model     Game, Banner, Category, GameRating
        repo      GameRepository — in-memory `object` exposing StateFlow,
                  designed so a Retrofit-backed implementation can drop in
                  later by emitting into the same flows

navigation ─►   Screen sealed routes + PlayVerseNavHost (nested graphs so
                Detail keeps the Home tab highlighted)
```

### Key conventions

- **No hardcoded colors** outside `ui/theme/Color.kt`. Tokens that don't fit Material 3's `ColorScheme` (`surfaceElevated`, `divider`, `accentRed`, etc.) are exposed via the `PlayVerseTheme.colors` extension.
- **No hardcoded strings** in composables. All user-facing copy lives in `res/values/strings.xml`.
- **No DI framework yet.** `GameRepository` is a Kotlin `object`. ViewModels are constructed via `viewModel()` (or a small explicit factory for `GameDetailViewModel`, which needs the navArg `gameId`). Hilt can be added later by promoting the `object` to a `@Singleton` class and binding it.
- **Mock data** is keyed by stable IDs so [picsum.photos](https://picsum.photos) cover URLs (`https://picsum.photos/seed/playverse-{id}/...`) cache deterministically.
- **Edge-to-edge** is enabled via `enableEdgeToEdge()` in `MainActivity`. Each screen handles its own status- and navigation-bar insets via `windowInsetsPadding`.
- **Dark theme is forced.** Light system theme is intentionally ignored to preserve the brand.

### Design tokens (extracted from spec)

| Token              | Hex       |
|--------------------|-----------|
| background         | `#0E0B1A` |
| surface            | `#161227` |
| surfaceElevated    | `#1E1A30` |
| primary            | `#A78BFA` |
| primaryPressed     | `#8B5CF6` |
| textPrimary        | `#FFFFFF` |
| textSecondary      | `#A0A0B8` |
| textMuted          | `#6B6880` |
| accentRed          | `#EF4444` |
| divider            | `#2A2740` |

Typography: `Inter` / `SF Pro` fallback via `FontFamily.Default`. Display 28sp/700, Title 20sp/700, Body 14sp/400, Caption 12sp/500.

Shapes: cards `16dp`, banners `20dp`, chips & buttons full-pill (`50%`).

Spacing: screen padding `20dp`, section gap `24dp`, card gap `12dp`.

---

## Roadmap

- [ ] Wire a real Retrofit + OkHttp data source behind `GameRepository`
- [ ] Add Hilt for DI; promote `GameRepository` to a `@Singleton` class
- [ ] Real search + library + profile screens
- [ ] Persist favorites to DataStore
- [ ] Unit tests for ViewModels and repository
- [ ] Compose UI tests for Home → Detail navigation
- [ ] CI: GitHub Actions running `assembleDebug` + `lint`

---

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── java/com/playverse/app/
│   ├── PlayVerseApp.kt
│   ├── MainActivity.kt
│   ├── ui/
│   │   ├── theme/{Color, Type, Shape, Theme}.kt
│   │   ├── components/{BadgeLabel, BottomNav, FeaturedBanner,
│   │   │              FilterChipRow, GameCard, GameListItem,
│   │   │              PriceTag, SectionHeader}.kt
│   │   └── screens/
│   │       ├── home/{HomeScreen, HomeViewModel}.kt
│   │       ├── detail/{GameDetailScreen, GameDetailViewModel}.kt
│   │       ├── store/{StoreScreen, StoreViewModel}.kt
│   │       ├── search/SearchScreen.kt
│   │       ├── library/LibraryScreen.kt
│   │       ├── profile/ProfileScreen.kt
│   │       └── common/ComingSoonScaffold.kt
│   ├── data/
│   │   ├── model/{Game, Category, Banner, GameRating}.kt
│   │   └── repo/GameRepository.kt
│   └── navigation/{Screen, PlayVerseNavHost}.kt
└── res/
    ├── values/{strings, colors, themes}.xml
    ├── values-night/themes.xml
    └── xml, drawable, mipmap-anydpi-v26
```

---

## Developed By

<div align="center">

<img width="380" height="420" alt="engr-mejba-ahmed" src="https://github.com/user-attachments/assets/83e72c39-5eaa-428a-884b-cb4714332487" />


### **Engr Mejba Ahmed**

**AI Developer | Software Engineer | Entrepreneur**

[![Portfolio](https://img.shields.io/badge/Portfolio-mejba.me-10B981?style=for-the-badge&logo=google-chrome&logoColor=white)](https://www.mejba.me)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/mejba)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/mejba13)

</div>

---

## Hire / Work With Me

I build AI-powered applications, mobile apps, and enterprise solutions. Let's bring your ideas to life!

| Platform | Description | Link |
|----------|-------------|------|
| **Fiverr** | Custom builds, integrations, performance optimization | [fiverr.com/s/EgxYmWD](https://www.fiverr.com/s/EgxYmWD) |
| **Mejba Personal Portfolio** | Full portfolio & contact | [mejba.me](https://www.mejba.me) |
| **Ramlit Limited** | Software development company | [ramlit.com](https://www.ramlit.com) |
| **ColorPark Creative Agency** | UI/UX & creative solutions | [colorpark.io](https://www.colorpark.io) |
| **xCyberSecurity** | Global cybersecurity services | [xcybersecurity.io](https://www.xcybersecurity.io) |

---

