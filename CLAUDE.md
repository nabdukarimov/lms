# Loyiha 3: LMS — o‘quv markazi tizimi, Kundalik va Hemis kabi

PDP «AI full course» — 3-modul loyihasi (Backendni yakunlash, frontend va birinchi deploy).

## Stack

Backend 2-moduldagi stack (API, ORM, migratsiyalar), JWT, kesh, frontend — HTML/CSS/Bootstrap/JavaScript, VPS + domen + HTTPS

## Bu loyihaning qat'iy qoidalari

- Har endpointda rol VA egalik tekshiriladi: o'qituvchi faqat o'z guruhini, talaba faqat o'z ma'lumotini ko'radi.
- Parollar faqat hash holida; parol va token hech qachon logga yozilmaydi.
- Har so'rov request_id bilan loglanadi.
- Maxfiy sozlamalar faqat `.env`da; `.env` Git'ga tushmaydi.
- Docker, mobil ilova, to'lov va xabarnomalar YO'Q.
- Frontend freymvorksiz: HTML, CSS, Bootstrap, JavaScript.

## Umumiy ish qoidalari

- Bosqichma-bosqich ishlanadi: bir vaqtda faqat bitta bosqich. Tartib va tayyorlik mezonlari — @SKILL.md.
- TZ'da yo'q funksiya qo'shilmaydi; «Bu loyihada kerak emas» bo'limidagi narsalar taklif ham qilinmaydi.
- Bu o'quv loyiha va himoyada kodni tushuntirish kerak: har o'zgarishdan keyin nima va nega qilingani qisqa tushuntiriladi.
- Har bosqich oxirida mazmunli commit; commit faqat foydalanuvchi so'raganda yoki tasdiqlaganda qilinadi.
- Javoblar o'zbek tilida.

## Texnik topshiriq (TZ)

Manba: kurs dasturi. Quyidagi matn TZ'ning o'zi — o'zgartirilmaydi.

### Loyiha 3 — LMS: o‘quv markazi tizimi

- **Daraja:** O‘rta (3/6)
- **Ish shakli:** individual

#### Loyiha haqida

- O‘quv markazi uchun guruhlar, dars jadvali, davomat va baholarni yurituvchi veb-ilova.
- Bu birinchi to‘liq loyiha: backend, frontend, login va internetga deploy.
- Har rol faqat o‘ziga ruxsat berilgan ma’lumotni ko‘radi.

#### Foydalanuvchilar

- Admin — o‘qituvchi va talabalarni qo‘shadi, guruhlarni yaratadi.
- O‘qituvchi — o‘z guruhlarida davomat va baho qo‘yadi.
- Talaba — o‘z jadvali, davomati va baholarini ko‘radi.

#### Asosiy funksiyalar

- Login va chiqish, access va refresh token bilan seans.
- Admin: o‘qituvchi va talaba akkauntlarini yaratish.
- Admin: guruh yaratish, unga o‘qituvchi va talabalarni biriktirish.
- Guruhning haftalik dars jadvali.
- O‘qituvchi: dars bo‘yicha davomat belgilash (keldi, kelmadi, kechikdi).
- O‘qituvchi: talabalarga 1 dan 5 gacha baho qo‘yish.
- Talaba: o‘z jadvali, davomati va baholarini ko‘rish.
- Admin: guruh bo‘yicha davomat va o‘rtacha baho hisoboti.

#### Texnik talablar

- Backend 2-moduldagi kabi: API, ORM, migratsiyalar, validatsiya.
- Parollar hash qilinadi, JWT bilan access va refresh token ishlaydi.
- Rollar tekshiriladi: o‘qituvchi boshqa guruhni ko‘ra olmaydi.
- Hisobot yoki jadval uchun kesh ishlatiladi va kerak paytda yangilanadi.
- Har so‘rov request_id bilan loglanadi, parol va token logga yozilmaydi.
- Kamida 10 ta test: unit va integration.
- Frontend HTML, CSS, Bootstrap va JavaScript’da, API’ga ulangan.
- VPS’ga deploy: domen, HTTPS va .env’dagi maxfiy sozlamalar.

#### Bu loyihada kerak emas

- Docker (4-modulda o‘rganiladi), mobil ilova, to‘lov, xabarnomalar.

#### Topshirish

- Internetda ishlayotgan sayt havolasi (HTTPS).
- Har rol uchun test akkauntlar.
- GitHub repository va README.
- Test plan va kamida 2 ta namunaviy bug report.

#### Baholash

- Login, token va rollar — 25 ball.
- Asosiy funksiyalar (guruh, jadval, davomat, baho) — 25 ball.
- Frontend va API’ga ulanish — 15 ball.
- Testlar, kesh va logging — 15 ball.
- Deploy va HTTPS — 10 ball.
- Hujjatlar va himoya — 10 ball.

#### User story’lar

- **US-3.1.** Foydalanuvchi sifatida men login va parol bilan kirishni xohlayman, toki faqat o‘z ma’lumotlarimni ko‘ray.
  - Noto‘g‘ri parolda tushunarli xabar chiqadi.
  - Access token muddati tugasa refresh token bilan seans davom etadi.
- **US-3.2.** Admin sifatida men o‘qituvchi va talaba akkauntini yaratishni xohlayman, toki ular tizimdan foydalana olsin.
  - Rol yaratishda tanlanadi.
  - Bir xil login bilan ikkinchi akkaunt yaratib bo‘lmaydi.
- **US-3.3.** Admin sifatida men guruh yaratib, unga o‘qituvchi va talabalarni biriktirishni xohlayman, toki darslar tashkil qilinsin.
  - Guruhda bitta o‘qituvchi va bir nechta talaba bo‘ladi.
  - Talaba bir nechta guruhda o‘qishi mumkin.
- **US-3.4.** Admin sifatida men guruhning dars jadvalini kiritishni xohlayman, toki hamma qachon dars borligini bilsin.
  - Hafta kuni, boshlanish va tugash vaqti kiritiladi.
  - Jadval o‘qituvchi va talabalarga ko‘rinadi.
- **US-3.5.** O‘qituvchi sifatida men dars uchun davomat belgilashni xohlayman, toki kim kelmaganini bilay.
  - Faqat o‘z guruhidagi talabalar ro‘yxati chiqadi.
  - Har talabaga keldi, kelmadi yoki kechikdi belgisi qo‘yiladi.
- **US-3.6.** O‘qituvchi sifatida men talabaga baho qo‘yishni xohlayman, toki uning o‘zlashtirishini kuzatay.
  - Baho 1 dan 5 gacha bo‘ladi.
  - Boshqa guruh talabasiga baho qo‘yishga urinish 403 qaytaradi.
- **US-3.7.** Talaba sifatida men o‘z baholari va davomatimni ko‘rishni xohlayman, toki qayerda orqada qolganimni bilay.
  - Faqat o‘zining ma’lumotlari ko‘rinadi.
  - O‘rtacha baho avtomatik hisoblanadi.
- **US-3.8.** Admin sifatida men guruh bo‘yicha hisobot ko‘rishni xohlayman, toki qaysi guruh yaxshi o‘qiyotganini bilay.
  - Hisobotda davomat foizi va o‘rtacha baho bor.
  - Takroriy so‘rovda hisobot keshdan tez qaytadi.
- **US-3.9.** Foydalanuvchi sifatida men saytni telefondan ham qulay ochishni xohlayman, toki istalgan joydan foydalana olay.
  - Sahifalar telefon ekraniga moslashadi.
  - Yuklanish va xato holatlari ko‘rsatiladi.
- **US-3.10.** Dasturchi sifatida men har so‘rovni logda kuzatishni xohlayman, toki xatoni tez topay.
  - Har log yozuvida request_id, vaqt va status bor.
  - Parol va token hech qachon logga tushmaydi.
