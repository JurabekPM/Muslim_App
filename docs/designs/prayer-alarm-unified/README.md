# Namoz signali

**Dizayn taklifi · 2026-12-12.** Telefon ochiq bo‘lganda signal darhol bitta kartada chiqadi. Rasmda o‘sha karta ikki xil fon ustida ko‘rsatilgan. Telefon qulflangan yoki displey o‘chiq bo‘lsa, signal butun ekranni egallaydi.

| Bosh ekran | Boshqa ilova | Qulf ekrani |
| --- | --- | --- |
| [![Tog‘ manzarasi ustidagi ixcham signal](bosh-ekran.webp)](bosh-ekran.webp) | [![Chatlar ro‘yxati ustidagi ayni karta](boshqa-ilova.webp)](boshqa-ilova.webp) | [![C · yirik namoz nomi](typography-bold/c-namoz.webp)](typography-bold/c-namoz.webp) |

[Yuqoriga surilgan holat](surish.webp) · [Harakatni ko‘rish · 7 soniya, ovozsiz](signal.webm)

## Qulf ekranidagi yozuvlar

**C varianti tanlandi.** Qulf ekranida «Shom» yoki «Sinov» kabi qisqa nom oltin rangda, ikki yonidagi mayin chiziqlar bilan ko‘rinadi. Bildirishnomada jumla to‘liq qoladi. Tik ekranda boshqaruv pastda, keng yotiq ekranda o‘ng tomonda turadi.

![C variantida besh namoz va sinov uchun dizayn namunalari](typography-bold/c-nomlar.webp)

Android uchun [Nunito Bold](https://github.com/google/fonts/tree/main/ofl/nunito) va [Google Sans Flex](https://github.com/google/fonts/tree/main/ofl/googlesansflex) asosidagi kichik Alarm Digits shrifti ilovaga joylandi. Raqamlar uchun `wght 610`, `ROND 93`, `opsz 24`, `wdth 105` tanlandi. Ikkala shrift litsenziyasi `app/src/main/assets/licenses/` ichida. Rasm va videolar dizayn namunalari. Video va [avvalgi qulf ekranida](qulf-ekrani.webp) sarlavha boshqacha edi.

### Qalinroq yozuvlar va yumaloq raqamlar

Avvalgi C variantidan foydalanuvchiga ma’qul bo‘lgan ikki yon chiziq saqlandi. Namoz nomi yonidagi chiziqlar chetga qarab mayin so‘nadi. Uchala ko‘rinishda ham hudud nomi 18 px. O‘lchamlar 390 px kenglikdagi eskiz uchun berilgan.

![Namoz nomi va vaqt o‘lchamlarining uch xil nisbati](typography-bold/taqqoslash.png)

[To‘liq ekranlar](typography-bold/ekranlar.webp) · [B variantida besh vaqt va sinov](typography-bold/nomlar.webp)

| Variant | Sarlavha | Soat | Birinchi ko‘zga tashlanadigan ma’lumot |
| --- | --- | --- | --- |
| [A · Soat yirik](typography-bold/a-soat.webp) | Shom vaqti · 36 px, 690 | 94 px, 660 | Vaqt |
| [B · Muvozanat](typography-bold/b-muvozanat.webp) | Shom · 56 px, 735 | 70 px, 575 | Oltin tusdagi namoz nomi. Biroz balandroq raqamlar vaqtni o‘qishni osonlashtiradi. |
| [C · Namoz nomi yirik](typography-bold/c-namoz.webp) | Shom · 68 px, 700 | 52 px, 610 | Namoz nomi |

Asosiy shrift [Google Sans Flex](https://fonts.google.com/specimen/Google+Sans+Flex). B variantida sarlavha uchun `ROND 85`, raqamlar uchun `ROND 96` tanlandi. A va B da 6 hamda 9 raqamlarining egri chiziqlari uchun [Nunito](https://fonts.google.com/specimen/Nunito) 700 va 600 ishlatildi. C sarlavhasi ham Nunito. Eskizlardagi vaqtlar namuna.

Brauzerda 320, 360 va 390 px kengliklarda har uchala variantdagi beshta namoz nomi markazga joylashishi, chetdan chiqmasligi va vaqt hamda hudud satrlari bilan ustma-ust tushmasligi tekshirildi.

### Dastlabki variantlar

![Namoz nomi, soat va hudud yozuvining uch varianti](typography/taqqoslash.png)

[Uchala ko‘rinishni to‘liq ekranda solishtirish](typography/ekranlar.webp)

| Variant | Matn va joylashuv | Shrift |
| --- | --- | --- |
| [A · Mayin](typography/a-mayin.webp) | «Shom namozi» soat tepasida. Yumaloq raqamlar ostida hudud nomi shaffof kapsulada turadi. | [Nunito](https://fonts.google.com/specimen/Nunito) 600, 400 va 500 |
| [B · Sodda](typography/b-sodda.webp) | Hudud tepada. Yirik soat ostidagi «Shom vaqti kirdi» jumlasi signal sababini bildiradi. | Soat uchun Roboto Flex 335, qolgan yozuvlar uchun [Manrope](https://fonts.google.com/specimen/Manrope) 500 |
| [C · Nafis](typography/c-nafis.webp) | «Shom vaqti» oltin tusdagi kursivda. Raqamlar ingichka, hudud nomi soat ostida. | [Lora](https://fonts.google.com/specimen/Lora) Italic 500 va Manrope 300, 500 |

Uchta rasmda ham fon, yog‘du va signalni o‘chirish boshqaruvlari bir xil. Yuqoridagi videoda oldingi yozuvlar bilan surish harakati ko‘rsatilgan.

## Harakat va boshqaruv

- Karta yuqoridan mayin tushadi. Namoz nomi, vaqti, hudud va qolgan soniyalar darhol ko‘rinadi. Karta tanasini bosish yangi oyna ochmaydi. Foydalanuvchi avval alohida bildirishnomani bosishi shart emas.
- Kartaning ikki chetida, qo‘ng‘iroq va «To‘xtatish» atrofida ko‘k yog‘du yoyiladi. Yorug‘ fonda karta ostidagi nur biroz pasayadi. Qulf ekranida asosiy vaqt joyida qoladi. Qo‘ng‘iroq atrofidagi iliq shafaq yog‘dusi asta yorishib, so‘nadi.
- Ochiq telefonda «To‘xtatish» bir bosishda ishlaydi. Qulf ekranida ham shu tugmani bosish, ham pastdan yuqoriga surish mumkin. Animatsiya tugashini kutmasdan ovoz va tebranish to‘xtashi kerak. Holat almashsa ham shu signalning 60 soniyalik muddati davom etadi. Javob bo‘lmasa signal o‘zi tugaydi. Sinov ham shu tartibda ishlaydi.
- Fon, chatlar, hudud va vaqt namuna sifatida chizilgan. Haqiqiy qurilmada amal qiladigan jadval hamda foydalanuvchi tanlagan til ishlatiladi.

## Qulf ekranida yuqoriga surish

[Payme yo‘riqnomasidagi](https://t.me/payme_uz/3241) yuqoriga surib tasdiqlash harakati namuna sifatida olindi. Quyidagi masofa va vaqtlar ushbu prototip uchun tanlandi.

1. Tugma yoki uning atrofidagi pastki qismdan yuqoriga suring. Tizimning pastki navigatsiya chizig‘i uchun joy qoldirilgan. Ko‘k tugma barmoqqa ergashib torayadi va uning ortidan mayin yorug‘lik ko‘tariladi.
2. Telefon kengligining taxminan 22,5 foizicha masofa bosilganda «Qo‘yib yuboring» yozuvi chiqadi. Barmoq shu holatda qo‘yib yuborilsa, signal tugaydi. Tugma tasdiq belgisiga aylanib, so‘nadi.
3. Chegaraga yetmasdan qo‘yib yuborilsa yoki barmoq qaytib tushsa, tugma taxminan 385 ms ichida o‘z joyiga qaytadi. Signal va vaqt sanog‘i davom etadi. Yonlama va pastga surish hamda bekor qilingan harakat bosish deb hisoblanmaydi.

## Tekshiruv va keyingi qadam

Brauzerda 320 va 736 piksel kengliklarda uchala holat, bosish, to‘liq va qisqa surish, yonlama va pastga tortish, bekor qilish, klaviatura hamda qayta ko‘rish tekshirildi. Karta ikki fonda ham bir joyda turdi. Vaqtni tezlatib, holat almashsa ham signal 60 soniyada tugashi tekshirildi. Video oxirigacha ijro etildi.

Qulf ekranidagi C varianti Android kodiga qo‘shildi. Ochiq telefonda [avvalgi ikki bosqichli oqimni](https://github.com/JurabekPM/Muslim_App/pull/52) bitta kartaga o‘tkazish alohida vazifa bo‘lib qolmoqda. Samsung’da ruxsatlar, kartaning takrorlanmasligi, qulfga qaytish hamda o‘chirishni tekshirish kerak.

<details>
<summary>Fonlar va ularni yaratish uchun ishlatilgan so‘rovlar</summary>

Fonlar ichki ImageGen vositasida yaratildi. Matn, ikonka, shisha va harakat alohida chizildi.

[Bosh ekran foni](art/home.webp)

> Use case: photorealistic fine-art phone wallpaper, portrait ratio 9:19.5, edge-to-edge, deep tranquil alpine mountain landscape at dawn. Hundreds of fine dark evergreen trees in silhouette, layers of deep teal tree-covered receding steep hillsides leading the eye into a spectacular distant snowy rocky mountain peak catching apricot light, high thin copper clouds, quiet pale warm subtle daylight between the distant ridges, layers of low white mist in the valley. Moody desaturated petrol teal and midnight navy. Rich dark top edge of the sky, golden diffuse sunlight on the summit in center of the composition 42% down and shadowy dark pines fill bottom third. Exquisite photographic detail and restrained soft matte dynamic range. No lakes, no water, no river, no man-made structures, no moon, no people, no text, no UI, no borders. Just a beautiful timeless photograph of the mountains.

[Shafaq foni](art/shafaq.webp)

> Vertical 9:19.5 full bleed background for a high-end minimalist evening prayer alarm. Breathtaking cinematic fine-art architectural photograph looking over a DRY Central Asian desert hillside town at sunset. Architectural portrait in the style of a cover of an luxury travel editorial. Very dark inky navy night sky at top, gradually transitioning through aubergine toward the horizon, here it blazes with soft apricot and peach-gold rays, layered mauve misty distant mountain ridgelines like silk, small hot glowing sun disk in the center about 66 percent down. In foreground in the bottom third, gorgeous ancient Uzbek Samarkand landmark: a beautifully detailed luminous ribbed turquoise tiled dome with gold finial on RIGHT, delicate patterned pencil minaret on the LEFT, catching the sun from the side. Gold brick ornament, tiny warm lights between shadowy dark rooftops, atmospheric haze in the city. Dense layers of tiny domes and dry urban rooftops receding into the distance. Deep shadowed plum at the very bottom. Refined modern nuanced natural gradient sky dominates with only a few delicate wisps of peach clouds near horizon. Keep the top 50 percent seamless, expansive and dark with tiny distant few stars, plenty of negative space at the center. No water anywhere, no river, no lake, no reflections, no seaside, no sea, no shiny floor, no lettering, no UI or text, no numbers, no fake phone or borders, no people, no decorative effects. Maintain the immense power of the sunset's soft shadowy glow.

</details>
