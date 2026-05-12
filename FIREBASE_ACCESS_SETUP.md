# Firebase access setup

Ung dung doc cau hinh dang nhap tu Firebase Realtime Database qua node `pet_ai_access`.
Khong dua Firebase service account JSON hoac private key vao app Android.

## Database URL

App hien dang doc:

```text
https://xonvccna8-default-rtdb.asia-southeast1.firebasedatabase.app/pet_ai_access.json
```

Neu database cua ban dung URL khac, sua `CONFIG_URL` trong `FirebaseAccessRepository.kt`.

## Tao node tren Realtime Database

Vao Firebase Console -> Realtime Database -> Data, tao node goc `pet_ai_access` voi du lieu:

```json
{
  "enabled": true,
  "password": "123456",
  "version": 1,
  "message": "Phien test da het han."
}
```

Y nghia:

- `enabled`: `true` thi cho dang nhap, `false` thi khoa app.
- `password`: mat khau hien tai de vao app.
- `version`: ma phien dang nhap. Tang so nay de da tat ca nguoi dung ra khoi app.
- `message`: thong bao hien khi app bi khoa hoac phien khong con hop le.

## Fix loi Permission denied

Neu app bao khong doc duoc Firebase hoac Firebase dang chan quyen doc, vao Firebase Console -> Realtime Database -> Rules, dan rules trong file `database.rules.json` roi bam Publish.

Ban cung co the copy nhanh ban tong hop nay:

```json
{
  "rules": {
    ".read": false,
    ".write": false,
    "pet_ai_access": {
      ".read": true,
      ".write": false
    },
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        ".write": "auth != null && auth.uid === $uid"
      }
    },
    "prescriptions": {
      "$doctorUid": {
        ".read": "auth != null && (auth.uid === $doctorUid || root.child('users').child(auth.uid).child('role').val() === 'PHARMACIST')",
        "$rxId": {
          ".write": "auth != null && (auth.uid === $doctorUid || root.child('users').child(auth.uid).child('role').val() === 'PHARMACIST')"
        }
      }
    },
    "Parent": {
      "$uid": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    },
    "TheoDoi": {
      "$email": {
        ".read": "auth != null",
        ".write": "auth != null",
        "$trackingId": {
          ".read": "auth != null",
          ".write": "auth != null"
        }
      }
    }
  }
}
```

Rules nay cho app doc node `pet_ai_access` truoc khi dang nhap, nhung khong cho app ghi node nay. Cac node con ban dua vao van yeu cau `auth != null` theo tung rule rieng.

Neu van loi, kiem tra them:

- App dang doc dung URL `asia-southeast1.firebasedatabase.app`.
- Node `pet_ai_access` nam o goc database, khong nam trong node con khac.
- Database dang la Realtime Database, khong phai Firestore.

## Doi mat khau va da nguoi dung ra

Vi du dang la:

```json
{
  "enabled": true,
  "password": "123456",
  "version": 1,
  "message": "Phien test da het han."
}
```

Muon doi pass thanh `888888`, sua thanh:

```json
{
  "enabled": true,
  "password": "888888",
  "version": 2,
  "message": "Mat khau da duoc doi. Vui long dang nhap lai."
}
```

Sau khi Firebase luu xong:

- Nguoi dang mo app se bi day ve man hinh dang nhap trong khoang 15 giay.
- Nguoi mo lai app sau do cung phai nhap pass moi.
- Neu chi muon da het nguoi dung ma khong doi pass, chi can tang `version`.
- Neu muon khoa app tam thoi, dat `enabled` thanh `false`.
