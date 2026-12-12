# Namoz vaqtida jiringlaydigan signal

[Uch ekranli maket](prayer-alarm-flow.png)

Rasm dastlabki maketni ko‘rsatadi. Telefon sinovidan keyin foydalanuvchi ixcham kartada faqat «To‘xtatish» amalini tanladi. Quyidagi jadval shu qarorni aks ettiradi.

| Holat | Signal qanday ishlaydi |
| --- | --- |
| Menyu → Namoz eslatmalari | Ekranning ovoz va tebranish qismi ostida «Sinov signali» joylashadi. «10 soniyadan keyin» tugmasi bir martalik sinovni rejalaydi. Shu vaqt ichida foydalanuvchi telefonni qulflashi, boshqa ilovaga o‘tishi yoki sinovni bekor qilishi mumkin. |
| Sinov va haqiqiy namoz vaqti | Ikkalasi ham bir xil jiringlash va to‘xtatish oqimidan foydalanadi. Sinovda sarlavha «Sinov signali» bo‘ladi. Haqiqiy signalda tanlangan namoz nomi, uning jadvaldagi vaqti va hudud ko‘rinadi. Sinov kunlik jadvalni o‘zgartirmaydi. |
| Telefon qulflangan yoki ekran o‘chiq | Android to‘liq ekran uchun ruxsat berganida alohida signal ekrani ochiladi. Ruxsat yetishmasa, Android signalni bildirishnoma orqali ko‘rsatadi. [Android’ning to‘liq ekran qoidalari](https://source.android.com/docs/core/permissions/fsi-limits) |
| Boshqa ilova ochiq | Samsung’da batafsil qalquvchi signal kartasi ekranning yuqorisida chiqadi. Kartani bosganda ixcham oyna ko‘rinadi. Ikkalasida ham yagona amal «To‘xtatish». Uslub «Namoz eslatmalari → Signal kartasini sozlash» orqali tanlanadi. Status satridagi alohida taymerning ko‘rinishini Android boshqaradi. [Android Live Updates](https://developer.android.com/develop/ui/views/notifications/live-update) |
| Sinov kutilayotganda | Tizim sanagichi 10 soniyadan orqaga sanaydi. «Bekor qilish» ilovaga qaytmasdan sinovni bekor qiladi. |
| Jiringlash | Mayin kuy qisqa tanaffuslar bilan takrorlanadi. Tebranish foydalanuvchining tanloviga bog‘liq. «To‘xtatish» ovoz va tebranishni darhol tugatadi. Javob bo‘lmasa, signal 60 soniyadan so‘ng o‘zi to‘xtaydi. |

<details>
<summary>ImageGen uchun ishlatilgan prompt</summary>

Use case: ui-mockup. Design a high-fidelity, production Android UI triptych for the Uzbek app Muslim App, showing how a user tests a ringing prayer alarm outside the app. WIDE landscape artboard, three equal upright mobile screen rectangles side by side; straight-on, thin frames with small corner radii, minimal slate-grey neutral background/gutters. Fill the width, use crisp substantial type. The design should feel calm, practical, elegant and contemporary: warm off-white, ink navy #223249, slate, pale muted saffron #efcb7c, spare simple line icons, Material/Compose spacing. Only legible Uzbek Latin UI strings as specified. No artboard title, no explanatory marketing copy, no numbered badges, no bottom nav on the ringing screen.
LEFT PHONE: lightweight warm-white reminder settings screen titled “Namoz eslatmalari”, slim back arrow. At top a compact dark navy summary card “Keyingi namoz” / “Asr · 15:09”. Then a grouped section “Signal” with two separate enabled toggles labeled “Mayin ovoz” and “Tebranish”. Lower a distinct softly tinted section “Sinov signali” with one short sentence “Telefonni qulflab sinab ko‘ring.” and a broad softly rounded yellow action with small timer icon “10 soniyadan keyin”. No extra text.
MIDDLE PHONE is the hero. Dedicated dark, full-screen alarm interface on locked Samsung. Rich ink navy with very soft atmospheric gradient and perfectly restrained silhouetted layered Central Asian mosque domes, one minaret near the bottom, like an editorial paper-cut tonal landscape, tiny soft muted saffron accents. Upper small bell in a thin circular halo, large clear title “Asr vaqti kirdi”, extremely clear and large centered digits “15:09”, smaller “Qo‘qon”. One unmistakable wide light saffron pill button near bottom with square stop icon and exactly “To‘xtatish”. Harmonious, no extra actions, no other text or logos.
RIGHT PHONE: unlocked everyday phone showing a neutral realistic simple weather screen with pale sky, a small sun and “18°”. At the very top below the status bar a Samsung-like expanded heads-up notification, carefully readable elevated warm-white rounded card: small bell and “Muslim App”, bold “Asr vaqti kirdi”, below “15:09 · Qo‘qon”, then two distinct text actions “To‘xtatish” and “Ochish”. Ensure this is clearly a notification over the weather app. Three phones aligned to the same vertical baseline, identical dimensions; show all entire interfaces. Tip: keep all device text large enough for the user to inspect. No spelling changes, no additional words, no decorative text labels outside the phones.

</details>
