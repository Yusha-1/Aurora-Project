package otopark.yonetim;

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
        return plaka.replaceAll("\\s+", "").toUpperCase();
    }

    private static String yerNoNormalize(String yerNo){
        if (yerNo == null || yerNo.trim().isEmpty()){
            throw new IllegalArgumentException("Park yeri numarası boş olamaz.");
        }
        return yerNo.trim().toUpperCase();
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
        if (parkYerleri.iceriyor(yerNo)){
            throw new IllegalStateException("Bu park yeri zaten kayıtlı: " + yerNo);
        }
        ParkYeri yer = new ParkYeri(yerNo);
        parkYerleri.koy(yerNo, yer);
        bosYerler.ekle(yer);
    }

    public void aracEkle(String plaka, String sahipAdi, String telefon) {
        plaka = plakaNormalize(plaka);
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
        arac.setSahipAdi(yeniAd);
        arac.setTelefon(yeniTelefon);
    }

        public void cikisZamaniGuncelle(String kayitId, LocalDateTime yeniCikis) {
        if (kayitId == null) {
            throw new IllegalArgumentException("Kayıt ID boş olamaz.");
        }
        for (GirisKaydi k : tamamlananlar) {
            if (k.getKayitId().equals(kayitId)) {
                k.cikisZamaniGuncelle(yeniCikis);
                return;
            }
        }
        throw new IllegalStateException("Tamamlanmış kayıt bulunamadı: #" + kayitId);
    }

    public void tarifeGuncelle(double saatlikUcret, int ucretsizDakika) {
        this.guncelTarife = new Tarife(saatlikUcret, ucretsizDakika);
    }

    public BagliListe<GirisKaydi> getAktifGirisler() { return aktifGirisler.degerler(); }
    public BagliListe<GirisKaydi> getTamamlananlar() { return tamamlananlar.kopyala(); }
    public BagliListe<Arac> getAraclar() { return araclar.degerler(); }
    public BagliListe<ParkYeri> getParkYerleri() { return parkYerleri.degerler(); }

    public Arac aracBul(String plaka) { return araclar.getir(plakaNormalize(plaka)); }
    public GirisKaydi aktifKayitBul(String plaka) { return aktifGirisler.getir(plakaNormalize(plaka)); }

    public int toplamYerSayisi() { return parkYerleri.boyut(); }
    public int bosYerSayisi() { return bosYerler.boyut(); }
    public int doluYerSayisi() { return parkYerleri.boyut() - bosYerler.boyut(); }
    public Tarife getGuncelTarife() { return guncelTarife; }
}