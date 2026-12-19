# SiteLedger Android

Native Android rebuild of the SiteLedger APK using Kotlin and Jetpack Compose.

## Current checkpoint

The app has native Overview, Projects, and Expenses tabs. Projects and expenses can be created, edited, and deleted; both are stored locally in Room using stable UUID identifiers. The database currently uses destructive fallback during schema changes because its data is test data. The Overview updates spend, budget balance, active project count, and recent expenses. Expense search and project filtering are available in the Expenses tab. Project details show project-specific spending and costs.

## Architecture

- Compose screens use ViewModels and domain models; they do not depend on Room classes.
- Domain repository interfaces define the project and expense operations the app needs.
- Room DAOs and entities are kept in the data layer. The Room-backed repositories map entities to domain models.
- A future API implementation can add request/response DTOs in a remote data source and map them to the same domain models. DTOs are intentionally deferred until an API contract exists.
- `SiteLedgerApplication` is the composition point that currently selects the Room-backed repositories. A future local-plus-cloud repository can be wired there without changing the screens.

This boundary makes the storage implementation replaceable. Cloud sync will still need explicit decisions about accounts, offline writes, conflict handling, and retry behavior.

## Build and run

Open this directory in Android Studio, allow Gradle sync to finish, then run the `app` configuration on a connected Android device. The project uses Android API 37 to compile and targets API 36 for Play compatibility.

The Gradle wrapper is included so the same Gradle version can be used from Android Studio, a terminal, and CI.

See [DEPLOYMENT.md](DEPLOYMENT.md) for GitHub Actions CI, signed app bundle publishing to Play internal testing, and the one-time Play Console setup.
