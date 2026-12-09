# ERD — ma'lumotlar modeli

Migratsiya: `src/main/resources/db/migration/V1__init_schema.sql`

```mermaid
erDiagram
    users ||--o{ study_groups : "o'qituvchi sifatida olib boradi"
    users ||--o{ group_students : "talaba sifatida o'qiydi"
    study_groups ||--o{ group_students : "talabalari"
    study_groups ||--o{ schedule_slots : "haftalik jadvali"
    study_groups ||--o{ attendance : "davomati"
    study_groups ||--o{ grades : "baholari"
    users ||--o{ attendance : "talaba"
    users ||--o{ grades : "talaba"
    users ||--o{ refresh_tokens : "seanslari (2-bosqich)"

    users {
        bigint id PK
        varchar login UK
        varchar password_hash "BCrypt"
        varchar full_name
        varchar role "ADMIN | TEACHER | STUDENT"
        timestamp created_at
    }
    study_groups {
        bigint id PK
        varchar name UK
        bigint teacher_id FK "users.id, rol TEACHER"
        timestamp created_at
    }
    group_students {
        bigint group_id PK,FK
        bigint student_id PK,FK "users.id, rol STUDENT"
        timestamp joined_at
    }
    schedule_slots {
        bigint id PK
        bigint group_id FK
        smallint day_of_week "1..7, ISO"
        time start_time
        time end_time "end > start"
    }
    attendance {
        bigint id PK
        bigint group_id FK
        bigint student_id FK
        date lesson_date
        varchar status "PRESENT | ABSENT | LATE"
        timestamp updated_at
    }
    grades {
        bigint id PK
        bigint group_id FK
        bigint student_id FK
        smallint value "1..5"
        date grade_date
        timestamp created_at
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK "SHA-256, ochiq token saqlanmaydi"
        timestamp expires_at
        boolean revoked
    }
```

## Jadvallar va TZ bilan bog'liqlik

| Jadval | Vazifasi | TZ |
|---|---|---|
| `users` | Barcha rollar bitta jadvalda, `role` ustuni bilan. `login` unikal. Parol faqat hash. | US-3.1, US-3.2 |
| `study_groups` | Guruh. `teacher_id` NOT NULL, ya'ni guruhda **bitta** o'qituvchi bor. | US-3.3 |
| `group_students` | Guruh va talaba orasidagi ko'pga-ko'p bog'lanish: talaba bir nechta guruhda o'qiy oladi. | US-3.3 |
| `schedule_slots` | Haftalik jadval: hafta kuni, boshlanish va tugash vaqti. | US-3.4 |
| `attendance` | Bitta dars (guruh + sana) uchun har talabaga bitta belgi: `UNIQUE(group_id, student_id, lesson_date)`. | US-3.5 |
| `grades` | Baho 1–5 (`CHECK`). Bir talabaga bir nechta baho qo'yiladi; o'rtacha qiymat hisoblanadi. | US-3.6, US-3.7 |
| `refresh_tokens` | Refresh token seanslari va chiqish. **2-bosqichda** `V2` migratsiyasi bilan qo'shiladi. | US-3.1 |

## Dizayn qarorlari

1. **Rollar uchun bitta `users` jadvali.** Login, parol va kirish uchala rolda bir xil ishlaydi. Alohida `teachers`/`students` jadvallari qo'shimcha ustun bermaydi, faqat kodni murakkablashtiradi.
2. **`groups` emas, `study_groups`.** `GROUPS` SQL standartida kalit so'z, shuning uchun nomlashdagi to'qnashuvdan qochildi.
3. **«Dars» alohida jadval emas.** Dars = guruh + sana. Davomat va baho bevosita `group_id` + sana bilan yoziladi. Sana shu guruhning jadvalidagi hafta kuniga to'g'ri kelishini servis qatlamida (4-bosqich) tekshiramiz.
4. **Davomat va bahoda `group_id` bor.** Talaba bir nechta guruhda o'qiydi, shuning uchun baho yoki belgi qaysi guruhga tegishli ekanini bilish kerak. Egalik tekshiruvi ham shunga tayanadi: o'qituvchi faqat `study_groups.teacher_id = o'zi` bo'lgan guruhlarga yoza oladi.
5. **Rol mosligi (masalan, `teacher_id` haqiqatan TEACHER ekani)** DB triggeri bilan emas, servis qatlamida tekshiriladi. Shunda xato tushunarli 400 xabar bilan qaytadi.
6. **Davomat foizi** = (PRESENT + LATE) / jami belgilar × 100. Kechikkan talaba darsda qatnashgan hisoblanadi.
7. **Sxemani faqat Flyway boshqaradi** (`ddl-auto: validate`). Hibernate jadval yaratmaydi, faqat entity va jadval mosligini tekshiradi.
