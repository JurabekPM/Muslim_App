# Muslim App davom ettirish qaydi

Oxirgi yangilanish 2026-12-30. Bu qayd foydalanuvchining qarorlari, saqlangan ishlar va amalda bajarilgan tekshiruvlarni jamlaydi. Keyingi vazifadan oldin ildizdagi `AGENTS.md` faylini o‘qing.

## Hozirgi holatdan davom etish

- GitHub’dagi `master` PR #69 gacha yangilangan. Ishchi nusxada `codex/optimize-rendering-and-alarm-delivery` branchi faol. PR #70 draft va ochiq, ushbu qaydga qadar GitHub CI muvaffaqiyatli yakunlangan. [PR #70](https://github.com/JurabekPM/Muslim_App/pull/70)
- PR #70 HONOR kabi qurilmalarda Tasbix uchun yengil chizishni qo‘llaydi va namoz signalining ochiq ekrandagi hamda qulfdagi ko‘rinishlarini ajratadi. Yakuniy debug APK bilan 87 ta unit test o‘tdi. HONOR’dagi bir xil ssenariyda Tasbix p95 kadr vaqti 121 ms dan 61 ms ga tushdi. Bo‘lim almashishida tezlashish tasdiqlanmadi. [O‘lchov tafsilotlari](#kam-resursli-qurilmalardagi-unumdorlik)
- Keyingi tekshiruv Samsung SM-S916N ADB’da ko‘ringanda PR #69 va PR #70 APK’larida Tasbixning yakuniy jilosi hamda namoz signal kartasining ilova ichida, bosh ekranda va Android Sozlamalari ustida chiqishini solishtirish. Qurilma oxirgi urinishda ADB ro‘yxatida chiqmagan. Sinov jismoniy telefonda bajariladi. PR’ni masterga qo‘shish alohida tasdiqlanadi. Play Market ishlari keyinga qoldirilgan.
- Android Studio nusxasi `C:/Users/turgu/StudioProjects/Muslim_App` manzilida, `master`da. Undagi mahalliy `.idea` sozlamalarini saqlang. Sinov uchun GitHub’dagi PR branchidan yoki zaxiradagi APK’lardan foydalanish mumkin.
- Asosiy dizayn qarorlari va materiallari [Mavzular](designs/app-appearance/mavzular-tartib.png), [Keng manzara](designs/app-appearance/keng-manzara.png), [ilova tili](designs/language-picker-expanded.png), [namoz signali](designs/prayer-alarm-unified/README.md) va [planshet maketi](designs/tablet-landscape-approved.jpg) orqali topiladi. Kod va repo ichidagi maketlar Git bilan, interaktiv maketlar hamda sinov APK’lari esa kompyuterdagi `Documents/Muslim App backups` zaxirasida saqlanadi.

## Ilova tili

2026-12-16. «Menyu → Ilova tili» uchun «Yoyiladigan qator» tanlandi. Qator bosilgan joyidan kengayib, sakkizta til ko‘rinadigan oynaga aylanadi. Faol til yumshoq rang va belgi bilan ajraladi. Til bir marta bosilganda oyna yig‘iladi va mavjud tilni saqlash oqimi ishlaydi. Orqaga qaytish, tashqariga bosish va «Yopish» tanlovni qo‘llamasdan oynani yopadi. Ixcham ekranlarda ro‘yxat aylanadi.

Debug APK’lar yig‘ildi va 85 ta unit test o‘tdi. Samsung SM-S916N’da uchta ADB sinovi o‘tdi. Ishlayotgan ilova qozoqchadan inglizchaga o‘tkazildi, til tanlagichi qayta ochildi va qozoqcha tanlov tiklandi. [Samsung’da kengaygan til oynasi](designs/language-picker-expanded.png).

## Shisha sinishi va signal animatsiyalari

2026-12-16. Hudud va namoz almashishida Asosiy ekrandagi Prism jilosi Karta va Keng manzara rasmlari ustida, namoz matni ostida chiziladi. Yorug‘lik rasm qirralariga yetguncha asta pasayadi va faza oxirida silliq so‘nadi. Hudud va sana yozuvi jilo hududidan tashqarida. Hudud jadvali yangilanayotgan paytda bitta aks ishlaydi. Namoz almashishida progress va faol qator ham yengil aks oladi.

Debug va qurilma test APK’lari yig‘ildi. 85 ta unit test va Samsung SM-S916N’da 6 ta ADB testi o‘tdi. Karta va Keng manzaraning ichida jilo ko‘rinishi hamda chetlarida keskin rang farqi chiqmasligi uchta animatsiya fazasida piksel orqali tekshirildi. Test soatidagi namoz almashishi, Tasbix yakuni va ochiq ekran signali ham tekshirildi. Yangi APK Samsung’ga o‘rnatildi. Andijondan Qo‘qonga qaytishda Asosiy ekrandagi jilo so‘nishi yozib tekshirildi va tanlov Qo‘qonda qoldirildi.

2026-12-16. Ochiq ekrandagi signal uchun «Keng to‘lqin» tasdiqlandi. 1,55 soniyalik aks tanlangan signal rangini oladi, karta atrofida kuchayadi va ekranning katta qismiga yoyilib so‘nadi. Signal kartasi aks vaqtida ochiladi. Muslim App ochiq bo‘lsa, ilovaning tasviri ham shu fazada yengil egiladi. Bosh ekran va boshqa ilovalarda rangli aks chiziladi, fon xiralashishi Android oynalar orasidagi blur imkoniyatiga bog‘liq.

Qibla barqaror tasdiqlanganda kompas halqasidan qisqa jilo aylanib o‘tadi. Bugungi jadval navbatdagi haqiqiy namozga o‘tganda Asosiy ekranning progressi va faol namoz qatori qisqa aks oladi. Mavzu saqlanganda jilo yangi rangga moslashadi. Hudud o‘zgarganda AppBar hudud tugmasi joriy jadval ma’lumoti kelgach yonadi. Ilova ichidagi bu akslar joriy tema rangidan foydalanadi.

Debug va qurilma test APK’lari yig‘ildi, 85 ta unit test va Samsung SM-S916N’da 13 ta ADB testi o‘tdi. Ochiq signal aksi ilovada 1 477 ms, bosh ekranda 1 221 ms va Android Sozlamalari ustida 1 495 ms kuzatildi. Bu Samsung’da tizim fonining blur radiusi 0 px bo‘ldi. Testlar to‘lqinning Zumrad va Asal tuslari, Tasbix sanoq foni, Qibla tasdig‘i, namoz almashishi, hudud jadvali tayyor bo‘lishi, mavzu tanlovi va ixcham kartani to‘xtatish hamda tiklashni qamrab oldi. Yangi APK Samsung’ga o‘rnatildi. Emulyator ishlatilmadi.

2026-12-16. Tasbixda maqsadga yetganda sanoq ostidagi to‘rtburchak qora mavzuda sezilib qoldi. Rangli jilo endi sanoq hududidan uzluksiz o‘tadi. Raqamni tiniq saqlash uchun faqat tasvir egilishi sanoq atrofida ellips shaklida yumshoq kamayadi. Oq va qora mavzuda yorug‘likning avvalgi to‘rtburchak ichidan o‘tishi uchun piksel testi qo‘shildi.

Debug va qurilma test APK’lari yig‘ildi, 85 ta unit test va Samsung SM-S916N’da 3 ta Tasbix testi o‘tdi. Oq va qora mavzuda jilo sanoq orqasida uzilmasligi, egilishdan himoyalangan hudud barqarorligi va maqsad effekti vaqtida so‘nishi tekshirildi. Yangi APK Samsung’ga o‘rnatildi.

2026-12-16. Samsung videosida oldingi aks 6,7–7,1 soniya oralig‘ida ekranni ingichka rangli halqadek kesib o‘tdi. Qayta ishlangan talqinda tasvir kengroq maydonda egilib, yengil xiralashadi va mayin qaytadi. Tasbix tugmasi va sanoq, qulfdagi «Klassik» sarlavhasi hamda ixcham kartaning o‘zi, matni va belgisi turli kechikishlarda liqillaydi. Tasbix aksi 1,6 soniya, qulfdan chiqish aksi 1,25 soniya va ochiq signal aksi 1,55 soniya davom etadi. Android qo‘llaganida ochiq ekrandagi aks paytida fon qisqa muddat xiralashadi.

Yangi debug va qurilma test APK’lari yig‘ildi, 85 ta unit test o‘tdi. Samsung SM-S916N’da 9 ta ADB sinovi o‘tdi. Ilova ichida aks 1 517 ms, bosh ekranda 1 291 ms, Android Sozlamalari ustida 1 484 ms kuzatildi. Samsung sinovida tizim fonining blur radiusi 0 px bo‘ldi. Tasbix sanoq hududi uchun piksel tekshiruvi o‘tdi. Ixcham kartadagi tugmani bosish va qulfdagi ikkala uslubda surib to‘xtatish signalni darhol o‘chirdi. Sinov signali va jismoniy telefon ishlatildi.

2026-12-16. Tasbix maqsadga yetganda jilo tugma qirrasida yig‘ilib, keyin ekran bo‘ylab yoyiladi. U o‘tgan joylarda tasvir qisqa muddat egiladi, yakuniy sanoq atrofi himoyalangan. Qulf ekranida «Klassik» tugmasi va «To‘lqinli» paneli yuqoriga chiqayotganda ularning qirralari bo‘ylab jilo yuradi. «To‘xtatish» signalli ijroni darhol tugatadi. Ochiq telefonda rangli aks ixcham karta ochilayotgan paytda ekranga yoyiladi. Tashqi qatlam rangli aksni chizadi, tasvirning optik sinishi esa ilovaning o‘z oynasi va signal kartasida chiziladi.

Debug APK va qurilma test APK’si yig‘ildi. 85 ta unit test o‘tdi. Release lint 0 ta xato va avvalgi 6 ta ogohlantirishni qayd etdi. Samsung SM-S916N’da ADB orqali 8 ta sinov o‘tdi. Tasbixda effekt bir marta chiqishi, fon piksellari siljishi va sanoq hududi barqarorligi tasdiqlandi. Sinov signalida bosh ekran hamda Android Sozlamalari ustida bitta karta chiqdi, vaqtinchalik aks olib tashlandi, kartadagi «To‘xtatish» ishladi va karta qayta ochilganda aks takrorlanmadi. Qulfdagi ikkala uslubda surishni bekor qilish signalni davom ettirdi, tasdiqlab qo‘yib yuborish esa uni darhol to‘xtatdi. Yangi debug APK Samsung’da qoldirildi. Emulyator ishlatilmadi.

## Tasbix va signalning rangli shisha effekti

2026-12-14. Foydalanuvchi maketdan uch holatni tanladi. Maxsus sanoq maqsadiga yetganda rangli aks Tasbix tugmasidan ilovaning butun oynasiga yoyiladi. Qulfda signal darhol o‘chadi, «Klassik» tugmasi va «To‘lqinli» paneli rangli aks bilan birga yuqoriga chiqadi. Ochiq telefonda signal ilk kirganda aks bosh ekran yoki boshqa ilova ustiga chiziladi. Ixcham karta aks harakatlanayotgan paytda tepada ochiladi. Bildirishnomadan qayta ochish aksni takrorlamaydi.

Uch holat umumiy chizish kodidan foydalanadi. Yengil rejimda qirralar gradient bilan chiziladi. Android’da animatsiya o‘chiq bo‘lsa, aks chizilmaydi. Tashqi qatlam mavjud overlay ruxsatidan foydalanadi, fokus yoki teginishni olmaydi va bir martalik chizish tugagach darhol olib tashlanadi. Signal taymeri va ijrosi alohida davom etadi.

Samsung SM-S916N’da oltita ADB sinovi o‘tdi. Tasbix effekti faqat maqsadga yetganda paydo bo‘lib so‘ndi. Klassik va To‘lqinli ekranlarda bekor qilingan surishda signal davom etdi, tasdiqlangan surishda darhol to‘xtadi. Bosh ekran va Android Sozlamalari ustida aks va karta birga ko‘rindi, signal qayta ochilganda aks takrorlanmadi. Sinov signali ishlatildi. Emulyator ishlatilmadi.

Yakuniy debug va qurilma test APK’lari yig‘ildi, 85 ta unit test o‘tdi. Release lint 0 ta xato va avvalgi 6 ta ogohlantirish qayd etdi. Yakuniy debug APK Samsung’ga o‘rnatildi, Tasbix va signal oynasi yana sinovdan o‘tdi va ilova sovuq ishga tushdi.

## 14-dekabr yakuniy tekshiruvlari

- Samsung SM-S916N’da «Bezovta qilmang» rejimining to‘liq jim holatida sinov signali ishga tushdi. Android signal ovozini bostirdi, vibrator tarixi impulslarni `ignored_app_ops` deb qayd etdi. Eslatma 60,079 soniyada yopildi, telefon rejimi avvalgi holatiga qaytarildi.
- Samsung qayta yuklandi. 15:09 da Android hali birinchi qulf ochilishini kutayotgan edi. Qulf ochilgach `AlarmManager` namoz eslatmasi uchun 16:54 dagi Shomni qayta rejalagani tasdiqlandi. Haqiqiy namoz signalining chalinishi bu sessiyada tasdiqlanmadi.
- Qo‘qondagi Masjidul Latif uchun bino ichidagi nomsiz OSM nuqtasi takroriy ekani tasdiqlandi. Katalogdagi bino yozuvi va muqobil qidiruv nomi ishlatiladi. APK va AAB ichida 2 295 ta yozuv tasdiqlandi. Boybul, Yakkatut va boshqa nomzodlarning dalillari [qamrov qaydida](MOSQUE_COVERAGE.md).
- Debug APK va qurilma test APK’si yig‘ildi, 85 ta unit test o‘tdi va release lint 0 ta xato, 6 ta ogohlantirish qayd etdi. Foydalanuvchi Play Market bo‘yicha ishlarni keyinga qoldirdi.
- Faqat maketlar va qayddan iborat [PR #60](https://github.com/JurabekPM/Muslim_App/pull/60) yopildi. Tanlangan Marvarid va Tosh ko‘k ko‘rinishlari [PR #61](https://github.com/JurabekPM/Muslim_App/pull/61) orqali ilovada bor.

### Planshet foni va Mavzular

- Planshetdagi Keng manzara uchun oltita sahna ImageGen’dagi asl rasmlar asosida keng formatda qayta ishlanib, eni 1 942–2 061 px bo‘lgan rasmlar sifatida `drawable-sw600dp-nodpi`ga joylandi. So‘rov har bir namozga tegishli osmon rangi, yoritish va masjid shaklini saqlash, manzarani yonlarga kengaytirish va gumbaz hamda minoralarning konturini tiniqlashtirishni belgiladi. Planshetda Kartali va Keng manzara bitta rasm resursidan foydalanadi. Keng manzarada asosiy bino ustidagi shaffof qatlam yengillashdi.
- «Mavzular»da yo‘nalish o‘zgarganda tanlangan jonli namuna va ochilgan jadval eslab qolinadi. Jonli namuna rangi planshetning butun foniga qo‘llanadi. Yotiq planshetda shrift oilasi va qalinligi bitta qatorda ko‘rinadi. Katta shrift o‘lchamlarida ular ustma-ust joylashadi.
- Namoz eslatmalarida sahifa foni planshetning butun enini qoplaydi. Yotiq joylashuvda rasmning ikki cheti fon rangiga mayin o‘tadi, boshqaruvlar markazdagi amaldagi o‘lchamda turadi.
- Lenovo TB373FU’da Kartali va Keng manzaraning sakkizta kombinatsiyasi ko‘rildi. Tasbex, 7 kunlik, 30 kunlik, Qibla, Yaqin masjidlar, hudud tanlash, Menyu, Namoz eslatmalari va qulf uslubi ekranlari oq va qora rejimda, tik va yotiq yo‘nalishda ochildi. Asrning yuqori aniqlikdagi rasmi tik va yotiq holatda haqiqiy bosh ekranda ko‘rildi. Yakuniy APK’da oltita ADB testi, jumladan jonli namuna yo‘nalish almashganda saqlanishi, ikkala bosh ekran rasm almashishi, qolgan vaqt tugmasi, eslatma mavzusi va oflayn masjid qidiruvi o‘tdi. Planshet sozlamalari tiklandi. Emulyator ishlatilmadi.

## Ilova mavzulari va asosiy ekran

2026-12-17. Tasdiqlangan «Mavzular» tartibida «Ko‘rinish» (Tizim, Oq, Qora) tepada, uning ostida Asosiy ekran namunasi va ochiladigan namoz jadvali turadi. Sozlamalar «Asosiy ekran», «Ranglar» va «Matn» bo‘limlarida ko‘rsatiladi. Jonli namunaning ekran tanlagichi olib tashlandi. Yo‘nalish o‘zgarganda ochiq bo‘lim va jadval holati saqlanadi. «Qo‘llash» va «Asliga qaytarish» avvalgi draft va saqlash oqimida ishlaydi.

Yorug‘lik rejimi yoki palitra almashganda yangi ko‘rinish tanlangan tugma atrofidan ekranning chetigacha 440 ms davomida yoyiladi. O‘tish bitta Compose sahifasida chiziladi. Android animatsiyasi o‘chirilganda ko‘rinish darhol yangilanadi. Tizim va Oq yoki Qora bir xil ko‘rinishga olib kelsa, tanlov darhol belgilanadi. [Tasdiqlangan «Mavzular» maketi](designs/app-appearance/mavzular-tartib.png)

Debug APK va qurilma test APK’si yig‘ildi. 85 ta unit test va Samsung SM-S916N’da ADB orqali 13 ta qurilma testi o‘tdi. Animatsiyaning boshlanishi, oraliq kadri va yakuni piksellar orqali tekshirildi. Sozlamalar bo‘limlari, yo‘nalish almashganda tanlov, jadval holati hamda saqlash oqimi tasdiqlandi. Yangilangan debug APK Samsung’da o‘rnatildi. Emulyator ishlatilmadi.

2026-12-13. Menyu → Mavzularda Klassik, Marvarid, Tosh ko‘k, Shafaq, Zumrad va Asal palitralari bor. Amaldagi dizayn «Klassik» tanlovida saqlanadi va u boshlang‘ich mavzu. Oq, qora va tizim rejimi alohida tanlanadi. Jonli namuna Asosiy, Tasbex, 7 kunlik, 30 kunlik, Menyu, Namoz eslatmalari, Qibla, Yaqin masjidlar, Hudud tanlash va Qulf ekrani uslubi ko‘rinishlarini almashtiradi. «Qo‘llash» o‘zgarishlarni saqlaydi, «Asliga qaytarish» boshlang‘ich tanlovni namunaga qaytaradi.

Asosiy ekranda «Kartali» va «Keng manzara» bor. Kartali ko‘rinishda namoz kartasi va zarrachali indikator ishlatiladi. Ikkala ko‘rinish ham amaldagi namoz vaqti uchun Kartalidagi ayni rasmni ishlatadi. Qolgan vaqtni ko‘rsatadigan yumaloq shisha tugma bosilganda yoyiladi va qayta bosilganda yig‘iladi. Ichidagi rang o‘tgan vaqtni ko‘rsatadi. Namoz va soat matnini chapga, o‘rtaga yoki o‘ngga qo‘yish, bugungi jadvalni ochiq yoki yumshoq kartada ko‘rsatish mumkin. Jadval tanlanmaguncha telefon va planshetning avvalgi joylashuvi amal qiladi. [Klassik maket](designs/app-appearance/klassik.png) · [Keng manzara maketi](designs/app-appearance/keng-manzara.png)

Asl shrift, Signal, Nunito, DM Sans, Outfit, Rubik, Inter va Noto Serif oflayn ishlaydi. Qalinlik avtomatik yoki 300–900 oralig‘ida tanlanadi. Yangi tanlovlar mavjud `appearance` sozlamalarida saqlanadi. Eski oq-qora rejim migratsiyasiz o‘qiladi. Hisoblash, jadval so‘rovlari va keshi, hudud, Tasbex va signallar amaldagi logikadan foydalanadi. Qulfdagi signal va ochiq telefon ustidagi signal kartasi o‘z sozlamalariga ega.

Debug va qurilma test APK’lari yig‘ildi. 82 ta unit test o‘tdi. Release lint 0 ta xato va 8 ta ogohlantirish qayd etdi. Samsung SM-S916N’da ADB orqali 22 ta test o‘tdi. Bosh ekranda «Klassik»ning qora rejimi va «Zumrad» palitrasining oq rejimida Hovli hamda yumshoq jadval kartasi ko‘rildi. Shisha tugma yoyilib-yig‘ildi, ikki kadrda jilosi siljidi va ilova qayta ochilganda mavzu saqlandi. Sinovdan keyin telefonning avvalgi sozlamalari tiklandi. Jismoniy planshetda tekshirilmadi. Emulyator ishlatilmadi. [Samsung’dagi Keng manzara](designs/app-appearance/samsung-keng-manzara.png)

### Mavzular va Keng manzaraning dizayn ko‘rigi

Jonli namuna telefon ekranida ixchamlashdi. Namoz jadvali namunaning ichidan ochiladi. Keng oynada namuna va sozlamalar alohida aylantiriladi. 7 kunlik namunada kun kartalari, 30 kunlik namunada amaldagi kalendar ishlaydi. Oq va qora rejim orasida almashganda tizim satridagi belgilar ham moslashadi. [Samsung’dagi Mavzular](designs/app-appearance/samsung-mavzular-polish.png)

Manzara va appbar soyasi uzluksiz o‘tadi. Rasmlar tiniqroq o‘lchamda paketlandi, tanlov kataklari va yengil render rejimi kichik nusxalardan foydalanadi. Shisha sanoq kengligi matnga mos hisoblanadi, qora mavzudagi to‘ldirish ranglari matn kontrastiga moslandi va jilo har kadrda yangi gradient yaratmasdan harakatlanadi. Yotiq telefonda Keng manzaraning namoz vaqti va jadvali yonma-yon chiqadi. Samsung ko‘rigida oltita jadval qatori pastki navigatsiya ustida to‘liq ko‘rindi. [Qora Keng manzara](designs/app-appearance/samsung-qora-manzara-polish.png) · [Samsung’dagi yotiq ekran](designs/app-appearance/samsung-yotiq-manzara-polish.png)

Yakuniy APK bilan 83 ta unit test va Samsung SM-S916N’da ADB orqali 26 ta qurilma testi o‘tdi. Oltita palitraning oq va qora rejimidagi kontrast juftlari, 280 dp kenglikda 1,8× shrift, uchala matn joylashuvi va keng oynada mustaqil aylantirish tekshirildi. Telefonning asl mavzusi, aylanishi va ekran kutish vaqti tiklandi. Release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. Keng oyna Samsung’da o‘lcham berilgan Compose testi orqali sinaldi. Jismoniy planshet va emulyator ishlatilmadi.

### Kartali va Keng manzarada umumiy namoz rasmlari

Ikkala ko‘rinishga bitta namoz displeyi holati va bitta rasm manbasi ulandi. Bomdod, Quyosh, Peshin, Asr, Shom va Xufton uchun Kartalidagi rasmlar ishlatiladi. Vaqt o‘zgarganda rasm mayin almashadi. Keng manzaradagi Tong, Hovli va Moviy tun tanlovi olib tashlandi. Saqlangan «Kartali» yoki «Keng manzara» tanlovi va qolgan mavzu sozlamalari ishlashda davom etadi. Jonli namunada ikkala ko‘rinish ayni Peshin rasmini ko‘rsatadi.

85 ta unit test va Samsung SM-S916N’da ADB orqali 12 ta test o‘tdi. Sinov jadvalida Peshindan Asrga o‘tilganda ikkala rasm birga yangilandi. Haqiqiy bosh ekranda Peshin rasmi ikkala ko‘rinishda solishtirildi. Release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. Sinovdan oldingi mavzu va ekran kutish vaqti tiklandi. Emulyator ishlatilmadi. [Kartali](designs/app-appearance/samsung-peshin-kartali.png) · [Keng manzara](designs/app-appearance/samsung-peshin-keng-manzara.png)

## Namoz eslatmalari ekranining mavzulari

2026-12-17. «Klassik» tanlanganda eslatmalar sahifasi oq rejimda iliq Marvarid va bronza tuslarida ko‘rinadi. Qora rejim uchun asosiy palitra iliq grafit fon, qum tusidagi kartalar, xira tillarang aksent va mayin bej tugmaga o‘tkazildi. «Mavzular»da boshqa palitra tanlanganda sahifa foni, kartalar, vaqt, tanlangan qator, tugmalar va manzara ustidagi yengil tus o‘sha mavzu ranglarini oladi. Manzara ustidagi soya yorug‘lik rejimini hisobga oladi.

Iliq grafit palitrali yakuniy debug APK Samsung SM-S916N’ga o‘rnatildi. Qayta tekshiruvda 85 ta unit test va 6 ta ADB sinovi o‘tdi. Oltita palitraning oq va qora rejimlari uchun mavzuga bog‘lanish va matn kontrasti tekshirildi.

2026-12-13. Foydalanuvchi Menyu → Namoz eslatmalari uchun ochiq mavzuga [Marvarid](https://github.com/JurabekPM/Muslim_App/blob/d65d6c00e7d82b60ba92117458b350c3274f1767/docs/designs/namoz-eslatmalari/yangi-ranglar/01-marvarid.png), qorong‘i mavzuga [Tosh ko‘k](https://github.com/JurabekPM/Muslim_App/blob/d65d6c00e7d82b60ba92117458b350c3274f1767/docs/designs/namoz-eslatmalari/yangi-ranglar/03-tosh-kok.png)ni tanladi. Ekran ilovaning amaldagi mavzusiga mos o‘zgaradi. Keyingi namoz, uning vaqti va hudud manzara ustida ko‘rinadi. Besh vaqt shisha panelga joylangan va keyingi namoz ajralib turadi. Ovoz, tebranish, qulf uslubi va sinov tugmasi uning tagida. Katta shrift va tor ekranda ovoz hamda tebranish alohida qatorlarga o‘tadi. Yotiq planshetda ikki ustunli tartib ishlatiladi.

Ekran uchun ImageGen’da tayyorlangan ikkita Samarqand me’morchiligidan ilhomlangan manzara qo‘shildi. Ovoz va tebranish, jadval, signal rangi hamda tizim ruxsatlari avvalgi sozlamalardan olinadi. Qulf uslubi qatorida foydalanuvchi tanlagan uslub va rang ko‘rsatiladi. Ilova bo‘ylab rang mavzulariga oid keyingi vazifa alohida ko‘rib chiqiladi.

Debug va qurilma test APK’lari yig‘ildi, 82 ta unit test o‘tdi. Yakuniy APK Samsung SM-S916N (Android 17) qurilmasiga o‘rnatildi va ADB orqali 12 ta qurilma testi o‘tdi. Mavzu almashganda sozlamalarning saqlanishi, 280 dp kenglikda 1,6× shrift, besh namoz, ovoz, tebranish, qulf uslubi va sinov signali tekshirildi. Menyu orqali ikkala mavzu ochildi. Ekrandagi sinov tugmasidan sanoq ishga tushirilib, 8 soniya qolganida bekor qilindi. Sinov tugmasi qaytdi va signal xizmati yopildi. Emulyator ishlatilmadi.

## Faol signal oynasini qaytarish

2026-12-12. [PR #57](https://github.com/JurabekPM/Muslim_App/pull/57) `master`ga qo‘shildi va Android Studio nusxasi yangilandi. Faol signalni tiklash tuzatishi [PR #58](https://github.com/JurabekPM/Muslim_App/pull/58)da.

Home ishorasi signalni to‘xtatmaydi. Ekran o‘chganda va uyg‘onganda xizmat joriy signal uchun qulf oynasini tekshiradi. Oyna ko‘rinmasa to‘liq ekran so‘rovini yangilaydi. Bir martalik qo‘shimcha urinishdan oldin signal, muddat, ekran, ruxsatlar, kanal va «Bezovta qilmang» holati qayta tekshiriladi. Telefon ochilsa ixcham karta qaytadi. Faol bildirishnomani bosish ham kartani tiklaydi. Boshqa ilovalar ustida ko‘rsatish imkoni bo‘lmasa, bosganda shu kartaning ixcham dialogi chiqadi. Signal, ovoz va tugash vaqti yangidan boshlanmaydi.

Debug va qurilma test APK’lari yig‘ildi. 77 ta unit test hamda Wi-Fi ADB qayta ulangach Samsung SM-S916N’da 7 ta sinov o‘tdi. 5 tasi ochiq ekranda bajarildi. `PrayerAlarmGlassTest#notificationTapRestoresMissingGlassWithoutRestartingTheAlarm` oynani olib tashlab, bildirishnomaning bosish amalini chaqirdi. Karta qaytdi, ikkinchi bosishda bitta qoldi va to‘xtatilgach qayta ochilmadi.

Qulfda `PrayerAlarmLockTest` ikki marta bajarildi. Home tugmasidan keyin (`-e lockedAlarm sleep`) ekran o‘chgach 2118 ms da, pastki chetdan surib chiqilgach (`-e lockedAlarm swipe`) 2168 ms da to‘liq oyna o‘zi qaytdi. Ikkalasida ham signal identifikatori va tugash vaqti saqlandi, bildirishnomadagi «To‘xtatish» amali oynani yopdi va xizmat to‘xtadi. Sinov signali ishlatildi, haqiqiy namoz vaqti kutilmadi. Emulyator ishlatilmadi.

## Ikkala uslubdagi harakat va signal rangi

2026-12-12. [PR #57](https://github.com/JurabekPM/Muslim_App/pull/57) doirasida «Klassik» va «To‘lqinli» uchun bitta umumiy rang saqlanadi. Shafaq, Zumrad, Asal yoki Binafshani ikkala uslubda ham tanlash mumkin. «Saqlash»dan keyin keyingi sinov va namoz signalining qulf ekrani, bosh ekran va boshqa ilovalar ustidagi kartasi shu rangda chiqadi. Tizim bildirishnomasiga ham rang va mos belgi beriladi, yakuniy ko‘rinishni Android boshqaradi. `use_shom`, `wave_color` va namoz jadvali o‘zgarmadi.

Yuqoriga surib, barmoqni uzmasdan keskin pastga qaytarish to‘xtatish ishorasini bekor qiladi. «Klassik» tugmasi cho‘zilib, «To‘lqinli» paneli barmoq ostida to‘lqinlanib, harakat tezligiga qarab tebranadi va joyiga qaytadi. Signal davom etadi. Bosish yoki yetarlicha yuqoriga surib qo‘yib yuborish signalni to‘xtatadi. Ovozsiz namunada ham shu harakatlar ishlaydi.

Yangilangan [Klassik](designs/shom/klassik.png) va [To‘lqinli](designs/shom/tolqinli.png) namunalari Samsung’dan olindi. 73 ta unit test va ADB orqali Samsung SM-S916N’da 28 ta qurilma sinovi o‘tdi. 25 ta avtomatik tekshiruvdan tashqari bosh ekrandan Kalkulyatorga o‘tish va kartadan to‘xtatish, qulfda «Klassik» (Binafsha) va «To‘lqinli» (Zumrad) uchun keskin qaytarish va qayta yuqoriga surish sinovdan o‘tdi. Avvalgi sozlamalar tiklandi. Sinov signali ishlatildi, haqiqiy namoz vaqti kutilmadi. Emulyator ishlatilmadi.

Release APK va AAB yig‘ildi. `lintRelease` 0 xato va avvalgi 6 ta ogohlantirish bilan yakunlandi.

### «Klassik» tugmasini sekin pastga qaytarish

2026-12-12. «Klassik» surish yo‘nalishini harakat boshida aniqlaydi. Barmoq yonga og‘sa ham tugma vertikal harakatni kuzatadi. Shakl surilgan masofaga bog‘liq. Ko‘rsatma almashganda katta shriftda ham tugma joyidan siljimaydi. Qaytayotgan «Klassik» tugmasi yoki «To‘lqinli» panelini qayta ushlaganda harakat o‘sha joydan boshlanadi. Yangi surish masofasi alohida hisoblanadi. Ikkinchi barmoq surishni bekor qiladi. Bir marta bosish, yuqoriga surib qo‘yib yuborish va keskin qaytarish saqlandi.

Debug va qurilma test APK’lari yig‘ildi. `master` asosida 78 ta, [#58](https://github.com/JurabekPM/Muslim_App/pull/58) bilan birga mahalliy tekshiruvda 82 ta unit test o‘tdi. Sekin qaytish 100 xil kenglik, zichlik va yon og‘ish kombinatsiyasida sinaldi. Qo‘shimcha JVM tekshiruvida 5 000 ta surish yo‘lining 1 205 000 nuqtasida tasdiqlash chegarasidan pastdagi balandlik xatosi 0,001 pikseldan oshmadi.

Samsung SM-S916N (Android 17, 1080 × 2340, 450 dpi) qurilmasida ADB orqali eski versiyada ikkala xato takrorlandi. 48 dp yon og‘ishda tugma 48 dp balandlikdan nolga tushdi. Chegaradan o‘tishda balandligi 174 dan 191 pikselga sakradi. Telefonga #58 va [#59](https://github.com/JurabekPM/Muslim_App/pull/59) birga yig‘ilgan debug APK o‘rnatildi. Ikkala tekshiruv ham o‘tdi. 36 ta ssenariy 18 ta takror bilan jami 54 marta muvaffaqiyatli bajarildi. «To‘lqinli»ning birinchi urinishida ekran to‘liq o‘chmagani uchun sinov boshlanmadi. Qulf tayyor bo‘lgach har ikki uslubda ikkitadan qulf sinovi o‘tdi.

Pastki chetdan surib chiqqach signal oynasi qayta qulflashda 2187 ms da, Home orqali chiqqach 2159 ms da qaytdi. Signal identifikatori va tugash vaqti saqlandi. Sinovdan so‘ng avvalgi uslub va rang tiklandi, signal xizmati to‘xtadi. Sinov signali ishlatildi. Haqiqiy namoz vaqti kutilmadi. Emulyator ishlatilmadi.

## Qulf ekrani uslubi va rang tanlovi

2026-12-12. [PR #56](https://github.com/JurabekPM/Muslim_App/pull/56) `master`ga qo‘shildi. Ishchi va Android Studio nusxalaridagi `master` shu holatga yangilandi. Faqat avvalgi maketlar bo‘lgan #49–51 yopildi.

«Menyu → Namoz eslatmalari → Qulf ekrani uslubi» alohida sahifa ochadi. Telefon tik turganda tepada ovozsiz jonli namuna, pastda tanlovlar turadi. Keng yotiq ekranda ular yonma-yon joylashadi. Ikkala namuna haqiqiy qulf ekrani komponentlaridan foydalanadi. Bosish yoki yuqoriga surish faqat namunani to‘xtatadi. «Qayta ko‘rish» uni qayta boshlaydi.

Uslublar «Klassik» va foydalanuvchi tanlagan «To‘lqinli» deb ataladi. Shom namozi nomi va `use_shom` kaliti o‘zgarmadi. Ranglar hujjatdagi Shafaq (asosiy), Zumrad, Asal va Binafsha. «Saqlash» tanlovni keyingi sinov va haqiqiy signallarga qo‘llaydi. Orqaga qaytish saqlanmagan tanlovni bekor qiladi. «Klassik» avval saqlangan rangni unutmaydi. `wave_color` yo‘q yoki noma’lum bo‘lsa, Shafaq ishlaydi.

[Klassik, yorug‘ mavzu](designs/shom/klassik.png) va [To‘lqinli, qorong‘i mavzu](designs/shom/tolqinli.png) rasmlari Samsung’dagi sinovdan olindi. Ularda namuna uchun Samarqand va 16:53 berilgan. Ilovada navbatdagi namoz va hudud ko‘rsatiladi. Jadval bo‘lmasa, «Sinov» va joriy vaqt chiqadi.

«Klassik»dagi tugmani yuqoriga tortganda tugma doiraga yig‘ilib, ✓ ko‘rinadi. Yetarlicha surib qo‘yib yuborganda signal darhol to‘xtaydi va doira 480 ms davomida yuqoriga chiqadi. Qisqa yoki bekor qilingan surish tugmani qaytaradi. Bir marta bosish avvalgidek darhol ishlaydi.

Samsung SM-S916N (API 37) da dastlab 44 ta qurilma testi o‘tdi. 10 soniyalik sinov belgilangan paytdan 179 ms keyin boshlanib, 59,942 soniya chalindi. Yakuniy versiyada 69 ta unit test, 17 ta tegishli qurilma testi va alohida ikkita haqiqiy qulf sinovi (`-e lockedAlarm classic` va `-e lockedAlarm shom`) o‘tdi. To‘lqin uchun boshqa rang berildi, sinovdan keyin avvalgi sozlamalar tiklandi. Android tizimidagi ortga qaytish saqlanmagan tanlovni bekor qilishi ham tekshirildi. Haqiqiy namoz vaqti kutilmadi, emulyator ishlatilmadi.

## Qulf ekranining birinchi versiyasi

2026-12-12. [PR #55](https://github.com/JurabekPM/Muslim_App/pull/55) bilan #46–48 va #52–54 ham `master`ga qo‘shildi. Ishchi nusxadagi `master` va Android Studio nusxasi shu holatgacha yangilandi. #49–51 alohida dizayn takliflari bo‘lib qoldi.

«Menyu → Namoz eslatmalari → Qulf ekrani uslubi»da dastlab «Klassik» tanlangan. «Shom» tanlansa, keyingi sinov va barcha namozlarning qulf ekranida [shafaq fonidagi to‘lqin](designs/shom/namuna.png) chiqadi. Tanlov sakkiz tilda mavjud va jadvalni almashtirmaydi. Shafaq asosiy rang, qolgan uch rang komponentga parametr sifatida beriladi. Telefon ochiq bo‘lsa, ikkala uslubda ham ko‘k karta saqlanadi.

Pastki panelni bosish yoki ekran balandligining 70/786 qismicha yuqoriga surib qo‘yib yuborish ayni signalni to‘xtatadi. ✓ chiqqach ham barmoqni ushlab turish, yuqorigacha tortish va qaytarish mumkin. Qisqa yoki uzilgan surishda signal davom etadi. Ovoz va tebranish darhol o‘chadi, panel 750 ms da chiqadi. Kam harakat rejimida 150 ms davomida so‘nadi. Signal o‘zi tugasa, panel barmoq uzilguncha harakatni kuzatadi.

Samsung SM-S916N (API 37) da ADB orqali tekshirildi. 42 ta avtomatik qurilma sinovi va 68 ta unit test o‘tdi. 10 soniyalik sinov belgilangan paytdan 193 ms keyin boshlandi va 60,008 soniya davom etdi. Ochiq telefonda bosh ekran va Kalkulyator ustidagi bitta 1080 px oyna, tugma bilan yopish va qayta ishga tushmaydigan ovoz tekshirildi. «Yaqin masjidlar» qidiruv testida natijani tekshirishdan oldin klaviatura yopiladi. Sahifaning o‘zi o‘zgarmadi.

Qulflangan Samsung’da `PrayerAlarmLockTest` uchun `-e lockedAlarm shom` haqiqiy sinov signalini yoqadi. Qisqa surish, tepada ikki soniya kutish, pastga qaytish va ikkinchi surishda o‘chirish tekshirildi. Telefon qulfda qoldi va oldingi uslub tiklandi. Sinov yozuvi mahalliy saqlandi. APK va AAB yig‘ildi, release lintda 0 xato va avvalgi 6 ogohlantirish qoldi. Namunadagi ikkala Node.js tekshiruvi o‘tdi. TalkBack amali semantika orqali tekshirildi. Haqiqiy navbatdagi namoz vaqti kutilmadi. Emulyator va unga mo‘ljallangan, saqlangan jadvalni almashtiradigan ikki sinov ishlatilmadi.

## Namoz signali uchun yangi qaror

2026-12-12. Telefon ochiq bo‘lsa, bosh ekranda ham, boshqa ilovada ham ayni ixcham karta darhol tepada chiqishi kerak. [PR #52](https://github.com/JurabekPM/Muslim_App/pull/52) dagi avval bildirishnoma, keyin uni bosib shisha oynani ochish tartibi bekor qilindi. Karta tanasi boshqa oyna ochmaydi. Yagona amal «To‘xtatish». Ekran o‘chiq yoki telefon qulflangan bo‘lsa, to‘liq ekran kerak.

[Dizayn va video](designs/prayer-alarm-unified/README.md) · [Qulf ekranida yuqoriga surish](designs/prayer-alarm-unified/surish.webp). Foydalanuvchi qulf ekranida bosish va yuqoriga surishning ikkalasini ham tanladi. Qisqa yoki bekor qilingan surishda tugma joyiga qaytadi, signal davom etadi. Ochiq telefonda bir bosish saqlanadi. Telegram uslubidagi karta, qo‘ng‘iroq va tugma atrofidagi soyali yog‘du kuchaytirildi. Liquid Glass effekti shisha qirrasidagi aks va yorug‘lik orqali berildi.

Brauzer prototipida bosish, yuqoriga surish, tugmaning qaytishi, ikki fonda karta joylashuvi va holatlar o‘rtasida davom etadigan 60 soniyalik sanoq tekshirildi.

[Dastlabki yozuvlar](designs/prayer-alarm-unified/typography/taqqoslash.png) ichidan foydalanuvchiga C dagi sarlavhaning ikki yonidagi chiziqlar ma’qul bo‘ldi. 2026-12-12 kuni shu bezaklar bilan [uchta qalinroq, yumaloq shriftli variant](designs/prayer-alarm-unified/typography-bold/taqqoslash.png), [to‘liq ekranlar](designs/prayer-alarm-unified/typography-bold/ekranlar.webp) va [besh vaqt hamda sinov](designs/prayer-alarm-unified/typography-bold/nomlar.webp) tayyorlandi. Foydalanuvchi [yangi C variantini](designs/prayer-alarm-unified/typography-bold/c-namoz.webp) tanladi. 390 px kenglikda namoz nomi 68 px, soat 52 px, hudud 18 px. Brauzerda uch variantning har birida beshta namoz nomi 320, 360 va 390 px kenglikda markazga sig‘ishi va satrlar ustma-ust tushmasligi tekshirildi.

### Android’da tanlangan C varianti

Qulf ekranida [besh namoz va sinovning qisqa nomlari](designs/prayer-alarm-unified/typography-bold/c-nomlar.webp) ishlatiladi. To‘liq jumla bildirishnomada qoladi. Nunito Bold, yumaloq raqamlar va shafaq foni oflayn ishlaydi. Keng yotiq oynada boshqaruv o‘ngga o‘tadi. «To‘xtatish»ni bosish yoki pastki boshqaruvdan yuqoriga surib qo‘yib yuborish mavjud signalni o‘chiradi. Qisqa, yonlama yoki bekor qilingan ishorada signal davom etishi kerak.

2026-12-12. [PR #54](https://github.com/JurabekPM/Muslim_App/pull/54) Samsung SM-S916N (API 37) da ADB bilan tekshirildi. Pastki chetdan Home ishorasi bilan chiqilgach, qulf ekranida signal oynasi qaytmayotgan edi. Endi ekran uyg‘onganda telefon hali qulflangan, signal faol va oyna yashirin bo‘lsa, xizmat ayni signal bildirishnomasini yangilaydi. Samsung avval kartani, taxminan 5–6 soniyadan so‘ng to‘liq oynani ko‘rsatdi. Signal identifikatori va tugash vaqti o‘zgarmadi. Bosish va to‘liq yuqoriga surish signalni to‘xtatdi. Qisqa va yonlama surish signalni o‘chirmadi.

`AlarmFaceTest` va `PrayerAlarmTest`dagi 7 ta test hamda alohida `PrayerAlarmLockTest` o‘tdi. Oxirgisini ekran o‘chiq va qulflangan paytda `-e lockedAlarm relock` bilan boshlang. Signal ko‘ringach Home ishorasi bilan chiqing, ekranni o‘chirib yoqing va oyna qaytgach «To‘xtatish»ni bosing. Yakuniy avtomatik sinovda 10 soniyalik kutishdan 103 ms keyin signal keldi va 60,040 soniyada tugadi. Ovoz, takroriy tebranish va xizmatning yopilishi ADB orqali tekshirildi. 58 ta unit test o‘tdi. Release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. Emulyator ishlatilmadi.

### Ochiq telefondagi ko‘k Liquid Glass karta

2026-12-12. Foydalanuvchi [ko‘k karta](designs/prayer-alarm-unified/bosh-ekran.webp) uchun boshqa ilovalar ustida ko‘rsatishga ruxsat berdi. So‘ng kartani kengaytirishni va soyali yog‘du harakatini kuchaytirishni so‘radi. Telefonning ikki chetida 7 dp joy qoladi. Qo‘ng‘iroq va tugma tagidagi yorug‘lik siljiydi, aks qirra bo‘ylab yuradi. Sanoq, hudud, vaqt va yagona «To‘xtatish» tugmasi ko‘rinadi.

Android 8+ da xizmat signal vaqtida `TYPE_APPLICATION_OVERLAY` oynasini yaratadi. Asosiy ilova, bosh ekran va boshqa ilovalarda shu bitta karta qoladi. Karta tanasi hech qanday oyna ochmaydi. Bildirishnomalar ro‘yxatidagi jim xabarda ham «To‘xtatish» bor. Android ruxsat bermasa tizim bildirishnomasi ishlaydi. Himoyalangan ilovalar kartani yashirishi mumkin. Qulfdagi C oynasi alohida to‘liq ekran ruxsatidan foydalanadi. Signal tugaganda yoki telefon qulflanganda karta olib tashlanadi. Ruxsat holati va Android sozlamalariga o‘tish «Menyu → Namoz eslatmalari → Sinov signali»da sakkiz tilda mavjud.

Samsung SM-S916N (API 37) ga ADB bilan o‘rnatildi. Faqat asosiy Muslim App uchun `SYSTEM_ALERT_WINDOW` yoqildi. Dastlabki ochiq ekran sinovi bitta oynani va jim bildirishnomani tasdiqladi, lekin «To‘xtatish» bosilguncha telefon qulflanib, sinovning kutish vaqti tugadi. Karta kengaytirilgach 58 ta unit test, namoz nomlari hamda qulfda Home ishorasidan keyin oynaning qaytishi va tugma orqali signalni to‘xtatish sinovlari o‘tdi. Release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. Emulyator ishlatilmadi.

Qolgan tekshiruv uchun Samsung’ni qulfdan ochib, `PrayerAlarmGlassTest`ni `-e glassAlarm true` bilan ishga tushiring. 10 soniyadan keyin bosh ekranda karta enini va yog‘du harakatini tekshiring, karta matniga tegib, Kalkulyatorga o‘ting. Ustida ayni karta qolishi, «To‘xtatish» bosilgach yo‘qolishi kerak. Yangilangan variantda telefon qulflangani sababli bu tekshiruv yakunlanmadi.

## PR #52 dagi avvalgi holat va tekshiruvlar

2026-12-11. Foydalanuvchi shafaq va suyuq shisha dizaynini beshta holat uchun tasdiqladi. Eslatmalar o‘chiq va yoqilgan sahifalarida haqiqiy jadval, tanlangan hudud, mayin ovoz va tebranish boshqaruvlari ko‘rinadi. Sinov 10 soniyadan keyin boshlanadi. Signal «To‘xtatish» bosilganda yoki 60 soniya o‘tganda tugaydi. [Tasdiqlangan dizayn va harakat](https://github.com/JurabekPM/Muslim_App/pull/51) · [Signalning ishlashi](designs/prayer-alarm-flow.md)

Qulf ekranida shafaq nurlari, qo‘ng‘iroq atrofidagi halqalar va shisha paneldagi ovoz chiziqlari harakatlanadi. Vaqt va boshqaruvlar joyida turadi. Ochiq telefonda Android qalquvchi kartani va jonli taymerni chizadi. Karta bosilganda ilovaning ixcham shisha oynasi ochiladi. Ikkala oynada ham taymer jiringlash boshlangan paytdan sanaladi.

Samsung SM-S916N’da ADB orqali beshta holat ko‘rildi. Asosiy sozlama o‘chirib-yoqildi va avvalgi holatiga qaytarildi. Ikki kadrda shisha akslarining siljishi tekshirildi. Bosh ekrandan qalquvchi kartani bosganda 900 × 409 px ixcham oyna ochildi. Telefon qulflanganda signal to‘liq ekranda ochildi. Har ikkala oynadagi yagona «To‘xtatish» tugmasi jiringlashni yakunladi. 58 ta unit test o‘tdi. Release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. [Samsung’dan olingan beshta holat](screenshots/shafaq-samsung.jpg)

Samsung audio jurnali signalning budilnik ovoz kanalida boshlanganini ko‘rsatdi. Tebranishlar jiringlash boshlanganidan 33 soniya o‘tganda ham uch soniyalik oraliqda qayd etildi. Yakuniy APK’da 10 soniyalik sanashdan 140 ms keyin bildirishnoma chiqdi va taymer 59,935 soniyada o‘zi tugadi. Bu o‘lchov ovozsiz bajarildi. Bekor qilish, namoz signalining sinovdan ustunligi va qora mavzudagi sozlamalar ham qurilmada alohida tekshirildi. [Implementatsiya PR #52](https://github.com/JurabekPM/Muslim_App/pull/52)

Signal boshqa ilova ustida ajralib turishi kerak. Foydalanuvchi ochiq telefonda ixcham kartani va yagona «To‘xtatish» tugmasini tanladi. Kartani bosish ham ixcham oynaga olib o‘tadi. Katta signal oynasi faqat ekran qulflangan yoki o‘chiq paytga mo‘ljallangan. Samsung Clock’dagi status satri taymeri ixtiyoriy. SM-S916N’da birlamchi qisqacha uslubda suratda faqat qo‘ng‘iroq belgisi ko‘rindi. Muslim App uchun «Batafsil qalquvchi oyna» tanlangach, bosh ekranda signal kartasi ko‘rindi. «Namoz eslatmalari → Signal kartasini sozlash» Samsung’dagi ilova bildirishnoma sozlamalarini ochadi.

Vazifa turlicha talqin qilinsa, foydalanuvchi ish boshlanishidan avval xatti-harakatni aniq savol bilan kelishib olishni so‘radi.

Android 17 da kartada qolgan vaqtni tizim sanaydi. Ochiq telefondagi haqiqiy kartada signal nomi, hudud, vaqt va yagona «To‘xtatish» tugmasi ko‘rindi. Kartani bosganda Samsung’da 900 × 373 piksel oyna ochildi va bosh ekran uning orqasida ko‘rinib turdi. Qulf faol bo‘lganda 1080 × 2340 piksel signal oynasi ochildi. Har ikkala oynadagi «To‘xtatish» faol signalni yopdi. Menyudagi havola Samsung’da aynan Muslim App bildirishnoma sozlamalarini ochishi tasdiqlandi. Qurilmada to‘rtta instrumentatsiya testi o‘tdi. Avtomatik sinovda signal 10 soniyalik kutishdan 68 ms keyin chalindi va 60,029 soniyada o‘zi tugadi. Yakuniy buildda 58 ta unit test o‘tdi, release lint 0 ta xato va 6 ta ogohlantirish qayd etdi. [Samsung’dagi signal kartasi](screenshots/prayer-alarm-popup.png)

Samsung SM-S916N (One UI 9) asosiy nusxasida ADB orqali 10 soniyalik sinov ilovadan chiqilganda ham chalindi. SystemUI kutish va jiringlash bildirishnomalarini jonli deb qayd etdi. Jiringlash 60,024 soniyada tugadi. ADB ovoz 55-soniyada ham chalinganini va 57-soniyada navbatdagi tebranish berilganini qayd etdi. Sinovni kartadan bekor qilish, haqiqiy namozning sinovdan ustunligi, eski «To‘xtatish» amali keyingi signalga ta’sir qilmasligi va eslatma sozlamalari tekshirildi. 58 ta unit test o‘tdi. Release lint natijasi 0 ta xato va 7 ta ogohlantirish. Asosiy nusxaga to‘liq ekranli signallar ruxsati foydalanuvchining roziligi bilan yoqildi.

Alohida sinov nusxasida saqlangan jadvaldan Asr rejalandi. Ekran o‘chiqligi hodisadan oldin o‘lchandi. Ikki tekshiruvda bildirishnoma belgilangan vaqtdan 71 va 78 ms keyin keldi. Android qulf ustida signal oynasini ochdi. Oxirgi tekshiruvda «To‘xtatish» tugmasi bosilgach signal yopildi. [PR #48](https://github.com/JurabekPM/Muslim_App/pull/48)

## Qanday davom ettirish kerak

Yangi Codex chatida ushbu loyiha papkasini oching va quyidagini yuboring.

> AGENTS.md va docs/PROJECT_CONTEXT.md fayllarini o‘qi. Git holati va PR #70 ni tekshir. «Hozirgi holatdan davom etish» bo‘limidan qolgan ishni davom ettir.

Oddiy ChatGPT chatida mahalliy papka avtomatik o‘qilmasligi mumkin. Bunday holatda ushbu qaydni biriktirish va loyiha fayllariga tegishli kirishni ta’minlash kerak.

Bu qayd butun suhbatning so‘zma-so‘z nusxasi emas. Kod, Git tarixi, muhim talablar va dizayn rasmlari birgalikda davom ettirish uchun saqlanadi. Chatdagi har qanday qayd etilmagan detal avtomatik tiklanishiga tayanmang.

## Papkalar va repozitoriy

- Ishchi nusxa `C:/Users/turgu/Documents/ChatGPT/Muslim App`.
- Android Studio nusxasi `C:/Users/turgu/StudioProjects/Muslim_App`. Oldingi implementatsiya ishlaridan keyin shu nusxa fast-forward orqali yangilangan. Yangi sessiyada yo‘lni va lokal o‘zgarishlarni tekshiring.
- Asosiy remote `origin` — `https://github.com/JurabekPM/Muslim_App.git`.
- Eski loyiha `upstream` — `https://github.com/JurabekDevelopment/Muslim_App.git`.
- Asosiy branch `master`. Har bir vazifa alohida `codex/…` branchida bajariladi. Git holatini ish boshida tekshiring.
- Ushbu qayd yaratilishidan oldingi oxirgi kod commiti `a1e40d77a6d29fc28cb7301a666549c8f14e10e8`, hudud tarjimalari va xatolarga chidamli qidiruv.
- Foydalanuvchi 2026-11-21 kuni GitHub uchun branch va pull request tartibini tanladi. Yakunlangan o‘zgarish branchga push qilinadi va `master`ga pull request ochiladi. Pull requestda o‘zgarish va haqiqiy tekshiruvlar qayd etiladi. Android Studio nusxasi o‘zgarish `master`ga qo‘shilgach xavfsiz fast-forward qilinadi.
- `.gradle/`, build natijalari va `$CODEX_HOME/generated_images` davom ettirish uchun yagona saqlash manbasi bo‘lmasin. Muhim maketlar `docs/designs/` ichiga ko‘chirildi.

## Mahsulot va uslub

Muslim App O‘zbekiston uchun namoz vaqtlari, tasbeh va Qibla funksiyalarini beradi. Kotlin va Jetpack Compose ishlatiladi. Foydalanuvchi ilovaning tez, yengil, aniq va qotishsiz ishlashini birinchi o‘ringa qo‘yadi.

- Ranglar navy/slate, iliq oltin/saffron, oq temada ivory fon. Amaldagi rang qiymatlarini `feature/presentation/theme` dan oling.
- AppBar glass, sahifaga singishgan. Pastki burchak radiusi olib tashlangan va fon pastga qarab yumshoq so‘nadi. Qora temada oynaning xiraligi 10 dp va ustidagi to‘q ko‘k qatlam kulrang tusni pasaytiradi.
- Umumiy AppBar uchun [C variant](designs/appbar-c-trailing-chip.png) tanlandi. Sarlavha chapda, tanlangan hududning qisqa va mahalliylashtirilgan nomi o‘ngdagi oval tugmada. Ovalning minimal ko‘rinadigan balandligi 30 dp, ikonlar 14 dp, hudud nomi `labelMedium` uslubida. Material 3 tugmaning 48 dp minimal bosish maydonini ta’minlaydi. Hudud tugmasi asosiy beshta bo‘limda, jumladan Menyuda ham bor. Qibla ekrani orqaga qaytish tugmasini saqlaydi.
- Telefon o‘lchamidagi oynada yangilanish va internet holati ikonka bilan birga AppBar’ning markazida, sarlavha qatori ostida ko‘rinadi. Holat matni so‘nib almashadi va panel balandligi barqaror. Planshetda holat sarlavha tagida joylashadi. Samsung SM-S916N’da pastga tortib yangilashda «Yangilanmoqda…» yozuvi to‘liq ko‘rindi. Qurilma testi ikonka va matn guruhi markazda ekanini hamda panel geometriyasi yangilanish oldidan, paytida va undan keyin bir xil bo‘lishini tekshirdi.
- PR #24 sinovidan keyin foydalanuvchi C variantdagi sarlavha va hudud tugmasi kontent surilganda ham doim ko‘rinib turishini tanladi. Glass fon, yumshoq soya, aloqa holati va bo‘lim almashgandagi sarlavha animatsiyasi saqlanadi. Debug APK, 45 ta unit test va `lintRelease` o‘tdi.
- Yakuniy APK Samsung SM-S916N’ga o‘rnatildi. Asosiy va 7 kunlik oynalar oq va qora mavzularda surilganda sarlavha hamda hudud tugmasi o‘z joyida qoldi. Surilgandan keyin ham tugma hudud tanlash oynasini ochdi. Avvalgi «Tizim» mavzusi tiklandi.
- Ixcham hudud tugmasi Samsung SM-S916N’da oq va qora mavzularda tekshirildi. «Qo‘qon» ovali 299 × 101 px dan 259 × 84 px ga kichraydi. Tugma markazidan 20 dp yuqorida, ovalning tashqarisida bosilganda ham ikkala mavzuda hudud tanlash ochildi. Avvalgi «Tizim» mavzusi tiklandi.
- BottomNav ajralib turadigan oval glass shaklda. Kontent uning orqasidan ko‘rinadi. Tanlov silliq siljiydi. Qora temada to‘q ko‘k qoplama va mayinroq yaltirash och kulrang tusni pasaytiradi.
- Tugmalarda mayin ichkariga bosilish hissi bor. Indikator ustida ham bosilish sezilishi kerak.
- BottomNav istalgan bo‘limidan bosib sudraganda indikator barmoqqa ergashadi. Belgilar vaqtincha tanlangan joyga mos ajraladi. Ekran barmoq qo‘yib yuborilganda almashadi.
- BottomNav indikatori bosilganda siqilib yaltiraydi, sudrashda barmoqqa ergashib cho‘ziladi va qo‘yib yuborilganda prujina bilan joyiga qaytadi. Indikatorning fon, aks va qirrasi bitta chizish qatlamida birlashgan. Sudrash harakati indikatorning joylashuvini qayta o‘lchamaydi, matn og‘irligi faqat ajratilgan tab almashganda o‘zgaradi. Samsung SM-S916N’da oq va qora mavzuda Asosiydan 30 Kunlikka sudrash, qo‘yib yuborilganda sahifa almashishi hamda Tasbex va 7 Kunlikni bosib ochish tekshirildi. Debug va test APK’lari yig‘ildi, 45 ta unit test va `lintRelease` (0 xato, 5 ogohlantirish) o‘tdi.
- Tanlangan ikonlar filled, tanlanmaganlari outlined. Almashish animatsiyali. Mavjud vector drawable tizimidan foydalaning.
- Matnlar qisqa, tushunarli, iliq va o‘qilishi oson. Holatlar va ekran sarlavhalari mayin almashadi.
- Ilova ichida ekran chetidan orqaga surilganda sahifalar asl o‘lchamida mayin so‘nib almashadi. Menyu, Tasbex va 7 kunlikdan Asosiyga qaytishda videoda ko‘ringan kichrayish Navigation Compose’ning standart animatsiyasidan kelgan. NavHost’da orqaga surish uchun o‘tishlar aniq berildi. Debug APK va 43 ta unit test o‘tdi. Samsung SM-S916N’da PR #22 va #23 birga yig‘ilgan APK o‘rnatildi. Telefon sozlamalari o‘zgartirilmagan holda 7 kunlik va Menyudan Asosiyga 1,1 soniyalik chet imo-ishorasi bilan qaytish kadrma-kadr ko‘rildi. Chiqayotgan sahifa kichraymadi.
- Murakkab yangi dizaynlarni avval maketda ko‘rsatish odati bor. Maket tanlanmagan bo‘lsa kodga qo‘llamang.

## Hozir amalda bor funksiyalar

### BottomNav ikonka animatsiyalari

2026-12-07 kuni `BottomNav_animatsiya_qollanma.docx` va `BottomNav_prompt.txt` dagi DillerNative harakatlari Muslim App’ning beshta belgisiga moslandi. Oldingi ikonka almashinuvi konturli va to‘liq vektor orasidagi 160 ms so‘nish edi. Endi tanlov progressi 320 ms, tanlovdan chiqish 245 ms davom etadi. Harakat yangi yo‘nalishda joriy qiymatidan davom etadi.

- Asosiydagi uy biroz ko‘tarilib, pastdan yuqoriga to‘ladi. Tasbex donalari ketma-ket to‘ladi va ip uchi mayin tebranadi.
- 7 va 30 Kunlik kalendarlari avval tepadan, keyin sana raqami joylashgan qismdan to‘ladi. Uy eshigi va kalendar raqamining kesimlaridan tagidagi fon ko‘rinadi.
- Menyuning uch chizig‘i 48 ms oralig‘ida qisqarib qayta yoyiladi. O‘rta chiziq o‘ng tomonga, qolganlari chap tomonga tortiladi.
- Telefon va planshetda bitta chizish kodi ishlaydi. Ikonka harakati tasdiqlangan navigatsiya holatiga bog‘langan. Surish paytida kapsula va rang barmoqqa ergashadi. Qora mavzuda ikonka va yorliq rangi kapsula holatiga moslashadi. Faol bo‘limni qayta bosish yoki Qibladan o‘sha bo‘limga qaytish ikonka animatsiyasini qayta boshlatmaydi. Tizim animatsiyasi o‘chiq bo‘lsa, ikonka yakuniy shaklini darhol oladi.

Debug va instrumentatsiya APK’lari yig‘ildi. 54 ta unit test va `lintRelease` o‘tdi. Lintda 0 xato va o‘zgarishdan tashqari 6 ta ogohlantirish bor.

Samsung SM-S916N’da ADB orqali uchta `BottomNavigationTest` sinovi o‘tdi. Ular Menyu chiziqlarining navbat bilan qisqarishini, o‘tish teskari ketganda shakl tiklanishini, animatsiya o‘chiq holatda yakuniy shakl darhol ko‘rinishini va tez bosilganda oxirgi jadval tanlanishini tekshirdi. Ilovaning o‘zida oq va qora mavzularda beshta tab, Tasbexni qayta bosish, Qibladan Asosiyga qaytish va 30 Kunlikdan Menyuga sudrash tekshirildi. Tasbex tanlangan holatidagi panel ikkala mavzuda ko‘rildi. Sinovdan keyin Qora mavzu tiklandi.

### Dust Dissolve animatsiyalari

2026-12-04 kuni foydalanuvchi avvalgi maketlar va keyingi to‘qqizta taklifni tasdiqladi. Yigirmata holat umumiy Compose chizish qatlami bilan ulandi. Bor komponentlarning kichik ikonka, chet va tanlov belgilarida 3–24 ta zarracha chiziladi. Tasbix bosishidagi 10 zarracha 150 ms ichida so‘nadi. Bir necha tez bosish sanoqqa darhol qo‘shiladi va mavjud bosish zarrachalari tugaguncha yangisi qo‘shilmaydi. Chizish tinch holatda kadr so‘ramaydi. Ilovaning yengil rejimi va tizimda o‘chirilgan animatsiya sozlamasi hisobga olinadi.

- **Tasbix** — bosish, maqsadga yetish, nollangandan keyingi Tarix ikonchasi, yangi maqsad halqasi, tarixda sanaga o‘tish va ovoz yoki tebranishni yoqish.
- **Qibla** — yo‘nalishni tasdiqlash va kompas aniqligi tiklanishi.
- **Namoz jadvallari** — Asosiydagi joriy namoz belgisi, 7 Kunlikda tanlangan kun, 30 Kunlikda sana va oy almashishi.
- **Hudud va Menyu** — GPS aniqlagan hudud tasdig‘i, qo‘lda saqlangan hududning AppBar belgisi va mavzu kartasidagi tasdiq belgisi.
- **Yaqin masjidlar** — xaritada tanlangan masjid, guruhga bosib yaqinlashish, pastki qidiruvni yopish, galereyadan qaytish va saralashni almashtirish. Pastki qidiruv hamda ro‘yxat/xarita tablari avvalgi joyida.

Animatsiyalar [DustFeedback.kt](../app/src/main/java/uz/turgunboyevjurabek/muslimapp/feature/presentation/ui/components/DustFeedback.kt) orqali chiziladi. Tashqi JitPack paketi o‘rniga ilovada kichik Compose zarrachalari ishlatiladi. GPS tasdig‘i hudud muvaffaqiyatli saqlangach ko‘rinadi. Bosish, navigatsiya, saqlash va lokallashtirilgan matnlar mavjud komponentlarga tayangan.

Debug va test APK’lari, 54 ta unit test va `lintRelease` o‘tdi. Samsung SM-S916N’da 13 ta instrumentatsiya testi o‘tdi. Ular zarrachalarning chizilishi va vaqtida yo‘qolishi, tez bosishdagi takrorlar, yengil rejim, Tasbixning ikkala mavzudagi amallari, Qibla tasdig‘i, masjid galereyasi va pastki qidiruvni qamrab oldi. Debug ilova Samsung’da odatdagi kirish nuqtasidan sovuq ishga tushdi.

Android 16 emulyatorida 800 × 1280 va 1280 × 800 dp oynalarning oq hamda qora mavzularida oflayn jadvallar va kun tanlash testlari o‘tdi. Masjid galereyasiga kiradigan ikkita test emulyatorda qidiruv tayyor bo‘lishini kutishda to‘xtadi. Ikkalasi Samsung’da qayta o‘tkazildi va o‘tdi. Vaqtinchalik emulyator yopildi. Haqiqiy GPS aniqlanishi, jonli xaritadagi zarrachalar va kadr vaqtining alohida o‘lchovi uchun qurilma sinovi qolgan.

2026-12-07 kuni foydalanuvchi effektlar ayrim amallarda xira ko‘rinishini aytdi. Zarrachalar ikkala mavzuda yirikroq va kontrastliroq chiziladi, tarqalish tez boshlanib asta so‘nadi. Tasbixdagi bosish effekti 220 ms, tasdiq halqasi 460 ms davom etadi. Xarita halqalari belgi o‘lchamiga mos. Qidiruv yopilganda zarrachalar shisha qatlam ustidan lupa tomon yig‘iladi. Ovoz va tebranish tugmalaridagi uchqun kalitning yoqilgan tomoni yonida chiqadi.

Debug APK, test APK, 54 ta unit test va `lintRelease` o‘tdi. Yangi APK Samsung SM-S916N’ga o‘rnatildi va sovuq ishga tushdi. Qurilmada 11 ta test o‘tdi. Effekt kadrlarining piksel sinovi tasdiq halqasining oq va qora fondagi kontrastini, bosish zarrachalarining 150 ms dan keyin ham ko‘rinishini, yakunida iz qolmasligini hamda tez bosishda bir-biriga qo‘shilmasligini tekshirdi. Tasbix, Qibla va masjidlarning pastki qidiruvi testlari ham o‘tdi. Jonli xarita halqalarini alohida ko‘rib chiqish qolgan.

Tasbix progress halqasi to‘lganda, yuqoridagi sariq va to‘q sariq ranglar tutashuvga yaqin asta aralashadi. Oddiy holatdagi progress uchining yaltirashi halqa yopilguncha so‘nadi, bosishdagi qisqa yaltirash saqlanadi. To‘la halqaning chap va o‘ng qirralari Samsung’da oq va qora mavzuda piksel bo‘yicha tekshirildi. Halqa tuzatishidan keyin debug va test APK’lari yig‘ildi, 54 ta unit test va 12 ta qurilma testi o‘tdi. Yakuniy APK Samsung’da ochildi.

### Planshet va o‘zgaruvchan ekran o‘lchami

- 2026-12-04 kuni foydalanuvchi haqiqiy planshet skrinshotlari asosidagi [tik](designs/tablet-portrait-approved.jpg) va [yotiq](designs/tablet-landscape-approved.jpg) maketlarni tasdiqladi. «Yaqin masjidlar» sahifasida qidiruv hamda ro‘yxat/xarita pastda qolishi tasdiqlandi. Ushbu sahifa ro‘yxati, xaritasi va dialoglari avvalgi joylashuvda.
- Planshet joylashuvi oynaning ikkala o‘lchami kamida 600 dp bo‘lganda ishlaydi. Yotiq oyna 840 dp kenglikdan boshlab ikki ustunga o‘tadi. Tik holatda Asosiy ekranda joriy namoz kartasi, ixcham kunlik jadval va ikkita yonma-yon amal chiqadi. Yotiqda [«Muvozanatli ustunlar» maketidagi](designs/tablet-home-balanced-columns.png) tartib ishlaydi. Asosiy karta va amallar bir tomonda, kunlik jadval qarshi tomonda.
- 7 Kunlikda tik oynada kunlar bitta qatorda, yotiq oynada esa tanlangan kunning vaqtlari qarshisida turadi. 30 Kunlikda 48 dp balandlikdagi sana kataklari va tanlangan kun kartasi tikda ustma-ust, yotiqda yonma-yon. Odatiy telefon o‘lchamida haftalik jadval ochilib-yopiladigan kartalarda chiqadi.
- Tasbex sanog‘i, sanash tugmasi va amallari tik planshetda ketma-ket, yotiqda sanash tugmasi alohida ustunda. Ovoz va tebranish oynasi tikda ixcham pastki panel, keng yotiqda markazdagi dialog. Qibla sahifasida burchak va holat bir kartada, kompas keng yotiqda uning yonida. Qisqa yotiq telefonlarda Tasbex va Qibla ikki ustunda chiqadi.
- Hudud tanlashda asosiy hududlar va qidiruv natijalari planshetda ikki ustun, joriy hudud va GPS tugmasi bir qatorda. Menyuda sozlamalar bir kartaga jamlangan, mavzular yotiqda uning yonida. Oq va qora mavzuda planshet doki mat rangda, tanlovning bosish va sudrash animatsiyasi saqlangan.
- 2026-12-03 dagi dizayn yangilanishida 1280 × 800, 800 × 1280 va 360 × 800 dp Android 16 emulyator oynalarida kunlik, haftalik va oylik jadvallarning keshdan tiklanishi, Asosiy ekrandagi Qibla kartasining joylashuvi va kalendardan kun tanlash sinovlari o‘tdi. Keng oynada BottomNav testi, Asosiy ekranning oq va qora mavzusi, Qibla joylashuvi hamda Tasbixda sanash tekshirildi. Emulyator to‘liq yopildi. Debug va test APK’lari, 45 ta unit test va `lintRelease` o‘tdi. Lintda 0 xato va avvalgi 5 ogohlantirish bor.
- Android 16 emulyatorida 360 × 800, 800 × 1280 va 1280 × 800 dp oynalarda namoz jadvallari keshdan tiklanishi, ustunlar joylashuvi va kalendardan boshqa kun tanlash tekshirildi. Qora mavzuda planshet tik holatdan yotiqqa burilganda tanlangan sana va uning namoz vaqtlari saqlandi.
- 800 × 360 dp yotiq oynada Tasbix tugmasi, Tarix, −1 va Nollash ko‘rindi. Bosish, kamaytirish va tasdiqdan keyin nollash amalda tekshirildi. Debug va test APK’lari yig‘ildi, 45 ta unit test va `lintRelease` (0 xato, avvalgi 5 ogohlantirish) o‘tdi. Jismoniy planshet sinovi qolgan.
- Keng oynada BottomNav testi o‘tdi. «Butun O‘zbekiston» ro‘yxati va «Faqih Abulays» qidiruvi ilovaning o‘zida tekshirildi. Masjid qidiruvining Compose testi avvalgi va yangi APK’da kutish vaqtidan chiqdi. Tasbix soyasini piksel bo‘yicha tekshiruvchi avtomatik sinov ham tasdiqlanmadi. Emulyator to‘liq yopildi.

- PR #35’ning 2026-12-04 yangilanishida Android 16 emulyatorining 800 × 1280 va 1280 × 800 dp oynalarida Asosiy, 7 va 30 Kunlik, Tasbex va ovoz dialogi, Qibla, Hudud, Menyu va maxfiylik oynasi oq hamda qora mavzuda ochilib tekshirildi. Oflayn jadval sinovida tik planshetda oxirgi haftalik kun va boshqa kalendar sanasi tanlandi. Masjidlar ro‘yxati, pastki qidiruv, «Faqih Abulays» tafsiloti va xaritaning oflayn xabari ilovada tekshirildi. Debug va test APK’lari, 54 ta unit test va `lintRelease` o‘tdi. Lintda 0 xato va avvalgi 5 ogohlantirish bor. Jismoniy planshet sinovi qolgan.

### Kam resursli qurilmalardagi unumdorlik

- HONOR CRT-LX1 (MT6769, tizim ko‘rsatgan xotira 5,6 GiB) kabi 6 GiB dan kam xotirali MT6768/MT6769 oilasida yengil chizish Tasbix ichida faollashadi. Tasbix raqami bir kadrda yangilanadi, tugmaning bosish akslari va yakuniy jilo ishlaydi. Ilova bo‘ylab yengil rejimning bo‘lim almashishiga foydasi tasdiqlanmagach, qo‘shimcha profil Tasbixga toraytirildi.
- Namoz signali ochiq ekranda ustki karta chiqsa fonda ovozsiz bildirishnoma joylaydi. Ustki karta ruxsati bo‘lmasa ochiq ekranga ixcham tizim bildirishnomasi yuboradi. Qulf yoki o‘chiq ekran uchun to‘liq ekran so‘rovi ishlatiladi. Fallback bildirishnomaning bosilishi signalni qaytadan boshlamaydi. Rejalangan signalni boshqa ilova ustida animatsiya bilan olish uchun ustki oynaga hamda aniq vaqtga ruxsat berish kerak.
- HONOR CRT-LX1’da master #69 va PR #70 debug APK’lari bir seansda ADB orqali ketma-ket o‘rnatildi va hash orqali tasdiqlandi. Har birida sakkizta bo‘lim almashishi hamda sakkizta Tasbix bosishi uch martadan takrorlandi. Tasbixda p95 mediani 121 ms dan 61 ms ga, kechikkan kadr ulushi 69,57% dan 44,79% ga, sekin bitmap yuklashlar mediani 19 tadan 0 taga tushdi. Bo‘lim almashishida p95 mediani 300 ms va 350 ms bo‘ldi, uch takrorning diapazonlari ustma-ust tushdi. Navigatsiya tezlashgani tasdiqlanmadi. Yakuniy APK qurilmada qoldi, Tasbix sanoqi va ekran kutish muddati tiklandi.
- HONOR’dagi signalning to‘rtta qurilma testi o‘tdi. Ochiq ekrandagi sinov signali 10 soniyalik kutish muddatidan 124 ms keyin joylandi va 59,975 soniya ishladi. Samsung USB yoki Wireless ADB ro‘yxatida chiqmagani sabab animatsiyalarni qurilmada solishtirish qolgan. Emulyator ishlatilmadi.
- 2026-12-01 dagi video AppBar’ning eski versiyasidan ekanini foydalanuvchi tasdiqladi. Unda Asosiy, 7 va 30 kunlik ekranlar o‘rtasida almashish, jadvalni surish va Tasbix ishlatilgan. Taqqoslash uchun amaldagi `master` APK’si olindi.
- Android 13 dan oldingi, `isLowRamDevice` sifatida belgilangan yoki tizim ko‘rsatgan jismoniy xotirasi 4 GiB dan kam qurilmada ilova yengil chizish usulini avtomatik tanlaydi. AppBar yumshoq gradient bilan, BottomNav va masjidlar qidiruvi yarim shaffof fon bilan chiziladi. To‘liq ekranlar darhol almashadi. Sunset ranglari va progress saqlanadi, uchqunlar tinch turadi. Tasbix bitta soya bilan chiziladi, tugma shakli har kadrda qayta hisoblanmaydi. Bosilganda siqilish va oltin yaltirash ishlaydi. Sanoq raqami joyiga tushgach, tepa-past so‘nish qatlami o‘chadi.
- Debug va test APK’lari yig‘ildi. 45 ta unit test va `lintRelease` o‘tdi, lint natijasi 0 xato va mavjud 5 ogohlantirish.
- Samsung SM-S916N’ga APK o‘rnatildi. Oq va qora mavzuda Asosiydan 30 Kunlikka sudrash va bevosita Tasbex hamda 7 Kunlikka o‘tish tekshirildi. Sinov yakunida avvalgi mavzu tiklandi.
- Bir xil 3 GB Android emulyatori va 720 × 1600 o‘lchamida `gfxinfo` bilan amaldagi master va yakuniy APK taqqoslandi. Tinch Asosiy ekran 4 soniyada 237 kadr o‘rniga 0 ta kadr chizdi. Kadr vaqtining 95-persentili 7 Kunlikni surishda 34 ms dan 19 ms ga, sakkizta Tasbix bosishida 48 ms dan 22 ms ga tushdi. Bo‘limlarni tez almashtirishda yakuniy 95-persentil 101 ms bo‘ldi. Bu bitta emulyator o‘lchovi. Kuchsizroq jismoniy telefonda qayta tekshirish kerak.
- Yakuniy APK’da emulyatordagi 8 ta qurilma testi o‘tdi. Ularda internetsiz qayta ochilgan kunlik, haftalik va oylik jadvallar hamda 7 ta Tasbix ssenariysi tekshirildi. Emulyator sinovdan keyin yopildi.
- 7 va 30 kunlikka o‘tishda BottomNav tanlangan tabni navigatsiya tasdiqlanguncha ushlab turadi. Jadvalning birinchi chizilishi indikator harakati boshlanganidan keyin bajariladi. Tez bosishlarda oxirgi tanlov ustun keladi. Kalendardagi sana raqamlari va haftalikdagi o‘zgarmas sana sarlavhalari oddiy matn, kam resursli rejimda yuklanish kartalari tinch fon bilan chiziladi.
- BottomNav tuzatishi bilan APK Samsung SM-S916N’ga o‘rnatildi. Oq va qora mavzuda Asosiydan 30 kunlikka sudrash, Tasbixga va undan 7 kunlikka bosib o‘tish tekshirildi. Telefonning avvalgi mavzusi tiklandi. Debug va test APK’lari yig‘ildi, 45 ta unit test va `lintRelease` (0 xato, 5 ogohlantirish) o‘tdi.
- 3 GB emulyatorda PR #33 ning avvalgi va yangi APK’lari solishtirildi. 12 ta bo‘lim o‘tishi uch martadan takrorlandi. Kechikkan kadrlar mediani 47 dan 26 ga, p95 kadr vaqti mediani 150 ms dan 61 ms ga tushdi. Tez bosishda oxirgi tab ochilishi va namoz jadvallarining internetsiz tiklanishi bo‘yicha ikkita qurilma testi o‘tdi. Emulyator yopildi.

### Yaqin masjidlar

- «Asosiy → Yaqin masjidlar» bo‘limi ochilganda «Yaqin atrof» rejimi telefon joylashuvini oladi va 20 km ichidagi eng yaqin 50 ta natijani chiqara oladi. Masofa to‘g‘ri chiziq bo‘yicha hisoblanadi. Hudud tanlagichida «Butun O‘zbekiston», 12 viloyat, Qoraqalpog‘iston Respublikasi va Toshkent shahri bor. Filtr ro‘yxat va xaritaga birdek ta’sir qiladi hamda namoz jadvali hududidan mustaqil.
- «Ro‘yxat/Xarita» tanlovi DataStore’dan tiklanadi. «Yaqin atrof»da shahar qidiruvi faqat hudud menyusidagi «Shahar tanlash» amali orqali ochiladi. Qo‘lda tanlangan shahar eslab qolinadi va keyingi safar shahar oynasida belgilanadi. Xarita tanlangan holda internet uzilsa, mavjud xabar orqali ro‘yxatga o‘tish mumkin.
- [PR #29](https://github.com/JurabekPM/Muslim_App/pull/29) Android’ning taxminiy va aniq joylashuv ruxsatlarini qabul qiladi. Joylashuv olinmasa, qisqa holat va qayta urinish tugmasi chiqadi. Koordinatalar diskka yozilmaydi. Samsung SM-S916N’da ruxsat berilgach ro‘yxat telefon joylashuvi bo‘yicha ochilishi va «Yaqin atrof» qayta tanlanganda shahar tanlash oynasi chiqmasligi tekshirildi. 8 ta masjidlar Compose testi, 45 ta unit test va `lintRelease` o‘tdi. Debug va AndroidTest APK’lari yig‘ildi.
- Butun mamlakat xaritasiga katalogdagi barcha nuqtalar beriladi. Hudud tanlanganda kamera shu hududdagi natijalarni qamrab oladi. Yaqin belgilar MapLibre’da soni yozilgan guruhga birlashadi. Guruh bosilganda xarita yaqinlashadi. Hudud kodi katalogga OpenStreetMap ma’muriy chegaralari bo‘yicha oflayn biriktiriladi. `scripts/update-mosque-catalog.ps1` va Node.js’dagi `scripts/assign-mosque-regions.mjs` geometriyani tekshiradi. Har bir yozuvda 14 hududdan birining kodi bor.
- Pastdagi lupa tanlangan ro‘yxatdagi masjidlarni nomi, muqobil nomi, manzili yoki aholi punkti bo‘yicha internetsiz qidiradi. Butun katalogdan izlash uchun «Butun O‘zbekiston» tanlanadi. Shahar nomi to‘liq mos kelsa tanlangan ro‘yxatdan uning 20 km atrofidagi masjidlar ham topiladi. Natija kartasidagi «Xaritada ko‘rish» tanlangan masjidni MapLibre xaritasida markazlaydi.
- OpenStreetMap asosidagi katalogga 2 280 ta masjid va 347 ta shahar yoki shaharcha kiritilgan. O‘zbekistonning 14 ta ma’muriy markazi atrofida natija borligi tekshirildi. Asosiy OpenStreetMap ma’lumoti 2026-11-23 kungi Overpass nusxasi, joy nomlari va bino chegaralari esa Geofabrik’ning 2026-11-22 kungi O‘zbekiston eksportidan olindi. Ma’lumot ODbL 1.0 bo‘yicha tarqatiladi. [Geofabrik O‘zbekiston nusxasi](https://download.geofabrik.de/asia/uzbekistan.html).
- 2026-12-04 kuni foydalanuvchi Bag‘dod tumanidagi Qorovultepa masjidi chiqmayotganini ko‘rsatdi. Avvalgi katalogda shu nuqtaga eng yaqin yozuv Oqil Mingboshi masjidi (4,4 km, to‘g‘ri chiziqda) edi. Qorovultepa va Qodirqul hoji masjidlarining nomi va manzili Musulmonlar idorasi ro‘yxati bilan solishtirildi, ikkala nuqta [ayrim tasdiqlangan masjidlar](../scripts/verified-mosque-locations.json) orqali oflayn katalogga qo‘shildi. Jami 2 282 ta yozuv, Farg‘ona viloyatida 211 ta. Katalog 14 hududni qamrab oladi, har bir tuman bo‘yicha to‘liqlik hali tekshirilmagan.
- Debug APK ichidagi 2 282 yozuv va 46 ta unit test tekshirildi. Katalog testi Qorovultepa yaqinida u eng yaqin natija ekanini, Farg‘ona qidiruvida lotin va kirill yozuvida chiqishini hamda Qodirqul hoji topilishini tasdiqlaydi. `lintRelease` 0 xato va avvalgi 5 ogohlantirish bilan o‘tdi. Jismoniy qurilmada sinov o‘tkazilmadi.
- PR #36 `master`ga qo‘shildi va Android Studio nusxasi fast-forward qilindi. Studio’dagi mahalliy `.idea` o‘zgarishlari saqlandi. [Tumanlar kesimidagi audit](MOSQUE_COVERAGE.md) doirasida 1 368 ta tarixiy yozuv va Samarqandning 2026-yilgi 204 ta yozuvi solishtirildi. Yangiobod va Xo‘ja Safoiy Vali qo‘shildi. Jami 2 284 ta yozuv. 67 ta mavjud nuqtaga nom biriktirildi, Masjidul Latif va Muhammad Amin ota uchun avvalgi nom qidiruvda saqlandi.
- Audit yangilanishida 48 ta unit test va `lintRelease` o‘tdi. Lintda avvalgi 5 ogohlantirish bor. Imzosi tekshirilgan debug APK ichidagi katalog ham tekshirildi. Yangiobod yaqin natijada, Yangiobod va Xo‘ja Safoiy Vali hudud qidiruvida, Masjidul Latif yangi va avvalgi nomi bilan topildi. Telefonda jonli sinov o‘tkazilmadi.
- PR #37 `master`ga qo‘shildi va Android Studio nusxasi mahalliy `.idea` sozlamalari saqlangan holda yangilandi. Audit Toshkentning 11 tumanidagi 122 ta va Namangan shahridagi 50 ta arxiv yozuvi bilan davom etdi, Yangihayotdagi ikkita mavjud masjid ham tekshirildi. Labi Zax, Sulton hoji va Shayx Zayniddin qo‘shildi. Jami 2 287 ta yozuv. Toshkent va Namangandagi 9 ta mavjud yozuvning ID va koordinatasi saqlanib, nomi to‘ldirildi yoki rasmiy yozuvga moslandi. `assembleDebug`, 50 ta unit test va `lintRelease` o‘tdi. Lintda 5 ta avvalgi ogohlantirish bor. Debug APK ichidagi katalog ishchi fayl bilan solishtirildi. Telefon GPS sinovi o‘tkazilmadi. [Audit natijalari](MOSQUE_COVERAGE.md#toshkent-va-namangan-shaharlari)
- PR #38 `master`ga qo‘shildi va Android Studio nusxasi mahalliy `.idea` sozlamalari saqlangan holda yangilandi. Farg‘ona viloyatidagi 18 ta tuman va shahar guruhining 199 ta arxiv yozuvi hamda Farg‘ona tumanining 15 ta masjid xatlovi ko‘rib chiqildi. Beshariqdagi Sarkor va Marg‘ilondagi Jannatlar kaliti qo‘shildi. Katalogda jami 2 289 ta, Farg‘ona viloyatida 213 ta yozuv bor. Olti mavjud masjidning nomi rasmiy ro‘yxatga moslandi, avvalgi nomlari qidiruvda saqlandi. Oxun hoji, Yakkatut va ikki yangi masjidning joyi hali aniqlashtiriladi. Debug APK yig‘ildi va ichidagi katalog tekshirildi. 51 ta unit test va `lintRelease` o‘tdi. Lintda avvalgi 5 ta ogohlantirish bor. Telefonda GPS sinovi o‘tkazilmadi. [Farg‘ona auditi](MOSQUE_COVERAGE.md#fargona-viloyati)
- PR #39 `master`ga qo‘shildi va Android Studio nusxasi mahalliy `.idea` o‘zgarishlari saqlangan holda yangilandi. Buxoro viloyatidagi 11 guruhning 103 ta arxiv yozuvi solishtirildi. Gazlidagi nomsiz nuqtaga Abdul Qodir Jiloni nomi berildi, Jondordagi Usto Farhod Qutayba ibn Muslim nomi bilan ham qidiriladi. Buxorodagi jami 5 ta mavjud yozuvning nomi to‘ldirildi yoki aniqlashtirildi. Pitnakdagi Sulton Sanjar Moziy va Abdul Marjon Xorazm katalogiga qo‘shildi. Jami 2 291 ta yozuv, Xorazmda 55 ta. Bog‘otdagi Erali eshon bobo koordinatasi hali tekshiriladi. Debug APK katalogi, 53 ta unit test va `lintRelease` tekshirildi. Lintda 0 xato va avvalgi 5 ogohlantirish bor. Telefonda jonli GPS sinovi o‘tkazilmadi. [Audit natijalari](MOSQUE_COVERAGE.md#buxoro-viloyati-va-pitnak)
- PR #40 `master`ga qo‘shildi va Android Studio nusxasi mahalliy `.idea` sozlamalari saqlangan holda yangilandi. Yakuniy solishtiruv 14 hududdagi 180 ta tuman va shahar guruhi hamda 1 866 ta manba yozuvini qamradi. Bog‘otda to‘rtta, Yakkasaroyda bitta masjid qo‘shildi, sakkizta mavjud yozuvning nomi yoki qidiruvdagi muqobil nomi to‘ldirildi. Jami 2 296 ta yozuv, Xorazmda 59 ta. Erali eshon bobo Xo‘jalik qishlog‘ida ekanligi tasdiqlandi. Bino koordinatasi topilmagani sabab u katalogga kiritilmadi. Debug APK ichidagi katalog tekshirildi, 54 ta unit test va `lintRelease` o‘tdi. Lintda 0 xato va avvalgi 5 ta ogohlantirish bor. Telefonda jonli GPS sinovi o‘tkazilmadi. [Audit natijalari](MOSQUE_COVERAGE.md#yakuniy-respublika-solishtiruvi)
- Yangilangan `scripts/update-mosque-catalog.ps1` bir xil joyga tegishli OpenStreetMap nomlarini ishlatadi. Manzili nashr qilingan manba bilan solishtirilgan yozuvlar `scripts/mosque-name-sources.json` da manbasi bilan saqlanadi. 21 ta nomsiz yoki umumiy nomli yozuvga alohida nom topildi. Hali alohida nomi tasdiqlanmagan 589 ta yozuvdan 586 tasida manzil yoki yaqin aholi punkti mavjud. Taxminiy aholi punkti «Yaqin hudud» deb belgilanadi.
- MapLibre Compose 0.20.0 va OpenGL faqat xarita ko‘rinishi ochilganda ishga tushadi. OpenFreeMap’ning Liberty va Dark stillari ishlatiladi. Masjid belgisi tafsilotlarni ochadi. «Yo‘lni ochish» tanlangan masjid koordinatalari bilan Google Maps havolasini ochadi. Interfeys matnlari sakkiz tilda.
- Samsung SM_S916N’da joriy joylashuv orqali ro‘yxat, qora mavzuda joylashuv belgisi, Toshkentni qo‘lda izlab tanlash, oq mavzuda xarita hamda masjid belgisi orqali tafsilotlar tekshirildi. Telefonning qora mavzusi tiklandi. Qurilmadagi ikkita avtomatik test internetsiz xarita holati, katalogdan ro‘yxatni ochish va maxfiylik dialogini qamradi. Google Maps’dagi marshrut alohida tekshirilmadi.
- Debug APK, release APK, release AAB va 40 ta unit test o‘tdi. `lintRelease` 0 ta xato va mavjud 6 ta ogohlantirish bilan o‘tdi. Debug APK va 64-bit MapLibre ELF segmentlari 16 KB alignment tekshiruvidan o‘tdi. Universal debug APK 19,7 MB dan 63,4 MB gacha oshdi. Release AAB ichidagi ARM64 MapLibre kutubxonalarining siqilgan hajmi 6 MB.
- Butun O‘zbekiston qidiruvi yangilanishida 42 ta unit test o‘tdi. Samsung SM_S916N’da ikkita Android testi o‘tdi. Ular tanlangan shahardagi ro‘yxatni va GPS hamda internet holati bo‘lmasdan Faqih Abulays masjidini topishni tekshirdi. Xaritada ochish amali internet talab qilishi ham tekshirildi.
- Hudud filtri yangilanishida 43 ta unit test va Samsung SM_S916N’dagi uchta Android testi o‘tdi. Telefonning jonli xaritasida «Butun O‘zbekiston» 2 280 ta va «Andijon viloyati» 190 ta masjidni ko‘rsatdi. Ikkala ko‘rinishda ham guruh belgilari va sonlar chizildi.
- Ro‘yxat, qidiruv va xaritadagi masjid kartalarida OpenStreetMap ID’si bo‘yicha 45 ta joyning 66 ta tekshirilgan Wikimedia Commons surati ko‘rsatiladi. JPEG fayllar ilovaga biriktirilgan, jami 2,42 MB va internetsiz ochiladi. Suratga bosganda ilova ichidagi galereya ochiladi. 10 ta yozuvda boshqa kadrlarga surish yoki o‘q tugmalari orqali o‘tish mumkin. Muallif, litsenziya va asl fayl ma’lumotlari «Menyu → Ilova haqida → Surat litsenziyalari»da ko‘rsatiladi. Surati topilmagan masjidda standart belgi ko‘rinadi. [Surat manbalari](MOSQUE_PHOTOS.md).
- Xaritadagi alohida nuqtalar masjid ikonkasiga almashtirildi. Tanlangan masjid kattaroq oltin belgi bilan ajraladi, uzoqdan yaqin masjidlar soni ko‘rsatilgan guruhlarga birlashadi. Debug APK va 43 ta unit test o‘tdi. Samsung SM_S916N’da to‘rtta Android testi o‘tdi, oq mavzuda Minor surati, standart rasm va tanlangan oltin xarita belgisi jonli ko‘rildi.
- Masjid belgisi 33 dp, tanlangani 40 dp. Kengroq bosish zonasiga bir nechta belgi tushsa, bosilgan joyga eng yaqini tanlanadi. Guruhlar zich joylarda belgilar ustma-ust chiqishini kamaytiradi. Tafsilot kartasi xarita ustida ochiladi va bo‘sh joyga yoki guruhga bosganda yopiladi. Samsung SM_S916N’da oq mavzuda mamlakat va Andijon xaritasi, ikonka chetidan tanlash, xarita siljimasligi, kartani yopish va guruhni yaqinlashtirish tekshirildi. Debug APK, 43 ta unit test va 4 ta Android testi o‘tdi.
- «Yaqin masjidlar»ga Asosiy oynadan kirish uchun uchta qora mavzudagi maket tayyorlandi. [1. Manzil ostidagi ixcham karta](designs/home-mosques-1-compact-card.png), [2. Manzil yonidagi tugma](designs/home-mosques-2-location-action.png), [3. Jadval ostidagi suratli karta](designs/home-mosques-3-preview-card.png). Har bir maketda yonma-yon ochiladigan masjidlar ekrani ham bor. Surat, xarita va jadval ma’lumotlari tasviriy namuna. Variant tanlangach dizayn ilovaga qo‘llanadi.
- Foydalanuvchi [jadval ostidagi keng kartalar](designs/home-mosques-qibla-banners.png) variantini tanladi. «Yaqin masjidlar» kirishi Menyudan Asosiy oynaga ko‘chdi, «Qibla» uchun ikkinchi karta qo‘shildi. Ikkala karta butun yuzasi bilan bosiladi, joriy sakkiz tilda ishlaydi va jadval yuklanishidan mustaqil. Tasvirlar ilovada saqlanadi. AppBar’dagi Qibla tugmasi, namoz kartasi, jadval va BottomNav dizayni saqlandi. Debug APK va 43 ta unit test o‘tdi. Samsung SM-S916N’da ikkala mavzudagi ko‘rinish va oq mavzuda ikkala kartadan ekran ochilishi tekshirildi. Telefonning avvalgi mavzusi tiklandi.
- PR #21 umumiy AppBar’dan Qibla tugmasini olib tashlaydi. Kompas Asosiy oynadagi Qibla kartasidan ochiladi. Hudud tanlash tugmasi Menyuda ham chap tomonda ko‘rinadi. PR #21, #22 va #23 birga yig‘ilgan debug APK Samsung SM-S916N’ga o‘rnatildi. Beshta asosiy bo‘lim AppBar’i, Menyudan hudud tanlashning ochilishi va Qibla kartasidan kompas ochilishi tekshirildi. Birgalikdagi yig‘ilishda 45 ta unit test o‘tdi.
- «Yaqin masjidlar» ekranini yangilash uchun ImageGen bilan dastlab uchta maket tayyorlandi. [1. Ixcham ro‘yxat](designs/nearby-mosques-1-compact-list.png) qidiruv, hudud va natija sonini ko‘rinadigan joyga qo‘yadi. [2. Keng xarita](designs/nearby-mosques-2-map-first.png) tanlangan masjidning yorqin belgisini pastdagi ixcham karta bilan bog‘laydi. [3. Suratli kartalar](designs/nearby-mosques-3-photo-cards.png) ro‘yxatdan tanlangan masjidning xaritadagi tafsilotiga o‘tishni ko‘rsatadi.
- [PR #25 qoralamasiga](https://github.com/JurabekPM/Muslim_App/pull/25) ro‘yxat uchun uchta yangi maket qo‘shildi. [4. Bosilganda ochiladigan qator](designs/nearby-mosques-4-expandable-rows.png) xarita va yo‘l tugmalarini tanlangan masjid ostida ko‘rsatadi. [5. Eng yaqini tepada](designs/nearby-mosques-5-nearest-first.png) «Yaqin atrof» rejimida birinchi natijani masofa va yo‘l tugmasi bilan ajratadi. [6. Pastdan ochiladigan tafsilot](designs/nearby-mosques-6-detail-sheet.png) tumanlar bo‘yicha ro‘yxatni va tanlangan masjid uchun pastdagi amallarni ko‘rsatadi. Surat, manzil va masofalar maket uchun namuna.
- Foydalanuvchi 5-variantning «Eng yaqin» kartasi va ixcham ro‘yxatini tanladi. Joylashuv va xarita boshqaruvi uchun ImageGen bilan uchta yangilangan maket tayyorlandi. [5A. Yonma-yon](designs/nearby-mosques-5a-location-map-row.png) GPS holati va alohida «Xarita» tugmasini bir qatorga qo‘yadi. [5B. Pastdagi almashtirgich](designs/nearby-mosques-5b-bottom-view-switch.png) «Ro‘yxat / Xarita» o‘tishini bosh barmoq yetadigan joyda ko‘rsatadi. [5C. Mini xarita](designs/nearby-mosques-5c-map-preview-action.png) tanlangan shahar yonida tasvirli «Xarita» tugmasini ko‘rsatadi. Mini xarita tasviriy namuna, jonli xarita alohida bosishda ochiladi.
- Keyingi maketlar uchun 5B tanlandi. Joylashuv va saralash uch xil ko‘rinishda chizildi. [5B-1. Alohida tugmalar](designs/nearby-mosques-5b-1-quick-controls.png) hudud va saralashni yonma-yon ko‘rsatadi, GPS va qo‘lda tanlangan shahar holatlarini ajratadi. [5B-2. Filtr va saralash oynasi](designs/nearby-mosques-5b-2-filter-sheet.png) hudud va tartibni birga tanlashga imkon beradi. [5B-3. Bir bosishda saralash](designs/nearby-mosques-5b-3-sort-tabs.png) «Masofa / Nomi» tanlovini ro‘yxat ustida ko‘rsatadi. «Eng yaqin» kartasi ro‘yxat boshida turadi. Maketlarning joylashuv va masofalari namuna.
- Foydalanuvchi biriktirgan rasm bilan 5B-1 ro‘yxat maketini tasdiqladi. [Ilk xarita maketi](designs/nearby-mosques-5b-1-map.png) oq mavzuda GPS va ko‘k nuqtani, qora mavzuda qo‘lda tanlangan shaharni ko‘rsatadi. Xarita tasviri va masofalar maket uchun namuna.
- Masjidlar ro‘yxatida hudud tugmasi yonidagi «Saralash» boshqaruvi «Yaqin atrof», viloyat va butun mamlakat holatlarida ham ko‘rinishi kerak. [Uchta oq va qora maket](designs/nearby-mosques-filter-options.png) tayyorlandi. «Ikki kapsula» saralash nomini qisqa ko‘rsatadi, «Bitta panel» hudud va saralashni bitta fon ichida ajratadi, «Oltin tugma» saralash amaliga mayin urg‘u beradi. Maketlarda joylashuv olinmaganda nom bo‘yicha saralash mavjud, masofa uchun joylashuv kerak. 320 px enida tugmalar sig‘ishi va maket menyulari tekshirildi. Variant tanlangach ilovaga qo‘llanadi.
- «Bitta panel» asosida [yozuvsiz saralash belgisining ikki holati](designs/nearby-mosques-sort-icon.png) tayyorlandi. Belgi o‘ngda yoki chapda turadi, qolgan joy hudud nomiga ajratiladi. Saralash usullari menyuda matn bilan ko‘rsatiladi. Oq va qora maketlar hamda tugmalarning 320 px enida sig‘ishi tekshirildi. Dizayn tanlovi [PR #30](https://github.com/JurabekPM/Muslim_App/pull/30) qoralamasida.
- Chapdagi yozuvsiz saralash belgisi uchun [uchta yangi uslub](designs/nearby-mosques-sort-left-styles.png) chizildi. «Yumshoq kapsula» yumaloq tugma fonini, «Ingichka kontur» yengil chiziq va ajratgichni, «Mayin oltin» oltin tusdagi ixcham tugmani ko‘rsatadi. Uchalasida hudud o‘ngda. Oq va qora ko‘rinishlar, 320 px enida joylashuv hamda maket menyulari tekshirildi.
- Foydalanuvchi «Yumshoq kapsula»ning chapdagi dumaloq saralash tugmasini ma’qulladi va [hudud tanlovi maketlaridan «Ixcham maydon»ni](designs/nearby-mosques-region-select-styles.png) tanladi. PR #30 da bitta yumshoq panel, chapda yozuvsiz tugma, o‘ngda yupqa konturli hudud maydoni qo‘llandi. Hudud nomi bitta qatorda, uzun nomlar uch nuqta bilan qisqaradi. Saralash barcha hududlar ro‘yxatida bor. Joriy koordinata mavjud bo‘lsa masofa, har qanday hududda nom bo‘yicha saralash mumkin. Masofa uchun «Yaqin atrof»da olingan koordinata faqat ochiq ekran davomida ishlatiladi. Saralash hisobi fon oqimida bajariladi. PR #30 joriy joylashuv uchun PR #29 commitlariga tayangan. Debug va test APK’lari yig‘ildi, 45 ta unit test va `lintRelease` o‘tdi.
- Yangilanish Samsung SM-S916N’ga o‘rnatildi va 8 ta masjidlar Compose testi o‘tdi. Butun mamlakat va viloyat ro‘yxatida saralash, joylashuv bilan masofa bo‘yicha tartiblash, joylashuvsiz nom bo‘yicha tanlov va xaritaning oflayn holati sinovdan o‘tdi. Andijon viloyati ro‘yxati oq va qora mavzuda telefonda solishtirildi. Chapdagi tugma va o‘ngdagi hudud maydoni ikkala mavzuda bir xil joylashdi, ikonka va hudud nomi aniq ko‘rindi. Sinovdan keyin «Tizim» mavzusi tiklandi.
- [Qayta chizilgan 5B-1 xarita maketi](designs/nearby-mosques-5b-1-map-v2.png) xaritani pastki boshqaruv orqasigacha yoyadi. Oq mavzuda GPS nuqtasi, joylashuvga qaytish tugmasi va masjid tanlanmagan holat ko‘rsatilgan. Qora mavzuda tanlangan shahar, oltin masjid belgisi va xarita ustidagi yopiladigan tafsilot kartasi bor. Pastdagi «Ro‘yxat / Xarita» almashtirgichi tanlangan ro‘yxat maketidagi shakl va mavzu ranglariga mos.
- 5B-1 ro‘yxati va qayta chizilgan xarita PR #25 da ilovaga qo‘llandi. Foydalanuvchi xaritadagi alohida «Yaqin atrof» tugmasini chizib tashladi. Hudud tanlash joylashuv qatoriga birlashtirildi. «Yaqin atrof»da qo‘lda shahar tanlash ham shu menyudan ochiladi. O‘ng tugma GPS’ni yangilaydi. Ro‘yxatda eng yaqin masjid tepada, qolganlari masofa yoki nom bo‘yicha saralanadi. Saralash xarita belgilariga tatbiq etilmaydi. Xarita pastki almashtirgich orqasigacha yoyiladi. Suratlar tasdiqlangan katalogdan yoki mavzuga mos standart ikonadan olinadi.
- Debug APK, 45 ta unit test va `lintRelease` o‘tdi. Samsung SM-S916N’da 5 ta Android testi o‘tdi. Jonli qora mavzuda GPS holati, ro‘yxatdan xaritaga o‘tish, joylashuv qatoridan hudud tanlash, masjid belgisidan karta ochish va yopish hamda GPS markazlash tugmasi sinaldi.
- Ro‘yxat tanlangan 5B-1 maketiga yaqinlashtirildi. Hudud va saralash tabletkalarida alohida ikonlar, masofa yonida pin, yo‘l amallarida burilish strelkalari ishlatiladi. «Eng yaqin» kartasida kengroq surat va to‘liq enli oltin tugma, keyingi qatorlarda ixcham gorizontal suratlar bor. Surat bo‘lmagan joyda sokin rangli standart ikonka chiqadi. Oltin tanlov kapsulasi pastdagi «Ro‘yxat / Xarita» ichida silliq siljiydi, ro‘yxat uchun boshqaruv ostida alohida joy ajratildi. Samsung’da oq va qora ro‘yxatlar vizual solishtirildi, almashtirgich sinaldi va avvalgi «Tizim» mavzusi tiklandi. Debug APK, 45 ta unit test, 5 ta Android testi va `lintRelease` o‘tdi.
- Oddiy masjid qatorlaridagi yo‘l tugmasi uchun oq va qora mavzuda uchta maket tayyorlandi. [1. Dumaloq strelka](designs/nearby-mosques-directions-round.png) ixcham rangli fonda yo‘nalish belgisini, [2. «Yo‘l» tugmasi](designs/nearby-mosques-directions-labeled.png) ikonka va qisqa matnni, [3. Chetga ajratilgan tugma](designs/nearby-mosques-directions-edge.png) ingichka chiziq va yumaloq burchakli tugmani ko‘rsatadi. Foydalanuvchi birinchi variantni tanladi. Oddiy qatorlarda 40 dp dumaloq fon, 48 dp bosish maydoni, mavzuga mos rang va mayin bosilish animatsiyasi ishlatiladi. Amaldagi yo‘l ochish va ekran o‘quvchisi yorlig‘i saqlangan.
- [PR #26](https://github.com/JurabekPM/Muslim_App/pull/26) da Qo‘qondagi Hadya Hoji, Marg‘ilondagi Said Ahmadxo‘ja majmuasi va Andijondagi Devonaboy suratlari oflayn miniatyuralarga qo‘shildi. Uch suratning katalog yozuvlari, litsenziyalari va JPEG o‘lchamlari tekshirildi. Debug APK yig‘ildi, uchala surat APK tarkibida borligi tasdiqlandi va 45 ta unit test o‘tdi. [Qo‘qondagi boshqa masjidlar bo‘yicha qidiruv](MOSQUE_PHOTOS.md#qoqondagi-qoshimcha-surat-manbalari) davomida bino mosligi yoki suratdan foydalanish ruxsati tasdiqlanmagan yozuvlar qayd etildi.
- PR #26 dagi APK Samsung SM-S916N’ga o‘rnatildi. Dumaloq yo‘l tugmasi oq va qora mavzularda vizual tekshirildi. Hadya Hoji qatoridagi tugma Google Maps’ni ochdi. Uchala yangi miniatyura va ularning muallif hamda litsenziya oynalari ochildi. Sinovdan so‘ng «Tizim» mavzusi tiklandi. `lintRelease` 0 xato va mavjud 8 ogohlantirish bilan o‘tdi.
- Foydalanuvchi masjid suratlari qamrovini imkon qadar butun O‘zbekiston bo‘yicha oshirishni so‘radi. Katalogdagi 2 280 ta OpenStreetMap yozuvida foto manbalari qidirildi. Mavjud Wikimedia bog‘lanishlari va qo‘shimcha qidiruvdan 13 ta ochiq litsenziyali surat qo‘shildi. Ular orasida Xonagoh (Marg‘ilon), Tillashayx (Toshkent), Hazrati Xizr va Xoja Ahror (Samarqand), Oq masjid va Bog‘bonli (Xiva) bor. Qo‘qondagi uchta galereya katalog joyiga solishtirildi. Samsung’da uchta galereya belgisi ko‘rindi, G‘ishtlik belgisi mos Yandex galereyasini ochdi. Yakuniy APK telefonga o‘rnatildi, Hazrati Xizr surati, muallifi va litsenziyasi ochildi. APK tarkibida 44 ta JPEG tasdiqlandi, 45 ta unit test va `lintRelease` o‘tdi. Qo‘qondagi Shayxon uchun tasdiqlangan surat hali topilmagan.
- Foydalanuvchi barcha topilgan suratlar ilova ichida ochilishini va bir nechta kadr bo‘lsa ularni shu yerda ko‘rishni so‘radi. PR #26 ga 22 ta ochiq litsenziyali surat, jumladan G‘ishtlikning uchta kadri, hamda suratlarni surib ko‘rish oynasi qo‘shildi. Galereyaga olib boruvchi tashqi havolalar olib tashlandi. Avg‘onbog‘, Zinbardor va Shayxon uchun foydalanish huquqi va masjidga mosligi tasdiqlangan surat hali topilmagan. APK ichida 66 ta JPEG tekshirildi. 45 ta unit test, `lintRelease` (0 xato, 8 ogohlantirish) va Samsung SM-S916N’dagi 5 ta masjid ekrani testi o‘tdi. Minor suratlari orasida surish, muallif yozuvining yangilanishi va asl manzilning ilovada matn sifatida ochilishi tekshirildi. Samsung’dagi odatiy qidiruvdan G‘ishtlik topildi va uchala kadri o‘q tugmasi orqali ochildi.

- PR #26 masterga qo‘shildi. Ishchi va Android Studio nusxalari fast-forward qilindi, Studio’ning mahalliy sozlamalari saqlandi. Keyingi taklif — ro‘yxat, qidiruv va xaritadan ochiladigan bitta [masjid tafsiloti sheeti](designs/nearby-mosques-sheet-detail.png). Unda mavjud manzil, masofa, suratlar va yo‘l amali birga ko‘rinadi. «Xaritada ko‘rish» amali ro‘yxat va qidiruvdan kirilganda kerak.
- «Yaqin masjidlar» uchun beshta oq va qora maket tasdiqlandi va [PR #27](https://github.com/JurabekPM/Muslim_App/pull/27) da qo‘llandi. Masjid tafsiloti ro‘yxat, qidiruv va xarita belgisidan ochiladi. «Xaritada ko‘rish» ro‘yxat va qidiruvdan tanlangan masjidni markazlaydi. Orqaga qaytish avvalgi ro‘yxat yoki qidiruvni ochadi. [Hudud](designs/nearby-mosques-sheet-area.png) va [shahar](designs/nearby-mosques-sheet-city.png) tanlovi pastdan ochiladi. [Suratlar](designs/nearby-mosques-photo-viewer.png) ilovaning ichidagi katta oynada, muallif va litsenziya ochiladigan manba qatorida ko‘rinadi. [Saralash](designs/nearby-mosques-sort-and-error.png) menyusida joriy tanlov belgilanadi, tashqi yo‘lni ochib bo‘lmasa ixcham dialog yordam beradi. Yangi matnlar sakkiz tilda.
- PR #27 ning debug APK’si Samsung SM-S916N’ga o‘rnatildi. Oq va qora mavzuda ro‘yxat va qidiruv natijasidan tafsilot, Minor xarita belgisidan shu sheetning ochilishi, shahar va hudud tanlovi, saralash hamda suratlar oynasi tekshirildi. Surat manbasi ilova ichida ochildi. Avvalgi «Tizim» mavzusi tiklandi. Samsung’da 6 ta Compose testi, jumladan yo‘l ochilmagandagi dialog va oflayn qidiruv, mahalliy 45 ta unit test hamda `lintRelease` o‘tdi. Lintda 0 xato va mavjud 8 ta ogohlantirish bor.

- PR #27 da foydalanuvchi belgilagan joylar ixchamlandi. Ro‘yxat va xaritadagi joylashuv kapsulasida bitta satr, hudud yoki shahar tanlovi va GPS amali bor. Galereyadagi «Surat manbasi» paneli olib tashlandi. Xaritaning pastidagi havolalar o‘rniga yuqori burchakdagi kredit ilova ichidagi litsenziya oynasini ochadi. Ro‘yxat oxiridagi OpenStreetMap yozuvi oddiy matn.
- Ixchamlashtirilgan debug APK va test APK yig‘ildi, 45 ta unit test o‘tdi. Debug APK Samsung SM-S916N’ga o‘rnatildi. Telefonda boshqa ilova ochiq bo‘lgani uchun ushbu yig‘ilishdagi interfeys va Compose testlari telefonda ishga tushirilmadi.

- PR #27 ning keyingi yangilanishida «Yaqin masjidlar»dagi GPS qatori va xaritadagi qurilma joylashuvi olib tashlandi. «Yaqin atrof» birinchi marta tanlansa shahar tanlagich ochiladi. Saqlangan shahar hudud tugmasidan almashtiriladi. Yaqin masjidlar faqat shu rejim ochilganda hisoblanadi. Masjid qidiruv indeksi so‘rovdan keyin quriladi va ekran ichida qayta ishlatiladi. OpenStreetMap yozuvi xarita tayyor bo‘lgach besh soniya ko‘rinadi, barcha xarita litsenziyalari burchakdagi ma’lumot tugmasidan ochiladi.
- Yangilangan APK Samsung SM-S916N’ga o‘rnatildi. Jonli sinovda qurilma joylashuvi qatori ko‘rinmasligi, OpenStreetMap yozuvining yig‘ilishi va litsenziya oynasining ilova ichida ochilishi tasdiqlandi. Samsung’da 7 ta Compose testi, jumladan GPSsiz shahar tanlash va oflayn ro‘yxat, hamda mahalliy 45 ta unit test o‘tdi.

- PR #27 dan keyingi katalog yangilanishida xira 44 ta surat manbadagi kattaroq nusxalardan qayta tayyorlandi. 6 ta masjidga 8 ta ochiq litsenziyali surat qo‘shildi. Shayxon (Kitob) va Abu Yusuf (Namangan) masjidlarida ikkitadan kadr bor. Jami 51 masjidning 74 surati ilova ichida internetsiz ochiladi. Har bir suratning uzun tomoni 768 px dan oshmaydi. Suratlar jami 6,4 MB. Muallif, litsenziya va asl fayllar [suratlar ro‘yxatida](MOSQUE_PHOTOS.md) qayd etilgan.
- Kitob tumanidagi 26 ta yozuv nomi Musulmonlar idorasi ro‘yxati bo‘yicha o‘zbek kirill va lotin yozuvida qo‘shildi. `scripts/mosque-name-sources.json` dagi manzil teglari OpenStreetMap bilan solishtirildi. Joy koordinatalari va 2 280 ta barqaror ID saqlandi. Alohida nomi tasdiqlanmagan 563 ta yozuv qoldi. Qo‘qondagi Avg‘onbog‘, Zinbardor va Shayxon uchun ilovada tarqatishga ruxsat berilgan suratlar hali kerak.
- Debug APK, test APK va `lintRelease` yig‘ildi, 45 ta unit test o‘tdi. 74 ta suratning ochilishi, resursga bog‘lanishi va hujjatdagi manbalari tekshirildi. Samsung ulangan edi, sinov vaqtida boshqa ilova ochilgani uchun katalog APK’si telefonga o‘rnatilmadi.

- [AppBar va pastki qidiruv maketlari](designs/nearby-mosques-sticky-dock.png) uch variantda tayyorlandi. Videodagi kabi ro‘yxat tepaga surilganda saralash va hudud tanlovi AppBar’da qoladi. Pastdagi shisha «Ro‘yxat / Xarita» tablari bilan qidiruv yonma-yon, alohida qatorda yoki yoyiladigan tugma ko‘rinishida.
- Foydalanuvchi 3-variantni tanladi va [yoyiladigan qidiruv maketini](designs/nearby-mosques-expandable-search.png) yangilashni so‘radi. O‘ngdagi lupa bosilganda maydon 320 ms davomida chapga kengayadi. Tablar o‘sha qatorning ichida mayin so‘nadi va joyini bitta qidiruv maydoniga beradi. Natijalar shu ekranda ko‘rinadi. Yopilganda avvalgi tab va ro‘yxatdagi joy tiklanadi. Chrome’da 320 va 790 px kenglikda oraliq animatsiya, qidiruv natijalari, yopish va AppBar tekshirildi. Ilovaga qo‘llashdan oldin foydalanuvchi yangilangan maketni ko‘radi.

- Foydalanuvchi [ikkita dumaloq tabli maketni](designs/nearby-mosques-round-search-tabs.png) ham ko‘rishni so‘radi. Qidiruv chapga yoyilganda «Ro‘yxat» va «Xarita» yozuvlari so‘nadi, ikkala tab yopiq lupa bilan bir xil o‘lchamdagi alohida dumaloq tugmalarga aylanadi. Ikkala tugma qidiruv ochiq turganda ham ishlaydi. Natijalar shu ekranda chiqadi. Chrome’da 320 va 790 px kenglikda animatsiya, tugma o‘lchamlari, qidiruv va tab almashishi tekshirildi. Maket #31 qoralamasiga qo‘shildi.

- Foydalanuvchi «Ro‘yxat» va «Xarita» qidiruv ochilganda [bitta dumaloq tugmaga](designs/nearby-mosques-single-search-toggle.png) yig‘ilishini aniqlashtirdi. Qidiruv o‘ngdan chapga yoyiladi. Dumaloq tugma bosilganda ro‘yxat va xarita shu ekranda almashadi, belgisi keyingi ko‘rinishni bildiradi. Qidiruv yopilganda yozuvli tablar qaytadi. Chrome’da 320 va 790 px kenglikda oraliq animatsiya, tugmaning o‘lchami, qidiruv va almashtirish tekshirildi. Ilovaga qo‘llashdan oldin maket ko‘riladi.

- Bitta dumaloq tugmali dizayn PR #31 da ilovaga qo‘llandi. Lupa 320 ms davomida chapga yoyiladi. Xiralashish va yaltiragan qirra yopiq lupa, ochiq qidiruv va dumaloq almashtirgichda chiziladi. Bosilganda tugmalar mayin siqilib, prujina kabi qaytadi. Hudud va saralash paneli ro‘yxat tepaga surilganda AppBar’da qoladi.
- Qidiruv mavjud oflayn katalogdan shu ekranda ishlaydi. Dumaloq tugma topilgan masjidlarni xaritada ochadi va klaviaturani yopadi. Ro‘yxatga qaytilganda so‘rov saqlanadi. «×» bosilganda yozuvli tablar va avvalgi ko‘rinish tiklanadi. Samsung SM-S916N’da oq va qora mavzularda «Minor» qidiruvi, xarita, ro‘yxatga qaytish va yopish jonli tekshirildi. Avvalgi ilova mavzusi tiklandi. Debug APK, test APK, 45 ta unit test va `lintRelease` o‘tdi. Lintda 0 xato va mavjud 6 ta ogohlantirish bor.

- Yakuniy APK Samsung’ga o‘rnatildi. Qurilmadagi `NearbyMosquesOfflineTest` sinfining 9 testi, jumladan qidiruv matnini ro‘yxat va xarita o‘rtasida saqlash va yozuvli tablarni tiklash sinovi o‘tdi. Jonli sinovda ro‘yxat surilganda sarlavha yig‘ildi, hudud va saralash tugmalari ko‘rinib qoldi.

- Lupa bosilganda ro‘yxat bo‘sh qidiruv ekrani bilan almashtirilishi va klaviatura butun oynani tepaga surishi tuzatildi. Lupa ochilishi ro‘yxatni va surilgan joyni saqlaydi. Maydon yoyilgach klaviatura ochiladi va maydon undan sal tepada turadi. So‘rov yozilganda o‘sha ro‘yxat tanlangan hudud bo‘yicha filtrlanadi. «×» bosilganda ro‘yxat avvalgi joyini tiklaydi. Debug APK, test APK, 45 ta unit test va `lintRelease` o‘tdi (0 xato, mavjud 6 ogohlantirish).
- Samsung SM-S916N’da klaviatura bilan ro‘yxat boshida va ro‘yxat surilgandan keyin jonli tekshirildi. Qidiruv klaviatura ustida qoldi. AppBar va ro‘yxat qatori joyi o‘zgarmadi. Surilgan holatda o‘lchangan qator qidiruv ochilishidan oldin, ochilganda va yopilganda bir xil Y=278 px holatda edi. «Yaqin atrof»da G‘ishtlik, «Butun O‘zbekiston»da Faqih Abulays topildi. Avvalgi hudud tanlovi tiklandi. Qidiruv natijalarini tekshiruvchi avtomatik sinovlar klaviaturadagi qidiruv amalini ham bajaradi. Samsung’da `NearbyMosquesOfflineTest` sinfining 10 testi o‘tdi.

- «Yaqin masjidlar» AppBar foni ro‘yxat va xarita ustiga mayin so‘nadigan shisha qatlam qilib qo‘yildi. Orqaga qaytish, hudud va saralash tugmalari shisha va bosilganda siqilib qaytish effektiga ega. Xarita shishani chizish uchun `TextureView` ishlatadi. Xarita ustidagi pastki tablar, lupa, qidiruv maydoni va dumaloq almashtirgichda ko‘cha yozuvlarini yumshatadigan mavzuga mos xira qatlam bor. Tab indikatori siljishda cho‘ziladi, bosilganda shisha nuri va sinishi kuchayadi. Debug APK, test APK, 45 ta unit test va `lintRelease` o‘tdi (0 xato, mavjud 6 ogohlantirish).
- Samsung SM-S916N’da oq va qora mavzularda ro‘yxat, xarita, AppBar, klaviatura ustidagi qidiruv va yozuvli tablarning qaytishi jonli ko‘rildi. Hudud kapsulasi va xarita tabining bosib turilgan shakli tinch holat bilan solishtirildi. `NearbyMosquesOfflineTest` sinfining 10 testi o‘tdi. Sinovdan keyin telefon oq ko‘rinishga qaytarildi.

- Foydalanuvchi rasmda belgilangan yaltiroq tugmalarni avvalgi ko‘rinishga qaytarishni tanladi. Orqaga, hudud va saralash boshqaruvlari oldingi uslubiga qaytdi. AppBar foni «7 Kunlik» va boshqa asosiy ekranlar ishlatadigan umumiy `AppBarGlassBackground` bilan chiziladi. Ro‘yxat surilganda ixcham AppBar va filtr paneli ishlaydi. Debug APK, Android test APK, 45 ta unit test va `lintRelease` o‘tdi (0 xato, mavjud 6 ogohlantirish). Samsung SM-S916N’da oq mavzuda AppBar «7 Kunlik» bilan solishtirildi, avvalgi filtrlar, klaviatura ochilganda ularning o‘rni va xarita tekshirildi. 10 ta qurilma testi o‘tdi.

- Ro‘yxat surilganda ixcham AppBar fonida status paneli bilan filtrlar orasidagi keskin chegara bartaraf etildi. Orqaga, hudud va saralash tugmalari bitta umumiy fon ustida, ro‘yxat esa uning tagida mayin so‘nadi. Samsung SM-S916N’da oq va qora mavzuda ixcham AppBar, tugmalar joylashuvi va saralash menyusi tekshirildi. Qurilmadagi 10 ta test va 45 ta unit test o‘tdi. Debug va test APK’lari yig‘ildi. `lintRelease` 0 xato va 5 ogohlantirish bilan o‘tdi.

- Pastki shisha boshqaruvlarda tebranish kuchaytirildi. «Ro‘yxat / Xarita» oltin indikatori siljishda cho‘zilib, o‘rniga yetganda mayin qaytadi. Dumaloq tugmalar va qidiruv shishasi bosilganda siqilib, oltin aks bilan javob beradi. Matn, ikonlar va bosish maydonlari qatlam animatsiyasidan mustaqil. Qidiruv kengligi o‘lchash bosqichida yangilanadi, bosish paytida Haze optikasi qayta sozlanmaydi. Debug va test APK’lari yig‘ildi, 45 ta unit test o‘tdi. `lintRelease` 0 xato va 5 ogohlantirish bilan o‘tdi. Samsung SM-S916N’da oq va qora mavzuda ro‘yxat, xarita, lupa va qidiruvni yopish sinovdan o‘tdi. Tinch va bosib turilgan kadrlar solishtirildi. 10 ta qurilma testi o‘tdi va avvalgi tema tiklandi.

- PR #28–#31 masterga qo‘shildi. #28 dan keyin surat litsenziyalari testida bir muallifga tegishli bir nechta yozuv chiqishi hisobga olindi.

### Namoz vaqtlari va kesh

- Kunlik, 7 kunlik, oylik jadvallar ishlaydi.
- Oldingi 502 javob beradigan manba almashtirilgan. `ApiService` hozir `https://namoz-vaqti.uz/index.php?format=json&lang=lotin` orqali so‘raydi.
- API’da `lotin`, `kirill`, `ru`, `en`, `kk`, `ky`, `tg`, `tk` tillari mavjud. Oldingi sessiyada har birining haqiqiy JSON javobi tekshirilgan.
- Hisoblash, kesh va rasm tanlash uchun kanonik kalitlar saqlanadi. Interfeys tarjimasi lokal resurslardan olinadi, tilni almashtirish keshni almashtirmaydi.
- DataStore orqali oxirgi yuklangan jadval ilova yopilganda ham saqlanadi. Internet bo‘lmasa saqlangan ma’lumot chiqadi. Birinchi yuklash va pastga tortib yangilash mavjud.
- Kesh va API o‘rtasidagi tanlovni `CachedPrayerScheduleRepository` boshqaradi. ViewModel ekranga jadval holatini uzatadi, xato matnlari interfeysda tarjima qilinadi. DataStore fayli, saqlash formati va hudud kalitlari saqlangan.
- Ekran almashganda keskin qayta yuklashdan qochilgan. Yuklanish uchun shimmer va internet holati uchun AppBar’da jonli qisqa xabarlar bor.
- 7 kunlik kartalar animatsiya bilan ochilib yopiladi.
- 30 kunlik kalendar va vaqt kartalari oval. Yuqori va yon chetlari kesilmasin. Boshqa sana tanlanganda ham bugungi sana bilinib tursin.

Android instrumentatsiya testi namunaviy jadvallarni amaldagi repository orqali DataStore’ga yozadi. Skript emulyatordagi ilova jarayonini to‘xtatib, internet yo‘qligini tekshiradi. Test qayta ochilgan ilovada kunlik, 7 kunlik va oylik namoz vaqtlarini solishtiradi. Test uchun Muslim App o‘rnatilmagan emulyatordan foydalaning.

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest
.\scripts\test-offline-prayer-schedules.ps1 -Serial emulator-5554
```

Android 16 emulatorida ilova jarayoni to‘xtatildi va faol tarmoq yo‘qligi tasdiqlandi. Ilova qayta ochilganda kunlik jadval, 7 kunlik jadvalning birinchi va oxirgi kuni, hamda oylik jadvaldagi tanlangan kunning oltita namoz vaqti keshdagi namunalar bilan mos keldi. Shu sinovdan keyin emulyator yopildi. Keyingi qurilma sinovlari ulangan Samsung’da bajariladi.

### Home va progress

- Namozga mos alohida fon rasmlari silliq almashadi. Matn uchun kontrast qoplamalari mavjud.
- `FeaturedPrayerCard.kt` minimal balandligi 150 dp.
- Progress kartaning eng pastki chetiga yopishgan, balandligi 12 dp. Kartaning radiusiga qirqiladi. To‘lgan qismning old uchi yumaloq, Sunset gradienti to‘qsariqdan och oltinga o‘tadi.
- Qolgan vaqt ixcham yoziladi. Alohida qora progress paneli olib tashlangan.
- Telegram Stars videosi asosida mayda oltin uchqunlar va old uchida yumshoq pulsatsiyali oq nur qo‘shilgan. Qolgan vaqt kamayganda harakat tezlashadi.
- Bugungi vaqtlar timeline’da ko‘rsatiladi. Joriy qatordagi vaqt vertikal markazga moslangan bo‘lishi kerak.

### Qibla

- Oldingi qotib qolishlar, sensor holati va navigatsiya xatolari ustida ishlangan.
- Strelka va Ka’ba belgisi bir yo‘nalishda bo‘lishi kerak. Yo‘nalish hisobini dizayn uchun buzib yubormang.
- Aniqlik, vaqtincha moslik va tasdiqlangan moslik farqlanadi. Kam aniqlikni noto‘g‘ri ishonchli topildi deb ko‘rsatmasin.
- Qibla topilganda nur va soya yonib turadi, yo‘nalishdan chiqilganda so‘nadi. Yoy silliq yopiladi. Kompas qotib qolmasin va strelka yashirinmasin.
- Gradus kichik yoziladi. Status kartasi ixcham va pastda. Tomonlar nomi to‘liq yoziladi.
- Kalibrlash dialogi magnitli g‘ilof, metall va havoda 8 chizish haqida tushuntiradi.
- `QiblaHeadingTest` mavjud sensor va status regressiyalarini tekshiradi.

### Hudud tanlash

- Oldingi sheet alohida `RegionSelectionScreen` ga ko‘chirilgan. AppBar’dagi location tugmasidan ochiladi, shu ekranda asosiy BottomNav yashiriladi.
- 2C maketi qo‘llangan. Tanlangan hudud slate kartada, GPS uchun oltin keng tugma bor. [2C maket](designs/location-2c.png).
- Tablar olib tashlangan. Manbadagi 14 ta asosiy hududdan boshlanadi. Viloyat ichida shahar va tumanlar, Toshkent shahri ichida uning tumanlari chiqadi.
- `RegionHierarchy.kt` barcha 223 hududni provayder tartibida qamrab oladi. Ro‘yxat internetsiz ochiladi.
- Viloyatning o‘z jadvalini tanlash uchun ichki ro‘yxatda viloyat bo‘yicha qator ham mavjud.
- GPS mos hududni tanlaydi va `Hozirgi joylashuv` belgisi chiqadi. Qo‘lda tanlanganda belgi mayin so‘nadi.
- Hudud turini chapda qo‘shimcha badge qilib ko‘rsatish foydalanuvchi tomonidan bekor qilingan. Tur nom bilan bir matnda yoziladi.
- Til tanlash BottomNav’dagi Menyu ekraniga ko‘chirilgan.

### Sakkiz til va hudud nomlari

- `AppLanguage.kt` da o‘zbek lotin, o‘zbek kirill, rus, ingliz, qozoq, qirg‘iz, tojik, turkman tillari bor.
- Tanlov `SharedPreferences` dagi `app_language` / `tag` orqali saqlanadi. `MainActivity.attachBaseContext` locale kontekstini qo‘llaydi, til almashtirishda Activity qayta yaratiladi.
- String va kalendar resurslari `values`, `values-en`, `values-ru`, `values-b+uz+Cyrl`, `values-kk`, `values-ky`, `values-tg`, `values-tk` ichida.
- Home, 7/30 kunlik, hududlar, Qibla, Tasbeh va xabarlar lokalizatsiya qilingan. Tarjimalarning barcha tillardagi tabiiyligi professional muharrir tomonidan tasdiqlanmagan.
- `RegionNames.kt` keng ishlatiladigan tarjima nomlarini saqlaydi. Qo‘qon ruscha `Коканд`, o‘zbek kirillda `Қўқон`, inglizcha `Kokand`.
- Lug‘atda alohida nom yo‘q bo‘lsa transliteratsiya ishlaydi. O‘zbek kirill imlosi provayderning 223 ta hudud ro‘yxati bilan solishtirilgan, istisnolar yozilgan.
- `RegionSearchIndex.kt` oldindan tayyorlanadigan lokal indeksda lotin/kirill, muqobil nomlar va til variantlarini qidiradi. Avval aniq, prefiks va qisman mosliklar, ular yo‘q bo‘lsa xatoga chidamli mosliklar chiqadi.
- 4–6 harfli so‘zlarda 1, uzunroq so‘zlarda 2 ta tahrirga ruxsat beriladi. Yonma-yon harf almashishi bitta xato. Juda qisqa so‘rovlarda fuzzy qidiruv cheklangan.
- Viloyat ichidagi qidiruv o‘sha hudud bilan cheklanadi. Asosiy ro‘yxatdagi qidiruv barcha hududlarni qamrab oladi.
- Saqlangan slug va namoz jadvali identifikatorlarini tarjima qilmang.

## Menyu va mavzu

BottomNav’da beshinchi `Menyu` bo‘limi bor. `MenuScreen.kt` da ixcham mavzu tanlovi, sakkiz til uchun dialog va `Ilova haqida` oynasi joylashgan. `AppThemeMode.kt` tanlovni `appearance/theme` prefida saqlaydi. Standart `Tizim` Android mavzusiga ergashadi, `Oq` va `Qora` esa ilova mavzusini darhol qo‘llaydi. Kunduz va tun manzaralari Compose Canvas’da chiziladi.

- [7 — Ixcham namunalar](designs/menu-7-compact.png). Tizim/Oq/Qora uchun uchta kichik keng namuna bir qatorda. Shu joylashuv tanlangan.
- [8 — Bitta katta namuna](designs/menu-8-preview.png). Mavzu preview paneli va pastida segmented tanlov.
- [9 — Qatorli tanlov](designs/menu-9-rows.png). Har rejim alohida keng qatorda kichik preview bilan.
- [5 — Oldingi tayanch maket](designs/menu-5-theme-previews.png). Uchta balandroq mavzu preview’si, til va About qatorlari.

2026-11-21 kuni oldingi dizayn tahlili asosida uchta maket tayyorlandi. Foydalanuvchi mavjud ko‘k-oltin palitra va glass navigatsiya bilan Home’dagi Sunset progressni hamda Menyu uchun kunduz va tun namunalarini tanladi.

- [Asosiy ekran](designs/home-day-night.png). Oq va qora tema, Sunset progress, oltin bilan ajratilgan joriy namoz va eslatma belgilarining taklif etilgan joylashuvi.
- [Menyu va mavzu](designs/menu-day-night.png). «Tizim / Oq / Qora» uchun kunduz va tun manzaralari, til, eslatmalar va ilova haqida qatorlari.
- [Qibla va Ramazon](designs/qibla-ramadan-concept.png). Ka’ba belgili kompas va saharlik, iftor hamda qolgan vaqt uchun Ramazon konsepti.

Maketdagi namoz vaqtlari, progress va sanoq vizual namunalardir. Eslatmalar, Hijriy sana va Ramazon funksiyalari hozircha konsept.

Maketlar konsept rasmlaridir. Imagegen’dagi matn, tanlov holati yoki ayrim masofalar implementatsiyadagi qat’iy talab sifatida qabul qilinmasin. Besh bo‘limli nav uchun barcha sakkiz tilda uzun matn va katta font scale holatini hisobga olish kerak. Mavjud press/drag/filled-outline animatsiyalar saqlanishi talab etilgan.

## Tasbix maketlari

Tasbix uchun oq va qora temada uchta maket tayyorlandi. Ularda keng «Zikr +1» tugmasi, «33 / 99 / Erkin» tanlovi, «−1» va «Qayta boshlash» ko‘rsatilgan. «Subhanalloh» va 18/33 sanoq namuna sifatida ishlatilgan.

- [1 — Oltin halqa](designs/tasbix-gold-ring.png). Katta sanoq atrofida uzluksiz progress halqasi.
- [2 — Raqamli hisoblagich](designs/tasbix-digital-counter.png). Raqamlar yumaloq kartada, progress gorizontal chiziqda.
- [3 — Tasbeh donalari](designs/tasbix-bead-counter.png). Sanoq atrofidagi donalar ketma-ket oltin rangga o‘tadi. Maketdagi donalar soni tasviriy namuna.

Foydalanuvchi uchala maketdagi alohida katta «Zikr +1» tugmasi va bosish joyini noqulay deb topdi. [Bir qo‘lda sanash maketi](designs/tasbix-one-handed.png) oq va qora temada tayyorlandi. Katta sanoq va progress pastdagi keng kartada. Karta bo‘ylab bosish sanoqni oshiradi. «−1» va «Qayta boshlash» kartadan yuqorida. Keyin foydalanuvchi amaldagi joylashuvni saqlashni tanladi.

Foydalanuvchi amaldagi Tasbix joylashuvini afzal ko‘rdi. [Yangilangan maket](designs/tasbix-current-refinement.png) katta sanoqni tepada, bosiladigan ko‘pburchakni pastda saqlaydi. Uning tepasida bir xil uslubdagi «Tarix», «−1» va «Nollash» ikonkalari bor. Shu joylashuv ilovaga qo‘llandi. Qisqa bosishda ko‘pburchak doiraga yetib, silliq qaytadi. Uzoq bosishda doira barmoq qo‘yib yuborilguncha qoladi. Har yakunlangan bosish sanoqni bir marta oshiradi va qurilma sozlamalari ruxsat bersa yengil vibratsiya beradi. «−1» sanoqni bittaga kamaytiradi. Nollash tasdiqlanganda yakunlangan sanoq va vaqt DataStore tarixiga yoziladi. Oxirgi 20 ta yakunlangan sanoq saqlanadi. Eski sanoq uchun avvalgi DataStore kaliti ishlatiladi.

Debug APK va 23 ta unit test muvaffaqiyatli yakunlandi. Samsung SM_S916N’da alohida test DataStore bilan avvalgi sanoqni o‘qish, qisqa va uzoq bosishda bitta qo‘shish, −1, nollashni bekor qilish va tasdiqlash, nolga tushganda −1 bloklanishi hamda tarixda to‘g‘ri qiymat chiqishi sinovdan o‘tdi. Morf animatsiyasi kadrma-kadr o‘lchanmagan.

Tasbixning keyingi sayqalida Tarix, −1 va Nollash qatori biroz yuqoriga surildi. Shakl markazidagi yozuvga tasbeh belgisi qo‘yildi. Ekran o‘quvchisi uchun mahalliy «Zikr» nomi saqlandi. Yon va pastdagi bo‘sh maydonlar sanoqni oshiradi, amallar qatori mustaqil ishlaydi. Sanoq bir xil enli raqamlar bilan terildi, yordamchi matnlar ilova tipografiyasiga moslandi. Oshganda raqamlar yuqoriga, kamayganda pastga aylanadi. Tasdiqlangan nollashda razryadlar orqaga aylanib nolga keladi.

Debug build, 26 ta unit test va Samsung SM_S916N’da ikkita Tasbix instrumentatsiya testi o‘tdi. Shakl yonidagi bosish, tasdiqlash va tarix, shuningdek 124 dan 0 ga qaytishdagi oraliq kadr tekshirildi.

Tasbix raqamlari uchun animatsiya maydoni ekran eniga kengaytirildi va yuqori-pastki chetlarda yumshoq so‘nish qo‘shildi. Tasdiqlangan nollash 1050 ms davom etadi. Oddiy plus va minus 200 ms. Debug build va 26 ta unit test o‘tdi. Yangilangan APK Samsung SM_S916N’ga o‘rnatildi va ikkita Tasbix testi o‘tdi. 124 dan 0 ga qaytishda o‘rta va kechgi kadrlarning chetlari tekshirildi.

Nollashda chapdagi raqamlar pastga sirg‘alib so‘nadi, birlik razryadi aylanib markazda 0 bo‘lib to‘xtaydi. Davomiylik 1050 ms. Debug build, 26 ta unit test va Samsung SM_S916N’da ikkita Tasbix testi o‘tdi. 124 → 0 kadrlarida chapdagi raqamlarning pastga siljishi va so‘nishi hamda yakuniy nolning markazda turishi tekshirildi.

Nollash juda tez nolga o‘tgandek ko‘ringani uchun animatsiya 1550 ms ga uzaytirildi. Avval hamma razryad orqaga aylanadi. Chap raqamlar animatsiyaning 58 foizidan keyin pastga sirg‘alib so‘na boshlaydi va birlik noli markazga siljiydi. Debug build, 26 ta unit test va Samsung SM_S916N’da ikkita Tasbix testi o‘tdi. 124 → 0 da dastlabki, o‘rta, so‘nish va yakuniy kadrlar solishtirildi.

Nollanish animatsiyasini ko‘rish uchun debug versiyada saqlangan sanoq bo‘lmasa vaqtincha 1234 ko‘rsatiladi. Avvaldan saqlangan qiymat ustun. Tasdiqlangan nollash DataStore’ga 0 yozadi. Release uchun boshlang‘ich qiymat 0. Debug build va unit testlar o‘tdi. Samsung SM_S916N’da bo‘sh test DataStore uchun 1234, saqlangan qiymatning ustunligi va nollashdan keyin 0 yozilishi tasdiqlandi.

Debug versiyada katta Tasbix tugmasini uzoq bosish sinov uchun joriy sanoqni 1234 ga qo‘yadi. Bu amal tarixga yozuv qo‘shmaydi. Qisqa bosish sanoqni bittaga oshiradi. Release versiyada sinov amali faol emas. Debug build va unit testlar o‘tdi. Samsung SM_S916N’da uzoq bosish bilan 1234 ga o‘tish, keyingi qisqa bosishda 1235 chiqishi va tarix saqlanishi tekshirildi.

1234 → 0 nollanish videosida bir nechta yakuniy nol yonma-yon ko‘ringani aniqlandi. Endi chapdagi yakuniy nollar razryadga kirayotganda pastga tushib so‘nadi. Birlik noli markazda qoladi. Debug build va unit testlar o‘tdi. Samsung SM_S916N’da ikkita Tasbix testi o‘tdi, jumladan 1234 → 0 animatsiyasining yakuniga yaqin kadrda chap nollar qolmasligi tekshirildi.

Sinov uchun 1234 boshlang‘ich qiymati va uzoq bosish orqali 1234 qo‘yish amali olib tashlandi. Yangi sanoq 0 dan boshlanadi. Mavjud sanoq va tarix saqlanadi. 1234 → 0 faqat animatsiya regressiya testidagi namuna. Nollanish animatsiyasi saqlandi. Debug build va unit testlar o‘tdi. Samsung SM_S916N’ga APK o‘rnatildi. Telefonda boshqa ilova faol bo‘lgani uchun yakuniy instrumentatsiya testi o‘tkazilmadi.

Tasbix tugmasida soya ko‘pburchak va doira konturiga ergashadi. 16 dp yoyilish va 8 dp pastga siljish bor. Soya sanoqqa bog‘liq emas. Bosish animatsiyasi tugma chetida mayin oltin yaltirash beradi va qo‘yib yuborilganda so‘nadi. Debug build va unit testlar o‘tdi. Samsung SM_S916N’dagi birinchi sinov tugma foni oltin yaltirashni yopayotganini ko‘rsatdi. Chizish tartibi tuzatildi. Yangilangan APK o‘rnatildi va oq hamda qora mavzuda soyaning pastga yo‘nalishi, bosilgandagi oltin yaltirash, qo‘yib yuborilgandagi so‘nish va sanoq tekshirildi. Ikkita Tasbix instrumentatsiya testi o‘tdi.

Oq mavzuda bosilgandagi oltin yaltirashning eng yuqori opacity qiymati 0.48 dan 0.62 ga ko‘tarildi. Qora mavzuda 0.48 saqlandi. Debug build va unit testlar o‘tdi. Samsung SM_S916N’da oq va qora mavzuda soya, bosilgandagi yaltirash va qo‘yib yuborgandagi so‘nish qayta tekshirildi. Soyani yaqin ingichka va uzoq yumshoq qatlamlardan qilish hamda bosishda ularni ixchamlashtirish taklif qilindi.

Tasbix soyasining ikki qatlami qo‘llandi. Yaqin soya 6 dp, keng soya 18 dp yoyiladi. Bosilganda ikkalasi konturga yaqinlashadi, keng qatlam yengilroq bo‘ladi. Oltin yaltirashning oq va qora mavzudagi sozlamalari saqlandi. Sanoq maydoni balandligi 24 dp kengaytirildi. Raqamlar tepa va pastda yumshoq so‘nadi hamda chizish maydonidan to‘liq chiqib ketadi. Debug build, unit testlar va Samsung SM_S916N’da uchta Tasbix testi o‘tdi. Oq va qora mavzuda soya ixchamlashishi, oltin yaltirash va raqamlarning ikki yo‘nalishdagi oraliq kadrlari tekshirildi.

Tasbixda +1 va −1 raqam aylanishi oxirgi ikki bosish oralig‘iga mos ravishda 64–340 ms davom etadi. Birinchi bosish va uzoq pauzadan keyingi bosish 340 ms. Nollash avvalgi animatsiyani ishlatadi. Sanoqning tepa va pastki so‘nish maydoniga yana 24 dp qo‘shildi, gradient chuqurligi 30 dp dan 42 dp ga oshirildi. Debug build, 29 ta unit test va Samsung SM_S916N’da uchta Tasbix testi o‘tdi. Ketma-ket oltita +1 va oltita −1 saqlanishi hamda ikkala mavzuda yuqoriga va pastga harakat kadrlari tekshirildi.

Tasbixning tez aylanishida joriy va keyingi raqam bitta razryadda birga yorqin turmasligi uchun ularning shaffofligi navbat bilan pasayadi. Tepa-pastki gradient saqlandi. +1 va −1 animatsiyalari 80–460 ms oralig‘ida, yakka bosish 460 ms. Sanoq ostida doimiy markazlangan «Zikrni boshlang» yoki «Zikr davom etmoqda» yozuvi chiqadi. Sakkiz til resursi yangilandi. Debug build, unit testlar va Samsung SM_S916N’da uchta Tasbix testi o‘tdi. Tez +1/−1, oq va qora mavzudagi raqam kadrlari hamda ikkala yozuv holati tekshirildi.

### Tasbix dialoglari maketlari

«Zikr tarixi» va «Hisobni nollash» dialoglari uchun ImageGen orqali oq va qora mavzuda uchta maket tayyorlandi.

- [1 — Ixcham](designs/tasbix-dialogs-1-compact.png). Tarix bitta ixcham ro‘yxatda, joriy sanoq bir qatorda.
- [2 — Kartali](designs/tasbix-dialogs-2-cards.png). Tarix kartalarda, joriy sanoq kattaroq panelda.
- [3 — Keng tugmalar](designs/tasbix-dialogs-3-stacked.png). Tarix vaqt chizig‘ida, nollash tugmalari vertikal joylashgan.

Yana uchta maket oq va qora mavzuda tayyorlandi.

- [4 — 143 → 0](designs/tasbix-dialogs-4-reset-preview.png). Tarix sana, vaqt va sanoq bilan tartiblangan. Nollashda natija oldindan ko‘rsatiladi.
- [5 — Bosh barmoqqa yaqin](designs/tasbix-dialogs-5-bottom-sheet.png). Tarix pastdan ochiladi, nollash tasdig‘i pastda keng tugmalar bilan chiqadi.
- [6 — Sokina](designs/tasbix-dialogs-6-quiet.png). Yengil ajratkichli tarix va ixcham nollash dialogi.

Foydalanuvchi Tarix uchun 3-maketdagi vaqt chizig‘i bilan pastdan ochiladigan sheetni, Nollash uchun 1-maketdagi ixcham dialogni tanladi. Tarixda uzun ro‘yxat LazyColumn ichida aylanadi, «Yopish» tugmasi pastda ko‘rinib turadi. Mavjud saqlash chegarasi 20 yozuv. Nollash joriy sanoqni ko‘rsatadi, bekor qilish va tasdiqlash tugmalari ajratilgan. Sanoq tarixga faqat tasdiqdan so‘ng qo‘shiladi. «Joriy sanoq» yorlig‘i sakkiz tilda bor. Debug build va unit testlar o‘tdi. Samsung SM_S916N’ga yangilanish o‘rnatildi. Boshqa ilova faol bo‘lgani uchun 100 yozuv bilan varaqlash va dialoglarning telefon sinovi hali bajarilmadi.

[Tasdiqlangan oylar bo‘yicha tarix maketi](designs/tasbix-history-by-month.png) oq va qora mavzuda qo‘llandi. Eng yangi yozuvli oy ochiq turadi. Boshqa oy tanlanganda ro‘yxat va oy belgisi animatsiya bilan o‘zgaradi. Oy qatorida yozuvlar soni, ochiq bo‘limda kun, vaqt va zikr soni chiqadi. «Sana tanlash» orqali faqat yozuv bor kun tanlanadi va ro‘yxat o‘sha kunga o‘tadi. «Yopish» tugmasi pastda turadi. Tarixning 20 yozuvlik chegarasi olib tashlandi. Mavjud DataStore fayli, kaliti va yozuvlar formati saqlandi.

Debug APK, test APK va 36 ta unit test o‘tdi. `lintRelease` 0 xato va avvalgi 4 ta ogohlantirish bilan yakunlandi. Samsung SM-S916N’da 5 ta Tasbix testi, jumladan oq va qora mavzuda boshqa oyni ochish va sana tanlash, hamda 100 yozuvda «Yopish» tugmasining ko‘rinib turishi tekshirildi. Qurilmaning Tasbix saqlov fayli xeshi yakuniy APK o‘rnatilishidan oldin, keyin va sinovdan so‘ng bir xil bo‘ldi. Eski formatdagi 20 ta namuna yozuvi yangi nollashdan keyin ham saqlanib, testda qayta ochildi.

Tasbixdagi «Zikrni boshlang» va «Zikr davom etmoqda» yozuvlari sanoq bilan bitta vertikal tartibda joylashadi. Amallar qatoridan oldin alohida oraliq bor. Katta sanash tugmasi qolgan balandlikka mos o‘lchanadi. Raqamlarning yuqori va pastda so‘nish maydoni saqlandi. Debug APK, test APK va 36 ta unit test o‘tdi. `lintRelease` 0 xato va avvalgi 4 ta ogohlantirish bilan yakunlandi. Samsung SM-S916N’da 5 ta Tasbix testi, jumladan oq va qora mavzuda yozuvning sanoq ostida va amallardan ajralib turishi tekshirildi. Qurilmadagi mavjud sanoq va tarix fayli sinovdan oldin va keyin bir xil bo‘ldi.

Tasbix uchun [Sanoq rejimi](designs/tasbix-count-modes.png) va [Sunset konturining 3-varianti](designs/tasbix-sunset-button.png) tanlandi. Sanoq tepasidagi ixcham tugma «33 marta», «99 marta», «Erkin sanoq» yoki «Boshqa son» tanlovini pastdan ochadi. Tanlov saqlanadi, joriy sanoq va tarix qoladi. Standart rejim Erkin. Maqsadli rejimda sanoq maqsaddan keyin ham davom etadi va kontur to‘liq to‘lgan holatda qoladi. Maqsadga birinchi yetish bitta alohida haptik signal beradi. Nollash keyingi sanoq uchun signalni tiklaydi, tanlangan sonni saqlaydi.

Sunset progressini katta tugma konturi chizadigan `MorphPolygonShape` bilan bir xil shakl belgilaydi. Bosib turganda ikkalasi birga dumaloqlashadi. Oltin press yaltirashi maqsadli rejimda kontur chizig‘ining ichkarisida, pastki qismda. Home va Tasbix Sunset ranglari va yaltirash fazasi yordamchisidan birga foydalanadi. «Zikrni boshlang» va «Zikrni davom ettiring» yozuvlari kirishda va nollashdan keyin 5 soniya ko‘rinib so‘nadi, joyi saqlanadi.

Debug APK, test APK va 37 ta unit test o‘tdi. `lintRelease` 0 xato va avvalgi 4 ta ogohlantirish bilan yakunlandi. Samsung SM-S916N’da yakuniy APK bilan 6 ta Tasbix testi o‘tdi. Oq va qora mavzuda Sunset chizig‘ining bo‘sh va bosilgan kadrlari, 33, 99, Erkin va 54 lik boshqa son, nolni rad etish va yordamchi yozuvning so‘nishi tekshirildi. Test oldi va keyingi haqiqiy sanoq va tarix fayllari xeshi mos keldi. Maqsad chegarasidagi bitta signal mantiqi va rejimning qayta ochilishda saqlanishi unit testda tekshirildi.

PR #17 dagi vizual sayqalda Sunset chizig‘i 7 dp dan 9 dp ga qalinlashdi. Tashqi chiziq tugma chetiga tutashadi. Bosilgandagi oltin nur pastki ichki qirra bo‘ylab tarqaladi, tashqi soyaning yoyilishi bosilganda qisqaradi. Samsung SM-S916N’da 6 ta Tasbix testi o‘tdi. Oq va qora mavzudagi bosilgan kadrlar ko‘rildi, mavjud sanoq va tarix fayli saqlandi. Build, 37 ta unit test va 0 xatoli `lintRelease` o‘tdi.

Sanoq maqsadi tanlanganda bosishdagi oltin nur pastki ichki qirrada kuchaytirildi. Nur gradienti yuqoriga qarab so‘nadi. Samsung SM-S916N’dagi oldingi va yangi oq hamda qora kadrlar solishtirildi. Ikkala mavzuda ham qirradagi nur kuchaygani ko‘rindi. 6 ta qurilma testi, 37 ta unit test va `lintRelease` o‘tdi.

Bosish animatsiyasi uchun [6-variant](designs/tasbix-bead-glow.png) tanlandi. Katta tugmadagi tasbeh donalari ketma-ket yaltiraydi. Tez bosishda nur donalar bo‘ylab yurishni yakunlab so‘nadi. Sanoqning Sunset progressi qirrada turadi. Qo‘shimcha Sunset effekti uchun joylashuv maketlari ko‘rib chiqilmoqda.

Samsung SM-S916N’da 6 ta Tasbix testi o‘tdi. Oq va qora mavzuda maqsadli hamda Erkin rejimdagi donalar yaltirashi, Sunset konturi va bosishdan keyingi tiklanish tekshirildi. Mavjud sanoq va tarix fayli saqlandi. Debug build, 37 ta unit test va `lintRelease` o‘tdi.

Sunset uchun [progress uchi varianti](designs/tasbix-sunset-tip.png) tanlandi. Tugma bosilganda progress uchidagi qisqa oq-oltin chaqnash chiziq ichida ko‘rinib, taxminan 300 ms da so‘nadi. Tez bosishlarda nur joriy yorqinlikdan yangilanadi. [Qo‘shimcha nur maketlari](designs/tasbix-sunset-press-options.png) yuqori chapdan boshlab progress konturi, tugma tagi, barcha tomon va barmoq tekkan tomondagi qisqa yoyni ko‘rsatadi.

Samsung’da `TasbexScreenTest` sinfidagi 6 ta sinov o‘tdi. Oq va qora mavzuda progress uchi bosish boshida yorishishi va bosib turilganda so‘nishi tekshirildi. Telefonda sanoq va tarix fayli saqlandi. Debug APK, 37 ta unit test va `lintRelease` muvaffaqiyatli yakunlandi (0 xato, 4 ogohlantirish).

Tashqi nur uchun avval 4-variant tanlandi. Barmoq tekkan tomonga eng yaqin qirrada qisqa Sunset yoyi paydo bo‘ladi, tugmaning shakliga ergashadi va mayin so‘nadi. Markazga bosilganda nur pastki qirrada chiqadi. Erkin rejimda ham qirra yaltiraydi. Progress uchidagi chaqnash shu bosish animatsiyasidan foydalanadi. Keyin 1-variantni, ya’ni to‘lgan progress konturi bo‘ylab nurni, taqqoslash uchun sinash rejalashtirilgan.

Samsung SM-S916N’da 6 ta Tasbix sinovi o‘tdi. Oq va qora mavzuda chap hamda o‘ng bosishlar mos qirrani yoritishi, ushlab turilganda nur so‘nishi va progress uchidagi chaqnash ishlashi kadrlar orqali tekshirildi. Haqiqiy sanoq va tarix fayli saqlandi. Debug va test APK’lari yig‘ildi, 37 ta unit test hamda `lintRelease` o‘tdi (0 xato, 4 ogohlantirish).

4-variant takomillashtirildi. Bosilgan tomondagi Sunset yoyi kengaydi, qirra ortidagi iliq soya 38 dp gacha yoyilib yumshoq so‘nadi. Nur bosib turilganda yonadi, qo‘yib yuborilganda yoki bosish bekor qilinganda so‘nadi. Tasbeh donalaridagi nur to‘lqini 650 ms davom etadi va tez bosishlarda boshlanib bo‘lgan to‘lqin oxirigacha yuradi. Progress uchiga oq yadro, oltin atrof va qisqa yorug‘ iz qo‘shildi. Barmoq qo‘yib yuborilganda yorug‘ uch yangi sanoqqa siljiydi.

Samsung SM-S916N’da takroriy sinovda 6 ta Tasbix testi o‘tdi. Oq va qora mavzuda chap va o‘ng qirra 800 ms bosib turilganda yoniq qolgani, bosish tugagach so‘ngani, donalar yaltirashi 448 ms da ko‘ringani va progress uchidagi oq nuqta ajralishi kadrlar bo‘yicha tasdiqlandi. Haqiqiy sanoq va tarix fayli xeshi mos keldi. Debug va test APK’lari, 37 ta unit test va `lintRelease` o‘tdi (0 xato, avvalgi 4 ogohlantirish).

1- va 4-variantlar Samsung’da bir xil 24/33 sanoqda oq va qora mavzuda solishtirilgach, foydalanuvchi 4-variantni tanladi. Oq mavzuda qirra nuri va progress uchida to‘qroq Sunset aksenti ishlatiladi. Katta tugma bosib sudralganda nur barmoq yo‘nalishiga qarab qirra bo‘ylab eng qisqa yo‘ldan silliq siljiydi. Barmoq markazdan o‘tganda oxirgi yo‘nalish saqlanadi. Oddiy bosish bir marta sanaydi. Sudrash tugaganda nur so‘nadi va sanoq o‘zgarmaydi. [Taqqoslash sinovi PR #18](https://github.com/JurabekPM/Muslim_App/pull/18).

Samsung SM-S916N’da 6 ta Tasbix testi o‘tdi. Oq va qora mavzuda bitta ushlab turilgan barmoq bilan chapdan past orqali o‘ngga sudrash, chap va o‘ng qirraning navbat bilan yorishishi hamda barmoq qo‘yib yuborilgandan keyingi so‘nish kadrlar bo‘yicha tekshirildi. Sudrashdan keyingi sanoq va oddiy bosishdagi bitta qo‘shish tasdiqlandi. Qurilmadagi asl sanoq va tarix fayli xeshi mos keldi. Debug va test APK’lari, 37 ta unit test va `lintRelease` o‘tdi (0 xato, avvalgi 4 ogohlantirish).

Tasbixda «Ovoz va tebranish» sozlamasi sanoq rejimining o‘ng tomonida. Bosish va yakun uchun ovoz hamda tebranish alohida yoqiladi yoki o‘chiriladi. Ovozlar dastlab o‘chiq va telefon ovozsiz yoki faqat tebranish rejimida chalinmaydi. Tebranishlar dastlab yoqilgan va tizim sozlamasiga amal qiladi. Yakunda bir martalik 165 ms tebranish, qisqa ikki notali ovoz hamda sanoq ostida «33 ta zikr bajarildi» kabi 2,3 soniyalik xabar bor. Sozlamalar avvalgi DataStore faylida alohida kalitlarda saqlanadi. Matnlar sakkiz tilda.

Samsung SM-S916N’da 7 ta Tasbix sinovi o‘tdi. Oq va qora mavzuda to‘rtta sozlama, 33 ga yetishdagi so‘nuvchi xabar va keyingi bosishda qayta chiqmasligi tekshirildi. Samsung jurnali ikkita qisqa ovozning boshlanganini va yakundagi 165 ms tebranish effektini qayd etdi. Asl sanoq va tarix fayli xeshi mos keldi.

Debug va test APK’lari yig‘ildi, 38 ta unit test hamda `lintRelease` o‘tdi (0 xato, avvalgi 4 ogohlantirish). Unit test alohida sozlamalar parallel yozilganda, sanoq nollanganda va DataStore qayta ochilganda saqlanishini tekshirdi.

## Muhim kod yo‘llari

Asosiy prefiks `app/src/main/java/uz/turgunboyevjurabek/muslimapp/`.

- `MainActivity.kt` va `feature/presentation/navigation/MuslimApp.kt` kirish va umumiy scaffold.
- `feature/presentation/navigation/AppRoute.kt` barqaror navigatsiya yo‘llari.
- `feature/presentation/ui/components/MyTopBar.kt`, `MyBottomNavigationBar.kt` umumiy glass elementlar.
- `feature/presentation/ui/components/FeaturedPrayerCard.kt`, `PrayerTimeline.kt` Home kartasi va vaqt chizig‘i.
- `feature/presentation/ui/screens/RegionSelectionScreen.kt` hudud tanlash. `MenuScreen.kt` mavzu, til dialogi va ilova haqida oynasi.
- `feature/domain/model/Regions.kt`, `RegionHierarchy.kt`, `RegionNames.kt`, `RegionSearchIndex.kt`, `RegionAddressMatcher.kt` hudud katalogi va mosliklar.
- `feature/presentation/ui/components/LocalizedScheduleText.kt`, `ScheduleRegion.kt` tarjima qilingan jadval matnlari.
- `feature/presentation/state/PrayerScheduleViewModel.kt` jadvalni ekran bilan bog‘laydi.
- `feature/data/repository/CachedPrayerScheduleRepository.kt` va `ScheduleCache.kt` kesh, API so‘rovi va saqlash qoidalari.
- `feature/data/location` sensorlar va GPS.
- `app/src/test` mavjud JUnit testlar.

## Rivojlantirish yo‘li

[Arxitektura auditi bo‘yicha vaqtinchalik reja](ROADMAP.md) faqat 2026-11-21 kungi tavsiyalar uchun PR’lar tartibini belgilaydi. Avval Android CI, so‘ng kesh, domen modellari, Tasbix va hudud sozlamalari, kutubxonalar hamda Play Store tayyorgarligi. PR’lar masterga tasdiqdan keyin qo‘shiladi. 1-bosqichda GitHub Actions masterga ochilgan PR va masterga push bo‘lganda debug build hamda unit testlarni ishga tushiradi. Mahalliy debug build va 30 ta unit test o‘tdi. GitHub Actions tekshiruvi o‘tdi va PR #2 masterga qo‘shildi.

2-bosqichda kunlik, haftalik va oylik jadvallar DataStore qayta ochilgach yangi repository orqali internetsiz o‘qilishi sinovdan o‘tdi. Mos davr bo‘lmasa so‘nggi jadval ko‘rsatiladi. Qo‘lda yangilashdagi HTTP 502 va tarmoq xatolarida saqlangan jadval qoladi. Mahalliy debug build va 30 ta unit test o‘tdi. Samsung’da shu bosqich uchun amaliy sinov o‘tkazilmagan. PR #3 masterga qo‘shildi va Android Studio nusxasi yangilandi.

Namoz jadvali uchun API DTO’lari `feature/data/network` ichida, v1 kesh DTO’lari hamda ularning xaritalashi `feature/data/local/ScheduleCacheFormat.kt` ichida. Repository Gson’dan mustaqil Kotlin modellarini qaytaradi. Kunlik, haftalik va oylik yozuvlar bir xil DataStore fayli, JSON maydonlari va hudud kalitlaridan foydalanadi. Debug build va 31 ta unit test o‘tdi. Testlar API xaritalashini, eski JSON’dan o‘qishni va shu formatda qayta yozishni qamrab oldi. Samsung SM_S916N’da yangilashdan oldin olingan haqiqiy kesh nusxasidan kunlik, 7 kunlik va oylik jadvallarning barcha namoz vaqtlari tarmoq so‘rovisiz o‘qildi. PR #4 masterga qo‘shildi va Android Studio nusxasi yangilandi.

Qibla uchun sensorlar va magnit og‘ish hisobini `QiblaSensors` boshqaradi. Ekran yo‘nalish, aniqlik va tasdiq uchun ixcham ViewModel holatini oladi. Route sensorlarni ekran faol bo‘lganda ishga tushiradi va chiqilganda to‘xtatadi. Hudud tanlashdagi Android ruxsati va GPS so‘rovi `RegionSelectionRoute` ichida. Ekran izlash, natija yoki xato holatini ko‘rsatadi. Qo‘lda tanlash GPS so‘rovini bekor qiladi.

Qibla/GPS o‘zgarishida debug build va 32 ta unit test o‘tdi. Samsung SM_S916N’da Qibla animatsiyasi instrumentatsiya testi o‘tdi. Jonli sinovda Qibla yo‘nalishi yuklandi, 7 kunlik jadvalga o‘tilganda kompas yopildi va qaytilganda yana ishga tushdi. Android sensor jurnali magnetometr hamda aylanish sensori har safar ro‘yxatga olingani va chiqishda bo‘shatilganini ko‘rsatdi. «Hozirgi joylashuvim» hududni tanladi va qayta ochilganda GPS belgisi chiqdi. Aniq yo‘nalishga qo‘lda burib, telefonning haqiqiy azimutini alohida o‘lchash o‘tkazilmadi.

PR #5 masterga qo‘shildi va Android Studio nusxasi yangilandi. 4-bosqichda Tasbix sanoqi, kamaytirish, nollash va tarix `TasbihRepository` orqali boshqariladi. DataStore fayli `counter`, `counter` va `dhikr_history` kalitlari hamda tarixning `timestamp:count` formati saqlangan. Nollash ikkala qiymatni bitta saqlash operatsiyasida yangilaydi. Amaldagi tarix chegarasi 20 yozuv. Hudud sozlamalarini ajratish roadmap’da keyingi vazifa.

Tasbix repository o‘zgarishida debug build va 34 ta unit test o‘tdi. Unit testlar eski formatni qayta ochish, parallel nollashda bitta yozuv qo‘shilishi, 20 yozuv chegarasi va tez bosishlarni qamrab oldi. Samsung SM_S916N’da 4 ta instrumentatsiya testi o‘tdi. Ularda nollash dialogi, oq/qora mavzudagi animatsiyalar, tarix va 100 ta namunaviy yozuvni varaqlash tekshirildi. Haqiqiy sanoq va tarix yangilashdan oldin va keyin ekranda solishtirildi, asl DataStore fayli o‘zgarmadi.

PR #6 masterga qo‘shildi va Android Studio nusxasi yangilandi. Hudud tanlovi va GPS belgisi uchun saqlash `RegionSelectionRepository` orqali boshqariladi. DataStore fayli `region`, `select_region` va `select_region_from_gps` kalitlari saqlangan. Eski nomlar kanonik hududga avvalgidek moslanadi. Mahalliy debug build va 36 ta unit test o‘tdi. Testlar eski tanlov va GPS belgisini qayta ochish, qo‘lda tanlanganda belgini o‘chirish va yangi GPS tanlovini saqlashni qamrab oldi.

Samsung SM_S916N’da haqiqiy hudud tanlovi va «Hozirgi joylashuv» belgisi yangilanishdan oldin hamda APK o‘rnatilib ilova qayta ochilgandan keyin ekranda solishtirildi. Ikkalasi mos keldi. Asl DataStore fayli o‘zgarmadi. Shu o‘zgarish bilan 4-bosqich yakunlandi.

PR #7 masterga qo‘shildi va Android Studio nusxasi yangilandi. 5-bosqichda Compose BOM 2026.11.01, Kotlin va Compose compiler 2.4.21 hamda Lifecycle 2.11.1 tanlandi. Compose 1.13.0 talab qilgan Android SDK 37.1 build va CI’da ishlatiladi. Rangli soya Compose’ning Android `nativePaint` API’siga o‘tdi.

Yangilangan Gradle build Kotlin Gradle plugin va Compose compiler 2.4.21 ni tanlagani tasdiqlandi. Debug APK, AndroidTest APK va 36 ta unit test o‘tdi. Samsung SM_S916N’da oq va qora mavzuda Asosiy va 7 kunlik ekranlar, glass AppBar/BottomNav, ro‘yxatni varaqlash va karta soyasi ko‘rildi. Tasbix hamda Qiblaning 5 ta instrumentatsiya testi o‘tdi. Telefonning oldingi mavzusi tiklandi.

PR #8 masterga qo‘shildi va Android Studio nusxasi yangilandi. 2026-11-21 kuni Retrofit va converter-gson 3.0.0, Hilt plagini, Android kutubxonasi va protsessori 2.60.1, Haze va haze-glass 2.1.0 Maven Central’dagi eng so‘nggi barqaror nashrlar ekani tasdiqlandi. Shu uch kutubxonaning amaldagi versiyalari PR #8 dagi Samsung sinovida ishlatilgan. Birlashtirilgan master’da debug build va 36 ta unit test o‘tdi. Kutubxona sozlamalariga o‘zgartirish talab qilinmadi. 5-bosqich yakunlandi.

6-bosqichda Google Play telefon ilovalari uchun talab qilgan Android 16 (API 36) `targetSdk` sifatida tanlandi. `compileSdk` 37.1, `minSdk` 24. Release AAPT tekshiruvida yettita JPEG rasmining kengaytmasi .png ekani aniqlandi. Fayllar o‘sha resurs nomlari bilan .jpg qilindi. GitHub Actions APK’lar, release AAB va unit testlarni tekshiradi.

Release APK, release AAB, release lint va 36 ta unit test o‘tdi. AAB bundletool orqali tekshirildi, 16 KB zip alignment va to‘rtta 64-bit ELF kutubxonasida 16 KB LOAD alignment tasdiqlandi. Samsung SM_S916N Android 17 (API 37) va 4 KB sahifada mahalliy sinov imzosi qo‘yilgan non-debuggable release APK ishga tushdi. Asosiy, 7 va 30 kunlik ekranlar, AppBar/BottomNav insets, Qibla yo‘nalishi, Android orqaga ishorasi, mavjud joylashuv ruxsatlari, GPS orqali hudud tanlash va Tasbix tarixi tekshirildi. 16 KB qurilmada ishga tushirish alohida tekshiriladi.

PR #9 masterga qo‘shildi va Android Studio nusxasi fast-forward qilindi. 6-bosqich uchun [maxfiylik siyosati](PRIVACY_POLICY.md) va [Data safety javoblari](PLAY_DATA_SAFETY.md) loyihalari tayyorlandi. Maxfiylik matni sakkiz tilda Android resurslariga qo‘shildi. Tashqi jadval xizmatiga hudud va davr yuboriladi. Android geokodlash, Location SDK uzatmalari va jadval xizmatining log siyosati tasdiqlangach Data safety javoblari yakunlanadi.

Android 16 x86_64 emulyatorda haqiqiy sahifa o‘lchami `16384` bayt edi. Sahifa moslik rejimi o‘chirildi va mahalliy sinov imzosi qo‘yilgan release APK o‘rnatilib, asosiy Activity sovuq ishga tushdi. APK’ning `zipalign -P 16` sinovi va AAB ichidagi ARM64 hamda x86_64 kutubxonalarining 16 KB ELF tekshiruvi o‘tdi. Debug va release build, release AAB hamda 36 ta unit test o‘tdi. Alohida `lintRelease` oldingi kodda oltita xatoni ko‘rsatdi. Ular API 26 chaqiruvlari va `app_name` tarjimasi bilan bog‘liq.

PR #10 masterga qo‘shildi va Android Studio nusxasi fast-forward qilindi. Kalendar loyihadagi Java vaqt API desugaring’idan foydalanadi va ortiqcha API 26 cheklovlari olib tashlandi. Qibla tebranishi uchun Android 7.0 va 7.1 ga mos chaqiruv qo‘shildi. «Muslim App» tarjima qilinmaydigan brend nomi sifatida belgilandi. `lintRelease` 0 ta xato va avvalgi 49 ta ogohlantirish bilan o‘tdi. Debug APK, release APK, AAB va 36 ta unit test muvaffaqiyatli yakunlandi.

PR #11 da «Menyu → Maxfiylik siyosati» bandi dialogga ulandi. Android 16 emulyatorda standart tarmoq o‘chiq holda `PrivacyPolicyTest` o‘tdi. Test dialog sarlavhasi, to‘liq matni va yopilishini tekshiradi.

PR #11 masterga qo‘shildi va Android Studio nusxasi fast-forward qilindi. AAB til bo‘yicha ajratilmaydi va ilova ichidagi sakkiz til birga paketlanadi. Ishlatilmayotgan resurslar va bir xil launcher ikonka nusxalari olib tashlandi. Launcher’ning mavjud shaffof logosi mavzuli ikonka qatlami sifatida ishlatiladi. Til va mavzu sozlamalari AndroidX KTX orqali avvalgi saqlash kalitlariga yoziladi.

`lintRelease` 0 ta xato ko‘rsatdi, ogohlantirishlar 49 tadan 4 taga tushdi. `OldTargetApi` ogohlantirishi bilan `targetSdk 36` joriy Google Play talabiga mos holda saqlandi. Qolgan uchta `PluralsCandidate` qisqa vaqt birliklariga tegishli. Ularning sakkiz tildagi yozilishi son bilan o‘zgarmaydi. Debug APK, release APK, AAB va 36 ta unit test o‘tdi. AAB ichidagi sakkiz til va 16 KB joylashuvi hamda APK ichidagi mavzuli ikonka qatlami tekshirildi.

PR #12 masterga qo‘shildi va Android Studio nusxasi yangilandi. GitHub Actions `master`ga ochilgan PR’larda va `master`ga push qilinganda APK/AAB buildlari hamda unit testlar bilan birga `:app:lintRelease`ni ham ishga tushiradi.

Play Store’ga hozircha nashr qilinmaydi. Yuborishdan oldin tasdiqlangan maxfiylik siyosatining ommaviy URL’i, Data safety javoblari, upload kaliti bilan imzolangan AAB, Play App Signing va hisob turiga tegishli sinov talablari qoladi. [Target API](https://developer.android.com/google/play/requirements/target-sdk) · [16 KB](https://developer.android.com/guide/practices/page-sizes) · [App signing](https://developer.android.com/studio/publish/app-signing) · [Maxfiylik va Data safety](https://support.google.com/googleplay/android-developer/answer/10144311).

## Build va qurilmada tekshirish

AppBar soyasining pastki o‘tishi 68 dp gacha kengaytirildi. Debug build va unit testlar o‘tdi. Yangilangan APK Samsung SM_S916N’da o‘rnatilib, oq temada 7 kunlik ro‘yxat AppBar ostidan surilganda o‘tish tekshirildi.

Qora AppBar va BottomNav ranglari yangilangach debug build va unit testlar o‘tdi. 2026-11-21 kuni yangilangan APK Samsung SM_S916N’ga o‘rnatildi va Asosiy ekran qora temada oldingi skrinshot bilan solishtirildi. Fon nuqtalarida AppBar `#383F47` dan `#182028` ga, BottomNav `#646E77` dan `#293640` ga o‘zgargani tasdiqlandi.

Menyu va Sunset yangilanishida debug build va unit testlar o‘tdi. Samsung’da oq va qora Menyu ko‘rinishlari, qora mavzuning ilova qayta ochilganda saqlanishi, Tizim tanlovining belgilanishi va saqlanishi, til dialogi hamda «Ilova haqida» oynasi tekshirildi. Foydalanuvchi qolgan telefon tekshiruvlarini o‘zi bajarishini aytdi.

Joriy versiyalarni Gradle fayllaridan tekshiring. Oxirgi holatda compileSdk 37.1, minSdk 24, targetSdk 36. Compose BOM 2026.11.01, Kotlin va Compose compiler 2.4.21, Lifecycle 2.11.1. Haze va haze-glass 2.1.0. Android Studio JBR bilan build ishlatilgan.

PowerShell namunasi, kompyuterdagi yo‘llar mavjudligini avval tekshiring.

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_HOME = "$env:LOCALAPPDATA/Android/Sdk"
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline --quiet --max-workers=3
```

Gradle va SDK keshi workspace tashqarisida. Sandbox muhiti sabab ularga kirish yoki ADB uchun eskalatsiya kerak bo‘lishi mumkin. `--offline` faqat dependency’lar mavjud bo‘lsa ishlaydi. APK `app/build/outputs/apk/debug/app-debug.apk` ichiga yig‘iladi.

Foydalanuvchi fizik Samsung SM_S916N’da tekshirishni afzal ko‘radi va oldin bunga ruxsat bergan. Wi-Fi ADB seriali o‘zgarishi mumkin. `adb devices -l` bilan tekshiring, boshqa ilovadagi ishiga xalal bermaslikka harakat qiling. Qulf yoki uzilgan qurilma bo‘lsa tekshirilmagan qismni aniq yozing.

Oxirgi kod ishida build va unit testlar o‘tgan. Samsung’da `Koknad` so‘rovi rus tilida `город Коканд`, o‘zbek kirillda `Қўқон шаҳри` topgan. Sinovdan keyin telefon o‘zbek lotin tiliga qaytarilgan. Avvalgi sessiyada sakkiz til menyusi, yangi besh tilda Home va oylik kalendar, ingliz tilining restartdan keyin saqlanishi, ruscha namoz va Qibla tekshirilgan. Bu eski tekshiruvlar keyingi o‘zgarishlarni avtomatik tasdiqlamaydi.

## Namoz eslatmalari

2026-12-11. Foydalanuvchi uchinchi maketni tanladi. «Menyu → Namoz eslatmalari» bo‘limi «Ilova tili» ostida joylashgan. Birinchi ochishda eslatmalar o‘chiq. Yoqilgach, tanlangan hudud jadvali bo‘yicha besh namozning har biri, 1,4 soniyalik mayin ovoz va ikki qisqa tebranish alohida boshqariladi. «Sinab ko‘rish» tanlangan signalni namoyish etadi. [Tasdiqlangan dizayn](designs/prayer-reminders-menu-v3.png) · [Samsung’dan surat](screenshots/prayer-reminders.png) · [Ovoz namunasi](designs/prayer-reminder-tone.wav)

Jadval telefonda saqlanadi. Hudud, sana yoki jadval o‘zgarganda ilova keyingi eslatmani qayta hisoblaydi. Aniq vaqt ruxsati o‘chiq bo‘lsa, taxminiy vaqt ishlatiladi va sozlamaga o‘tish tugmasi chiqadi. Telefon qayta yoqilganda ham reja tiklanadi.

Samsung SM-S916N’da ADB orqali oq mavzuda menyudan kirish va signalni sinash, qora mavzuda namozlar va signal tugmalari tekshirildi. Alohida sinov nusxasida aniq vaqt ruxsati bilan Asr uchun hodisa rejalandi. Ekran o‘chiqligida Android bildirishnomani rejadan 72 ms keyin joyladi. Mayin ovoz URI’si va 70 hamda 90 ms davom etadigan ikki tebranish tasdiqlandi. Asosiy ilovadagi eslatma avvalgi o‘chiq holatiga qaytarildi. Telefonni qayta yoqish va «Bezovta qilmang» rejimi alohida qurilma sinovidan o‘tkazilmadi.

Yakuniy debug APK Samsung’da foydalanuvchi ma’lumotlarini saqlagan holda yangilandi. 58 ta unit test o‘tdi. Release lint hisobotida 0 ta xato va 7 ta ogohlantirish bor.

## Qaydni yangilash

Har ish tugagach quyidagilarni dolzarb tuting.

1. Qaysi talab bajarildi va foydalanuvchi qaysi maketni tanladi.
2. Hali kutilayotgan qaror yoki qolgan texnik muammo.
3. Haqiqiy build, test va telefon tekshiruvi natijasi.
4. Muhim rasm yoki faylning repozitoriy ichidagi yo‘li.

Kod va ushbu qaydni GitHub’ga birga yuklash qaydni boshqa kompyuterda ham olish imkonini beradi. Noutbukdagi papkani o‘chirish yoki diskni yo‘qotishdan himoya uchun remote’ga push qilinganini alohida tekshiring.
