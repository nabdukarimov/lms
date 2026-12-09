# API shartnomasi

- Baza manzil: `/api`
- Format: JSON. Sana `YYYY-MM-DD`, vaqt `HH:mm`.
- Autentifikatsiya: `Authorization: Bearer <accessToken>` (`/api/auth/login` va `/api/auth/refresh` bundan mustasno).
- Har javobda `X-Request-Id` sarlavhasi bo'ladi (5-bosqich).

## Umumiy xato formati

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Bu guruh sizga tegishli emas",
  "requestId": "3f2a9c1e-...",
  "timestamp": "2026-12-09T10:15:00Z",
  "fieldErrors": { "value": "1 dan 5 gacha bo'lishi kerak" }
}
```

`fieldErrors` faqat validatsiya xatosida (400) bo'ladi.

| Kod | Qachon |
|---|---|
| 400 | Validatsiya xatosi (masalan, baho 6, tugash vaqti boshlanishdan oldin) |
| 401 | Token yo'q, noto'g'ri yoki muddati tugagan; noto'g'ri login/parol |
| 403 | Rol mos emas yoki resurs foydalanuvchiga tegishli emas |
| 404 | Resurs topilmadi |
| 409 | To'qnashuv (masalan, login band) |

---

## 1. Auth — barcha rollar (US-3.1)

| Metod | Yo'l | Tana | Javob |
|---|---|---|---|
| POST | `/api/auth/login` | `{ "login", "password" }` | 200 `TokenResponse`; 401 «Login yoki parol noto'g'ri» |
| POST | `/api/auth/refresh` | `{ "refreshToken" }` | 200 yangi `TokenResponse` (eski refresh token bekor qilinadi); 401 |
| POST | `/api/auth/logout` | `{ "refreshToken" }` | 204 |
| GET | `/api/auth/me` | — | 200 `{ "id", "login", "fullName", "role" }` |

```json
// TokenResponse
{
  "accessToken": "eyJ...",
  "refreshToken": "b1c9...",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": { "id": 1, "login": "admin", "fullName": "Admin", "role": "ADMIN" }
}
```

Access token qisqa muddatli (15 daqiqa), refresh token uzoq muddatli (7 kun). Frontend 401 olganda `/refresh` chaqirib, so'rovni qaytaradi.

Birinchi admin `.env`dagi `ADMIN_LOGIN` / `ADMIN_PASSWORD` asosida ilova ishga tushganda yaratiladi (agar hali yo'q bo'lsa). Parol migratsiya yoki kodda saqlanmaydi.

---

## 2. Admin — faqat `ADMIN` roli

### Akkauntlar (US-3.2)

| Metod | Yo'l | Tana | Javob |
|---|---|---|---|
| POST | `/api/admin/users` | `{ "login", "password", "fullName", "role": "TEACHER" \| "STUDENT" }` | 201 `User`; 409 login band; 400 |
| GET | `/api/admin/users?role=TEACHER` | — | 200 `[User]` (`role` ixtiyoriy filtr) |

Validatsiya: `login` 3–50 belgi (harf, raqam, `._-`), `password` kamida 6 belgi, `fullName` bo'sh emas.

### Guruhlar va biriktirish (US-3.3)

| Metod | Yo'l | Tana | Javob |
|---|---|---|---|
| POST | `/api/admin/groups` | `{ "name", "teacherId" }` | 201 `Group`; 400 agar `teacherId` TEACHER emas; 409 nom band |
| GET | `/api/admin/groups` | — | 200 `[GroupSummary]` |
| GET | `/api/admin/groups/{id}` | — | 200 `GroupDetail` |
| PUT | `/api/admin/groups/{id}/teacher` | `{ "teacherId" }` | 200 `Group` |
| POST | `/api/admin/groups/{id}/students` | `{ "studentId" }` | 204; 400 agar STUDENT emas; 409 allaqachon guruhda |
| DELETE | `/api/admin/groups/{id}/students/{studentId}` | — | 204 |

### Jadval (US-3.4)

| Metod | Yo'l | Tana | Javob |
|---|---|---|---|
| POST | `/api/admin/groups/{id}/schedule` | `{ "dayOfWeek": 1..7, "startTime": "14:00", "endTime": "15:30" }` | 201 `ScheduleSlot`; 400 |
| DELETE | `/api/admin/groups/{id}/schedule/{slotId}` | — | 204 |

### Hisobot (US-3.8) — keshlanadi

| Metod | Yo'l | Javob |
|---|---|---|
| GET | `/api/admin/groups/{id}/report` | 200 `GroupReport` |

```json
// GroupReport
{
  "groupId": 3,
  "groupName": "Java-1",
  "attendancePercent": 87.5,
  "averageGrade": 4.2,
  "students": [
    { "studentId": 7, "fullName": "Ali Valiyev", "attendancePercent": 90.0, "averageGrade": 4.5 }
  ]
}
```

Davomat yoki baho o'zgarganda shu guruh hisobotining keshi tozalanadi (5-bosqich).

---

## 3. O'qituvchi — faqat `TEACHER` roli va faqat o'z guruhlari

`{id}` guruhi mavjud bo'lsa-yu, o'qituvchiga tegishli bo'lmasa: **403**. Mavjud bo'lmasa: **404**.

| Metod | Yo'l | Tana | Javob |
|---|---|---|---|
| GET | `/api/teacher/groups` | — | 200 `[GroupSummary]` (faqat o'ziniki) |
| GET | `/api/teacher/groups/{id}` | — | 200 `GroupDetail` (talabalar + jadval); 403 |
| GET | `/api/teacher/schedule` | — | 200 `[ScheduleItem]`: barcha guruhlarining haftalik jadvali (US-3.4) |
| GET | `/api/teacher/groups/{id}/attendance?date=2026-12-09` | — | 200 `[{ "studentId", "fullName", "status" \| null }]`: guruhdagi har talaba (US-3.5) |
| PUT | `/api/teacher/groups/{id}/attendance` | `{ "date", "records": [{ "studentId", "status": "PRESENT" \| "ABSENT" \| "LATE" }] }` | 200; mavjud belgilar yangilanadi; 403; 400 agar talaba guruhda emas |
| GET | `/api/teacher/groups/{id}/grades` | — | 200 `[Grade]` |
| POST | `/api/teacher/groups/{id}/grades` | `{ "studentId", "value": 1..5, "date" }` | 201 `Grade`; 400 baho 1–5 emas; **403** begona guruh yoki talaba bu guruhda emas (US-3.6) |

---

## 4. Talaba — faqat `STUDENT` roli va faqat o'z ma'lumoti

Yo'llarda talaba `id`si yo'q: talaba tokendan aniqlanadi. Shuning uchun boshqa talabaning ma'lumotini so'rashning iloji yo'q (US-3.7).

| Metod | Yo'l | Javob |
|---|---|---|
| GET | `/api/student/schedule` | 200 `[ScheduleItem]`: o'qiydigan barcha guruhlarining jadvali |
| GET | `/api/student/attendance` | 200 `{ "attendancePercent", "items": [{ "groupName", "date", "status" }] }` |
| GET | `/api/student/grades` | 200 `{ "averageGrade", "groups": [{ "groupId", "groupName", "averageGrade", "grades": [{ "value", "date" }] }] }` |

---

## Umumiy DTO'lar

```json
// User
{ "id": 7, "login": "ali", "fullName": "Ali Valiyev", "role": "STUDENT", "createdAt": "2026-12-09T10:00:00" }

// GroupSummary
{ "id": 3, "name": "Java-1", "teacher": { "id": 2, "fullName": "Olim Karimov" }, "studentCount": 12 }

// GroupDetail
{ "id": 3, "name": "Java-1", "teacher": { "id": 2, "fullName": "Olim Karimov" },
  "students": [{ "id": 7, "fullName": "Ali Valiyev" }],
  "schedule": [ScheduleSlot] }

// ScheduleSlot
{ "id": 10, "dayOfWeek": 1, "startTime": "14:00", "endTime": "15:30" }

// ScheduleItem (o'qituvchi/talaba umumiy jadvali)
{ "groupId": 3, "groupName": "Java-1", "dayOfWeek": 1, "startTime": "14:00", "endTime": "15:30" }

// Grade
{ "id": 50, "studentId": 7, "fullName": "Ali Valiyev", "value": 5, "date": "2026-12-09" }
```

## Rol × yo'l matritsasi

| Yo'l | ADMIN | TEACHER | STUDENT | Token yo'q |
|---|---|---|---|---|
| `/api/auth/login`, `/refresh` | ✓ | ✓ | ✓ | ✓ |
| `/api/auth/me`, `/logout` | ✓ | ✓ | ✓ | 401 |
| `/api/admin/**` | ✓ | 403 | 403 | 401 |
| `/api/teacher/**` | 403 | ✓ (faqat o'z guruhi, aks holda 403) | 403 | 401 |
| `/api/student/**` | 403 | 403 | ✓ (faqat o'zi) | 401 |
