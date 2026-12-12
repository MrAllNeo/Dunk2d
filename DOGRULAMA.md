# dunk2d 0.4.0 — doğrulama

12 Aralık 2026. `com.berkay.sokakbasket`, versionCode5; minAPI26, targetAPI35. Görünen uygulama adı dunk2d. Kaynak sürümü 0.3.0'dan geliştirildi.

## Derleme ve otomatik kontroller

- Engine/Wallet: **160176 kontrol**; 10000 ulaşılabilir atış, çarpışma/skor/altın, kılavuzun her20 skorda0.85 ile azalması ve 5 nokta alt sınırı. Fizik ve kılavuz algoritması 0.3.0 ile aynı.
- Catalog: **431 kontrol**; 69 öğenin tümü, isimlerin benzersizliği, fiyatlar, satın alma/ücretsiz yeniden donatma, kategorilerin bağımsızlığı,23.bit sahipliği, bozuk indisler ve eski3bit kayıt biçimi. Sekiz sayfada23öğenin tamamı bir kez listelenir.
- MainActivity: **123 sözleşme regresyon kontrolü**; SDK26/29/30–36 dalları, decor/controller yokluğu ve görünümün bağlı/ayrılmış durumları. Bildirilen açılış hatasına karşı0.2.1 düzeltmesi aynen korunur. Bu test doubles çalışması gerçekAndroid16 emülatör/cihaz testi değildir.
- GameAudio: **30 sözleşme kontrolü**; ayrı müzik/efekt anahtarları, arka plan, asenkron hazırlık, ses odağı, descriptor kapatma ve tekrar çağrılabilir temizlik. Ses yaşam döngüsü kodu0.3.0 ile aynı.
- Görseller: **161 koleksiyon dosyası** çözüldü;23 farklı saha,23top×24=552benzersiz dönüş karesi, pano/çember katmanları ve önizleme ölçüleri doğrulandı. Ortak iki16karelik file atlası korunur. Kontrol: `python3 tests/check_collection.py`.
- APK paket/zipalign/v2-v3 imza kontrolü geçti. Aynı paket ve özel geliştirme anahtarı kullanılır; anahtar public depoya dahil edilmez.

APK SHA-256: `d8aae421e751d7a3716e9ec47b2afb10a31fb84fd88ad6d6910d6c5e976e801d`.

## Kaynak ve bellek sınırları

Her kategoride23öğe bulunmasına rağmen yalnızca seçili büyük saha/top/pota, iki ortak file atlası ve görünen üç mağaza kartının küçük resimleri tutulur. Hesaplanan üst canlı piksel bütçesi **11,71MiB**'dir; bu toplam Android süreç belleği değildir. Önizleme aynı cache'i geçici set için kullanır; kapatınca satın alınmış seçime döner. PNGham kaynakları APK'da yoktur.

Kılavuz, iz ve parçacıklar sabit tamponlardır. Tema efektleri önceden oluşturulmuş23gradyan ve yeniden kullanılan Path/Matrix/Paint nesneleriyle çizilir. Çizim içinde yeni efekt nesnesi veya bitmap üretilmez. Canlı efekt/önizleme için ekran ön plandayken kare döngüsü çalışır; arka planda callback ve ses durur. Mağazada yalnızca görünür üç thumbnail açılır. Dikey direk yoktur.

Android emülatörü sanal CPU/sessiz ses çıkışı kullanır. Fiziksel telefon ses dengesi, uzun oturum/ısı/pil ve üreticiye özel davranışlar ayrıca değerlendirilmelidir. Sıfır sızıntı/sabitFPS garantisi verilmez.

## Atlas boyutu optimizasyonu

20 yeni topun atlasları WebPquality95 ile sıkıştırıldı. Toplam8123724bayttan2858436bayta indi; bütün alfa örnekleri birebir korundu. Oyun boyutuna yakın30piksel örneklerde en büyük RGBRMS farkı1,88/255 oldu. Küçük mağaza top resimleri kayıpsız kaldı. Kaynak Blender renderları yeniden üretilebilir; paketleme betiği aynı kodlamayı kullanır. APK boyutu 10920654bayt.

## Android10 / API29 uygulama kontrolü

- 0.3.0 üzerine0.4.0 kurulum sonucu başarıyla alındı; aynı imza/paket ve eski35altın/7rekor/seçili mavi top kaydı korundu. İlk emülatör oturumunda SystemUI ANR penceresi görüldü; bu app açılışı için gerçekAndroid16 testi olarak sunulmaz.
- Temiz API29 oturumunda final **10920654bayt** APK yüklendi. Ana menüde dunk2d adı ve yeni marka yazısı görüldü. Sekiz sayfalık mağazada ilk üç yeni set ve son21/22kimlikleri kontrol edildi; grafiti seti ve profesyonel salon önizlemesi açıldı.
- Inferno ve galaksi önizlemelerinde2saniye sonra yapılan ilk ekran yakalamaları siyah kare verdi. Aynı sahneler12saniye beklenen tekrarda düzgün çizildi; siyah karelerin kesin nedeni belirlenmedi. İlgili loglarda uygulamaya ait fatalexception/crash/ANR bulunmadı. Bu nedenle anlık ilk yükleme davranışı gerçek cihazda da gözlenmelidir.
- Ücretsiz önizlemelerden sonra normal ilk deliksiz basket oynandı: seri1, altın1. Satın alınmış/seçili görünüm kayıtları başlangıç değerinde kaldı; önizleme altın kazandırmadı/harcamadı.
- Galaksi önizlemesinde bir meminfo örneği **49387KiB PSS**,1Activity. Önceki örnek45837KiB. Bu kısa örnekler uzun süreli sızıntı ispatı değildir.
- Donanım hızlandırmasız TCG ve sanal GPU kullanılan emülatörde314karelik gfxinfo örneği: medyan150ms,p90=300ms,%100janky. Bu ortamda gerçek telefon akıcılığı doğrulanmış değildir; düşük donanım FPS/pil/termal profili için fiziksel cihaz ölçümü gerekir.

Depodaki `docs/screenshots/` görselleri gerçek emülatör ekranlarıdır; yapay bir UI maketi değildir.

Son mağaza sayfasından22kimlikli Grafiti topu için ayrı sentetik test kaydı kullanıldı:1000altın/rekor7/eski üç top sahipliği7. Satın alma955altın,selected1=22,owned1=4194311 yaptı. Zorla kapatma ve soğuk yeniden açılıştan sonra bu değerler korundu; saha ve pota sahiplikleri1,seçimleri0olarak kaldı. Böylece en yüksek sahiplik biti ve kategoriye özel satın alma UI üzerinden de kontrol edildi.
