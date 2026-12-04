# R&Mflix

Kotlin Android app that lets a user create a local account, sign in, browse characters from the
[Rick and Morty API](https://rickandmortyapi.com/) and manage a profile.

## Features

- **Auth**: registration with per-field validation, login, one local account per device, session restored on relaunch.
- **Home**: search by name (debounced), status filter (All / Alive / Dead), status order (Alive first / Dead first),
  adaptive grid, Load more paging through each status group, retry for first and later pages, details bottom sheet.
- **Profile**: photo from the Android Photo Picker (copied to app storage), masked password with Show/Hide,
  logout with confirmation that removes the account and the private photo copy.

## Tech stack

Jetpack Compose + Material 3, Navigation Compose (type-safe routes), Hilt, Retrofit + Gson, OkHttp + logging interceptor,
Coil 3, Kotlin coroutines and Flow. Min SDK 24, target SDK 37, AGP 9.

## Architecture

```
data          service (CharacterService), model + model/response (DTOs), local (EncryptedAccountStore,
              AccountLocalDataSource), remote (CharacterRemoteDataSource), repository
domain        model, repository interfaces, interactor (Authenticator, CharacterInteractor, ProfileInteractor + Impl)
presentation  activity, composable, mapper, reducer, screen (home, login, profile, registration), theme, utils
network       RetrofitExceptionHandler
mapper        AccountMapper, CharacterMapper, NetworkFailureMapper
di            DataModule, DomainModule, PresentationModule, Qualifiers
navigation    auth and main routes and graphs, activity navigator
exception     app exceptions
extensions    shared helpers (SharedPreferencesExt, ResultExtensions)
```

Each screen uses MVVM with MVI inside the view model: a `State`, `Action` and `Effect` type in its `*Mvi.kt` file,
one public `onAction`, and every state change goes through a reducer.

## Storage

| Where | What |
|---|---|
| `profile_prefs` | name, surname, age, photo file name |
| `secure_account_prefs` (excluded from backup) | email, password and session marker as AES/GCM ciphertext + IV, key in Android Keystore |
| `files/profile_photos` | private copy of the chosen photo |

## Run

Open the project in Android Studio and run the `app` configuration, or:

```bash
./gradlew installDebug
./gradlew testDebugUnitTest
```

Test account used during development: `sanani@test.com` / `pass1234`.
