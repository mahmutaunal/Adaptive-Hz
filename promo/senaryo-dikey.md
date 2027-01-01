# Adaptive Hz: dikey tanıtım videosu, son senaryo

**Çalışma adı:** My finger stopped. My screen didn't.
**Biçim:** 9:16, 1080 × 1920, 60 kare/sn
**Dil:** Önce İngilizce. Türkçe sürüm aynı sahnelerle sonra çıkar, metni aşağıda hazır.
**Süre:** 2 dk 56 sn, 21 sahne

## Son kararlar

| Konu | Karar | Neden |
|---|---|---|
| Görüntü | Tamamı çizim. Emülatör, ekran kaydı ve gerçek çekim yok. | İstenen bu. Ayrıca her kare kontrol edilebilir, Türkçesi aynı koddan çıkar. |
| Uygulama ekranları | Compose koduyla birebir. Yazılar doğrudan `strings.xml`'den gelir. | Tasarım değişirse video uygulamadan sapmaz. |
| Uygulama dışındaki ekranlar | Android, Shizuku, mağaza ve tarayıcı sade ve temsilî çizilir. Adımlar ve düğme adları doğru olur. | Her telefonda farklı görünürler, kopyaları gereksiz. |
| Anlatım | Birinci tekil şahıs, kısa ekran yazıları. İnsan sesi yok. | Çoğu kişi sessiz izliyor. Kesio videolarında da bu yöntemi kullandık. Ses sonradan eklenebilir. |
| Müzik ve efekt | Kesio videosundaki gibi kodla üretilir, bu videoya özel. | Telif sorunu olmaz. |
| Kişi | Yüz, el ve mekân çizilmez. Dokunuş dairesi, saat, pil ve günün ışığı hikâyeyi taşır. | Çizilmiş el yapay durur ve ekranı kapatır. |
| Otobüs, kafe ve koltuk sahneleri | Çıkarıldı. Yerlerine günün saati geçti. | Gerçek çekim için yazılmışlardı. |
| Süre | 3 dakikanın altında. Kurulum yaklaşık 1 dakika, hiçbir adım çıkmadı. | Tek video Shorts sınırına sığar, ayrı bir tanıtım sürümü gerekmez. |
| Desteklenen telefonlar | Sona iki ayrı sahne: önce durum listesi, sonra topluluk çağrısı. | Tek sahnede ikisi de okunmuyor. |
| AlpWare Studio | En sonda, Kesio yapay zekâ videosundaki kapanışın aynısı. | Stüdyonun bütün videoları aynı imzayla biter. |

## Görsel kurallar

- **Kadraj:** Üstte yazı, altında büyük telefon. Telefon neredeyse ekran genişliğinde, alttan taşar. Kamera dokunulan yeri izler. Telefonun tamamı küçük gösterilirse uygulama yazıları okunmaz.
- **Boş bırakılan yerler:** Üst 220, alt 340, sağ 120 piksel. Platform düğmeleri burayı kapatır. Önemli yazı ve dokunuş buraya gelmez.
- **Hız göstergesi:** Yazı ile telefonun arasında sabit durur. 90 Hz mavi `#6fa0ff`, 60 Hz yeşil `#7fe0a3`. Kurulumda gizlenir.
- **Dokunuş:** Her dokunuş görünür. Hiçbir ekran kendiliğinden değişmez.
- **Yazı:** Aynı anda en fazla bir başlık ve bir alt satır.
- **Örnek uygulamalar:** Feed, Reader, Game ve Video. Gerçek marka ve logo yok.

---

## BÖLÜM 1: SORUN

### Sahne 1. Kanca (0:00–0:05, 5 sn)

**Görüntü:** Akış kaydırılıyor, parmak 2. saniyede kalkıyor. Liste duruyor, gösterge 90'da kalıyor.

| English | Türkçe |
|---|---|
| My finger stopped. | Parmağım durdu. |
| My screen didn't. | Ekranım durmadı. |

### Sahne 2. Hep 90 (0:05–0:13, 8 sn)

**Görüntü:** Telefonun ekran ayarı: **High 90 Hz** ve **Standard 60 Hz**. High seçili. Okuma ekranı, parmak yok, gösterge 90. Saat 9:40'a akıyor, pil %18.

| English | Türkçe |
|---|---|
| My Galaxy A52: 90 Hz or 60 Hz. Nothing in between. | Galaxy A52'm: Ya 90 Hz ya 60 Hz. Arası yok. |
| Always 90: smooth, but 18% left by 9:40 PM. | Hep 90: akıcı, ama 21.40'ta pil %18. |

### Sahne 3. Hep 60 (0:13–0:19, 6 sn)

**Görüntü:** Standard'a dokunuş, gösterge yeşil. Ardından 90 ve 60 Hz aynı hareketi ağır çekimde yan yana yapıyor.
**Küçük not:** Same movement, slowed down / Aynı hareket, yavaşlatılmış

| English | Türkçe |
|---|---|
| Always 60: easier on the battery, but not as smooth. | Hep 60: pil rahat, ama o kadar akıcı değil. |

### Sahne 4. İstediğim (0:19–0:25, 6 sn)

**Görüntü:** İki seçenek arasında giderek hızlanan dokunuşlar, ani kesme. Sade zeminde yalnız gösterge: dokunuş gelince 90, gidince 60. Uygulama simgesi beliriyor.

| English | Türkçe |
|---|---|
| I just wanted 90 when I touch, 60 when I don't. | İstediğim basitti: Dokununca 90, dokunmayınca 60. |
| That's Adaptive Hz. | Adaptive Hz tam olarak bu. |

---

## BÖLÜM 2: ÇÖZÜM

### Sahne 5. İlk gösterim (0:25–0:33, 8 sn)

**Görüntü:** Kesme yok. Dokunuş, gösterge anında 90. Bırakınca göstergenin çevresinde 2 saniyelik halka doluyor, sayı 60'a iniyor. Aynı hareket ikinci kez, yazısız.

| English | Türkçe |
|---|---|
| Touch: 90 Hz. | Dokun: 90 Hz. |
| Let go: 60 Hz after 2 seconds. | Bırak: 2 saniye sonra 60 Hz. |

---

## BÖLÜM 3: KURULUM

Başlığın üstünde adım numarası durur: 1 / 5, 2 / 5…

Kurulum 1 dakikaya şöyle iner: İndirme, yükleme ve sayfa geçişi beklenmez. Kamera doğrudan dokunulacak düğmede açılır. Yazı, dokunuşla aynı anda gelir. **Her dokunuş yine görünür, yalnızca aradaki boşluklar kesilir.**

### Sahne 6. Giriş (0:33–0:36, 3 sn)

**Görüntü:** Beş boş kutu: Install, Accessibility, Shizuku, Permission, Start.

| English | Türkçe |
|---|---|
| Full setup. No root, no computer. | Eksiksiz kurulum. Root yok, bilgisayar yok. |

### Sahne 7. Adım 1/5: Yükle (0:36–0:43, 7 sn)

**Görüntü:** Sürümler sayfası, **Assets**, `.apk`, **Open**. Tarayıcıya yükleme izni. **Install**, **Open**. Setup ekranı açılıyor.

| English | Türkçe |
|---|---|
| Download the APK from GitHub and install it. | APK'yı GitHub'dan indirip yükleyin. |
| Allow your browser if Android asks. | Android sorarsa tarayıcınıza izin verin. |

### Sahne 8. Adım 2/5: Erişilebilirlik (0:43–0:56, 13 sn)

**Görüntü:**
1. **Accessibility Service** kartı, kırmızı **MISSING**. **Open Accessibility**.
2. **Installed apps → Adaptive Hz**. "Restricted setting" penceresi, **OK**.
3. Uygulamaya dönüş, aynı kartta **Open app info**.
4. **⋮ → Allow restricted settings**.
5. Yeniden **Open Accessibility → Adaptive Hz**, anahtar açılıyor, **Allow**.
6. Kartta onay işareti.

| English | Türkçe |
|---|---|
| Turn on the accessibility service. | Erişilebilirlik servisini açın. |
| Detects touch. Doesn't read or store what you type. | Dokunuşu algılar. Yazdıklarınızı okumaz, saklamaz. |
| "Restricted setting"? Open app info → ⋮ → Allow restricted settings | "Kısıtlanmış ayar" mı? Uygulama Bilgilerini Aç → ⋮ → Kısıtlanmış ayarlara izin ver |
| Go back and switch it on. | Geri dönün ve servisi açın. |

### Sahne 9. Adım 3/5: Shizuku (0:56–1:17, 21 sn)

**Görüntü:**
1. Mağaza sayfasında Shizuku, **Install**.
2. **Settings → About phone → Software information → Build number**, yedi dokunuş ve sayaç.
3. **Developer options → Wireless debugging**, Wi-Fi açık.
4. Shizuku'da **Start via Wireless debugging**, **Pairing**, bildirim izni.
5. **Pair device with pairing code**, altı haneli kod.
6. Bildirim paneli, **Enter pairing code**, "Pairing successful".
7. Shizuku'da **Start**, "Shizuku is running".
8. Adaptive Hz'de **Grant Shizuku permission**, **Allow all the time**. Kartta onay işareti.

| English | Türkçe |
|---|---|
| Install Shizuku, a free helper. | Ücretsiz yardımcı Shizuku'yu yükleyin. |
| Tap Build number 7 times. *Settings → About phone → Software information* | Yapım numarasına 7 kez dokunun. *Ayarlar → Telefon hakkında → Yazılım bilgileri* |
| On Wi-Fi, turn on Wireless debugging. *Settings → Developer options* | Wi-Fi'de Kablosuz hata ayıklama'yı açın. *Ayarlar → Geliştirici seçenekleri* |
| In Shizuku, tap Pairing. | Shizuku'da eşleştirmeyi başlatın. |
| Type the 6-digit code into the notification. | Altı haneli kodu bildirime yazın. |
| Back in Shizuku, tap Start. | Shizuku'ya dönüp Başlat'a dokunun. |
| Give Adaptive Hz access. | Adaptive Hz'e izin verin. |

### Sahne 10. Adım 4/5: İzin (1:17–1:23, 6 sn)

**Görüntü:** **ADB Permission** kartı, **Grant with Shizuku**, "Required permission granted successfully." Onay işareti. Ardından kısa bir terminal görüntüsü ve kopyalanan komut.

| English | Türkçe |
|---|---|
| Tap Grant with Shizuku. | Shizuku ile İzin Ver'e dokunun. |
| On a computer, one command does the same. | Bilgisayarda tek komut aynı işi görür. |

### Sahne 11. Adım 5/5: Başla (1:23–1:32, 9 sn)

**Görüntü:** **Disable Battery Optimizations**, **Usage Access** ve **Stability Mode** kartları sırayla onaylanıyor. **Continue**. "Control Adaptive Hz faster" sayfasında iki kez **Add**, sonra **Done**. Ana ekran: "Adaptive Hz Enabled", **Adaptive** seçili. Beş kutu da dolu.

| English | Türkçe |
|---|---|
| Recommended: let it run in the background. | Önerilir: Arka planda çalışsın. |
| Tap Continue. | Devam et'e dokunun. |
| Add the shortcuts if you like. | İsterseniz kısayolları ekleyin. |
| Done. Adaptive is already on. | Bitti. Adaptif mod zaten açık. |

---

## BÖLÜM 4: KULLANIM

### Sahne 12. Sıradan bir gün (1:32–1:44, 12 sn)

**Görüntü:** Ana ekranda Feed simgesine dokunuş, uygulama açılırken 90. Kaydırma, 90. Durup okuma, halka, 60. Video uygulaması: oynat, parmak yok, 60. Altyazı üç kez değişiyor, gösterge kıpırdamıyor.

| English | Türkçe |
|---|---|
| Open an app, scroll: 90. | Uygulama aç, kaydır: 90. |
| Stop and read: 60. | Dur ve oku: 60. |
| Watch a video: 60, even when subtitles change. | Video izle: Altyazı değişse de 60. |
| With Shizuku, only a real touch counts. | Shizuku ile yalnızca gerçek dokunuş sayılır. |

### Sahne 13. Modlar (1:44–1:52, 8 sn)

**Görüntü:** **Minimum**: kaydırırken 60. **Maximum**: dokunmadan 90. Ana ekrandaki widget'ta OFF, MIN, AUTO, MAX; **AUTO**'ya dokunuş.

| English | Türkçe |
|---|---|
| Battery low? Minimum. | Pil mi azaldı? Minimum. |
| Always smooth? Maximum. | Hep akıcı mı olsun? Maksimum. |
| Or switch from the home screen. | Ya da ana ekrandan değiştirin. |

### Sahne 14. Uygulamaya özel (1:52–2:05, 13 sn)

**Görüntü:** **Per-app refresh rate** listesinde Game, **Maximum**, **Apply profile**. Reader, **Minimum**, **Apply profile**. Game açılıyor: parmak yokken de 90. Reader açılıyor: sayfa çevrilirken de 60. Feed açılıyor: adaptif.

| English | Türkçe |
|---|---|
| Give any app its own rule. | Her uygulamaya kendi kuralını verin. |
| Game: Maximum. Always 90. | Oyun: Maksimum. Hep 90. |
| Reader: Minimum. Always 60. | Okuma: Minimum. Hep 60. |
| Everything else stays adaptive. | Geri kalan her şey adaptif. |

### Sahne 15. Gecikme (2:05–2:10, 5 sn)

**Görüntü:** **Settings → Drop delay after touch**. Kaydırıcı 2 saniyeden 1 saniyeye. Dokunup bırakınca halka daha çabuk doluyor.

| English | Türkçe |
|---|---|
| Choose how long the high rate stays. | Yüksek hız ne kadar kalsın, siz seçin. |
| 0.25 to 4.5 seconds | 0,25 ile 4,5 saniye arası |

### Sahne 16. Özel hızlar (2:10–2:19, 9 sn)

**Görüntü:** İkinci bir telefon giriyor, üstünde "Galaxy S24" etiketi. **Custom refresh rate** kartı. **Touch refresh rate** listesi: Default, 10, 24, 30, 48, 60, 80, 120 Hz. **80 Hz**. **Idle refresh rate**, **30 Hz**. Gösterge 80 ile 30 arasında.
**Küçük not:** Tested on the Galaxy S24. Needs Shizuku. Not available on every phone. / Galaxy S24'te test edildi. Shizuku gerekir. Her telefonda yoktur.

| English | Türkçe |
|---|---|
| More than two rates? Pick your own. | İkiden fazla hız mı var? Kendiniz seçin. |
| 80 Hz on touch, 30 Hz at rest. | Dokununca 80, beklerken 30 Hz. |

---

## BÖLÜM 5: KAPANIŞ

### Sahne 17. Aynı akşam (2:19–2:28, 9 sn)

**Görüntü:** Sahne 2'nin son karesi: 9:40, aynı okuma ekranı. Pil bu kez %26. Ardından Sahne 1'in hareketi: parmak kalkıyor, liste duruyor, gösterge bu kez 60'a iniyor.
**Küçük not:** Measured on full days of mixed use. Results vary. Battery levels shown are an example. / Karışık kullanılan tam günlerde ölçüldü. Sonuç değişir. Gösterilen pil seviyeleri örnektir.

| English | Türkçe |
|---|---|
| Galaxy A52: about 5–15% less battery use than always 90 Hz. | Galaxy A52: Hep 90 Hz'e göre yaklaşık %5–15 daha az pil tüketimi. |
| This time, my screen slowed down too. | Bu kez ekranım da yavaşladı. |

### Sahne 18. Desteklenen telefonlar (2:28–2:39, 11 sn)

**Görüntü:** Üç kart sırayla açılıyor ve ekranda birlikte kalıyor.

| English | Türkçe |
|---|---|
| Will it work on my phone? | Telefonumda çalışır mı? |
| **Working:** Samsung One UI · HyperOS 1 and 3 · Nothing Phone (3a) | **Çalışıyor:** Samsung One UI · HyperOS 1 ve 3 · Nothing Phone (3a) |
| **Needs testers:** Pixel · LineageOS · Lenovo ZUI | **Test edecek kişi aranıyor:** Pixel · LineageOS · Lenovo ZUI |
| **Others:** it depends | **Diğerleri:** telefona bağlı |
| Android 12+. Full list on GitHub. | Android 12+. Tam liste GitHub'da. |

### Sahne 19. Topluluk (2:39–2:48, 9 sn)

**Görüntü:** Ortada tek bir Samsung telefon. Çevresine "community report" etiketiyle dört telefon ekleniyor: Redmi Note 14 Pro 5G, Poco X8 Pro Max, Poco F3, Nothing Phone (3a). Yanlarında boş bir çerçeve: "Yours?". Sonra uygulamada **Settings → Write to the developer → How it works on my phone**.

| English | Türkçe |
|---|---|
| One developer, only Samsung phones to test on. | Tek geliştirici, elinde yalnızca Samsung telefonlar. |
| People like you made the rest possible. | Gerisi sizin gibi kullanıcılar sayesinde. |
| Try it. Send your result from the app. *Settings → Write to the developer* | Deneyin. Sonucunuzu uygulamadan gönderin. *Ayarlar → Geliştiriciye yazın* |

### Sahne 20. Uygulama kartı (2:48–2:53, 5 sn)

**Görüntü:** Uygulama simgesi, ad, slogan, adres.

| English | Türkçe |
|---|---|
| Smooth on touch. Efficient at rest. | Dokununca akıcı. Bırakınca tasarruflu. |
| Free. Open source. No ads. | Ücretsiz. Açık kaynak. Reklamsız. |
| github.com/mahmutaunal/Adaptive-Hz | github.com/mahmutaunal/Adaptive-Hz |

### Sahne 21. AlpWare Studio (2:53–2:56, 3 sn)

**Görüntü:** Kesio yapay zekâ videosundaki kapanışın aynısı. `#0D1628` zemin. Önce A, hemen ardından W aşağıdan yerine oturuyor, logo hafifçe küçülerek duruyor. "AlpWare Studio" harf harf geliyor. Aynı üç notalı imza sesi.
**Küçük not:** Screens are illustrative and waiting times are shortened. Product names belong to their owners. / Görüntüler temsilîdir, bekleme süreleri kısaltılmıştır. Ürün adları sahiplerine aittir.

| English | Türkçe |
|---|---|
| AlpWare Studio | AlpWare Studio |

---

## Sürümler

Hepsi aynı sahnelerden çıkar, yeniden çizim gerekmez.

| Sürüm | Süre | Sahneler | Kullanım |
|---|---|---|---|
| Ana video | 2:56 | Hepsi | Shorts, Reels, TikTok, web sitesi |
| Kısa sürüm | 0:41 | 1, 4, 5, 14 (kural atama, oyun ve "Everything else stays adaptive."), 17 (yalnızca pil), 20, 21 | Kısa gönderi, istenirse ücretli reklam |

## Çizimler

21 sahnenin bütün ekranları çizildi: 65 İngilizce sabit kare. `node promo/render.mjs vertical en` komutu bunları `promo/out/vertical-en/` klasörüne yeniden çizer. Dosya adı sahne numarasıyla başlar, örneğin `09-7-pair-code.png`.

| Dosya | İçerik |
|---|---|
| `vertical.js` | Karelerin listesi: yazı, gösterge, telefon ve dokunuş |
| `vertical-ui.js` | Bu video için çizilen ekranlar |
| `vertical.css`, `vertical.html` | Dikey kadraj ve yerleşim denetimi |
| `texts/vertical-en.json` | İngilizce metinler |

## Video

İngilizce ana video hazır: `assets/adaptive-hz-vertical-en.mp4`. Aynı videoyu yeniden çıkarmak için `promo` klasöründe sırayla:

1. `node render.mjs vertical-check en` bütün kareleri denetler. 130. ve 159. saniyelerdeki geçiş uyarıları normaldir.
2. `node render.mjs vertical-video en` görüntüyü çıkarır.
3. `node vertical-sound.mjs en` müziği ve efektleri üretip videoya ekler. Yeni video `promo/out/` klasörüne çıkar, beğenilirse `assets/` klasörüne taşınır.

41 saniyelik kısa sürüm `assets/adaptive-hz-vertical-short-en.mp4` dosyasıdır. Aynı komutlar başlarına `CUT=short` yazılınca onu çıkarır. Sahne listesi `vertical-motion.js` içindeki `CUTS` bölümündedir.

Sahne süreleri, dokunuşlar ve geçişler `vertical-motion.js`, ses `vertical-sound.mjs` dosyasındadır.

README'deki yatay video aynen kalır.

## Yayın koşulları

Videonun yapımına engel değiller, ama yayından önce tamamlanmalılar.

1. **Kararlı sürüm.** GitHub'da "Latest" olan 2.3.0'da bilgisayarsız izin adımı ve özel hızlar yok. Video, bunları içeren kararlı sürümle birlikte çıkmalı.
2. **İki hızlı bir telefonda deneme.** A52 test edilmiş telefonlar arasında. Ancak 2.5.0 beta notları, o sürümün iki hızlı bir telefonda denenmediğini söylüyor. Videodaki akışı A52 benzeri bir telefonda bir kişi baştan sona denemeli.
3. **Samsung Otomatik Engelleyici.** Açıksa APK yüklemesini durdurabilir. Aynı denemede bakılmalı, gerekirse sabit yoruma yazılmalı.
4. **Telefon listesi.** Sahne 18 ve 19, yayın günü `docs/DEVICES.md` ile yeniden karşılaştırılmalı.

## Sabit yorum (İngilizce)

> Works on Android 12 or newer with at least two refresh rates. Full phone list and setup guide: github.com/mahmutaunal/Adaptive-Hz
>
> After a restart, start Shizuku again. On Samsung and Xiaomi, the normal modes keep working without it. On Pixel, Nothing, Lenovo and LineageOS-based ROMs, every mode needs it.
>
> On Xiaomi, Redmi and POCO, first turn on "USB debugging (Security settings)" in the developer options.
>
> Before you uninstall the app, turn it off inside the app. Otherwise your phone can stay at the last rate.
>
> The app sends crash reports and usage statistics. You can turn this off in Settings → Privacy.

## Söylenmeyecekler

- "Doubles your battery life" gibi ölçülmemiş sözler. Tek ölçüm A52'deki %5–15.
- "Works on every phone."
- "Collects no data." Hata raporları ve istatistikler varsayılan olarak açık.
- A52 üzerinde özel hız seçimi. Uygulama iki hızlı telefonda seçim sunmaz.

## İddiaların kaynağı

| Videoda söylenen | Kaynak |
|---|---|
| A52'de bütün modlar çalışıyor, S24'ün hızları, telefon listesi | `docs/DEVICES.md` |
| %5–15 daha az pil tüketimi | `README.md`, FAQ |
| 2 sn varsayılan, 0,25–4,5 sn arası gecikme | `AdaptiveHzPrefs.kt` |
| Yeni kurulum Adaptive ile başlar | `DefaultModeTest.kt` |
| Shizuku bilgisayarsız izin verir | `SetupContent.kt`, `ShizukuPermissionGranter.kt` |
| Shizuku ile yalnızca gerçek dokunuş sayılır | `AdaptiveHzEngine.kt`, `docs/HOW_IT_WORKS.md` |
| Uygulama kuralı genel modun önüne geçer | `EffectiveRefreshPolicy.kt` |
| Tek geliştirici, yalnızca Samsung'da test | `README.md`, Help the project |
