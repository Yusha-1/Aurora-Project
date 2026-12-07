package otopark.model;
import otopark.kutuphane.Sure;
import otopark.kutuphane.IdUretici;
import java.time.LocalDateTime;


public class GirisKaydi {
    private final String kayitId;
    private final Arac arac;
    private final ParkYeri parkYeri;
    private final LocalDateTime girisZamani;
    private LocalDateTime cikisZamani;
    private final Tarife uygulananTarife;
    private double ucret;


    // NORMAL KULLANIM: giriş zamanı "şimdi" olur
    public GirisKaydi(Arac arac, ParkYeri parkYeri, Tarife guncelTarife) {
        this(arac, parkYeri, guncelTarife, LocalDateTime.now());
    }

    // TEST / GEÇMİŞ TARİHLİ KAYIT İÇİN: giriş zamanı dışarıdan verilir
    public GirisKaydi(Arac arac, ParkYeri parkYeri, Tarife guncelTarife, LocalDateTime girisZamani) {
       if (arac == null) {
            throw new IllegalArgumentException("Araç boş olamaz.");
        }
        if (guncelTarife == null) {
            throw new IllegalArgumentException("Tarife boş olamaz.");
        }
        if (girisZamani == null) {
            throw new IllegalArgumentException("Giriş zamani boş olamaz.");
        }
        this.kayitId = IdUretici.uret();
        this.arac = arac;
        this.parkYeri = parkYeri;
        this.girisZamani = girisZamani;
        this.cikisZamani = null;
        // İLERİDE GÜNCEL TARİFE DEĞİŞSE BİLE BU KAYDIN TARİFESİ SABİT KALSIN DİYE KOPYALIYORUZ
        this.uygulananTarife = new Tarife(guncelTarife);
        this.ucret = 0.0;

        if (this.parkYeri != null) {
            this.parkYeri.doldur();
        }
    }

    public boolean isAktif() {
        return this.cikisZamani == null;
    }

    public void cikisYap(LocalDateTime cikisZamani) {
        if (!isAktif()) {
            throw new IllegalStateException("Bu araç zaten cikis yapmis. Kayit id: " + kayitId);
        }
        hesaplaVeAta(cikisZamani);

        if (this.parkYeri != null) {
            this.parkYeri.bosalt();
        }
    }

    // UML'DEKİ cikisZamaniGuncelle(): çıkış sonradan düzeltilirse ücret yeniden hesaplanır
    // (park yeri zaten boşaltıldığı için tekrar bosalt() çağrılmaz)
    public void cikisZamaniGuncelle(LocalDateTime yeniCikisZamani) {
        if (isAktif()) {
            throw new IllegalStateException("Cikis yapmamis kaydin cikis zamani güncellenemez.");
        }
        hesaplaVeAta(yeniCikisZamani);
    }

    private void hesaplaVeAta(LocalDateTime cikis) {
        if (cikis == null) {
            throw new IllegalArgumentException("Çıkış zamanı boş olamaz.");
        }
        if (cikis.isBefore(this.girisZamani)) {
            throw new IllegalArgumentException("Çıkış zamanı giriş zamanından önce olamaz.");
        }
        this.cikisZamani = cikis;
        this.ucret = this.uygulananTarife.ucretHesapla(Sure.arasinda(this.girisZamani, cikis));
    }

    // GETTER METHODLARI
    public String getKayitId() { return kayitId; }
    public Arac getArac() { return arac; }
    public ParkYeri getParkYeri() { return parkYeri; }
    public LocalDateTime getGirisZamani() { return girisZamani; }
    public LocalDateTime getCikisZamani() { return cikisZamani; }
    public Tarife getUygulananTarife() { return uygulananTarife; }
    public double getUcret() { return ucret; }

    @Override
    public String toString() {
        return "GirisKaydi{id=" + kayitId
                + ", arac=" + arac
                + ", parkYeri=" + parkYeri
                + ", giris=" + girisZamani
                + ", cikis=" + cikisZamani
                + ", ucret=" + ucret + "}";
    }
}


