# CI and Google Play deployment

## What the workflows do

- `Android CI` builds a debug APK on pushes to `main`/`master`, pull requests, and manual runs. The APK is retained as a GitHub Actions artifact for 14 days.
- `Publish to Play internal testing` runs for a `v*` tag or a manual run. It creates a signed Android App Bundle (AAB), assigns a version code starting at 10,001 using the GitHub Actions run number, and uploads it to the Play internal testing track. It does not publish to production.

Both workflows compile against Android API 37. This app currently targets API 36, which meets the Play requirement currently in effect.

## Before GitHub Actions can run

The Android project folder must be the root of a GitHub repository so GitHub can discover `.github/workflows/`. The current workspace has no GitHub remote or initial commit and its Git root is the parent `GitRepos` folder, which also contains unrelated project folders. Create a dedicated repository for this Android project, with the contents of this directory at the repository root, then push the project to it. Do not push the parent `GitRepos` folder as the SiteLedger repository.

After pushing, check **Actions** in that GitHub repository. The debug APK should be downloadable from the successful CI run under **Artifacts**.

## One-time Google Play setup

Google Play Console requires the developer account owner to be at least 18. An adult account owner must complete the account registration and Play Console actions. Registration currently has a one-time US$25 fee. Play Console policy and fees can change; confirm the current requirements there.

1. Create the app in Play Console using package name `com.siteledger.expenses`. This package name is fixed once the first bundle is uploaded.
2. Enable the Google Play Android Developer API in a Google Cloud project linked from Play Console's **API access** page.
3. Create a Google Cloud service account and JSON key. In Play Console **API access**, grant that service account access to this app with permissions to manage testing-track releases. Keep the JSON key private.
4. Generate an Android upload keystore. Store a protected backup outside GitHub and outside this repository. Enroll in Play App Signing when Play Console offers it; Google will protect the app-signing key and the keystore remains the upload key.
5. Make the first signed AAB upload manually in Play Console, using version code `1`, complete the Play App Signing flow, and create/activate the internal testing track. The Play publishing API requires the app to exist in the Play Console account before automated uploads. Later GitHub uploads start at version code `10,001`.
6. Add these repository **Actions secrets** in GitHub:

   - `ANDROID_UPLOAD_KEYSTORE_BASE64`: base64-encoded upload `.jks` file
   - `ANDROID_UPLOAD_STORE_PASSWORD`: upload keystore password
   - `ANDROID_UPLOAD_KEY_ALIAS`: key alias in the keystore
   - `ANDROID_UPLOAD_KEY_PASSWORD`: key password
   - `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`: full service-account JSON document

7. Push a tag such as `v0.1.1`, or run **Publish to Play internal testing** manually and provide a version name. Check the workflow log and then the internal testing track in Play Console.

Do not commit a keystore, service-account JSON, passwords, or signing properties. The repository `.gitignore` excludes common keystore and local-secret files.

## Later production release

After internal/closed testing and Play Console app setup are complete, decide how to promote a tested version to production. Production publishing is intentionally not automated by these workflows; a maintainer should review the exact AAB and Play Console release details before rolling it out.

For personal developer accounts created after November 13, 2023, Google currently requires a closed test with at least 12 testers opted in continuously for 14 days before applying for production access.
