# Tokli Shopping Suite (User App + Admin App)

This repository contains **two Android applications** built with **Kotlin + Firebase**:

1. **UserApp** (customer shopping app)
2. **AdminApp** (admin panel)

Both apps are intentionally beginner-friendly, but organized in a production-style layered structure:
- `data/model`
- `data/repo`
- `ui/*`

---

## Features Included

## User App
- Email/password registration and login (Firebase Auth)
- Product listing (real-time Firestore listener)
- Product detail screen (name, price, description, image URL)
- Cart and total calculation
- Place order flow
- Order history with real-time status updates

## Admin App
- Secure admin login (Firebase Auth + admins collection check)
- Add products (with optional image upload to Firebase Storage)
- Edit and delete products
- View all orders in real-time
- Update order status: Pending / Shipped / Delivered
- Dashboard summaries for products and orders

---

## Database Structure (Firestore)

### `products`
- `id` (document id)
- `name: string`
- `price: number`
- `description: string`
- `imageUrl: string`

### `users`
- `id` (document id)
- `name: string`
- `email: string`

### `orders`
- `id` (document id)
- `userId: string`
- `productList: array`
- `totalPrice: number`
- `status: string` (`Pending`, `Shipped`, `Delivered`)
- `timestamp: number`

### `admins`
- `id` (document id = Firebase auth uid)
- `email: string`
- `role: string` (optional, e.g. `super_admin`)

---

## Setup Instructions (Step-by-Step)

1. Install latest Android Studio (Hedgehog+ recommended).
2. Open Firebase Console and create one project (or two if preferred).
3. Enable Authentication -> Email/Password.
4. Create Firestore (production or test mode).
5. Enable Firebase Storage.
6. Add **Android app package names**:
   - `com.tokli.user`
   - `com.tokli.admin`
7. Download `google-services.json` for each and place into:
   - `UserApp/app/google-services.json`
   - `AdminApp/app/google-services.json`
8. In Firestore, manually create an admin user document under `admins/{uid}` after registering your admin account.
9. Sync Gradle and run apps.

---

## Build APK files

From this repo root:

```bash
cd UserApp && ./gradlew assembleDebug
cd ../AdminApp && ./gradlew assembleDebug
```

Generated debug APKs (after successful build):
- `UserApp/app/build/outputs/apk/debug/app-debug.apk`
- `AdminApp/app/build/outputs/apk/debug/app-debug.apk`

---

## Recommended Firestore Rules (starter)

> Save in Firebase Console -> Firestore Rules and adapt for production hardening.

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    match /products/{productId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }

    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    match /orders/{orderId} {
      allow create: if request.auth != null;
      allow read: if request.auth != null && (
        resource.data.userId == request.auth.uid ||
        exists(/databases/$(database)/documents/admins/$(request.auth.uid))
      );
      allow update: if request.auth != null && exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }

    match /admins/{adminId} {
      allow read: if request.auth != null && request.auth.uid == adminId;
      allow write: if false;
    }
  }
}
```

---

## Recommended Storage Rules (starter)

```text
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /products/{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

---

## Notes

- Real-time sync is handled via `addSnapshotListener` in both apps.
- This is a clean starter suitable for extension into a production app:
  - add Paging
  - Glide/Coil for image loading
  - Room cache/offline-first
  - proper DI (Hilt/Koin)
  - unit/UI tests
  - role/claims-based admin auth
