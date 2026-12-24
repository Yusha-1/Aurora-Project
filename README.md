# Otopark Otomasyon Projesi

Java Swing ile yazılmış, 3 katlı ve 90 araçlık bir otoparkın giriş, çıkış,
ücret ve kayıt işlemlerini yöneten dönem sonu projesi.

## Özellikler
- Araç girişi ve çıkışı, ücretin otomatik hesaplanması
- Kat kat park yeri haritası, doluluk ve günlük gelir bilgisi
- Araç sahibi, park yeri, tarife ve çıkış zamanı güncelleme
- Plaka, park yeri, tarih aralığı ve içerideki araçlara göre sorgulama
- Giriş saatine veya ücrete göre sıralama
- Kayıtların `otopark.txt` dosyasına otomatik kaydedilmesi ve geri yüklenmesi
- Plaka, isim, telefon, tarih ve tarife için giriş kontrolleri

## Uygulama Ekranları

### Kontrol paneli
Katlardaki boş ve dolu yerler, günlük gelir, hızlı giriş ve çıkış.

![Kontrol paneli](docs/kontrol-paneli.png)

### Sorgulama
Plaka, park yeri, tarih aralığı ve içerideki araçlara göre arama.

![Sorgulama](docs/sorgulama.png)

### Sıralama
Kayıtlar giriş saatine göre merge sort, ücrete göre quick sort ile sıralanır.

![Sıralama](docs/siralama.png)

### Güncelleme ve silme
Araç sahibi, park yeri, tarife ve çıkış zamanı işlemleri.

![Güncelleme ve silme](docs/guncelle-sil.png)

## Veri Yapıları ve Algoritmalar
| Yapı / Algoritma | Kullanıldığı yer | Karmaşıklık |
|---|---|---|
| Çift hash tablosu | Araçlar, park yerleri, içerideki kayıtlar | Ortalama O(1) |
| Min-heap | En küçük numaralı boş park yeri | O(log n) |
| Bağlı liste | Çıkış yapmış kayıtlar, sorgu sonuçları | Sona ekleme |
| Merge sort | Giriş saatine göre sıralama | O(n log n) |
| Quick sort | Ücrete göre sıralama | Ortalama O(n log n) |

## Klasör Yapısı
```
src/otopark
├── arayuz      Pencere ve sekmeler
├── islemler    Sıralama ve sorgulama
├── kutuphane   Kayıt ID üretimi ve süre hesabı
├── model       Arac, ParkYeri, GirisKaydi, Tarife
├── yapilar     BagliListe, CiftHashTablosu, MinYigin
└── yonetim     OtoparkYonetici (iş kuralları ve TXT kaydı)
```

## Derleme ve Çalıştırma
Proje klasöründe:
```
javac -encoding UTF-8 -sourcepath src -d target/classes src/otopark/arayuz/AnaPencere.java
java -cp target/classes otopark.arayuz.AnaPencere
```
VS Code'da `AnaPencere.java` açılıp **Run** düğmesine de basılabilir.
İlk çalıştırmada örnek veriler yüklenir.

## Grup Üyeleri
- Cuma Yuşa Karakaş: Yönetim,arayüz(durum paneli)
- Muhammed Emin Akil: Giriş kaydı, tarife, TXT kayıt işlemleri
- İsrafil Polat: Arayüz, park yeri,  sorgulama
- Yusuf Talha Beyazoğlu: Araç,arayüz, sıralama
