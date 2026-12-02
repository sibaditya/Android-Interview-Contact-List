# ContactBook

Android (Kotlin + Jetpack Compose) practice project: Clean Architecture + MVVM,
a Retrofit API (JSONPlaceholder `/users`), and two screens (list -> detail) via Navigation Compose.

## Open it
1. Android Studio -> File -> Open -> select this `ContactBook` folder.
2. Accept the Gradle sync prompt (Studio downloads Gradle 8.9 from `gradle-wrapper.properties`).
3. If Studio offers to upgrade AGP / Kotlin / dependencies, you can accept or keep the pinned versions.
4. Run on an emulator (needs internet access).

## Layout
- `domain/`: model, repository interface, use cases (no Android or Retrofit imports)
- `data/`: Retrofit API, DTO, mapper, repository implementation (cache + remote)
- `di/ServiceLocator.kt`: shared singleton repository (manual DI)
- `presentation/list|detail`: UiState + ViewModel + Route/Screen per page
- `presentation/navigation/AppNavGraph.kt`: list and detail routes
- `presentation/components/`: stateless ContactForm and ContactList

## Notes
- JSONPlaceholder is a fake API: writes return success but are not persisted, and it only knows users 1-10.
  The repository keeps an in-memory cache as the source of truth and updates it after a successful call.
- Editing a contact you added yourself may show an error snackbar (the server does not know that id).
- Pinned versions (AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Navigation 2.8.5, Lifecycle 2.8.7)
  form a consistent, known-good set. To move to newer releases you will likely need a newer AGP and compileSdk.
