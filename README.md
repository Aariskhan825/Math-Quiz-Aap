# Math Quiz & Rewards — Native Android (Kotlin + Jetpack Compose) & Real-Time Backend

Full-stack mobile-first Math Quiz & Rewards platform consisting of:
- **`backend/`**: Node.js + Express + built-in SQLite (`node:sqlite`) + WebSocket (`ws`) real-time API server.
- **`android/`**: Native Android app written in Kotlin + Jetpack Compose (Material 3) + Google AdMob SDK (`play-services-ads`) + Retrofit + OkHttp WebSockets + WebView Ad fallback.

---

## Features Implemented

1. **Authentication, Signup & Vector Password Toggles**
   - Real-time debounced username availability check (`Username available` / `Username already taken`).
   - Auto-generated unique uppercase alphanumeric promo code per user.
   - Optional referral/promo code validation on signup (rejects invalid/self referrals; credits configurable bonus coins to both new user and referrer and logs separate `Referral Bonus` transactions).
   - Crisp vector `Eye` / `EyeOff` password visibility toggle on every password field (Login, Signup, Change Password, Admin Login).
2. **User Dashboard & Dual Quiz Modes**
   - Top header with username, live coin balance pill, Leaderboard, Transaction History, Profile, and Customer Support icons.
   - **Normal Math Quiz**: `+`, `-`, `×`, `÷` integer questions with 4 clickable options, server-verified rewards, and ad modal every `X` questions.
   - **Double Coin Earning (2x)**: Awards `2x` coins per correct answer, triggers `N` consecutive rewarded ads with a configurable countdown timer every `Y` questions.
   - Bottom responsive Banner Ad container rendering Admin-configured HTML/JS tags.
3. **Real-Time Automatic Leaderboard**
   - Automatically sorted by `totalCoinsEarned` descending with live WebSocket updates, Gold/Silver/Bronze Top 3 badges, and pinned user rank card.
4. **Profile & Transaction History**
   - Update Full Name, Default Redeem Email Address, Change Password, and one-click Copy Promo Code card.
   - Chronological Transaction History ledger (`+` green, `-` red) with status badges (`Completed`, `Pending`, `Approved`, `Rejected`).
5. **Redeem Store**
   - Dynamic tiers loaded from the Admin Redeem Table Builder.
   - Balance check, pre-filled email confirmation modal, atomic coin deduction, `Pending` transaction log, and confirmation popup.
6. **Built-In Admin Control Panel**
   - Accessible via **Admin Login** on the Login screen (`superadmin` / `#FFHUDT6O3jDiEywJPo7eN`, overridable via `ADMIN_USERNAME` / `ADMIN_PASSWORD` env vars).
   - **Redemption Requests Queue**: Approve or Reject (auto-refunds coins + logs refund transaction).
   - **Dynamic Redeem Table Builder**: Add/Delete/Save `[ Coins Required | Amount (₹) | Button Text ]` rows.
   - **Quiz & Referral Reward Controls** + **Ads & Frequency Manager** + **Customer Support Links Manager** (WhatsApp, Email, Telegram).

---

## Running the Backend

```bash
cd backend
pnpm install
pnpm test
pnpm start
```

Server listens on `http://0.0.0.0:3000` (and WebSocket `/ws`).

---

## Building the Android App (APK)

Because this Termux environment does not have the Android SDK / JDK / Gradle installed locally, open `android/` in **Android Studio** (or build via GitHub Actions / a machine with Android SDK 35 & JDK 17):
- Default backend URL is `http://10.0.2.2:3000/` (for Android Emulator).
- On a physical device running Termux locally, tap the **gear icon** on the Login screen and change the Backend Server URL to `http://127.0.0.1:3000/` (same phone) or `http://<YOUR_LAN_IP>:3000/`.
