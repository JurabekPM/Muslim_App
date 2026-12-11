# Namoz eslatmalari

**Dizayn taklifi · 11 dekabr 2026.** Foydalanuvchi kunlik namoz vaqti kirganda mayin ovoz va tebranish bilan ogohlantirishni so‘radi. [Telefon maketi](prayer-reminders.png) sozlama yoqilgan holatni ikki mavzuda va qulf ekranidagi bildirishnomani ko‘rsatadi. Maketdagi hudud va vaqtlar misol sifatida olingan.

## Kirish va birinchi yoqish

**Qabul qilingan UX.** Menyudagi qator «Ilova tili» ostidan ochiladi. [Uchinchi maket](prayer-reminders-menu-v3.png) shu oqimning uslubiy taklifi. Namoz vaqtlari o‘qishga qulay bitta ustunda, ovoz va tebranish alohida guruhda joylashadi. Asosiy ekrandagi qo‘shimcha kirish nuqtasi oldingi muhokama varianti bo‘lib qoladi.

[Yangilangan maketda](prayer-reminders-menu-v2.png) chapda «Menyu → Ilova tili» qatoridan keyingi kirish nuqtasi, o‘rtada ochilgan ekran, o‘ngda uning qora mavzusi tasvirlangan. Qatorni bosish sozlamani ochadi. Menyudagi fon rasmi va mavzu eskizlari illyustrativ. Asosiy dizayn taklifi eslatma qatori va uning ichki ekraniga tegishli.

- **A variant, tavsiya.** Menyudagi «Namoz eslatmalari» qatori alohida sozlama ekranini ochadi. Qator ostida «O‘chiq» yoki «Keyingi · Asr 15:09» ko‘rinadi.
- **B variant.** Xuddi shu ekranga Asosiy sahifadagi joriy namoz kartasining burchagidan qo‘ng‘iroqcha orqali ham kirish mumkin. Belgining o‘qib beriladigan nomi «Namoz eslatmalari» bo‘ladi.
- Yangi o‘rnatilganda umumiy tugma o‘chiq turadi. Foydalanuvchi yoqqanda Android 13 va yuqori versiyalarda bildirishnoma ruxsati so‘raladi. Rad etilsa, «Bildirishnomalar yopiq» holati va «Sozlamalarni ochish» amali chiqadi. [Android bildirishnoma ruxsati](https://developer.android.com/develop/ui/compose/notifications/notification-permission)
- Birinchi yoqishda Bomdod, Peshin, Asr, Shom va Xufton tanlangan bo‘ladi. Har birini alohida o‘chirish mumkin. «Quyosh» jadvaldagi quyosh chiqishi vaqtini ko‘rsatadi. Barcha namozlar o‘chirilsa, «Eslatma uchun namoz tanlang» yozuvi chiqadi. Umumiy tugmani o‘chirib qayta yoqqanda shaxsiy tanlovlar tiklanadi.

## Eslatma kelganda

«Asr vaqti kirdi» sarlavhasi ostida «Qo‘qon · 15:09» chiqadi. Bildirishnomani bosish tanlangan hududning kunlik jadvalini ochadi. Qulf ekranidagi ko‘rinish va matnning ochiqligi telefon sozlamalariga bog‘liq.

Taklif etilgan [1,4 soniyalik ovoz](prayer-reminder-tone.wav) ikki yumshoq notadan iborat, oxiri asta so‘nadi. Tebranish namunasi — 70 ms tebranish, 100 ms tanaffus, 90 ms tebranish. Namoz kirganda bir marta chalinadi. «Sinab ko‘rish» tanlangan ovoz va tebranishni darhol sinash imkonini beradi. Ovoz va tebranish bir-biridan mustaqil. Ikkovi o‘chirilsa, ekranga matnli bildirishnoma keladi.

Android 8 va undan yuqorida har bir ovoz/tebranish kombinatsiyasiga barqaror bildirishnoma kanali mos keladi. Tizimda foydalanuvchi kanal ovozini o‘zgartirgan yoki kanalni yopgan bo‘lsa, bu tanlov hisobga olinadi. «Sinab ko‘rish» uchun ham tegishli kanal ishlatiladi. Ovoz balandligi, tebranish va «Bezovta qilmang» rejimini Android boshqaradi. [Android bildirishnoma kanallari](https://developer.android.com/develop/ui/compose/notifications/channels)

## Vaqt va hudud

| Vaziyat | Kutiladigan xatti-harakat |
| --- | --- |
| Ilova yopiq, ekran qulflangan | Telefonda oldindan rejalangan keyingi namoz hodisasi ishga tushadi. Android 12+ da aniq vaqtga maxsus ruxsat zarur bo‘lgan qurilmada holat tekshiriladi. Ruxsatsiz taxminiy rejimda «Eslatma kechikishi mumkin» va aniq vaqtni yoqish amali ko‘rsatiladi. |
| Hudud almashdi yoki jadval yangilandi | Eski reja bekor qilinib, tanlangan hududning yangi jadvalidagi kelajak vaqtlar qo‘yiladi. Kelgan hodisaning hududi va vaqti yuborishdan avval yana tekshiriladi. |
| Internet uzildi | Saqlangan jadvalda aynan shu hudud va sana uchun vaqt bo‘lsa eslatma ishlaydi. Vaqt yetishmasa «Jadvalni yangilang» holati chiqadi. Internet qaytganda keyingi vaqtlar tiklanadi. |
| Xuftondan keyin yoki oy oxirida | Keyingi mavjud sanadan birinchi yoqilgan namoz olinadi. Jadval qamrovi tugashidan oldin keyingi davr yuklanadi. |
| Telefon qayta yondi, soat yoki vaqt mintaqasi o‘zgardi | Jadval va tanlovlardan kelajak hodisalari qayta tuziladi. O‘zbekiston jadvalidagi vaqtlar ilovada ishlatiladigan Asia/Tashkent mintaqasida talqin qilinadi. O‘tib ketgan vaqtlar uchun ketma-ket signal berilmaydi. |

Amaldagi ilovada namoz vaqtlari va mahalliy jadval keshi bor. Eslatma shu manbalardan foydalanishi, har sana uchun haqiqiy vaqtni olishi va bir hudud, sana, namoz uchun takror yuborishni oldini olishi kerak. Jadval yangilash va vaqtida uyg‘otish alohida vazifalar. Kelajakdagi eng yaqin hodisani AlarmManager rejalashtiradi. [Android’da aniq va taxminiy vaqtni rejalashtirish](https://developer.android.com/develop/background-work/services/alarms)

## Samsung’da qabul qilish mezonlari

1. Bitta namozga sinov eslatmasini rejalab, ilovani fonda qoldirish va telefonni qulflash. Belgilangan hamda yetib kelgan vaqtni solishtirish, qayta ochishda dublikat chiqishini tekshirish.
2. Oq va qora mavzuda, katta shriftda, tik va yotiq holatda sarlavha, vaqt va tugmalar o‘qilishini tekshirish. Planshetda namozlar va signal sozlamalarini yonma-yon joylashtirish.
3. Ovoz va tebranishning to‘rt kombinatsiyasini, jim rejim, «Bezovta qilmang», bildirishnoma va aniq vaqt ruxsatlari o‘chirilgan holatlarni tekshirish.
4. Hududni almashtirish, telefonni qayta yoqish, internetni uzish va kun almashishida faqat yangi rejaga mos eslatma kelishini tekshirish. «Quyosh» va o‘chirilgan namozlar uchun hodisa yaratilmasligi kerak.
