# Clean View — Kullanım Kılavuzu

**Clean View**, IntelliJ tabanlı IDE'ler için sade bir okuma panelidir. Açık olan dosyayı
(veya yapıştırdığın herhangi bir metni) tek yazı tipi, tek renk ve beyaz zemin üzerinde gösterir:
sözdizimi renkleri, dalgalı altçizgiler, satır içi ipuçları, kenar ikonları, girinti çizgileri
yok. Sadece metin — okumak, sunmak veya ekran paylaşmak için temiz bir görünüm.

> Clean View yalnızca IDE'de zaten açık olan veya panodaki metni **okur**. Hiçbir şeyi
> saklamaz, hiçbir yere göndermez.

---

## İçindekiler

1. [Kurulum](#kurulum)
2. [Hızlı başlangıç](#hızlı-başlangıç)
3. [Kısayollar](#kısayollar)
4. [Nasıl çalışır](#nasıl-çalışır)
   - [Sayfalama (satır satır kesme)](#sayfalama-satır-satır-kesme)
   - [Yazı tipi](#yazı-tipi)
   - [Punto / zoom](#punto--zoom)
   - [Uzun satırlar](#uzun-satırlar)
5. [Sık sorulanlar / sorun giderme](#sık-sorulanlar--sorun-giderme)

---

## Kurulum

Mağaza erişimi olmadan, diskten kurulum:

1. Proje klasöründe paketi derle:

   ```powershell
   gradle buildPlugin
   ```

2. IDE'de **Settings → Plugins → ⚙ → Install Plugin from Disk…**
3. `build\distributions\clean-view-0.1.4.zip` dosyasını seç.
4. IDE'yi yeniden başlat.

Güncelleme de aynı yolla olur: yeni sürümü derle, diskten kur, yeniden başlat — eski sürümün
üstüne gelir.

---

## Hızlı başlangıç

1. Sağdaki **Clean View** araç penceresini aç (veya `Ctrl+Alt+Shift+R`).
2. **Load active file** düğmesine bas; o an açık olan dosya panele temiz haliyle yüklenir.
   - Konsol çıktısı gibi bir metni okumak için **Load from clipboard**.
3. Tam ekran okuma için bir dosyadayken `Ctrl+Alt+Shift+Z` (veya editörde **sağ tık →
   Clean View: Toggle Full Screen**). Çıkmak için `Esc`.
4. Yazıyı büyütüp küçültmek için `+` / `-`, varsayılana dönmek için `0`.

---

## Kısayollar

### Genel (her yerde çalışır)

| Kısayol | Ne yapar |
| --- | --- |
| `Ctrl+Alt+Shift+Z` | Tam ekran okuyucuyu aç/kapat (aktif dosyayı yükler) |
| `Ctrl+Alt+Shift+R` | Yan paneli aç/kapat (aktif dosyayı yükler) |
| `Esc` | Tam ekranı kapat |

### Menüden (kısayolsuz, hiçbir şeyle çakışmaz)

- Editörde **sağ tık → Clean View: Toggle Full Screen**
- **Tools → Clean View** → Toggle Side Panel / Load From Clipboard / Toggle Full Screen
- Yan paneldeki **Load active file** ve **Load from clipboard** düğmeleri

### Görünüm içinde (odaktayken)

Tam ekran açıldığında odak zaten görünümdedir; yan panelde bir kez içine tıkla.

| Tuş | Ne yapar |
| --- | --- |
| `PageDown` / `PageUp` / `Space` | Sonraki / önceki sayfa (tam satır, üst üste binmez) |
| `↑` / `↓` | Bir satır yukarı / aşağı |
| `Ctrl+Home` / `Ctrl+End` | İlk / son sayfa |
| `←` / `→` | Sola / sağa kaydır (uzun satırlar için) |
| `+` / `-` | Yazıyı büyüt / küçült |
| `0` | Puntoyu varsayılana döndür |
| `Ctrl` + fare tekerleği | Yakınlaştır / uzaklaştır |
| `Shift` + fare tekerleği | Yana kaydır |

> Genel kısayolları değiştirmek için **Settings → Keymap** → arama kutusuna "Clean View" yaz.
> Çakışma varsa IDE kırmızıyla gösterir.

---

## Nasıl çalışır

### Sayfalama (satır satır kesme)

Clean View metni **sayfa sayfa** gösterir, piksel piksel kaydırmaz:

- Bir sayfa = ekrana sığan **tam satır** sayısıdır. Alt kenarda yarım satır kırpılmaz.
- `PageDown` bir sonraki sayfaya geçer; bir sayfada görünen satır **sonraki sayfada tekrar
  etmez** (üst üste binme yok).
- Sonda yalnızca birkaç satır kaldıysa, son sayfa **sadece o kalan kısmı** gösterir (üste
  yaslı); ekranı doldurmak için geriye çekilmez.
- `↑` / `↓` ile tek tek satır kaydırabilir, fare tekerleğiyle birkaç satır oynayabilirsin.

Sayfadaki satır sayısı pencere boyutuna ve puntoya göre otomatik hesaplanır. Punto küçüldükçe
bir sayfaya daha çok satır sığar.

### Yazı tipi

Metin, plugine gömülü **IBM Plex Mono** ile çizilir. Böylece yazı tipi sistemde kurulu olsun
olmasın her zaman aynı, net ve okunması kolay gelir; `I` / `l` / `1` gibi benzer karakterler
birbirinden ayrışır. (Font gömülemezse JetBrains Mono / Consolas gibi kurulu bir eşdeğerine
düşer.)

### Punto / zoom

Punto, panelin üstündeki **Size** kutusundan, `+` / `-` tuşlarından veya `Ctrl` + fare
tekerleğinden ayarlanır (8–28 arası).

- Seçtiğin punto **yan panel ve tam ekran arasında ortaktır**.
- Bir sonraki açılışta ve IDE'yi kapatıp açtığında **hatırlanır**.
- `0` ile varsayılana (15) dönersin.

### Uzun satırlar

Satır kaydırma (wrap) yoktur; kod satırları olduğu gibi durur. Ekrana sığmayan uzun bir satırı
görmek için:

- Yazıyı `-` ile küçült (satır sığana kadar), veya
- `←` / `→` ya da `Shift` + fare tekerleğiyle yana kaydır.

---

## Sık sorulanlar / sorun giderme

**`Ctrl+Alt+Shift+Z` çalışmıyor / başka bir şey oluyor.**
Keymap'te başka bir eklenti/aksiyon aynı tuşu kullanıyor olabilir. **Settings → Keymap** →
"Clean View" ile kontrol et; çakışan satır kırmızı görünür, oradan yeni bir tuş ata. Alternatif
olarak editörde **sağ tık → Clean View: Toggle Full Screen** her zaman çalışır.

> Not: Eski `Ctrl+Alt+Shift+V` IDE'nin "Paste Simple" (biçimsiz yapıştır) varsayılanıyla
> çakıştığı için tam ekran `Ctrl+Alt+Shift+Z`'ye taşındı.

**Yazı tipi beklediğim gibi değil.**
Gömülü IBM Plex Mono kullanılıyor. Font okunamaz/eksikse plugin kurulu bir monospace'e düşer;
bu durumda IDE'nin fontlarının bozuk olmadığından emin ol.

**Panel boş / "No file is open" yazıyor.**
Önce bir dosya sekmesine geç, sonra **Load active file** (veya `Ctrl+Alt+Shift+R`). Pano
boşsa **Load from clipboard** "The clipboard is empty." gösterir.

**Metin güncellenmedi.**
Clean View anlık görüntü yükler; dosya değişince tekrar **Load active file** yap.

---

Sürüm 0.1.4 · Apache License 2.0 · Gömülü font: IBM Plex Mono (SIL OFL 1.1)
