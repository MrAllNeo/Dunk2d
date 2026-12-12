# dunk2d 🏀

Çevrimdışı, portre ekranda oynanan Android basketbol oyunu. Sağdaki topu aşağı ve hafif sağa çek, soldaki potaya fırlatmak için bırak. Basket oldukça seri devam eder; ilk kaçırışta skor ekranı açılır. Çembere veya panyaya değmeden giren her basket **1 altın** kazandırır.

**[Android APK indir — 0.4.0](https://github.com/MrAllNeo/Dunk2d/raw/refs/heads/main/apk/dunk2d-0.4.0.apk)** · Android 8.0 ve üzeri.

Önceden Sokak Basket yüklüyse silmeden güncelle. Ekrandaki adı dunk2d olur; aynı paket/imza ve kayıt biçimi sayesinde altın, rekor, alınmış/seçili görünümler ve ses tercihleri korunur. Yeni sürüm versionCode5.

| Inferno | Ay galaksisi | Pro Arena / NBA |
|---|---|---|
| ![Alevli set](docs/screenshots/inferno.png) | ![Galaksi seti](docs/screenshots/galaxy.png) | ![Salon seti](docs/screenshots/pro-arena.png) |

[Mağaza ekranı](docs/screenshots/store.png)

## 0.4.0 koleksiyonu

Her kategoride **23 seçenek**: mevcut üç görünüm korunur, **20 yeni top, 20 yeni pota, 20 yeni arka plan** eklenir. Top/pota/saha bağımsız seçilir; bütün görünümler aynı fizik kurallarıyla oynanır.

| Set | Top / pota / ortam |
|---|---|
| Inferno | Canlı alevler, alev çemberi, kor ışıklı saha |
| Ay galaksisi | Neon mor yıldızlı top, hareketli kara delik file, ay zemini ve galaksi |
| Pro Arena / NBA | Deri top, cam pano, profesyonel salon |
| Kutup | Buz kristalleri ve kutup ışıkları |
| Yıldırım | Şimşek desenleri, elektrik çemberi, fırtınalı çatı |
| Orman | Yeşil yaprak/vin desenleri, yağmur ormanı |
| Sakura | Çiçekli pembe top/pota, Japon bahçesi |
| Çöl | Güneş amblemleri, kum taşı ve vaha |
| Okyanus | Dalga desenleri, mercan renkleri, okyanus iskelesi |
| Siber sokak | Neon devreler, hologram pota, siber şehir |
| Magma | Parlayan çatlaklar, volkan çemberi, lav platosu |
| Toksik | Asit yeşili, reaktör potası, laboratuvar |
| Kraliyet | Altın taç, lacivert-altın pano, saray terası |
| Steampunk | Pirinç dişliler, bakır detaylar, hava gemisi hangarı |
| Şeker | Pastel top, şeker halkası, şeker dünyası |
| Samuray | Kızıl desenler, torii pota, dağ tapınağı |
| Mısır | Lapis/güneş/ankh desenleri, altın pano, piramitler |
| Fırtına | Gümüş-mavi desenler, kara bulut potası, kıyı |
| Korsan | Hazine topu, kara inci, gemi güvertesi |
| Grafiti | Canlı boya desenleri, urban pano, köprü altı saha |

Mağaza kategori başına sekiz sayfa kullanır. Önceki/sonraki düğmeleri veya yana kaydırma ile gezinilir. **Küçük resme veya ÖNİZLE'ye dokunmak ücretsiz hareketli set önizlemesini açar.** Önizleme otomatik basket animasyonu oynatır; altın harcamaz/kazandırmaz, görünümü satın almaz ve mevcut oyun serisini değiştirmez. Yeni set önizlemesi uyumlu top/pota/sahayı birlikte gösterir. Satın alma/equip yalnızca seçili kategori için uygulanır.

Toplar 24 gerçek 3D dönüş karesi kullanır. Panya/çember ve ön/arka file ayrı katmanlardır. Kara delik teması fileyi hareketli mor bir girdapla değiştirir; hedefin çarpışma boyutu değişmez. Çok katmanlı top izleri, kıvılcım/yıldızlar ve genişleyen basket halkaları temanın renklerini izler. Alev ve yıldızlar canlı çizilir; dekoratif efektler isabet hesabını etkilemez.

## Korunan oynanış

- İlk 20 atışta uzun kılavuz. Seri skoru20,40,60… oldukça kalan uzunluk0.85 ile çarpılır: %100 → %85 → %72,25 → %61,41… Alt sınır88 mantıksal piksel/5 nokta. Yeni seride uzun kılavuza dönülür.
- Küçük top/çember, geniş hedef konum aralığı, hızlı atış ve hareketli file; dikey pota direği yoktur.
- Satın alınan görünüm tekrar ücretlendirilmez. Bir kategoriye yapılan satın alma diğerini açmaz. İnternet, hesap, reklam veya sunucu gerekmez.
- Gerçek basketbol efektleri ve özgün86BPM hip-hop döngüsü. SES/MÜZİK ayrı kapanır; tercihler kaydedilir. Arka planda müzik ve efektler durur; ses odağı kesintileri yönetilir.

## Performans ve doğrulama

Yerel Android Canvas, bağımlılıksız Java, sabit120Hz fizik. Yalnızca seçili üç büyük görünüm ve ortak file atlasları bellekte tutulur. Mağaza sadece görünür üç kartın küçük resimlerini yükler. Koleksiyon sayısı arttıkça bütün atlaslar belleğe alınmaz. Canlı piksel bütçesi üç mağaza kartı dahil en çok yaklaşık **11,71MiB**; bu toplam süreç belleği değildir.

Efektler sabit tamponları ve önceden oluşturulmuş gradyanları kullanır; çizim içinde yeni bitmap/Path/parçacık nesnesi oluşturulmaz. Görsel efektli tema/önizleme aktifken kare döngüsü çalışır; arka plana geçince durur. Müzik PCM olarak bütünüyle RAM'e yüklenmez. Ayrıntılar ve gerçek kontroller `DOGRULAMA.md` içinde. Gerçek telefonda uzun oturum, pil ve termal profil için ek ölçüm gerekir.

## Derleme

JDK17+, Android SDK platform35/build-tools35.0.0 ve `zip`. Gradle/Maven indirmesi veya oyun motoru runtime'ı yoktur.

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_SDK_ROOT=/path/to/android-sdk
bash build.sh
```

Çıktı: `build/dunk2d-0.4.0.apk`. MinAPI26, targetAPI35. Paket kimliği güncelleme uyumu için `com.berkay.sokakbasket` olarak korunur. Derleme oyun/katalog, Activity açılışı ve ses yaşam döngüsü testlerini, paketleme, zipalign ve imza kontrolünü çalıştırır.

**Özel imzalama anahtarı depoda yoktur.** İlk yerel derleme kendi geliştirme anahtarını üretir. Farklı anahtarla kendi derlediğin APK, yukarıdaki dağıtımın üstüne güncelleme olarak kurulamaz. Dağıtılan sürüm önceki önizlemelerle aynı anahtarı kullanır.

## Varlıkların üretimi

`art-source/themes.json` sabit tema kimlikleri ve paletleri; `build_collection.py` orijinal Blender kaynaklarını genişleterek küre yüzeyi desenlerini, 24 dönüş karesini, pano/çember katmanlarını üretir. `ThemeFx.java` canlı alev/girdap/parçacık geometrisini çizer. Arka planlar built-in image generation ile ayrı ayrı oluşturulmuştur; son istemler `art-source/courts-prompts.json` içindedir. Son WebP varlıklar depodadır; uygulamayı derlemek için görselleri yeniden üretmek gerekmez. Yüksek çözünürlüklü ham PNG ve ara renderlar depoya eklenmez.

```bash
blender -b --python art-source/build_collection.py -- --output /absolute/render-folder
python3 art-source/pack_collection.py /absolute/render-folder
python3 tests/check_collection.py
```

Blender4.3.2 ve Pillow kullanıldı. Müzik/efekt üretim betikleri `audio-source/`, font lisansları ve kayıt kaynakları `licenses/` altındadır. Üçüncü taraf bildirimleri: `NOTICE.md`.
