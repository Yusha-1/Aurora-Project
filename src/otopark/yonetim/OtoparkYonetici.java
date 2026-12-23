package otopark.yonetim;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files; 
import java.nio.file.Path;
import java.nio.file.Paths;   
import java.time.LocalDateTime;
import otopark.model.Arac;
import otopark.model.GirisKaydi;
import otopark.model.ParkYeri;
import otopark.model.Tarife;
import otopark.yapilar.BagliListe;
import otopark.yapilar.CiftHashTablosu;
import otopark.yapilar.MinYigin;

public class OtoparkYonetici {

    private final CiftHashTablosu<String, ParkYeri> parkYerleri = new CiftHashTablosu<>();
    private final MinYigin<ParkYeri> bosYerler = new MinYigin<>((a, b) -> yerNoKarsilastir(a.getYerNo(), b.getYerNo()));
    private final CiftHashTablosu<String, Arac> araclar = new CiftHashTablosu<>();
    private final CiftHashTablosu<String, GirisKaydi> aktifGirisler = new CiftHashTablosu<>();
    private final BagliListe<GirisKaydi> tamamlananlar = new BagliListe<>();
    private final CiftHashTablosu<String, Boolean> kullanilmisYerler = new CiftHashTablosu<>();

    private Tarife guncelTarife;

    public OtoparkYonetici(Tarife baslangicTarifesi) {
        this.guncelTarife = baslangicTarifesi;
    }

    public static String plakaNormalize(String plaka) {
        if (plaka == null || plaka.trim().isEmpty()){
            throw new IllegalArgumentException("Plaka boş olamaz.");
        }
        return plaka.replaceAll("\\s+", "").toUpperCase(java.util.Locale.ROOT);
    }

    public static boolean plakaGecerliMi(String p) {
         if (p == null || !p.matches("(0[1-9]|[1-7][0-9]|8[01])[A-PR-VYZ]{1,3}[0-9]{2,4}")) {
            return false;
        }
        if (p.matches(".*[A-Z]0+")) return false;
        int harf = p.replaceAll("[^A-Z]", "").length();
        int rakam = p.length() - 2 - harf;          // baştaki 2 hane il kodu
        if (harf == 1) return rakam == 4;
        if (harf == 2) return rakam == 3 || rakam == 4;
        return rakam == 2 || rakam == 3;            // 3 harf
    }

    private static String yerNoNormalize(String yerNo){
        if (yerNo == null || yerNo.trim().isEmpty()){
            throw new IllegalArgumentException("Park yeri numarası boş olamaz.");
        }
        return yerNo.replaceAll("\\s+", "").toUpperCase(java.util.Locale.ROOT);
    }

    public static String adKontrol(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Sahip adı boş olamaz.");
        }
        ad = ad.trim().replaceAll("\\s+", " ");
        if (ad.length() < 2 || ad.length() > 40) {
            throw new IllegalArgumentException("Sahip adı 2 ile 40 karakter arasında olmalı.");
        }
        if (!ad.matches("\\p{L}+( \\p{L}+)*")) {
            throw new IllegalArgumentException("Sahip adında sadece harf ve boşluk olabilir.");
        }
        String kucuk = ad.toLowerCase(java.util.Locale.forLanguageTag("tr-TR"));
        if (kucuk.matches(".*(.)\\1\\1.*")) {
            throw new IllegalArgumentException("Sahip adında aynı harf art arda 2'den fazla yazılamaz.");
        }
        return ad;
    }

    public static String telefonKontrol(String telefon) {
        if (telefon == null || telefon.trim().isEmpty()) {
            throw new IllegalArgumentException("Telefon boş olamaz.");
        }
        telefon = telefon.replaceAll("[\\s()-]", "");
        if (!telefon.matches("05[0-9]{9}")) {
            throw new IllegalArgumentException("Telefon 05 ile başlamalı ve tam 11 rakam olmalı. Örnek: 0550 504 54 56");
        }
        return telefon;
    }

    private static int yerNoKarsilastir(String a, String b){
        try {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    public void parkYeriEkle(String yerNo){
        yerNo = yerNoNormalize(yerNo);
        if (!yerNo.matches("[1-3][A-C](0[1-9]|[1-9][0-9])")) {
            throw new IllegalArgumentException("Geçersiz park yeri: " + yerNo + " (Örnek: 1A11 - kat 1-3, blok A-C, numara 01-99)");
        }
        if (parkYerleri.iceriyor(yerNo)){
            throw new IllegalStateException("Bu park yeri zaten kayıtlı: " + yerNo);
        }
        ParkYeri yer = new ParkYeri(yerNo);
        parkYerleri.koy(yerNo, yer);
        bosYerler.ekle(yer);
    }

    public void aracEkle(String plaka, String sahipAdi, String telefon) {
        plaka = plakaNormalize(plaka);
        if (!plakaGecerliMi(plaka)){
            throw new IllegalArgumentException("Geçersiz plaka: " + plaka + "(Örnek : 34ABC123)");
        }
        sahipAdi = adKontrol(sahipAdi);
        telefon = telefonKontrol(telefon);
        if (araclar.iceriyor(plaka)){
            throw new IllegalStateException("Bu plaka zaten kayıtlı: " + plaka);
        }
         araclar.koy(plaka, new Arac(plaka, sahipAdi, telefon));
    }

    public GirisKaydi girisYap(String plaka, LocalDateTime zaman) {
        plaka = plakaNormalize(plaka);
        if (zaman == null) {
            throw new IllegalArgumentException("Giriş zamanı boş olamaz.");
        }
        Arac arac = araclar.getir(plaka);
        if (arac == null) {
            throw new IllegalStateException("Araç kayıtlı değil: " + plaka);
        }
        if (aktifGirisler.iceriyor(plaka))  {
            throw new IllegalStateException("Bu araç zaten içeride, ikinci açık giriş oluşturulamaz: " + plaka);
        }
        if (bosYerler.bosMu()) {
            throw new IllegalStateException("Otopark dolu.");
        }
        ParkYeri yer = bosYerler.cikar();
        GirisKaydi kayit = new GirisKaydi(arac, yer, guncelTarife, zaman);
        kullanilmisYerler.koy(yer.getYerNo(), Boolean.TRUE);
        aktifGirisler.koy(plaka, kayit);
        return kayit;
    }

    public GirisKaydi girisYap(String plaka, String yerNo, LocalDateTime zaman) {
    plaka = plakaNormalize(plaka);
    yerNo = yerNoNormalize(yerNo);
    if (zaman == null) {
        throw new IllegalArgumentException("Giriş zamanı boş olamaz.");
    }
    Arac arac = araclar.getir(plaka);
    if (arac == null) {
        throw new IllegalStateException("Araç kayıtlı değil: " + plaka);
    }
    if (aktifGirisler.iceriyor(plaka)) {
        throw new IllegalStateException("Bu araç zaten içeride: " + plaka);
    }
    ParkYeri yer = parkYerleri.getir(yerNo);
    if (yer == null || yer.isDolu()) {
        throw new IllegalStateException("Park yeri uygun değil: " + yerNo);
    }
    bosYerler.sil(yer);
    GirisKaydi kayit = new GirisKaydi(arac, yer, guncelTarife, zaman);
    kullanilmisYerler.koy(yerNo, Boolean.TRUE);
    aktifGirisler.koy(plaka, kayit);
    return kayit;
    }

    public GirisKaydi cikisYap(String plaka, LocalDateTime zaman){
        plaka = plakaNormalize(plaka);

        GirisKaydi kayit = aktifGirisler.getir(plaka);
        if (kayit == null) {
            throw new IllegalStateException("Bu plakayla içeride araç yok: " + plaka);

        }
        kayit.cikisYap(zaman);
        bosYerler.ekle(kayit.getParkYeri());
        aktifGirisler.sil(plaka);
        tamamlananlar.sonaEkle(kayit);
        return kayit;
    }

    public void aracSil (String plaka) {
        plaka = plakaNormalize(plaka);
        if (!araclar.iceriyor(plaka)) {
            throw new IllegalStateException("Araç kayıtlı değil: " + plaka);
        }
        if (aktifGirisler.iceriyor(plaka)) {
            throw new IllegalStateException("Araç şu an içeride, silinemez: " + plaka);
        }
        araclar.sil(plaka);
    }

    public void parkYeriSil(String yerNo){
        yerNo = yerNoNormalize(yerNo);
        ParkYeri yer = parkYerleri.getir(yerNo);
        if (yer == null) {
            throw new IllegalStateException("Park yeri kayıtlı değil: " + yerNo);
        }
        if (yer.isDolu()) {
            throw new IllegalStateException("Park yeri şu an dolu, silinemez: " + yerNo);
        }
        if (kullanilmisYerler.iceriyor(yerNo)) {
            throw new IllegalStateException("Park yeri daha önce kullanılmış, silinemez: " + yerNo);
        }
        parkYerleri.sil(yerNo);
        bosYerler.sil(yer);
    }

    public void sahipGuncelle(String plaka, String yeniAd, String yeniTelefon){
        plaka = plakaNormalize(plaka);
        Arac arac = araclar.getir(plaka);
        if (arac == null) {
            throw new IllegalStateException("Araç kayıtlı değil: " + plaka);
        }
        yeniAd = adKontrol(yeniAd);
        yeniTelefon = telefonKontrol(yeniTelefon);
        arac.setSahipAdi(yeniAd);
        arac.setTelefon(yeniTelefon);
    }

    public void cikisZamaniGuncelle(String kayitId, LocalDateTime yeniCikis) {
        if (kayitId == null) {
            throw new IllegalArgumentException("Kayıt ID boş olamaz.");
        }
        if (yeniCikis == null) {
            throw new IllegalArgumentException("Çıkış zamanı boş olamaz.");
        }
        // gelecekteki bir saat girilemez
        if (yeniCikis.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Çıkış zamanı şu andan sonra olamaz.");
        }
        for (GirisKaydi k : tamamlananlar) {
            if (k.getKayitId().equals(kayitId)) {
                // çıkış, girişten önce olamaz
                if (yeniCikis.isBefore(k.getGirisZamani())) {
                    throw new IllegalArgumentException("Çıkış zamanı giriş zamanından önce olamaz.");
                }
                cakismaKontrol(k, yeniCikis, tamamlananlar);
                cakismaKontrol(k, yeniCikis, aktifGirisler.degerler());
                k.cikisZamaniGuncelle(yeniCikis);
                return;
            }
        }
        throw new IllegalStateException("Tamamlanmış kayıt bulunamadı: #" + kayitId);
    }

    // Aynı araç ya da aynı park yeri, aynı saatlerde başka bir kayıtta da görünemez
    private static void cakismaKontrol(GirisKaydi k, LocalDateTime yeniCikis, BagliListe<GirisKaydi> kayitlar) {
        for (GirisKaydi d : kayitlar) {
            if (d == k) continue;
            boolean ayniArac = d.getArac().getPlaka().equals(k.getArac().getPlaka());
            boolean ayniYer = d.getParkYeri() == k.getParkYeri();
            if (!ayniArac && !ayniYer) continue;
            boolean oncekiBitti = !d.isAktif() && !d.getCikisZamani().isAfter(k.getGirisZamani());
            boolean sonraBasladi = !d.getGirisZamani().isBefore(yeniCikis);
            if (!oncekiBitti && !sonraBasladi) {
                throw new IllegalArgumentException("Bu çıkış zamanı başka bir kayıtla çakışıyor: #" + d.getKayitId());
            }
        }
    }

    public void tarifeGuncelle(double saatlikUcret, int ucretsizDakika) {
        this.guncelTarife = new Tarife(saatlikUcret, ucretsizDakika);
    }

    public BagliListe<GirisKaydi> getAktifGirisler() { return aktifGirisler.degerler(); }
    public BagliListe<GirisKaydi> getTamamlananlar() { return tamamlananlar.kopyala(); }
    public BagliListe<Arac> getAraclar() { return araclar.degerler(); }
    public BagliListe<ParkYeri> getParkYerleri() { return parkYerleri.degerler(); }

    public ParkYeri parkYeriBul(String yerNo) { return parkYerleri.getir(yerNoNormalize(yerNo)); }
    public Arac aracBul(String plaka) { return araclar.getir(plakaNormalize(plaka)); }
    public GirisKaydi aktifKayitBul(String plaka) { return aktifGirisler.getir(plakaNormalize(plaka)); }

    public int toplamYerSayisi() { return parkYerleri.boyut(); }
    public int bosYerSayisi() { return bosYerler.boyut(); }
    public int doluYerSayisi() { return parkYerleri.boyut() - bosYerler.boyut(); }
    public Tarife getGuncelTarife() { return guncelTarife; }
    
    //TXT YAZMA OKUMA İŞLEMLERİ(yazan : emin)
 public void dosyayaKaydet(String dosyaYolu) throws IOException {
    try (BufferedWriter w = Files.newBufferedWriter(Paths.get(dosyaYolu), StandardCharsets.UTF_8)) {
        w.write("TARIFE;" + guncelTarife.getSaatlikUcret() + ";" + guncelTarife.getUcretsizDakika());
        w.newLine();
        for (ParkYeri y : parkYerleri.degerler()) {
            w.write("YER;" + y.getYerNo());
            w.newLine();
        }
        for (Arac a : araclar.degerler()) {
            w.write("ARAC;" + a.getPlaka() + ";" + temizle(a.getSahipAdi()) + ";" + temizle(a.getTelefon()));
            w.newLine();
        }
        for (GirisKaydi k : aktifGirisler.degerler()) {
            w.write(kayitSatiri("AKTIF", k));
            w.newLine();
        }
        for (GirisKaydi k : tamamlananlar) {
            w.write(kayitSatiri("TAMAM", k));
            w.newLine();
        }
    }
}
 public void dosyadanYukle(String dosyaYolu) throws IOException {
    Path yol = Paths.get(dosyaYolu);
    if (!Files.exists(yol)) return;
    try (BufferedReader r = Files.newBufferedReader(yol, StandardCharsets.UTF_8)) {
        String satir;
        int satirNo = 0;
        while ((satir = r.readLine()) != null) {
            satirNo++;
            if (satir.trim().isEmpty()) continue;
            String[] p = satir.split(";", -1);
            try {
                switch (p[0]) {
                    case "TARIFE": tarifeGuncelle(Double.parseDouble(p[1]), Integer.parseInt(p[2])); break;
                    case "YER":    parkYeriEkle(p[1]); break;
                    case "ARAC":   araclar.koy(p[1], new Arac(p[1], p[2], p[3])); break;   // eski kayıtlar yüzünden program açılmaz olmasın
                    case "AKTIF":
                    case "TAMAM":  kayitYukle(p); break;
                    default: throw new IllegalArgumentException("Bilinmeyen satır türü: " + p[0]);
                }
            } catch (RuntimeException e) {
                throw new IOException(satirNo + ". satır okunamadı: " + satir + " (" + e.getMessage() + ")", e);
            }
        }
    }
}
  private void kayitYukle(String[] p) {
    Arac arac = araclar.getir(p[2]);
    String ad = p.length > 10 ? p[9] : (arac == null ? "" : arac.getSahipAdi());
    String tel = p.length > 10 ? p[10] : (arac == null ? "" : arac.getTelefon());
    // araç silinmişse ya da plaka başkasına geçmişse geçmiş kayıt kendi sahibiyle görünsün
    if (arac == null || !arac.getSahipAdi().equals(ad) || !arac.getTelefon().equals(tel)) {
        arac = new Arac(p[2], ad, tel);
    }
    ParkYeri yer = parkYerleri.getir(p[3]);
    if (yer == null) throw new IllegalStateException("Kayıttaki park yeri bulunamadı: " + p[3]);

    LocalDateTime giris = LocalDateTime.parse(p[4]);
    LocalDateTime cikis = p[5].equals("-") ? null : LocalDateTime.parse(p[5]);
    Tarife tarife = new Tarife(Double.parseDouble(p[7]), Integer.parseInt(p[8]));
    
       GirisKaydi k = new GirisKaydi(p[1], arac, yer, tarife, giris, cikis, Double.parseDouble(p[6]));
    kullanilmisYerler.koy(yer.getYerNo(), Boolean.TRUE);

    if (k.isAktif()) {
        bosYerler.sil(yer);
        aktifGirisler.koy(arac.getPlaka(), k);
    } else {
        tamamlananlar.sonaEkle(k);
    }
  }
   private static String kayitSatiri(String tur, GirisKaydi k) {
    Tarife t = k.getUygulananTarife();
    return tur + ";" + k.getKayitId()
            + ";" + k.getArac().getPlaka()
            + ";" + k.getParkYeri().getYerNo()
            + ";" + k.getGirisZamani()
            + ";" + (k.getCikisZamani() == null ? "-" : k.getCikisZamani())
            + ";" + k.getUcret()
            + ";" + t.getSaatlikUcret()
            + ";" + t.getUcretsizDakika()
            + ";" + temizle(k.getArac().getSahipAdi())
            + ";" + temizle(k.getArac().getTelefon());
}

// isim/telefon içinde ; ya da satır sonu varsa dosya bozulmasın
private static String temizle(String s) {
    return s == null ? "" : s.replace(";", " ").replace("\n", " ").replace("\r", " ");
}
}