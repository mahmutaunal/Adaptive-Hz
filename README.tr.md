<p align="center">
  <img src="assets/feature-graphic-tr.png" width="820" alt="Adaptive Hz: dokununca akıcı, boştayken tasarruflu" />
</p>

<h1 align="center">Adaptive Hz</h1>

<p align="center">
  <a href="README.md">English</a> · <strong>Türkçe</strong> · <a href="README.es.md">Español</a> · <a href="README.pt-BR.md">Português (Brasil)</a>
</p>

<p align="center">
  Ekrana dokunurken yüksek, dokunmazken düşük yenileme hızı.<br />
  Ücretsiz, açık kaynak, root gerektirmez, reklam yok.
</p>

<p align="center">
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/releases"><img src="https://img.shields.io/github/v/release/mahmutaunal/Adaptive-Hz?include_prereleases&label=s%C3%BCr%C3%BCm" alt="Son sürüm" /></a>
  <img src="https://img.shields.io/badge/Android-12%2B-3ddc84" alt="Android 12 veya üstü" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/lisans-ticari%20olmayan-lightgrey" alt="PolyForm Noncommercial lisansı" /></a>
  <a href="https://github.com/mahmutaunal/Adaptive-Hz"><img src="https://img.shields.io/github/stars/mahmutaunal/Adaptive-Hz?style=flat&label=y%C4%B1ld%C4%B1z" alt="GitHub yıldızları" /></a>
</p>

<p align="center">
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/releases"><strong>İndir</strong></a> ·
  <a href="#kurulum">Kurulum</a> ·
  <a href="#telefonumda-çalışır-mı">Desteklenen telefonlar</a> ·
  <a href="#yenilikler">Yenilikler</a> ·
  <a href="#projeye-destek-olun">Projeye destek olun</a> ·
  <a href="https://github.com/mahmutaunal/Adaptive-Hz/discussions">Tartışmalar</a>
</p>

> **Not:** **2.5.0 beta** yayında ve bu sayfa o sürümü anlatıyor. [Sürümler sayfasından](https://github.com/mahmutaunal/Adaptive-Hz/releases) indirebilirsiniz. Kararlı sürümü tercih ederseniz [2.3.0](https://github.com/mahmutaunal/Adaptive-Hz/releases/latest) sürümünü kullanın; burada yazanların hepsi o sürümde yoktur.

## Ne yapar?

Birçok telefonun ekranı 90 veya 120 Hz'dir, ama ya sürekli tam hızda çalışır ya da hızı yalnızca bazı uygulamalarda düşürür. Adaptive Hz, ekrana dokunduğunuzda veya kaydırdığınızda yenileme hızını yükseltir, bıraktıktan kısa süre sonra yeniden düşürür. Her uygulamada çalışır.

Bu kısa video (77 saniye, sessiz) uygulamanın nasıl yükleneceğini, kurulacağını ve kullanılacağını gösterir:

https://github.com/user-attachments/assets/e5e4ac89-2e83-48fc-92d4-b5223b8f5f14

| Mod | Yenileme hızı |
|---|---|
| **Adaptif** | Dokunurken yüksek, dokunmazken düşük |
| **Minimum** | Hep düşük, en uzun pil ömrü için |
| **Maksimum** | Hep yüksek, en akıcı ekran için |
| **Kapalı** | Telefon kendisi karar verir, uygulama yokmuş gibi |

<table>
  <tr>
    <td align="center"><img src="assets/store/tr/1.webp" width="190" alt="Üç modun bulunduğu ana ekran" /><br /><sub>Ana ekran</sub></td>
    <td align="center"><img src="assets/store/tr/3.webp" width="190" alt="Kendi profili olan uygulamaların listesi" /><br /><sub>Uygulama bazlı profiller</sub></td>
    <td align="center"><img src="assets/store/tr/4.webp" width="190" alt="Seçilebilen yenileme hızlarının listesi" /><br /><sub>Özel hızlar</sub></td>
    <td align="center"><img src="assets/store/tr/5.webp" width="190" alt="Ana ekran widget'ı, Hızlı Ayarlar kutucuğu ve bildirim" /><br /><sub>Widget, kutucuk, bildirim</sub></td>
  </tr>
</table>

<details>
<summary>Diğer görseller: dokunma ve bekleme, ayarlanabilir gecikme, temalar ve kurulum</summary>
<br />
<table>
  <tr>
    <td align="center"><img src="assets/store/tr/2.webp" width="190" alt="Dokunurken 120 Hz, dokunmazken 60 Hz" /><br /><sub>Dokunma ve bekleme</sub></td>
    <td align="center"><img src="assets/store/tr/6.webp" width="190" alt="Dokunma sonrası gecikmenin bulunduğu ayarlar" /><br /><sub>Ayarlanabilir gecikme</sub></td>
    <td align="center"><img src="assets/store/tr/7.webp" width="190" alt="Yarısı açık, yarısı koyu temada ana ekran" /><br /><sub>Açık ve koyu tema</sub></td>
    <td align="center"><img src="assets/store/tr/8.webp" width="190" alt="Shizuku ile İzin Ver düğmesini gösteren kurulum ekranı" /><br /><sub>Adım adım kurulum</sub></td>
  </tr>
</table>
</details>

<sub>Görseller temsilîdir. Ayrıntılar telefonunuzda farklı görünebilir.</sub>

## Özellikler

- **Uygulama bazlı profiller.** Bir oyunu Maksimum'da, bir okuma uygulamasını Minimum'da tutun ya da uygulamayı sisteme bırakın.
- **Özel yenileme hızları.** Ekranınız ikiden fazla hızı destekliyorsa hangilerinin kullanılacağını seçin. Örneğin dokunurken 80 Hz, beklerken 30 Hz.
- **Ayarlanabilir gecikme.** Parmağınızı kaldırdıktan sonra yüksek hızın ne kadar süreceğini belirleyin (varsayılan 2 saniye).
- **Hızlı kontroller.** Ana ekran widget'ı, Hızlı Ayarlar kutucuğu ve bildirim düğmeleri.
- **Kararlılık Modu.** Arka plandaki uygulamaları kapatan telefonlarda uygulamanın çalışmaya devam etmesini sağlar.
- **Kolay bildirim.** Kendi dilinizde, teknik bilgileri doldurulmuş hazır e-posta taslakları. Siz göndermeden hiçbir şey gönderilmez.
- **Dört dil.** English, Türkçe, Español ve Português (Brasil).

## Telefonumda çalışır mı?

Android 12 veya üstü ve en az iki yenileme hızı olan bir ekran gerekir.

| Telefonun yazılımı | Modlar | Özel hızlar | Shizuku |
|---|---|---|---|
| Samsung One UI | ✅ Çalışıyor | ✅ Galaxy S24'te test edildi | İsteğe bağlı, özel hızlar için gerekli |
| Xiaomi HyperOS 1 ve 3 | ✅ Çalışıyor | 🧪 Yalnızca HyperOS 3, her telefonda değil | İsteğe bağlı, özel hızlar için gerekli |
| Xiaomi HyperOS 2 ve MIUI | ⚠️ Yazılım sürümüne bağlı | — | İsteğe bağlı |
| Nothing OS | ✅ Phone (3a)'da test edildi | 🧪 Yeni, test edecek kişi aranıyor | **Gerekli** |
| LineageOS tabanlı ROM'lar, Pixel | 🧪 Yeni, test edecek kişi aranıyor | 🧪 Yeni, test edecek kişi aranıyor | **Gerekli** |
| Lenovo ZUI | 🧪 Yeni, test edecek kişi aranıyor | 🧪 Yeni, test edecek kişi aranıyor | **Gerekli** |
| Diğer markalar | ⚠️ Çalışması garanti değil | — | Önerilir |

Test edilen modeller ve bilinen sınırlar [cihaz ayrıntılarında](docs/DEVICES.md) (İngilizce). Telefonunuz listede yok mu? [Sonucunuzu bize yazın](https://github.com/mahmutaunal/Adaptive-Hz/issues/new?template=device_support.md).

## Kurulum

Kurulum birkaç dakika sürer. Bir kez [ADB](https://developer.android.com/tools/adb) kurulu bir bilgisayar ya da telefonunuzda Shizuku uygulaması gerekir. Root'lu telefonlarda 2. adımı uygulama sizin için yapabilir.

1. **Uygulamayı yükleyin.** [Sürümler sayfasından](https://github.com/mahmutaunal/Adaptive-Hz/releases) APK dosyasını indirip telefonunuzda açın.
2. **Yenileme hızını değiştirme izni verin.** İki yoldan birini seçin:

   - **Bilgisayarla:** USB hata ayıklamayı açın, telefonu bilgisayara bağlayın ve şu komutu çalıştırın:

     ```bash
     adb shell pm grant com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS
     ```

   - **Bilgisayarsız:** [Shizuku](https://shizuku.rikka.app/) uygulamasını yükleyin ve kablosuz hata ayıklama ile başlatın; nasıl yapılacağını Shizuku uygulaması gösterir. Adaptive Hz'in kurulum ekranında önce **Shizuku izni ver**, sonra **Shizuku ile İzin Ver** düğmesine dokunun. Bunun için 2.5.0 beta'dan daha yeni bir sürüm gerekir.

3. **Erişilebilirlik hizmetini açın.** Telefonun ayarlarında **Erişilebilirlik → Yüklü uygulamalar → Adaptive Hz** yolunu izleyin. Uygulama, ekrana dokunduğunuzu bu hizmetle anlar.
4. Uygulamada **bir mod seçin**. Telefonunuz arka plandaki uygulamaları kapatıyorsa **Kararlılık Modu**'nu da açın.

<details>
<summary>Bir şey çalışmıyorsa</summary>

- **Android, erişilebilirlik ayarının kısıtlandığını söylüyorsa:** Adaptive Hz'in uygulama bilgileri sayfasını açın, ⋮ simgesine dokunup **Kısıtlanmış ayarlara izin ver** seçeneğini seçin.
- **ADB komutu veya Shizuku ile İzin Ver Xiaomi telefonda hata veriyorsa:** Geliştirici seçeneklerinde **USB hata ayıklama (Güvenlik ayarları)** seçeneğini de açın.
- **Xiaomi telefonda bir süre sonra duruyorsa:** Adaptive Hz için pil tasarrufunu **Kısıtlama yok** yapın ve **Otomatik başlatma**'yı açın.
- **Hâlâ çözemediniz mi?** [Soru-cevap bölümünde](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/q-a) sorun.

</details>

> **Önemli:** Uygulamayı kaldırmadan önce içinden **kapatın**. Yoksa telefon son yenileme hızında kalabilir. Böyle olursa telefonun ekran ayarlarından yeniden bir hız seçin.

### Shizuku

[Shizuku](https://shizuku.rikka.app/), uygulamalara root olmadan ek yetki verir. Samsung ve Xiaomi'de isteğe bağlıdır ve iki şey kazandırır:

- **Daha doğru dokunma algılama.** Altyazılar ve animasyonlar dokunma sanılmaz, videolar düşük hızda kalır.
- **Özel yenileme hızları.**

LineageOS tabanlı ROM'lar, Pixel, Nothing OS ve Lenovo ZUI'de bütün modlar için gereklidir. Kullanmak için Shizuku'yu başlatın, Adaptive Hz'i açın ve izni verin. Root yoksa Shizuku'yu genellikle telefon her yeniden başladığında tekrar başlatmanız gerekir.

## Yenilikler

**2.5.0 beta**
- Özel yenileme hızları; dokunma ve bekleme için ayrı ayrı seçilebilir
- LineageOS tabanlı ROM'lar, Pixel, Nothing OS ve Lenovo ZUI için ilk destek
- Daha düzgün çalışma: Yazı yazarken hız gidip gelmiyor, bir uygulamanın profili sonrakini etkilemiyor
- Shizuku ile daha güvenilir dokunma algılama ve daha iyi tanılama

**Önceki sürümler**
- **2.3.0:** Yeni tasarım ve isteğe bağlı güncelleme kontrolü
- **2.2.0:** Dokunma sonrası ayarlanabilir gecikme
- **2.1.0:** Shizuku ile dokunma algılama
- **2.0:** Uygulama bazlı profiller ve tanılama

Tüm geçmiş [değişiklik günlüğünde](CHANGELOG.md) (İngilizce).

## Projeye destek olun

Adaptive Hz'i yalnızca Samsung telefonlarda test edebilen tek bir geliştirici yapıyor. Bu yüzden cihaz desteğinin çoğu, uygulamayı deneyip sonucunu yazan kişilerden geliyor. Yardım etmek için kod yazmanız gerekmez.

- **Test edin.** Uygulamayı bir gün kullanıp [sonucunuzu paylaşın](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/show-and-tell). "Her şey çalışıyor" demek de işe yarar. En çok LineageOS, Pixel, Lenovo ve HyperOS 2 sonuçlarına ihtiyaç var.
- **Hata bildirin.** [Kayıt açın](https://github.com/mahmutaunal/Adaptive-Hz/issues/new/choose) ve **Ayarlar → Tanılama → Raporu kopyala** ile aldığınız metni ekleyin ya da hazır bir e-posta için **Ayarlar → Geliştiriciye yazın** bölümünü kullanın.
- **Öneride bulunun.** [Fikirler](https://github.com/mahmutaunal/Adaptive-Hz/discussions/categories/ideas) bölümüne yazın.
- **Çevirin.** Bir dili iyileştirin veya yenisini ekleyin. Uygulamadaki metinler tek bir [dosyada](app/src/main/res/values/strings.xml).
- **Kod yazın.** [Katkı rehberi](CONTRIBUTING.md) ve [nasıl çalıştığını anlatan belge](docs/HOW_IT_WORKS.md) ile başlayın (İngilizce).
- **Destekleyin.** Projeye yıldız verin, bir arkadaşınıza anlatın veya [sponsor olun](https://github.com/sponsors/mahmutaunal).

### Teşekkürler

- İspanyolca çeviri için [@Forero-0](https://github.com/Forero-0)
- Brezilya Portekizcesi çevirisini gözden geçirdiği ve uygulama bazlı hız önerisi için [@odorizzioficial](https://github.com/odorizzioficial)
- LineageOS ayarlarını bulduğu için [@BlankFX1](https://github.com/BlankFX1)
- Lenovo ZUI'yi ayrıntılı incelediği için [@leoltl](https://github.com/leoltl)
- Hata bildiren, betaları deneyen ve soruları yanıtlayan herkes

## Sık sorulan sorular

**Ne kadar pil tasarrufu sağlar?**
Galaxy A52'de, karışık kullanılan tam günlerde pil tüketimi hep yüksek hızda kullanmaya göre yaklaşık %5–15 daha azdı. Sonuç telefona ve kullanımınıza göre değişir.

**Güvenli mi?**
Uygulama yalnızca Android'in yenileme hızı ayarlarını değiştirir, donanıma veya sistem yazılımına dokunmaz. **Kapalı** seçildiğinde kontrol telefona geri döner. Her telefon her hızı kabul etmez.

**Neleri görebilir?**
Erişilebilirlik hizmeti, uygulamaya ekranda bir şeye dokunulduğunu veya bir şeyin değiştiğini bildirir. Uygulama yazdıklarınızı okumaz ve saklamaz; hesap açmanız gerekmez.

Uygulama, hataları düzeltmek ve hangi telefonlarda çalışma gerektiğini görmek için Google Firebase üzerinden hata raporları ve kullanım istatistikleri gönderir. Bunlarda yazdıklarınız yer almaz, istatistikler hangi uygulamaları kullandığınızı söylemez. Reklam ve reklam kimliği yoktur. Bunu istediğiniz zaman **Ayarlar → Gizlilik** bölümünden kapatabilirsiniz; her şey aynı şekilde çalışır. Gönderilenlerin tam listesi [gizlilik politikasında](PRIVACY.md), izinler [izin listesinde](docs/PERMISSIONS.md) (İngilizce).

**Hız neden bazen seçtiğimden farklı oluyor?**
Son sözü telefon söyler. Pil tasarrufu, ısınma, kilit ekranı veya bir video hızı geçici olarak düşürebilir.

## Diğer belgeler

Bu belgeler İngilizcedir: [Değişiklik günlüğü](CHANGELOG.md) · [Cihaz ayrıntıları](docs/DEVICES.md) · [Nasıl çalışır](docs/HOW_IT_WORKS.md) · [İzinler](docs/PERMISSIONS.md) · [Gizlilik](PRIVACY.md) · [Destek](SUPPORT.md) · [Güvenlik](SECURITY.md) · [Davranış kuralları](CODE_OF_CONDUCT.md)

## Lisans

Adaptive Hz, [PolyForm Noncommercial License 1.0.0](LICENSE) ile ticari olmayan kullanım için açık kaynaktır. Kısaca:

- Ticari olmayan amaçlarla kullanabilir, inceleyebilir, değiştirebilir ve paylaşabilirsiniz.
- Yazılı izin almadan para kazanamazsınız. Örneğin uygulamayı satamaz veya reklamlı bir kopyasını yayınlayamazsınız.
- Aynı kurallar "Adaptive Hz" adı ve logosu için de geçerlidir.

Ticari kullanım için [AlpWare Studio](https://www.alpwarestudio.com/en/products/adaptive-hz/) ile iletişime geçin. Bu özet, [lisans metninin](LICENSE) (İngilizce) yerini tutmaz.

[AlpWare Studio](https://www.alpwarestudio.com/en/products/adaptive-hz/) tarafından özenle geliştirildi.
