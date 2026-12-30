# 📲 PolarBear Panel Mobile — Push Notification (FCM) Setup

> A step-by-step guide to getting the whole flow working:
> **server offline / CPU / RAM / disk overload → phone receives a push notification.**
> Written to be beginner-friendly — just follow along.

---

## 1. How the whole thing works (read this first)

Push notifications are not done by the app alone. It needs **the App + the Dashboard server + Firebase** working together:

```
① Android App                       ② Your server (Dashboard)              ③ Firebase Cloud
┌──────────────┐                   ┌───────────────────────┐               ┌──────────────┐
│  get FCM token│── report token ─▶│  store into push_tokens│              │              │
│               │                   │  detect alert          │── OAuth2 ──▶│  FCM service │
│  receive push ◀──────────────────┼────────────────────────┼── push ─────│              │
└──────────────┘                   └───────────────────────┘               └──────────────┘
```

In three sentences:
1. **App**: asks Firebase for a "device token", then reports that token to your Dashboard.
2. **Dashboard**: when it detects an alert, it uses `service-account.json` to authenticate with Firebase, then asks Firebase to push a notification to that token.
3. **Firebase**: the messenger in the middle that delivers the notification to the phone.

That's why there are **two Firebase files** with completely different purposes:

| File | Used by | Where it goes | Can it be committed to git? |
|------|---------|---------------|-----------------------------|
| `google-services.json` | **The App** (tells the app which Firebase project to use) | `app/` folder | ✅ Yes — public config, no private key |
| `service-account.json` | **The server** (the "key" the server uses to send pushes) | on your server | ❌ No — contains a private key |

> ⚠️ **`service-account.json` is a private key.** If it leaks, someone else can impersonate your project and send pushes / operate your Firebase. Never commit it, never put it in the app, never share it.

---

## 2. What you need

1. **An Android phone** (receiving pushes requires **Google Play services**; Huawei / some China-market ROMs without GMS can still view the panel, just not receive pushes).
2. **A computer that can build**: JDK 17+ installed (easiest: install Android Studio, which bundles JBR).
3. **A Google account** (needed for the Firebase console).
4. **A running PolarBear Monitor Dashboard** (deploy the server first if you haven't — see [PolarBear Monitor](https://github.com/kkk6769/PolarBear-Monitor)).

---

## 3. Apply for Firebase (one-time, ~5 minutes)

### Step 1: Create a Firebase project

1. Open https://console.firebase.google.com/ and sign in with your Google account.
2. Click **"Add project"**.
3. Name it anything, e.g. `PolarBear Monitor`.
4. Click through the remaining steps (Google Analytics is optional and does not affect push).

### Step 2: Register the Android app (get `google-services.json`)

1. In your new project, click the **Android icon** (the robot icon below the bear).
2. Fill in the **Android package name**:

   ```
   PolarBear.Panel.Mobile
   ```

   > ⚠️ **This must match exactly.** It is the `applicationId` of this project. If it's wrong, the app will fail to initialize Firebase.

3. Skip the remaining fields and click **"Register app"**.
4. The next step gives you a **`google-services.json`** file — click **"Download"**.
5. **Place it in the `app/` folder of this project** (path: `app/google-services.json`).
6. The console will then suggest "add dependencies" — **you don't need to do that**, it's already wired up in this project's code.

### Step 3: Generate the service account private key (get `service-account.json`)

This file is for the **server**, not the app.

1. In the Firebase console, click the **gear ⚙️ → Project settings**.
2. Switch to the **"Service accounts"** tab.
3. Click **"Generate new private key"**.
4. It downloads a `service-account.json`.
5. **Put it on your server** (e.g. `/opt/polarbear/service-account.json`), then set the Dashboard environment variables:

   ```bash
   POLARBEAR_FCM_CREDENTIALS=/opt/polarbear/service-account.json
   POLARBEAR_ALERT_ENABLED=true
   ```

   > If you installed the server via `install.sh`, the script will prompt you for these. For manual deployment, add them to your service config.

---

## 4. Where the files go (one diagram)

```
This repo (your code)                    Your server
├── app/
│   └── google-services.json   ← from Step 2, put it here
├── ... other source code ...
└── (no service-account.json here)

Your server
└── /opt/polarbear/
    └── service-account.json   ← from Step 3, put it here
```

Once more:
- `app/google-services.json`: **safe to commit** (public config).
- `service-account.json`: **server only**. The repo's `.gitignore` already excludes it (by filename).

---

## 5. Build the app

### 1. Make sure the file is in place

```
app/google-services.json   ← must exist!
```

### 2. Build

Windows:
```bat
gradlew.bat assembleDebug
```

macOS / Linux:
```bash
./gradlew assembleDebug
```

> The first build downloads dependencies (Gradle + Firebase SDK, etc.) and needs network access — give it a few minutes.

### 3. Output

```
app/build/outputs/apk/debug/app-debug.apk
```

Install this APK on your phone.

---

## 6. Run it and verify

1. Install `app-debug.apk`.
2. Open the app → go to **Settings** → enter your Dashboard URL (e.g. `http://192.168.1.5:8000`) → save.
3. On first launch it asks for notification permission — tap **Allow** (without it, no notifications).
4. Verify token reporting (connect the phone via USB and enable USB debugging):
   ```bash
   adb logcat -s PushRegistrar
   ```
   Seeing these two lines means the app side is OK:
   ```
   PushRegistrar: token ready: xxxxxxxxxx...
   PushRegistrar: report http=200 resp={"ok":true}
   ```
5. Then check the **server logs** — this line means the whole chain works:
   ```
   [push] registered token platform=android
   ```

---

## 7. Enable alerts on the server (what actually triggers a push)

The app only *reports the token*. The *push itself* is triggered by the server when an alert fires. The server needs alerts enabled:

| Env var | Default | Meaning |
|---------|---------|---------|
| `POLARBEAR_ALERT_ENABLED` | `false` | Must be `true` to enable alert pushes |
| `POLARBEAR_ALERT_CPU` | `90` | CPU threshold % |
| `POLARBEAR_ALERT_MEM` | `90` | Memory threshold % |
| `POLARBEAR_ALERT_DISK` | `90` | Disk threshold % |
| `POLARBEAR_ALERT_DURATION` | `10` | Overload must persist this many seconds |
| `POLARBEAR_ALERT_OFFLINE_DURATION` | `10` | Offline must persist this many seconds |
| `POLARBEAR_ALERT_COOLDOWN` | `300` | Cooldown seconds for the same alert |
| `POLARBEAR_FCM_CREDENTIALS` | empty | Path to `service-account.json` |

Restart the Dashboard after setting these. The log should show `[alert] FCM notifier ready`.

---

## 8. Troubleshooting

| Symptom | Cause | Fix |
|---------|-------|-----|
| Build fails: "google-services.json not found" | File not in place | Put it at `app/google-services.json` |
| Build fails: package_name mismatch | Wrong package name registered in Firebase | Must be `PolarBear.Panel.Mobile` |
| No `PushRegistrar` logcat on the phone | Firebase not initialized | Check `app/google-services.json` + `applicationId` |
| `getToken failed` | Phone can't reach Google / no Play services | Use a GMS device, check network |
| `dashboard url not set, skip report` | Dashboard URL not set | Enter it in Settings |
| `report http=404` | Server has no `/api/v1/push/register` route | Upgrade Dashboard to a push-capable version |
| `report http=200` but no notifications | Alerts not enabled / no service-account.json | Check section 7 env vars |
| Server log: `no registered tokens` | App token never reported | Re-verify section 6 |

---

## 9. What's already implemented in the app (no need to change)

| File | Purpose |
|------|---------|
| `PushRegistrar.kt` | Fetch FCM token + report to `/api/v1/push/register` |
| `PolarBearFirebaseMessagingService.kt` | Re-report on token rotation + show notification on receive |
| `MainActivity.kt` | Request notification permission + trigger token reporting on launch |
| `App.kt` | Create the notification channel |
| `AndroidManifest.xml` | Declare the FCM service + notification permission |

You only need to do **section 3 (apply for Firebase)** and **section 4 (place the files)**. The code is already done.
