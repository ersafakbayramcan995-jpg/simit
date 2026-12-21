# Simit Client — v0.3.0

Minecraft Java Edition **1.21.11** için Fabric tabanlı, koyu mor temalı istemci-side HUD/modül menüsü başlangıcı.

## Bu sürümde

- Sağ SHIFT ile açılan Simit Client menüsü
- Koyu tema ve mor vurgu rengi
- Menüden açılıp kapatılabilen modüller
- FPS göstergesi (FPS artırıcı optimizasyon değildir; FPS bilgisini gösterir)
- W/A/S/D tuş göstergesi
- Sol/sağ tıklama CPS sayacı
- Zırh dayanıklılığı HUD'u
- Nişangâhın doğrudan hedeflediği varlık için Target HUD
- Koordinat göstergesi
- İstemci tarafında Fullbright ve Zoom seçenekleri
- Auto Miner: tek ve çok oyunculuda normal Minecraft blok kırma/hareket etkileşimlerini kullanarak öndeki iki bloktan iki blok yüksekliğinde tünel açmayı dener, bir blok ilerler; lav, kırılamayan blok veya güvenli olmayan zemin algılarsa sağa döner. Çok oyunculuda sunucunun izinleri, korumalı alanları ve kuralları geçerlidir; engellenen kırma denemesi zaman aşımına uğrayınca sağa döner
- Modül ayarlarını `config/simitclient.properties` dosyasına kaydetme

## Gereksinimler

- Minecraft Java Edition 1.21.11
- Java JDK 21
- Fabric Loader 1.21.11 ile uyumlu sürüm
- Fabric API 1.21.11 ile uyumlu sürüm
- Gradle 9.2 veya uyumlu Gradle dağıtımı

## Derleme (Windows)

1. JDK 21 kurulu olduğundan emin ol.
2. Bilgisayarda Gradle 9.2 veya daha yeni bir uyumlu Gradle sürümü kurulu olsun.
3. Bu klasörde Komut İstemi aç.
4. `build.bat` dosyasını çalıştır veya `gradle build` komutunu gir.
5. Başarılı derlemeden sonra JAR dosyası `build\libs` klasöründe oluşur.

## Minecraft'a kurulum

1. Minecraft 1.21.11 için Fabric Loader profilini kur.
2. Uyumlu Fabric API JAR dosyasını `.minecraft\mods` klasörüne koy.
3. Derlenen `simit-client-0.3.0.jar` dosyasını da `.minecraft\mods` klasörüne koy.
4. Minecraft Launcher'dan Fabric 1.21.11 profilini başlat.
5. Oyunda **Sağ SHIFT** tuşuyla menüyü aç.

## Notlar

Bu sürüm HUD, kişisel görsel yardımcılar ve Auto Miner üzerine kuruludur. Auto Miner çok oyunculuda da normal Minecraft istemci etkileşimlerini kullanır. Sunucu blok kırmayı reddederse veya alan korumalıysa bunu aşmaya çalışmaz; denemeyi durdurup sağa döner. Sunucu kurallarına uy ve yalnızca otomasyona izin verilen sunucularda kullan. Reach, Aim Assist, Auto Clicker, duvar arkasından ESP/Tracers/Chams gibi diğer oyunculara karşı haksız avantaj sağlayan modüller eklenmez. CPS Counter yalnızca tıklama hızını ölçer; otomatik tıklama yapmaz. Auto Miner kullanılırken oyuncunun yönü, kazılan bloğun ön yüzüne göre ayarlanır; lav, kırılamayan blok ve güvenli zemin kontrolü yapılır.
