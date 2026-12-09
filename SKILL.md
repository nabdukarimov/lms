---
name: lms
description: "Loyiha 3: LMS — o‘quv markazi tizimi, Kundalik va Hemis kabi — loyihani bosqichma-bosqich qurish tartibi. Shu loyihada keyingi bosqichni boshlash, bosqichni yakunlash yoki holatni tekshirish so'ralganda ishlatiladi."
---

# Loyiha 3: LMS — o‘quv markazi tizimi, Kundalik va Hemis kabi — ish tartibi

## Qanday ishlanadi

1. Pastdagi ro'yxatdan birinchi belgilanmagan bosqich topiladi.
2. Boshlashdan oldin bosqich rejasi qisqa aytiladi va unga tegishli TZ bandlari (CLAUDE.md) qayta o'qiladi.
3. Faqat shu bosqich bajariladi — keyingisiga o'tib ketilmaydi.
4. «Tayyor» mezoni amalda tekshiriladi (ishga tushirib, sinab ko'rib), taxmin bilan emas.
5. Natija va qanday tekshirilgani ko'rsatiladi; foydalanuvchi tasdiqlagach bosqich `[x]` qilinadi va commit taklif etiladi.

## Bosqichlar

- [ ] **1. Tayyorgarlik va dizayn**
  - Ish: Loyiha skeleti, ERD (foydalanuvchi, guruh, jadval, davomat, baho), API shartnomasi.
  - Tayyor: ERD va endpointlar ro'yxati tasdiqlangan.
- [ ] **2. Auth**
  - Ish: Login/chiqish, parol hash, JWT access + refresh, rol tekshiruvi (US-3.1).
  - Tayyor: Uch rol bilan kirish ishlaydi; ruxsatsiz so'rov 401/403 qaytaradi.
- [ ] **3. Admin funksiyalari**
  - Ish: Akkaunt yaratish, guruh, biriktirish, haftalik jadval (US-3.2–3.4).
  - Tayyor: Admin oqimi API orqali to'liq o'tadi.
- [ ] **4. O'qituvchi va talaba**
  - Ish: Davomat, baho, talabaning o'z jadvali/davomati/baholari, admin hisoboti.
  - Tayyor: O'qituvchi begona guruhni ko'ra olmaydi — sinov bilan isbotlangan.
- [ ] **5. Kesh va logging**
  - Ish: Hisobot/jadval keshi va uni yangilash; request_id bilan log.
  - Tayyor: Ma'lumot o'zgarganda kesh yangilanadi; logda maxfiy narsa yo'q.
- [ ] **6. Testlar**
  - Ish: Kamida 10 ta unit va integration test, test plan, 2 ta namunaviy bug report.
  - Tayyor: Testlar bitta buyruq bilan yashil.
- [ ] **7. Frontend**
  - Ish: Login va har rol uchun sahifalar, API'ga ulanish.
  - Tayyor: Har rol brauzerda o'z oqimini boshidan oxirigacha bajaradi.
- [ ] **8. Deploy va topshirish**
  - Ish: VPS, domen, HTTPS, `.env`; test akkauntlar, README.
  - Tayyor: Sayt HTTPS havola orqali ochiladi va ishlaydi.

## Yakuniy tekshiruv

Topshirishdan oldin CLAUDE.md'dagi «Topshirish» va «Baholash» bo'limlari band-band solishtiriladi; bajarilmagan band bo'lsa ochiq aytiladi.

## Qarorlar jurnali

Bosqichlar davomida qabul qilingan muhim tanlovlar shu yerga sana bilan yoziladi.

- (hali yo'q)
