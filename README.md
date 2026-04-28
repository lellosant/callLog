# Permanent Call Log (Registro Chiamate)

An Android application designed to permanently store your call history, ensuring that your incoming, outgoing, and missed calls are never deleted by the system or default call managers.

## 📱 Motivation

Android systems and default dialer applications typically have a hard limit on the number of call logs they keep in their history (e.g., deleting older calls once you exceed 500 records). 

**Permanent Call Log** was created to solve this problem. It actively monitors your phone's call history in the background and silently copies every single call into a secure, private SQLite database on your device. This guarantees that your call history lasts forever and is never erased, even if the Android system purges its own logs to save space.

## ✨ Features

- **Unlimited History:** Saves an unlimited number of call logs permanently without any expiration date.
- **Background Synchronization:** Uses Android's `JobScheduler` to silently sync new calls in the background as soon as they happen.
- **Real-time Search:** Includes a search bar to instantly filter your call history by contact name or phone number.
- **Smart Formatting:** Displays call durations intuitively (e.g., "2 min 15 sec" instead of just total seconds).
- **Quick Dial:** Simply tap on any call log entry to instantly open the dialer with the number pre-filled.
- **Theme Support:** Fully supports both Android Light and Dark modes with dynamic text colors.

## 🚀 How it Works

Upon opening the app for the first time, you will be prompted to grant the `READ_CALL_LOG` and `READ_CONTACTS` permissions. Once granted:
1. The app imports your current Android call history.
2. It sets up a background listener (`TriggerContentUri`) that wakes up whenever a new call is registered by the system.
3. The new call is immediately mirrored into the app's internal database.

## 🛠️ Built With

- **Java** (Native Android)
- **SQLite** (via `SQLiteOpenHelper`)
- **RecyclerView** (for efficient infinite scrolling)
- **JobScheduler** (for battery-efficient background tasks)
