# Muslim App

Muslim App — O‘zbekiston hududlari uchun namoz vaqtlari, Qibla kompasi va tasbehni jamlagan o‘zbek tilidagi Android ilova. Ilova Kotlin va Jetpack Compose bilan yozilgan.

## Asosiy funksiyalar

- **Namoz vaqtlari.** Kunlik, 7 kunlik va oylik jadvallar. Asosiy ekranda joriy namoz vaqti ajralib turadi. Oylik kalendarda istalgan sanani tanlash mumkin.
- **Namoz eslatmalari.** «Menyu → Namoz eslatmalari» bo‘limida namozlarni, mayin ovoz va tebranishni tanlang. Android 8 va undan yangi tizimlarda «Boshqa ilovalar ustida ko‘rsatish»ga ruxsat bersangiz, telefon ochiq paytda tepada ixcham karta chiqadi. Ruxsatsiz tizim bildirishnomasi ishlaydi. Qulfdagi to‘liq ekran va aniq vaqt uchun alohida ruxsatlar shu bo‘limda.
- **Qulf ekrani uslubi.** «Menyu → Namoz eslatmalari → Qulf ekrani uslubi»ga kiring. «Klassik» yoki «To‘lqinli» uslubni va Shafaq, Zumrad, Asal yoki Binafsha rangini tanlang. Tepada ko‘rinadigan namunani ovozsiz sinab, «Saqlash»ni bosing. Rang ikkala uslub, bosh ekran va boshqa ilovalar ustidagi signal kartasi uchun umumiy. Orqaga qaytsangiz, avvalgi tanlov saqlanadi.
- **Signalni boshqarish.** Qulf ekranida tugmani yuqoriga surib, qo‘yib yuboring. Fikringiz o‘zgarsa, barmog‘ingizni uzmasdan keskin pastga qaytaring. Tugma yoki to‘lqin liqillab joyiga qaytadi va signal davom etadi.
- **Signal oynasiga qaytish.** Signal chalayotganda bosh ekranga chiqsangiz, bildirishnomani bosib ixcham kartani qaytaring. Ekranni qayta qulflaganda ilova to‘liq oynani ko‘rsatishni so‘raydi. Sanoq davom etadi. «To‘xtatish» signalni darhol o‘chiradi.
- **Sinov signali.** «10 soniyadan keyin»ni tanlab, bosh ekranga chiqing yoki telefonni qulflang. «To‘xtatish»ni bosing yoki qulf ekranida tugmani yuqoriga suring. Signal 60 soniyada o‘zi tugaydi.
- **Hudud tanlash.** 223 ta shahar, tuman va viloyat orasidan qidiring, filtrlang yoki telefon joylashuvi orqali mos hududni tanlang.
- **Internetsiz ko‘rish.** Avval yuklangan jadvallar telefonda saqlanadi va ilova qayta ochilganda ham ko‘rinadi. Internet bo‘lganda jadvalni yuqoridan pastga tortib yangilang.
- **Qibla kompasi.** Telefon joylashuvi va kompas sensori yordamida Ka’ba yo‘nalishini ko‘rsatadi.
- **Masjidlar.** «Yaqin atrof» telefon joylashuvi bo‘yicha eng yaqin masjidlarni ko‘rsatadi. Butun O‘zbekiston, alohida viloyat yoki shaharni ham tanlash mumkin. Ro‘yxat va qidiruv internetsiz ishlaydi. MapLibre xaritasida guruhlangan belgilar yaqinlashtirilganda alohida masjidlarni ko‘rsatadi.
- **Tasbeh.** Zikr hisoblagichi qiymatini saqlaydi va keyingi safar davom ettirishga imkon beradi.
- **Oq va qora tema.** Ilova telefonning tema sozlamasiga moslashadi.

## Ekran rasmlari

| Asosiy | 7 kunlik |
| :---: | :---: |
| <img src="docs/screenshots/daily.png" alt="Kunlik namoz vaqtlari" width="235"> | <img src="docs/screenshots/weekly.png" alt="7 kunlik namoz jadvali" width="235"> |
| **30 kunlik** | **Tasbeh** |
| <img src="docs/screenshots/monthly.png" alt="Oylik namoz vaqtlari kalendari" width="235"> | <img src="docs/screenshots/tasbex.png" alt="Tasbeh hisoblagichi" width="235"> |

## Android Studio’da ishga tushirish

**Talablar** — Android Gradle Plugin 9.4.1 bilan mos Android Studio, Android SDK Platform 37.1 va Android 7.0 (API 24) yoki undan yuqori telefon yoki emulyator. Gradle versiyasi loyihadagi Wrapper orqali olinadi.

1. Android Studio’da **Get from VCS** orqali repozitoriyani klonlang. Terminal orqali klonlash ham mumkin.

   ```bash
   git clone https://github.com/JurabekPM/Muslim_App.git
   cd Muslim_App
   ```

2. Android Studio’da loyihaning asosiy papkasini oching. **SDK Manager** orqali Android SDK Platform 37.1 ni o‘rnating. **Gradle JDK** uchun Android Studio bilan kelgan **Embedded JDK** ni tanlang va **Sync Project with Gradle Files** ni bajaring.
3. Qurilma ro‘yxatidan telefon yoki emulyatorni, ishga tushirish konfiguratsiyasidan **app** modulini tanlang. **Run ▶** ni bosing. Birinchi sinxronlash va namoz jadvallarini birinchi yuklash uchun internet kerak.
4. **Hozirgi joylashuvim** yoki **Qibla** funksiyasini ishlatganda Android so‘ragan joylashuv ruxsatini bering. Hududni ro‘yxatdan qo‘lda ham tanlash mumkin.

Unit testlarni Windows’da `.gradlew.bat :app:testDebugUnitTest`, macOS va Linux’da `./gradlew :app:testDebugUnitTest` bilan ishga tushiring.

## Kod tuzilishi

- **`feature/domain`** — hudud va namoz jadvali modellari hamda jadvalni olish interfeysi.
- **`feature/data`** — Retrofit so‘rovlari, DataStore keshi, internet holati va Android joylashuv xizmatlari.
- **`feature/presentation`** — Compose ekranlari `ui` ichida, ekran holati va ViewModel’lar `state` ichida, ekranlar orasidagi o‘tishlar `navigation` ichida.

Namoz jadvali ekranlari ViewModel orqali ishlaydi. ViewModel jadvalni domen interfeysi orqali oladi, Hilt esa Retrofit bilan ishlaydigan implementatsiyani ulaydi.

Namoz vaqtlari [Namoz vaqti API](https://namoz-vaqti.uz/?format=docs&lang=lotin&region=toshkent-shahri) orqali olinadi.

Masjidlar katalogi va shaharlar [OpenStreetMap ma’lumotlari](https://www.openstreetmap.org/copyright) asosida tuzilgan va ODbL 1.0 bo‘yicha tarqatiladi. Katalogda yetishmagan, nomi va joylashuvi tekshirilgan masjidlarning [manbalari](scripts/verified-mosque-locations.json) alohida qayd etiladi. Xaritani [OpenFreeMap](https://openfreemap.org/) ta’minlaydi.

Masjid suratlarining mualliflari va litsenziyalari [surat manbalari](docs/MOSQUE_PHOTOS.md) sahifasida keltirilgan.
