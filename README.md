# AllChrono Android Take-Home

## Overview

AllChrono is a native Android listing screen for a premium watch marketplace. It loads
~1,000 watches from a bundled local JSON file, renders them in a two-column grid with
incremental (10-at-a-time) pagination, and supports search, price-range filtering, and
price sorting — all while remaining fully usable offline, since only the product images
are network-dependent. Tapping a card opens a detail screen with a larger image and the
watch's full JSON-backed details.

## Features

- Native Android — Kotlin, Jetpack Compose, Material 3
- MVVM + a lightweight, genuine Clean Architecture split (presentation / domain / data)
- Local JSON dataset as the source of truth for listings
- Incremental grid pagination (10 items at a time, driven by scroll position)
- Search by make and/or model, case-insensitive
- Minimum / maximum price filtering
- Price sorting (Default, Low → High, High → Low)
- Tap-through detail screen with a larger image and full record details
- Network image loading via Coil, with loading and error placeholders
- Offline-aware behavior: the listing works with no network at all
- Branded splash screen that checks connectivity before loading the listing
- Unit tests for filtering, price range, sorting, and pagination

## Tech Stack

| Concern | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Clean Architecture (presentation → domain → data) |
| Async | Kotlin Coroutines & Flow |
| DI | Hilt |
| Image loading | Coil (`coil-compose`) |
| JSON parsing | kotlinx.serialization |
| Connectivity | `ConnectivityManager` wrapped in a small `ConnectivityObserver` abstraction |
| Splash | AndroidX Core SplashScreen |

## Architecture

```
Compose UI  (SplashScreen, WatchListScreen, WatchCard, WatchDetailScreen, FilterBottomSheet)
    ↓
ViewModel   (SplashViewModel, WatchListViewModel — own all UI state)
    ↓
Use Cases   (GetWatchesUseCase, FilterWatchesUseCase)
    ↓
Repository  (WatchRepository interface / WatchRepositoryImpl)
    ↓
Local JSON  (WatchLocalDataSource reads app/src/main/assets/watches.json)
```

- **Presentation** (`presentation/`) — Compose screens + ViewModels + immutable UI state.
  ViewModels never touch `Context` for business logic and never talk to the JSON file or
  repository directly — they go through use cases.
- **Domain** (`domain/`) — `Watch`, `WatchFilter`, `SortOrder`, the `WatchRepository`
  interface, and the two use cases. Pure Kotlin, no Android imports.
- **Data** (`data/`) — `WatchDto` (raw JSON shape), a mapper that turns a `WatchDto` into a
  domain `Watch` (or skips it if it's malformed), `WatchLocalDataSource` (reads the asset
  file), and `WatchRepositoryImpl` (caches the parsed list after the first successful load).

`ConnectivityObserver` is its own small abstraction in `core/network/` (interface +
`AndroidConnectivityObserver` impl) so connectivity logic isn't scattered through the UI,
and so `WatchListViewModel`'s pagination logic can be unit-tested against a fake.

## Key Decisions & Trade-offs

- **Local JSON as the source of truth.** The dataset is bundled in `assets/watches.json`
  and read once per process (the repository caches the parsed list in memory), because the
  assignment explicitly treats the catalog as local data — there's no backend to call.
- **Pagination lives in the presentation layer.** `FilterWatchesUseCase` returns the full
  filtered/sorted list; `WatchListViewModel` slices it to a `visibleCount` that grows by 10
  as the user scrolls. This is local incremental rendering, not simulated network paging —
  there's no artificial delay, and a duplicate load-more trigger is a no-op because
  `hasMore`/`isLoadingMore` gate it.
- **Images stay network-based.** Only `imageUrl` is remote; Coil handles loading/caching,
  and `SubcomposeAsyncImage`'s `loading`/`error` slots swap in placeholders without any
  manual state tracking. When the device is offline, `WatchCard` skips the network request
  entirely and shows the placeholder directly, rather than waiting on a request that's
  bound to fail.
- **Coil over other image loaders** — small, Compose-first API, sensible defaults for
  crossfade/caching, no reason to reach for anything heavier at this scale.
- **MVVM + Hilt** — a single `StateFlow<UiState>` per screen keeps state predictable and
  easy to reason about; Hilt removes manual factory boilerplate for the two ViewModels and
  the couple of injected classes, without adding a DI framework the size of the app doesn't
  justify.
- **Clean Architecture is intentionally lightweight.** There's no `AppModule.kt` with
  `@Provides` methods, because everything that isn't bound via `@Binds` (repository,
  connectivity observer) is a plain `@Inject constructor()` class — an empty module would
  exist only to match a diagram, not to do anything.
- **No backend/API.** Out of scope per the assignment — the "network" surface here is
  strictly image loading, not data fetching.
- **kotlinx.serialization over Gson/Moshi** — no reflection, plugs into the Kotlin compiler
  directly, and the project is small enough that a codegen-based parser is proportionate.
- **No navigation library.** There are three screens and one linear stack (splash → listing
  → detail), so a small `mutableStateOf`-driven switch in `MainActivity` — with
  `BackHandler` for the detail screen — does the job without pulling in Navigation-Compose.
- **Search matches make, model, and the combined "make model" string.** This was briefly
  narrowed to model-only, then reverted — a model-only search means typing a make like
  "Rolex" returns nothing, which reads as broken in a marketplace search box even though
  it was working as specified. `FilterWatchesUseCase.matchesQuery` checks `make`, `model`,
  and `"$make $model"` so a make alone, a model alone, or a combined query like
  "Rolex Submariner" all resolve sensibly. It's still plain case-insensitive substring
  matching — a query can match mid-word (e.g. "rol" matches "Cont**rol**").
- **The detail screen reuses in-memory data, no re-fetch.** `WatchListViewModel` already
  holds the full parsed list; tapping a card passes that `Watch` straight to
  `WatchDetailScreen` via a callback rather than looking it up again by ID through the
  repository — there's nothing to fetch that isn't already in memory.
- **Detail-screen offline state is a snapshot, not live-observed.** It's captured from
  `WatchListUiState.isOffline` at the moment of the tap. If connectivity changes while the
  detail screen is open, the image slot doesn't react — a live `ConnectivityObserver` on a
  single, short-lived detail screen wasn't worth the extra plumbing, and Coil's own
  error placeholder still covers the failure case regardless.

## Offline Behavior

```
Local dataset  → always available, works fully offline
Network images → require connectivity
Image failure  → placeholder (offline, slow, broken URL, or genuine 4xx/5xx — same placeholder)
```

The splash screen checks connectivity once (via `ConnectivityObserver.isCurrentlyConnected()`)
before handing off to the listing, purely to let the listing decide up front whether to
attempt image loads at all. It never blocks navigation on that check — there's a fixed,
short minimum splash duration, not a wait on network state. `WatchListViewModel` also
observes connectivity continuously while the listing is visible, so an offline banner
appears/disappears live if the device's network state changes mid-session, and images that
were pending resume loading once the network returns.

## Testing

Unit tests cover the two areas most worth protecting against regressions — filtering logic
and pagination:

- `FilterWatchesUseCaseTest` — search by model, search by make, combined "make model"
  queries, price-range bounds, null/blank bounds (no-op), ascending sort, descending sort,
  and all three composed together.
- `WatchListViewModelTest` — initial page is 10 items, each `onLoadMore()` grows the visible
  list by 10, loading past the end of the list is a no-op, and changing the search query
  resets pagination back to a single page.

Both use fakes (`FakeWatchRepository`, `FakeConnectivityObserver`) rather than mocks, so the
tests exercise real `GetWatchesUseCase`/`FilterWatchesUseCase` logic end-to-end from the
ViewModel's perspective.

Run them with:

```bash
./gradlew testDebugUnitTest
```

Manual verification (search, price filter + sort combined, pagination past 10/20/30 items,
offline mode with cached listings and placeholders, and live image loading) was done on an
Android emulator.

## AI Usage

This project was built with AI coding assistance (Claude Code) for scaffolding,
implementation, and iteration. Architectural decisions — the Clean Architecture split,
where pagination lives, the offline-handling strategy, and library choices — were directed
and reviewed manually against the assignment brief rather than accepted as-is.

## Future Improvements

- Real API integration behind the existing `WatchRepository` interface (no UI/ViewModel
  changes needed)
- A live connectivity observer on the detail screen, instead of a snapshot at tap time
- Favorites / saved searches
- Persisting the last-used filter and sort across app launches
- On-disk image caching for a fully offline gallery (Coil currently caches in memory + its
  default disk cache, but nothing is guaranteed available cold-offline on first launch)
- Backend-driven pagination once there's a real API to page against
- More sophisticated search (fuzzy matching, ranking by relevance)
- Compose UI tests / instrumentation tests for the grid, search, and filter sheet
