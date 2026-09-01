# AllChrono — Android Take-Home

A native Android watch marketplace listing built with **Kotlin, Jetpack Compose, MVVM, and Clean Architecture**.

The application consumes the supplied local watch dataset and presents the watches in a responsive, incrementally loaded grid. Product images are loaded from the network with graceful loading and error states.

---

## Overview

AllChrono is a marketplace for buying and selling watches.

The objective of this take-home was to build a production-minded watch listing screen using the provided dataset of approximately 1,000 watches.

The implementation focuses on:

- Clean and maintainable architecture
- Modern Android development with Jetpack Compose
- Search and filtering
- Price sorting
- Incremental loading of listing items
- Network-based product images
- Offline-aware behavior
- Graceful image loading failures
- A polished marketplace-oriented UI

The supplied dataset is treated as a snapshot of a production API, while the images are intentionally loaded over the network to simulate real product imagery.

---

## Screenshots

| Splash | Listing | Detail |
|---|---|---|
| ![Splash screen](docs/screenshots/splash.png) | ![Watch listing grid](docs/screenshots/listing.png) | ![Watch detail screen](docs/screenshots/detail.png) |

| Filter & Sort | Search | Empty state | Offline |
|---|---|---|---|
| ![Filter and sort bottom sheet](docs/screenshots/filter_sheet.png) | ![Search results for "Submariner"](docs/screenshots/search_results.png) | ![No results empty state](docs/screenshots/empty_state.png) | ![Offline listing with image placeholders](docs/screenshots/offline.png) |

All screenshots are from the actual running app on an Android emulator.

---

# Features

### Watch Listing
- Two-column scrollable watch grid
- Watch image
- Brand / make
- Model
- Price and currency
- Stable item keys for efficient Compose rendering

### Watch Detail
Tapping a card opens a detail screen with a larger version of the image and the full record: make, model, price, reference ID, and currency. It reuses the `Watch` object already held by the list's ViewModel rather than re-fetching anything.

### Incremental Loading

The UI initially displays **10 watches**.

As the user approaches the end of the currently visible list, another batch of 10 watches is made available.

```text
Initial
  │
  ├── Watches 1–10
  │
  ▼
Near bottom
  │
  ├── Watches 11–20
  │
  ▼
Near bottom
  │
  ├── Watches 21–30
  │
  ▼
  ...
```

This keeps the presentation layer lightweight while still allowing the complete dataset to be browsed.

### Search

Users can search the listing by watch model and make.

Search is case-insensitive and is applied to the local dataset.

Examples:

```text
Rolex
Submariner
Speedmaster
Cartier Tank
```

### Price Filtering

Users can specify:

- Minimum price
- Maximum price

Example:

```text
$5,000 → $20,000
```

Only watches within the selected range are displayed.

### Price Sorting

Supported sorting options:

- Default
- Price: Low → High
- Price: High → Low

### Network Images

Watch metadata comes from the bundled JSON dataset, while product images are loaded from their supplied network URLs.

Image states are handled explicitly:

```text
Loading
   │
   ├── Success ───────► Display image
   │
   └── Failure ───────► Display placeholder
```

### Offline-Aware Behavior

The application checks connectivity during startup.

However, the local watch dataset does **not** depend on an internet connection.

```text
                    ┌───────────────┐
                    │  Application  │
                    └───────┬───────┘
                            │
                            ▼
                    ┌───────────────┐
                    │ Splash Screen │
                    └───────┬───────┘
                            │
                    Check connectivity
                            │
                ┌───────────┴───────────┐
                │                       │
             Online                  Offline
                │                       │
                └───────────┬───────────┘
                            ▼
                    Load local JSON
                            │
                            ▼
                    Display listings
                            │
                            ▼
               Load remote product images
                            │
                 ┌──────────┴──────────┐
                 │                     │
              Success               Failure
                 │                     │
                 ▼                     ▼
             Image shown          Placeholder
```

This separation means that loss of network connectivity does not prevent the user from browsing the available watch metadata.

---

# Tech Stack

| Area | Technology |
|---|---|
| Platform | Android |
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | Clean Architecture + MVVM |
| Async | Kotlin Coroutines / Flow |
| Image Loading | Coil |
| Dependency Injection | Hilt |
| Data Source | Local JSON |
| Connectivity | Android Connectivity APIs |
| UI Components | Material 3 |
| Grid | Compose `LazyVerticalGrid` |

---

# Architecture

The application uses a **lightweight Clean Architecture with MVVM**.

The intention is not to introduce unnecessary enterprise-level abstraction. Instead, the architecture creates clear boundaries between:

1. Presentation
2. Domain
3. Data

```mermaid
flowchart TD
    UI["Compose UI"] --> VM["ViewModel"]
    VM --> UC["Use Cases"]
    UC --> RI["Repository Interface"]
    RI --> RD["Repository Implementation"]
    RD --> DS["Local JSON Data Source"]
    DS --> DTO["DTO"]
    DTO --> MAP["Mapper"]
    MAP --> DOMAIN["Domain Model"]
```

### Layer Responsibilities

#### Presentation

Responsible for:

- Compose screens
- UI state
- User interactions
- ViewModels
- Rendering loading/error/empty states

The ViewModel acts as the bridge between UI events and application/domain logic.

```text
User Action
    ↓
Compose
    ↓
ViewModel
    ↓
Use Case
```

#### Domain

Contains application/business concepts independent of Android implementation details.

Examples:

- Watch domain model
- Repository contracts
- Search/filter/sort use cases

The domain layer does not know where the data comes from.

```text
Domain
  │
  ├── knows WHAT data is required
  │
  └── does not know HOW data is stored
```

#### Data

Responsible for implementation details:

- Reading the JSON asset
- DTO representation
- Mapping DTO → domain model
- Repository implementation

This means the local JSON source can eventually be replaced by a real API without forcing changes throughout the presentation layer.

---

# Why Clean Architecture + MVVM?

A natural question for a project of this size is:

> Why not just use MVVM?

For a small application, **MVVM alone would absolutely be capable of solving the problem**.

However, this assignment explicitly asks us to treat the supplied dataset as a snapshot of a production API and encourages production-minded decisions and discussion of trade-offs.

The additional Clean Architecture boundaries provide a useful separation:

```text
MVVM answers:
"How does the UI communicate with application logic?"

Clean Architecture answers:
"How do we organize application logic and infrastructure so
that each part can evolve independently?"
```

### MVVM alone

A simplified MVVM implementation could look like:

```text
Compose
   ↓
ViewModel
   ↓
Repository
   ↓
JSON
```

That would be perfectly reasonable for a small prototype.

### Our approach

We instead use:

```text
Compose
   ↓
ViewModel
   ↓
Use Case
   ↓
Repository Interface
   ↓
Repository Implementation
   ↓
Data Source
```

This gives us clearer boundaries without introducing unnecessary complexity.

### Why this is useful for AllChrono

The current application uses a local JSON snapshot.

A realistic next step could be:

```text
Current
Local JSON
    ↓
Repository

Future
REST API
    ↓
Repository
```

The ViewModel and domain logic can remain largely unchanged because they depend on the repository abstraction rather than the underlying data source.

This is the primary reason for choosing Clean Architecture here: **maintainability and replaceability**, rather than simply adding layers for the sake of adding layers.

---

# Project Architecture

```mermaid
flowchart LR
    subgraph Presentation
        Screens["Compose Screens"]
        Components["UI Components"]
        ViewModels["ViewModels"]
        State["UI State"]
    end
    subgraph Domain
        Models["Domain Models"]
        UseCases["Use Cases"]
        Contracts["Repository Contracts"]
    end
    subgraph Data
        Repository["Repository Implementations"]
        DataSource["Local JSON Data Source"]
        DTO["DTOs"]
        Mapper["Mappers"]
    end

    Screens --> ViewModels
    Components --> Screens
    ViewModels --> State
    ViewModels --> UseCases
    UseCases --> Contracts
    Contracts --> Repository
    Repository --> DataSource
    DataSource --> DTO
    DTO --> Mapper
    Mapper --> Models
```

---

# Data Flow

The complete watch data flow is:

```mermaid
flowchart TD
    JSON["watches.json"]
    JSON --> DS["Local Data Source"]
    DS --> DTO["Watch DTO"]
    DTO --> Mapper["DTO → Domain Mapper"]
    Mapper --> Repository["Watch Repository"]
    Repository --> UseCase["Get Watches Use Case"]
    UseCase --> VM["Watch List ViewModel"]
    VM --> Filter["Search / Price Filter / Sort"]
    Filter --> Pagination["Incremental Pagination"]
    Pagination --> UI["LazyVerticalGrid"]
    UI --> Card["Watch Card"]
```

The supplied records contain the following core fields:

```json
{
  "id": "w-0001",
  "make": "Rolex",
  "model": "Submariner Date",
  "price": 14500,
  "currency": "USD",
  "imageUrl": "https://..."
}
```

The dataset contains varied watch brands/models and network image URLs.

---

# Search, Filtering & Sorting

Filtering is performed against the locally loaded dataset.

```mermaid
flowchart TD
    ALL["All Watches"]
    ALL --> SEARCH["Model / Make Search"]
    SEARCH --> PRICE["Minimum / Maximum Price"]
    PRICE --> SORT["Price Sorting"]
    SORT --> PAGINATION["Pagination"]
    PAGINATION --> RESULTS["Visible Results"]
```

The order is intentional.

We first determine the relevant dataset and ordering, then expose it incrementally to the UI.

When search/filter criteria change, pagination is reset so that the user starts from the first result set.

```text
Filter changed
      ↓
Recalculate results
      ↓
Reset visible count
      ↓
Display first 10
      ↓
Load more while scrolling
```

Search matching is plain case-insensitive substring matching against `make`, `model`, and the combined `"$make $model"` string — so a make alone ("Rolex"), a model alone ("Submariner"), or a combined query ("Rolex Submariner") all resolve sensibly. Being a substring match, a query can also match mid-word (e.g. "rol" matches "Cont**rol**" in "Master Control Date") — this was a deliberate choice over word-prefix matching, to keep the broadest recall for a small catalogue.

---

# Incremental Loading Strategy

The assignment provides approximately 1,000 watches.

Rendering every item as a visible UI element at once is unnecessary.

Instead, the implementation uses incremental presentation:

```text
Dataset
  │
  ├── 1,000 watches
  │
  ▼
Filtered / sorted dataset
  │
  ▼
Visible count = 10
  │
  ▼
LazyVerticalGrid
  │
  ▼
Near end?
  │
  ├── No → Continue
  │
  └── Yes
        ↓
   Increase visible count
        ↓
      +10 items
```

The UI uses Compose's lazy grid mechanism, which is appropriate for a potentially large scrolling collection.

---

# Image Loading

The dataset provides the image URLs, but images are deliberately retrieved over the network to mimic real marketplace product imagery.

The image lifecycle is:

```mermaid
stateDiagram-v2
    [*] --> Loading
    Loading --> Success
    Loading --> Error
    Success --> [*]
    Error --> [*]
```

### Loading

A neutral loading state prevents sudden layout changes while the image is being retrieved.

### Success

The remote image is displayed inside the watch card.

### Error

A dedicated placeholder is displayed instead of a broken image.

This ensures that one unavailable image does not affect the rest of the listing. When the device is offline, the card skips the network request entirely and shows the placeholder directly, rather than waiting on a request that's bound to fail.

---

# Connectivity Strategy

Connectivity is checked during the splash/startup flow.

```mermaid
flowchart TD
    START["App Launch"] --> SPLASH["Splash"]
    SPLASH --> NETWORK["Connectivity Check"]
    NETWORK --> ONLINE["Online"]
    NETWORK --> OFFLINE["Offline"]
    ONLINE --> DATA["Load Local Dataset"]
    OFFLINE --> DATA
    DATA --> LIST["Watch Listing"]
    LIST --> IMAGE["Network Image"]
    IMAGE --> SUCCESS["Image Loaded"]
    IMAGE --> FAILURE["Image Failed"]
    FAILURE --> PLACEHOLDER["Placeholder"]
```

A key design decision is that **connectivity and data availability are independent concerns**.

The dataset is local, therefore:

> No internet connection should not prevent users from browsing watch metadata.

Internet connectivity primarily affects the remote image experience. The check itself never blocks navigation — the splash screen has a fixed, short minimum duration rather than waiting on the connectivity result — and `WatchListViewModel` keeps observing connectivity continuously while the listing is visible, so the offline banner and image behavior react live if the device's network state changes mid-session.

---

# File Structure

The project follows a feature-oriented Clean Architecture structure. This is the actual repository tree:

```text
.
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/wrapper/
│
├── docs/
│   └── screenshots/
│       ├── splash.png
│       ├── listing.png
│       ├── detail.png
│       ├── filter_sheet.png
│       ├── search_results.png
│       ├── empty_state.png
│       └── offline.png
│
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   │
        │   ├── assets/
        │   │   └── watches.json
        │   │
        │   ├── res/
        │   │   ├── drawable/
        │   │   │   ├── ic_launcher_background.xml
        │   │   │   └── ic_launcher_foreground.xml
        │   │   ├── mipmap-anydpi-v26/
        │   │   │   ├── ic_launcher.xml
        │   │   │   └── ic_launcher_round.xml
        │   │   └── values/
        │   │       ├── colors.xml
        │   │       ├── strings.xml
        │   │       └── themes.xml
        │   │
        │   └── java/com/allchrono/
        │       ├── AllChronoApplication.kt
        │       ├── MainActivity.kt
        │       │
        │       ├── core/
        │       │   ├── network/
        │       │   │   ├── ConnectivityObserver.kt
        │       │   │   └── AndroidConnectivityObserver.kt
        │       │   └── util/
        │       │       └── CurrencyFormatter.kt
        │       │
        │       ├── data/
        │       │   ├── datasource/
        │       │   │   └── WatchLocalDataSource.kt
        │       │   ├── dto/
        │       │   │   └── WatchDto.kt
        │       │   ├── mapper/
        │       │   │   └── WatchMapper.kt
        │       │   └── repository/
        │       │       └── WatchRepositoryImpl.kt
        │       │
        │       ├── di/
        │       │   ├── AppModule.kt
        │       │   └── RepositoryModule.kt
        │       │
        │       ├── domain/
        │       │   ├── model/
        │       │   │   ├── SortOrder.kt
        │       │   │   ├── Watch.kt
        │       │   │   └── WatchFilter.kt
        │       │   ├── repository/
        │       │   │   └── WatchRepository.kt
        │       │   └── usecase/
        │       │       ├── FilterWatchesUseCase.kt
        │       │       └── GetWatchesUseCase.kt
        │       │
        │       └── presentation/
        │           ├── splash/
        │           │   ├── SplashScreen.kt
        │           │   ├── SplashUiState.kt
        │           │   └── SplashViewModel.kt
        │           ├── theme/
        │           │   ├── Color.kt
        │           │   ├── Theme.kt
        │           │   └── Type.kt
        │           └── watches/
        │               ├── FilterBottomSheet.kt
        │               ├── WatchCard.kt
        │               ├── WatchDetailScreen.kt
        │               ├── WatchListScreen.kt
        │               ├── WatchListUiState.kt
        │               ├── WatchListViewModel.kt
        │               └── components/
        │                   ├── EmptyState.kt
        │                   ├── SearchBar.kt
        │                   └── WatchImage.kt
        │
        └── test/java/com/allchrono/
            ├── domain/usecase/
            │   └── FilterWatchesUseCaseTest.kt
            └── presentation/watches/
                └── WatchListViewModelTest.kt
```

The important architectural rule is:

```text
Presentation
     ↓
Domain
     ↓
Data
```

rather than allowing UI code to directly read or manipulate the JSON source.

---

# Key Engineering Decisions

## 1. Native Android + Jetpack Compose

The assignment allowed either native iOS or Android.

Android was selected because it enables fast development with Kotlin and Compose while providing a modern declarative UI architecture.

Compose also makes the grid, state-driven UI, loading states and filter interactions straightforward to express.

---

## 2. Clean Architecture + MVVM

MVVM provides lifecycle-aware presentation state management.

Clean Architecture establishes boundaries around the domain and data layers.

Together they provide:

- Testability
- Separation of concerns
- Replaceable data sources
- Easier future API integration
- Clear ownership of responsibilities

The architecture remains intentionally lightweight because this is a single-screen take-home rather than a large multi-module application. There's no `di/AppModule.kt` full of unrelated `@Provides` methods for the sake of matching a diagram — everything not bound via `@Binds` (the repository, the connectivity observer) is a plain `@Inject constructor()` class, so `AppModule.kt` only contains the one binding that actually needs one.

---

## 3. Local JSON Instead of a Database

The supplied dataset is a static snapshot.

Introducing Room or another database would add persistence complexity without providing meaningful value for this assignment.

Therefore:

```text
watches.json
     ↓
Local Data Source
     ↓
Repository
```

is sufficient. The repository caches the parsed list in memory after the first successful load, so repeated calls (e.g. from the detail screen's parent) don't re-read or re-parse the asset.

If the product later requires:

- offline persistence,
- favorites,
- local user state,
- caching,
- synchronization,

then a database/cache layer could be introduced.

---

## 4. Network Images

The assignment explicitly asks for product images to be loaded over the network.

Therefore, the application does not convert the image URLs into local assets.

This better simulates the behavior of a real marketplace where product imagery originates from a remote service/CDN.

---

## 5. Incremental Loading

The source contains approximately 1,000 records.

The listing exposes them in batches of 10 to satisfy the assignment requirement while keeping the presentation state intentionally small.

This is presentation-level pagination rather than simulated network pagination because the source itself is local.

If the production API were introduced later, the same conceptual interface could evolve into server-side pagination.

---

## 6. Connectivity Check

Connectivity is checked during splash because the application has a network-dependent part: product images.

However, the local dataset remains accessible when offline.

This avoids an unnecessary "no internet = no application" dependency.

---

## 7. Graceful Image Failure

Product imagery is an external dependency.

A marketplace should not allow one failed image request to break the listing.

Therefore:

```text
Image unavailable
       ↓
Placeholder
       ↓
User can still see
brand + model + price
```

This makes the UI resilient to transient network failures, unavailable URLs and offline states.

---

## 8. Watch Detail Screen

The original brief scoped this out ("Do NOT add: watch detail screen"), on the reasoning that a single listing screen is the actual assessment surface. That trade-off still stands as the *default* recommendation for a take-home this size — but it was added here after initial delivery, on direct request, as a small, natural extension of tapping a card in a real marketplace app.

It's intentionally minimal: no navigation library, no re-fetch (the already-loaded `Watch` is passed straight from the list's ViewModel to the detail screen via a callback), and it reuses the same image-loading component as the grid card. Offline state on the detail screen is a snapshot taken at tap time rather than continuously observed — a live `ConnectivityObserver` on a single, short-lived screen wasn't worth the extra plumbing, and Coil's own error placeholder still covers the failure case regardless.

---

# UI Structure

Conceptually, the primary screen is:

```text
┌────────────────────────────────────┐
│              AllChrono             │
│                                    │
│  🔍 Search watches...        ⚙     │
│                                    │
│  ┌─────────────┐ ┌─────────────┐   │
│  │             │ │             │   │
│  │    IMAGE    │ │    IMAGE    │   │
│  │             │ │             │   │
│  ├─────────────┤ ├─────────────┤   │
│  │ Rolex       │ │ Omega       │   │
│  │ Submariner  │ │ Speedmaster │   │
│  │ $14,500     │ │ $7,200      │   │
│  └─────────────┘ └─────────────┘   │
│                                    │
│  ┌─────────────┐ ┌─────────────┐   │
│  │             │ │             │   │
│  │    IMAGE    │ │    IMAGE    │   │
│  │             │ │             │   │
│  └─────────────┘ └─────────────┘   │
│                                    │
│             Loading...             │
└────────────────────────────────────┘
```

See the [Screenshots](#screenshots) section above for how this actually renders.

The visual direction intentionally aims for a premium marketplace feel:

- Minimal
- Clean
- Strong typography
- Consistent spacing
- Product-focused cards
- Clear pricing
- Subtle visual hierarchy

---

# State Management

The UI is state-driven.

Conceptually:

```mermaid
flowchart LR
    EVENT["User Event"]
    EVENT --> VM["ViewModel"]
    VM --> STATE["Immutable UI State"]
    STATE --> UI["Compose"]
    UI --> EVENT
```

Examples of events include:

```text
Search query changed
Minimum price changed
Maximum price changed
Sort changed
Clear filters
Load more
Watch tapped
```

The ViewModel owns the resulting state rather than individual composables maintaining business logic.

This keeps composables primarily responsible for rendering and forwarding user events.

---

# Error & Empty States

The implementation considers several non-happy paths.

### Empty search/filter result

```text
No watches found
Try adjusting your search or filters.
```

### Image failure

```text
Image unavailable
```

represented through the application's visual placeholder.

### Offline

The local listing remains available while network images fall back appropriately.

### Invalid filter input

Price fields only accept digits (non-numeric input is filtered as it's typed), and an empty field is treated as "no bound" rather than crashing or defaulting to zero.

---

# Testing Strategy

Testing is focused on business-critical behavior rather than attempting to build a large test suite for a small take-home.

The most valuable areas to test are:

### Search

```text
Input:
"Submariner"

Expected:
Matching watch records only
```

### Price range

```text
Min: $5,000
Max: $10,000

Expected:
Every result is within the requested range
```

### Sorting

```text
Low → High
price[n] <= price[n + 1]
```

and:

```text
High → Low
price[n] >= price[n + 1]
```

### Pagination

```text
Initial → 10
Load more → 20
Load more → 30
...
```

The goal is to test the behavior that carries the most product and architectural risk. Concretely, this is `FilterWatchesUseCaseTest` (search by model, search by make, combined "make model" queries, price bounds, null/blank bounds, both sort orders, and all three composed together) and `WatchListViewModelTest` (initial page is 10, each load-more grows by 10, loading past the end is a no-op, and changing the search query resets pagination). Both use hand-written fakes (`FakeWatchRepository`, `FakeConnectivityObserver`) instead of a mocking framework, so they exercise the real use cases end-to-end rather than asserting on mocked interactions.

Run them with:

```bash
./gradlew testDebugUnitTest
```

---

# Build & Run

## Requirements

- Android Studio
- Android SDK
- JDK version compatible with the project's Gradle/Android Gradle Plugin configuration

## Run

1. Clone the repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Select an Android emulator or physical device.
5. Run the `app` configuration.

The project is designed to build and run using standard Android tooling as requested by the assignment.

---

# Assignment Requirements Mapping

| Requirement | Implementation |
|---|---|
| Native mobile | Native Android |
| Watch listing | Compose grid |
| Approximately 1,000 watches | Supplied local JSON dataset |
| Image, make, model, price | Watch card |
| Search/filter | Search + price filters |
| Network images | Coil |
| Scrollable listing | `LazyVerticalGrid` |
| Incremental loading | 10-item batches |
| Offline awareness | Connectivity check + local data |
| Image failure handling | Placeholder |
| Maintainability | Clean Architecture + MVVM |
| *(bonus, added post-delivery)* Watch detail | Tap-through detail screen, reusing loaded data |

The original assignment intentionally leaves UI/list-vs-grid and filtering implementation open-ended while asking candidates to explain their decisions and trade-offs.

---

# Trade-offs

## What was intentionally not implemented

The assignment is deliberately scoped as a watch listing rather than a complete marketplace.

The following were intentionally excluded:

- Authentication
- User accounts
- Favorites
- Cart
- Checkout
- Seller functionality
- Backend API
- Database persistence
- Remote pagination
- Analytics
- Push notifications

Adding these would increase implementation complexity without improving the core assessment objective. (A watch detail screen was in this list too, per the original brief — see [Key Engineering Decision #8](#8-watch-detail-screen) for why it ended up implemented anyway.)

---

# What I Would Improve With More Time

If this were moving from a take-home into production, the next improvements would include:

### 1. Real API Integration

Replace the local snapshot with a production API:

```text
REST API
   ↓
Remote Data Source
   ↓
Repository
   ↓
Domain
   ↓
Presentation
```

The existing repository abstraction makes this transition straightforward.

### 2. Server-Side Pagination

Instead of loading the entire snapshot:

```text
GET /watches?page=1
GET /watches?page=2
GET /watches?page=3
```

This would reduce memory usage and initial load time for a genuinely large catalogue.

### 3. Persistent Image Caching

A production implementation could use a more sophisticated cache strategy to reduce repeated network requests and improve offline image availability.

### 4. Live Connectivity on the Detail Screen

The detail screen currently captures offline state as a snapshot at tap time rather than observing it continuously like the listing screen does — worth revisiting if the detail screen grows beyond a single, short-lived view.

### 5. Favorites

Users could save watches locally or to their account.

### 6. More Advanced Search

Potential additions:

- Word-boundary / prefix matching as an alternative to raw substring matching
- Multiple brand filtering
- Search suggestions
- Fuzzy matching
- Search history

### 7. UI / Instrumentation Testing

More comprehensive Compose UI tests could cover:

- Search interactions
- Filter sheet
- Sorting
- Scrolling
- Empty states
- Image failure states
- Detail screen navigation

---

# AI Usage

AI tools were used during development, primarily **Claude**, to accelerate implementation and assist with coding.

The development process still involved deliberate engineering decisions around:

- Architecture
- Data flow
- State management
- Pagination strategy
- Offline behavior
- Error handling
- Scope prioritization
- UI/UX decisions

AI was treated as a development assistant rather than as a replacement for reviewing or understanding the implementation.

The final code and architectural decisions were reviewed against the assignment requirements. The assignment explicitly permits the use of AI tools and states that the result and engineering judgement are what matter.

---

# Why This Architecture Is Appropriate

The project intentionally sits between a prototype and a production feature.

It would be excessive to introduce:

- Multi-module architecture
- Multiple databases
- Complex dependency abstractions
- Backend services
- Advanced caching infrastructure

But it would also be unnecessarily simplistic to put:

```text
JSON parsing
filtering
sorting
pagination
connectivity
and UI state
```

inside a single ViewModel.

The chosen architecture provides the middle ground:

```text
             Clean Architecture
                    +
                  MVVM
                    +
              Jetpack Compose
                    │
                    ▼
        ┌────────────────────────┐
        │ Simple enough to build │
        │ quickly                 │
        ├────────────────────────┤
        │ Structured enough to   │
        │ evolve                  │
        └────────────────────────┘
```

The result is a codebase that is small enough for the assignment while still demonstrating production-oriented engineering judgement.

---

# Summary

The AllChrono Android implementation focuses on the core marketplace experience while maintaining clear architectural boundaries.

```mermaid
flowchart TD
    A["User"] --> B["Compose UI"]
    B --> C["ViewModel"]
    C --> D["Domain Use Cases"]
    D --> E["Repository"]
    E --> F["Local JSON"]

    B --> G["Coil"]
    G --> H["Network Images"]
    H --> I["Image / Placeholder"]

    J["Connectivity"] --> B
```

The main principles behind the implementation are:

> **Keep the UI reactive.**
> **Keep business logic outside the UI.**
> **Keep data sources replaceable.**
> **Treat network dependencies as unreliable.**
> **Don't over-engineer a small feature.**
> **Make the implementation easy to explain and evolve.**

---

## Assignment

Built as a response to the **AllChrono Mobile Take-Home** watch listing assignment.

The supplied assignment describes AllChrono as a watch marketplace and provides a dataset of approximately 1,000 watches to be rendered as a searchable/filterable listing with network-loaded images.

Demo video: https://drive.google.com/file/d/1hwcu3KNE2yiFfh6u032WNnJHrs1OWJKq/view?usp=sharing
