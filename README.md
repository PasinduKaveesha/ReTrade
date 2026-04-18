# 🔨 ReTrade — Certified Hardware Auction Platform

> **A real-time Android auction platform for certified pre-owned computer hardware, built with Java, Spring Boot, Firebase, and PayHere.**

---

## 📱 Overview

ReTrade is a full-stack mobile auction platform that connects buyers and sellers of verified computer hardware in Sri Lanka. Every listed item is certified by an admin operator before going live, giving bidders confidence that what they're buying is genuine and functional.

The platform consists of **three components**:

| Component | Tech | Description |
|---|---|---|
| `retrade-client` | Android (Java) | Bidder-facing app — browse, bid, pay, collect |
| `retrade-admin` | Android (Java) | Operator app — manage auctions, winners, payments |
| `retrade-backend` | Spring Boot + MySQL | REST API — business logic, notifications, email |

---

## ✨ Features

### Client App
- 🔐 Firebase Authentication with auto-login session
- 🏷️ Unique member tag generated on registration (`#RT-XXXXX`)
- 📧 Welcome email on sign-up via JavaMail SMTP
- 🏠 Home screen with live auction cards, countdown timers, and heart/watchlist toggle
- 🔍 Real-time search and category chip filtering (GPU, CPU, RAM, Storage, etc.)
- 📳 **Shake to refresh** auction list via accelerometer sensor
- 💳 **LKR 200 commitment fee** payment gate via PayHere before bidding unlocks
- 🔨 Competitive bidding with minimum increment validation and confirmation dialog
- 📋 My Bids screen with **Active** and **Won** tabs (ViewPager2)
- 🏆 Won auction screen with Lottie confetti animation and 7-day pickup countdown
- 💰 Full win payment via PayHere on the pickup screen
- 🗺️ OSMDroid warehouse map with marker and Get Directions (Google Maps deep link)
- 📞 Call Support button (telephony intent)
- ❤️ Watchlist with swipe-to-remove
- 📸 Profile photo upload via **Cloudinary**
- 🌙 Dark/Light mode toggle persisted in SharedPreferences
- 🔔 FCM push notifications for new auctions and winner alerts
- ⚙️ Background service for auction monitoring (foreground service)
- 📡 BroadcastReceiver for network connectivity changes
- 💾 Internal storage image cache for auction thumbnails

### Admin App
- 🔐 Firebase Auth with Firestore role verification (`role = admin`)
- 📊 Live dashboard — total auctions, active auctions, bids, revenue
- ➕ Create, edit, delete auction listings with date/time picker
- 📋 View all bids per auction, winner highlighted automatically
- 🔔 One-tap winner FCM notification via Firebase Admin SDK
- 💳 Payment management — view all payments, mark cash as received
- 👥 User list from Firestore
- 🔔 Auto-notify all users on new auction creation (FCM topic)

### Backend (Spring Boot)
- RESTful API with MySQL and Spring Data JPA
- Bid validation — rejects bids below current highest
- Payment types: `commitment` (LKR 200 fee) and `win` (full auction amount)
- Payment statuses: `paid` and `cash_pending`
- JavaMail SMTP welcome email on registration
- Firebase Admin SDK for FCM topic and device notifications
- Admin endpoints for stats, auction management, and payment oversight

---

## 🏗️ Architecture

```
┌─────────────────────┐     ┌─────────────────────┐
│   retrade-client    │     │   retrade-admin     │
│   Android (Java)    │     │   Android (Java)    │
└────────┬────────────┘     └──────────┬──────────┘
         │  Retrofit HTTP              │  Retrofit HTTP
         ▼                             ▼
┌──────────────────────────────────────────────────┐
│              retrade-backend                     │
│         Spring Boot 3.2 — Port 8080              │
│         REST API + FCM + JavaMail                │
└────────────────┬─────────────────────────────────┘
                 │
        ┌────────┴────────┐
        ▼                 ▼
   ┌─────────┐    ┌──────────────┐
   │  MySQL  │    │   Firebase   │
   │retrade_db│   │ Auth+Firestore│
   │         │    │ FCM          │
   └─────────┘    └──────────────┘

External Services
├── PayHere     — Payment processing (LKR)
├── Cloudinary  — Profile photo storage
└── OSMDroid    — Offline warehouse map
```

---

## 🗄️ Database Schema

| Table | Purpose |
|---|---|
| `auctions` | All auction listings with specs, timestamps, status |
| `bids` | All bid records per user and auction |
| `payments` | Commitment and win payments with type and status |
| `watchlist` | User watchlist entries |

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (Hedgehog or later)
- Java 17
- MySQL 8.0
- IntelliJ IDEA (for backend)
- Firebase project with Auth and Firestore enabled
- PayHere sandbox merchant account
- Cloudinary account with an unsigned upload preset

---

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/retrade.git
cd retrade
```

---

### 2. Backend Setup (`retrade-backend`)

**Database:**
```sql
CREATE DATABASE retrade_db;
```

**Configuration:**

Copy the example config and fill in your credentials:
```bash
cp src/main/resources/application.properties.example \
   src/main/resources/application.properties
```

Edit `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/retrade_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.mail.username=YOUR_GMAIL
spring.mail.password=YOUR_APP_PASSWORD
```

**Firebase Admin SDK:**

Download your Firebase service account key from:
> Firebase Console → Project Settings → Service Accounts → Generate new private key

Place it at:
```
src/main/resources/firebase-service-account.json
```

**Run:**
```bash
./mvnw spring-boot:run
```

Backend starts at `http://localhost:8080` ✅

---

### 3. Client App Setup (`retrade-client`)

1. Place your `google-services.json` in `retrade-client/app/`
2. Open in Android Studio
3. In `RetrofitClient.java`, set your PC's local IP:
```java
private static final String BASE_URL = "http://192.168.x.x:8080/";
```
4. In `ProfileFragment.java`, set your Cloudinary cloud name:
```java
private static final String CLOUD_NAME = "your_cloud_name";
```
5. Run on a real device connected to the same WiFi as the backend

---

### 4. Admin App Setup (`retrade-admin`)

1. Place your `google-services.json` in `retrade-admin/app/`
2. Open in Android Studio
3. In `RetrofitClient.java`, set your PC's local IP (same as client)
4. In Firebase Firestore, set your admin account's `role` field to `admin`
5. Run on a device or emulator

---

## 📁 Project Structure

```
retrade/
│
├── retrade-client/               # Android client application
│   └── app/src/main/java/lk/jiat/v1/retrade/
│       ├── activity/             # SplashActivity, HomeActivity, SignInActivity, SignUpActivity
│       ├── fragment/             # HomeFragment, BiddingFragment, PickupFragment, ProfileFragment, etc.
│       ├── adapter/              # AuctionAdapter, BidAdapter, WatchlistAdapter
│       ├── model/                # Auction, Bid, Payment, Watchlist
│       ├── netowrk/              # RetrofitClient, ApiService
│       ├── service/              # AuctionMonitorService, MyFirebaseMessagingService
│       ├── receiver/             # NetworkChangeReceiver
│       └── utils/                # SessionManager, DateUtils, DiskCache
│
├── retrade-admin/                # Android admin application
│   └── app/src/main/java/lk/jiat/v1/retradeadmin/
│       ├── activity/             # SplashActivity, LoginActivity, MainActivity
│       ├── fragment/             # DashboardFragment, AuctionsFragment, BidsFragment, PaymentsFragment, UsersFragment, AddEditAuctionFragment
│       ├── adapter/              # AuctionAdminAdapter, BidAdminAdapter
│       ├── model/                # Auction, Bid, Payment
│       ├── network/              # RetrofitClient, ApiService
│       └── utils/                # SessionManager
│
└── retrade-backend/              # Spring Boot REST API
    └── src/main/java/lk/jiat/v1/retrade_backend/
        ├── controller/           # AuctionController, BidController, PaymentController, WatchlistController, NotificationController, EmailController, AdminController
        ├── model/                # Auction, Bid, Payment, Watchlist
        ├── repository/           # JPA repositories
        ├── service/              # NotificationService, EmailService
        └── config/               # FirebaseConfig, SecurityConfig
```

---

## 🔌 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/auctions` | Get all active auctions |
| GET | `/api/auctions/{itemId}` | Get auction by ID |
| POST | `/api/auctions` | Create auction (admin) |
| PUT | `/api/auctions/{itemId}` | Update auction (admin) |
| DELETE | `/api/auctions/{itemId}` | Delete auction (admin) |
| POST | `/api/bids` | Place a bid |
| GET | `/api/bids/user/{userId}` | Get user's bids |
| POST | `/api/payments` | Record a payment |
| GET | `/api/payments/check` | Check commitment fee paid |
| GET | `/api/payments/check-pickup` | Check win payment recorded |
| GET | `/api/watchlist/{userId}` | Get user watchlist |
| POST | `/api/watchlist` | Add to watchlist |
| DELETE | `/api/watchlist/{userId}/{itemId}` | Remove from watchlist |
| POST | `/api/email/welcome` | Send welcome email |
| POST | `/api/notifications/new-auction` | Notify all users (FCM topic) |
| POST | `/api/notifications/auction-won` | Notify winner (FCM device) |
| GET | `/api/admin/stats` | Get platform statistics |
| PUT | `/api/admin/payments/{id}/mark-paid` | Mark cash payment as received |

---

## 🔐 Environment Variables / Sensitive Files

The following files are **gitignored** and must be configured locally:

| File | Location | What it contains |
|---|---|---|
| `google-services.json` | `app/` in both Android projects | Firebase project config |
| `firebase-service-account.json` | `retrade-backend/src/main/resources/` | Firebase Admin SDK credentials |
| `application.properties` | `retrade-backend/src/main/resources/` | MySQL password, Gmail SMTP credentials |

Use `application.properties.example` as the template.

---

## 🛠️ Built With

- **Android SDK** — Java, ViewBinding, Material Design 3
- **Spring Boot 3.2** — REST API, JPA, JavaMail
- **MySQL 8.0** — Relational database
- **Firebase** — Authentication, Firestore, Cloud Messaging
- **Retrofit 2** — HTTP client for Android
- **PayHere** — Sri Lankan payment gateway
- **OSMDroid** — Open-source Android map library
- **Cloudinary** — Cloud image storage
- **Lottie** — JSON animation library
- **Glide** — Image loading and caching

---

## 👨‍💻 Author

**Pasindu Kaveesha Meepawala**
Student ID: 200310712520
Java Institute for Advanced Technology
Handheld Device Programming II — Final Project

---

## 📄 License

This project was developed as an academic submission.
All rights reserved © 2026 Pasindu Kaveesha Meepawala.
