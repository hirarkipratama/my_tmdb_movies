# TMDB Movies

TMDB Movies is an Android app and modular starter project for browsing movie information from [The Movie Database (TMDB)](https://www.themoviedb.org/). Choose a genre to discover a paged list of films, then open a title to view its details, videos, and reviews.

The repository combines a working movie-browsing feature with reusable Android modules for shared UI, styling, dependency injection, networking, and app-level navigation. It is a starting point to adapt, not a fully environment-configured production template.

## Features

- Browse movie genres and discover movies in a selected genre.
- Load movie lists and reviews incrementally with Paging 3.
- View movie details and available videos.
- Display posters from TMDB's image service.
- Handle loading, empty, and retry states in the UI.
- Build production, UAT, and BVT variants.

## Tech stack

| Area | Technologies |
| --- | --- |
| Language and build | Kotlin, Gradle Kotlin DSL, Android Gradle Plugin, version catalog |
| UI | Jetpack Compose, Material 3, AndroidX Activity and Lifecycle |
| Architecture | Feature-based Gradle modules; presentation, domain, and data layers in the movies feature |
| Dependency injection | Koin |
| Networking | Retrofit, OkHttp, Gson |
| Async and state | Kotlin Coroutines, Flow, StateFlow |
| Pagination | AndroidX Paging 3 |
| Images | Glide |
| Local preferences | AndroidX DataStore |
| Diagnostics | Chucker in debug builds; no-op Chucker in release builds |
| Tests | JUnit 4, kotlinx-coroutines-test, AndroidX Test, Espresso |

## Architecture and modules

The project is a Gradle multi-module Android app. The `:app` module assembles the application; the other modules provide shared code and features.

```text
app/                 Application module, flavors, Koin startup, app navigation
core/                Base classes, common UI, result wrappers, exceptions
shared/              Shared models, preferences, use cases, and router contracts
styling/             Compose theme, colors, shapes, typography, and fonts
feature/movies/      TMDB movie feature: UI, domain, data, and networking
```

The movies feature follows a layered structure:

- **Presentation** — Compose screens, Activities, ViewModels, and UI state.
- **Domain** — movie models and use cases that express feature operations.
- **Data** — repository, data source, TMDB API service, DTOs, mappers, and Paging sources.

Koin modules are assembled when the `App` application class starts. The feature's Retrofit client is configured with the TMDB API endpoint and credentials supplied through Gradle configuration. The app uses Activities for feature destinations, with an `ActivityRouter` contract in `:shared` and an implementation in `:app`.

## Requirements

- Android Studio with support for Android Gradle Plugin 8.13.2.
- JDK 17 for Gradle.
- Android SDK Platform 37 (the project compile/target SDK).
- An Android device or emulator running Android 14 (API 34) or later (the project minimum SDK).
- A TMDB API credential to make authenticated requests.

The Gradle wrapper is included, so a separate Gradle installation is not required.

## Set up and run

1. Clone the repository and enter the project directory:

   ```bash
   git clone <repository-url>
   cd starterkit-android
   ```

2. Obtain an API credential from your TMDB account. In the root `local.properties`, add either a TMDB read access token (preferred) or an API key:

   ```properties
   TMDB_READ_ACCESS_TOKEN=your_tmdb_read_access_token
   # Alternatively, omit the token and provide:
   TMDB_API_KEY=your_tmdb_api_key
   ```

   Android Studio normally creates `local.properties` with your local SDK path. Keep that existing `sdk.dir` entry and add the credential below it. This file is ignored by Git; do not commit credentials. The same Gradle properties can also be supplied as Gradle `-P` properties or environment variables.

3. Open the project in Android Studio, install Android SDK Platform 37 if prompted, and allow Gradle sync to finish.

4. Choose a device or emulator running API 34 or later. To launch the default production debug variant from a terminal:

   ```bash
   ./gradlew :app:installProductionDebug
   ```

   You can also select `productionDebug`, `uatDebug`, or `bvtDebug` for the `app` module in Android Studio's **Build Variants** tool window and run the app.

Without a valid TMDB credential, the app can build, but requests to TMDB will not authenticate successfully.

## Build variants

The app defines a `starterkitAndroid` flavor dimension with three flavors:

| Flavor | Application ID behavior | Intended use |
| --- | --- | --- |
| `production` | `me.hirarkipratama.starter` | Production-flavored build |
| `uat` | Adds `.uat` | User acceptance testing |
| `bvt` | Adds `.bvt` | Build verification testing |

Each flavor has the normal Android build types, such as `Debug` and `Release`. For example, `uatDebug` can be installed alongside `productionDebug` because it has a distinct application ID. The TMDB service URLs are currently the same for all flavors; configure separate endpoints or credentials in the Gradle flavor configuration if your environments require them.

## Useful Gradle commands

Run these commands from the repository root:

```bash
# Build the production debug APK
./gradlew :app:assembleProductionDebug

# Install it on a connected device or emulator
./gradlew :app:installProductionDebug

# Run unit tests for the app and movies feature
./gradlew :app:testProductionDebugUnitTest :feature:movies:testProductionDebugUnitTest

# Run production debug unit tests in every module
./gradlew :app:testProductionDebugUnitTest \
  :core:testProductionDebugUnitTest \
  :shared:testProductionDebugUnitTest \
  :styling:testProductionDebugUnitTest \
  :feature:movies:testProductionDebugUnitTest

# Run Android lint for the app and movies feature
./gradlew :app:lintProductionDebug :feature:movies:lintProductionDebug

# List tasks and variants
./gradlew tasks
```

Instrumented tests require a connected device or running emulator:

```bash
./gradlew :app:connectedProductionDebugAndroidTest
```

## Configuration and credentials

The movies module reads `TMDB_READ_ACCESS_TOKEN` and `TMDB_API_KEY` from root `local.properties`, Gradle project properties, or environment variables, in that order. A non-empty read access token is used for authorization; if it is absent, the configured API key is added to the request URL.

Build configuration values are packaged into the app, so values supplied this way should not be treated as secrets in a distributed APK. Keep production credentials out of source control and use an appropriate secrets-management approach for release builds. Never publish a TMDB credential in issues, logs, screenshots, or documentation.

## Tests

Unit tests are located alongside their respective modules. The movies feature includes coverage for mapping, Paging behavior, use cases, and ViewModels. Use the Gradle commands above to run them; Android instrumented tests run on a device or emulator.

## Extending the project

- Put movie-specific UI, use cases, repository logic, and API work in `feature/movies`.
- Put genuinely reusable Android infrastructure in `core`.
- Put shared app contracts and cross-feature data in `shared`.
- Add reusable colors, typography, shapes, and components to `styling`.
- Register new Koin bindings in the owning module's DI setup.
- Add or update tests when changing data mapping, paging, use cases, or UI state.
- Keep environment-specific configuration explicit in the Gradle flavor setup.

## TMDB attribution

This product uses the TMDB API but is not endorsed or certified by TMDB. Movie metadata and artwork are provided by TMDB and are subject to TMDB's terms and attribution requirements.

## License

No `LICENSE` file is currently included. Add a license before redistributing this project.
