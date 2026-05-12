# Pet AI Bản Làng

Ứng dụng hỗ trợ học tập cho học sinh, gồm bản Android Jetpack Compose và bản web React/Vite được chuyển đổi từ app Android.

## Cấu trúc

- `app/`: mã nguồn Android Kotlin/Jetpack Compose.
- `web/`: bản web React/Vite.
- `database.rules.json`: rule Firebase Realtime Database.
- `FIREBASE_ACCESS_SETUP.md`: hướng dẫn cấu hình quyền truy cập Firebase.

## Chạy bản web

```powershell
cd web
npm install
npm run dev -- --port 5173
```

Mở: `http://127.0.0.1:5173`

## Build bản web

```powershell
cd web
npm run build
```

## Build Android

```powershell
.\gradlew.bat assembleDebug
```
