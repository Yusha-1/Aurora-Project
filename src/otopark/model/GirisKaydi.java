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
    
        // DOSYADAN YÜKLEME İÇİN – kayıt, ID'si ve saatleriyle olduğu gibi geri kurulur
    public GirisKaydi(String kayitId, Arac arac, ParkYeri parkYeri, Tarife tarife,
                      LocalDateTime girisZamani, LocalDateTime cikisZamani, double ucret) {
        if (kayitId == null || arac == null || tarife == null || girisZamani == null) {
            throw new IllegalArgumentException("Eksik kayıt bilgisi.");
        }
        this.kayitId = kayitId;
        this.arac = arac;
        this.parkYeri = parkYeri;
        this.girisZamani = girisZamani;
        this.cikisZamani = cikisZamani;
        this.uygulananTarife = new Tarife(tarife);
        this.ucret = ucret;

        IdUretici.kullanildi(kayitId);   // bu ID bir daha üretilmesin

        if (cikisZamani == null && parkYeri != null) {
            parkYeri.doldur();           // araç hâlâ içerideyse yer dolu olsun
        }
    }
    
    public boolean isAktif() {
        return this.cikisZamani == null;
    }
    //Normal çıkış için
     public void cikisYap(LocalDateTime zaman) {
        if (!isAktif()) throw new IllegalStateException("Bu kayıt için çıkış zaten yapılmış.");
        if (zaman == null) zaman = LocalDateTime.now();
        if (zaman.isBefore(girisZamani)) {
            throw new IllegalArgumentException("Çıkış zamanı giriş zamanından önce olamaz.");
        }
        this.cikisZamani = zaman;
        hesaplaVeAta();
        if (parkYeri != null) {
            parkYeri.bosalt();
        }
    }

    // UML'DEKİ cikisZamaniGuncelle(): çıkış sonradan düzeltilirse ücret yeniden hesaplanır
    // (park yeri zaten boşaltıldığı için tekrar bosalt() çağrılmaz)
   // Tamamlanmış kaydın çıkış saatini düzeltme; ücret yeniden hesaplanır
    public void cikisZamaniGuncelle(LocalDateTime yeniCikis) {
        if (isAktif()) throw new IllegalStateException("Araç henüz çıkış yapmadı.");
        if (yeniCikis == null) throw new IllegalArgumentException("Çıkış zamanı boş olamaz.");
        if (yeniCikis.isBefore(girisZamani)) {
            throw new IllegalArgumentException("Çıkış zamanı giriş zamanından önce olamaz.");
        }
        this.cikisZamani = yeniCikis;
        hesaplaVeAta();
    }

    private void hesaplaVeAta() {
       this.ucret = uygulananTarife.ucretHesapla(Sure.arasinda(girisZamani, cikisZamani));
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
                + ", arac=" + arac.getPlaka()
                + ", parkYeri=" + parkYeri
                + ", giris=" + girisZamani
                + ", cikis=" + cikisZamani
                + ", ucret=" + ucret + "}";
    }
}


