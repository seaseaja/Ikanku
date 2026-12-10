# IkanKu

An Android app for buying fresh fish through local "jastip" (personal shopper) partners, built with
**Kotlin** and **Jetpack Compose**. Customers order from fish markets, jastipers pick up and deliver,
and an admin dashboard oversees the platform.

## Features

- Two customer-facing roles chosen on the login screen: **Pelanggan** (customer) and **Jastiper** (partner)
- Customer: home feed, market news & recipes, cart, checkout, payment instructions, wallet top-up,
  transaction PIN, order details and rating, saved addresses, chat with jastipers, live sessions
- Jastiper: seller-style dashboard to manage pickup offers, orders, commission and chats
- Admin dashboard
- Offline-first data with Room; syncs with a PHP/MySQL REST backend via Retrofit + Moshi
- Offline login falls back to a local cache that stores only PBKDF2 password hashes

## Tech

Kotlin · Jetpack Compose (Material 3) · Room · Retrofit · Moshi · OkHttp · Coroutines/Flow ·
Robolectric · Secrets Gradle Plugin

## Build & run

1. Open the project in Android Studio (JDK 17, Android SDK 37).
2. Copy `.env.example` to `.env` and set `API_BASE_URL` to your backend
   (`http://10.0.2.2/IkanKu/` reaches XAMPP on your computer from the emulator).
3. Run the `app` configuration, or from the command line:

```bash
./gradlew assembleDebug        # build the APK
./gradlew testDebugUnitTest    # unit + Robolectric tests
```

The app expects the IkanKu PHP/MySQL backend (login, register, orders) at `API_BASE_URL`; the backend is
not part of this repository. For local UI testing without it, set `DEMO_ADMIN_EMAIL` and
`DEMO_ADMIN_PASSWORD` in `.env` to create a demo admin account in the local database.

Release builds read the signing key from `KEYSTORE_PATH`, `STORE_PASSWORD` and `KEY_PASSWORD`.
