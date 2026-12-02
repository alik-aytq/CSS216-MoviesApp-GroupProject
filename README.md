# Movies App

CSS216 Android Group Project

## Description

Movies App is an Android application for exploring
movies, managing personal movie collections, and
tracking watched and planned movies.

The application uses TMDB as its movie data source.

## Main Features

- Popular movies from TMDB
- Global movie search
- Movie details, genres, and runtime
- Favorites with editable personal notes
- Watchlist and Watched sections
- Offline movie catalog using Room
- Background synchronization using WorkManager
- Manual synchronization
- Rating-based sorting preferences

## Technologies

- Kotlin
- Jetpack Compose
- Material 3
- MVVM Architecture
- Retrofit and OkHttp
- Gson
- Coil
- Room Database
- Kotlin Coroutines
- StateFlow
- DataStore
- WorkManager
- Navigation Compose

## Database Structure

The application uses three Room tables:

1. `movies` - movie catalog and cached information
2. `saved_movies` - favorites and personal notes
3. `movie_watch_status` - watchlist and watched status

The database supports migrations from version 1
to version 2 and from version 2 to version 3.

## Background Synchronization

WorkManager periodically requests updated popular
movies from TMDB.

Synchronization requires a network connection.

Successful updates are saved to Room, allowing
previously cached movies to remain available offline.

Users can also request synchronization manually.

Android may delay periodic background work depending
on device conditions.

## Architecture

TMDB API
  -> Retrofit
  -> MovieRepository
  -> Room Database
  -> MoviesViewModel
  -> StateFlow
  -> Jetpack Compose

WorkManager also updates the Room movie cache.

## Setup

1. Clone this repository.
2. Open it in Android Studio.
3. Create or edit `local.properties`.
4. Add your TMDB API Read Access Token:

   TMDB_TOKEN=your_token_here

5. Sync Gradle.
6. Build and run the application.

Do not commit `local.properties` or real API tokens.

## Testing

Run unit tests:

./gradlew :app:testDebugUnitTest

Run instrumentation tests on an emulator or device:

./gradlew :app:connectedDebugAndroidTest

Important scenarios:

- Network request succeeds.
- Movies are available after going offline.
- Favorites survive application restart.
- Personal notes survive application restart.
- Watch statuses survive application restart.
- Room migration preserves existing data.
- Background synchronization updates the movie cache.

## Screenshots

Add actual screenshots to the `screenshots/` directory:

- home.png
- search.png
- movie_details.png
- favorites.png
- watchlist.png
- watched.png

## Group Members

### Aitkaliev Alikhan

- Room entity restructuring
- Database migrations
- TMDB API expansion
- Watch status persistence
- WorkManager Worker
- Database and synchronization tests

### Zhomart Mankeyev

- Offline UI integration
- Global search interface
- Movie details interface
- Watchlist and Watched screens
- WorkManager scheduling and sync status
- Project documentation

## Final Defense

The project demonstrates:

- REST API integration
- MVVM architecture
- Reactive UI state
- Room CRUD operations
- DataStore persistence
- WorkManager background tasks
- Multi-screen navigation
- Offline access
- GitHub contribution history
