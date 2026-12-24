# Personal Learning Vault (PLV)

A private-use, Instagram-first Android learning vault. Share content from Instagram (or other apps) into PLV, organise it locally, turn it into structured knowledge with ChatGPT-assisted prompts, and review it later.

## Current MVP

- Native Android share receiver for shared text and URLs.
- Local-first WebView application (HTML/CSS/JavaScript).
- IndexedDB storage: inbox, knowledge records, categories, flashcards and review history.
- ChatGPT prompt generation and structured JSON import.
- Search, category filtering, reflections and practical applications.
- JSON backup and restore through Android's document picker.
- No account, backend, analytics, cloud sync or paid API.

## Build an APK

The repository includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`. Run it manually from **Actions → Build Android APK → Run workflow**, or push a change to `main`.

Download the `PersonalLearningVault-debug-apk` artifact from the completed workflow.

You can also build locally with Android Studio (JDK 17, Android SDK 35) by opening this repository and running the `app` debug build task.

## Install

1. Download the APK onto your Android phone.
2. Open it and allow installation from that source if Android asks.
3. Launch Personal Learning Vault once.
4. In Instagram, use **Share** on a Reel or post and choose Personal Learning Vault. If Instagram only offers **Copy link**, copy the link and paste it into PLV's Capture screen.

## Instagram limitations

Android sharing can pass a URL, selected text, a title, or (for some apps) a media URI. Instagram does not guarantee that it passes the full caption, carousel slides, Reel video or transcript. PLV stores the payload Android actually supplies; it does not scrape Instagram, bypass access controls, or download private/ephemeral content.

For richer learning extraction, paste a transcript, caption or your own notes into the capture record, generate the prompt, process it in ChatGPT, and import the returned JSON.

## Data and privacy

All learning records are stored on the device in the app's WebView IndexedDB. ChatGPT is opened only when the user chooses to copy/use a prompt; PLV does not send content to an AI API. Use **Settings / Backup** to export JSON regularly. Clearing app data or uninstalling the app can erase the local vault.

The repository contains application source code, not your personal learning records. Do not store private learning backups in this GitHub repository.

## Sharing with up to three users

Each installation has its own independent local database. Users can exchange JSON backups manually. There is no shared live database or automatic multi-device sync in this MVP.

## Technology

- Kotlin Android shell and WebView
- HTML, CSS and vanilla JavaScript
- IndexedDB
- Android ACTION_SEND
- GitHub Actions debug APK build
