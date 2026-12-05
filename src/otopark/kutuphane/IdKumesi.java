package otopark.kutuphane;

public final class IdKumesi {

    // Bağlı listenin bir halkası. 
    private static final class Dugum {
        private final String anahtar;
        private Dugum sonraki;

        private Dugum(String anahtar, Dugum sonraki) {
            this.anahtar = anahtar;
            this.sonraki = sonraki;
        }
    }

    private static final int BASLANGIC_KOVA_SAYISI = 16;

    private Dugum[] kovalar;
    private int adet;

    public IdKumesi() {
        this.kovalar = new Dugum[BASLANGIC_KOVA_SAYISI];
        this.adet = 0;
    }

    // Anahtarı 0 .. kovaSayisi-1 arasındaki bir kova numarasına çeviriyor 
    private static int kovaNo(String anahtar, int kovaSayisi) {
        long h = 0;
        for (int i = 0; i < anahtar.length(); i++) {
            h = (h * 31 + anahtar.charAt(i)) % kovaSayisi;
        }
        return (int) h;
    }

    // Anahtar kümede var mı? Sadece var olan kovanın zincirine bakılır. 
    public boolean icerirMi(String anahtar) {
        if (anahtar == null) {
            return false;
        }
        Dugum d = kovalar[kovaNo(anahtar, kovalar.length)];
        while (d != null) {
            if (d.anahtar.equals(anahtar)) {
                return true;
            }
            d = d.sonraki;
        }
        return false;
    }

    public boolean ekle(String anahtar) {
        if (anahtar == null) {
            throw new IllegalArgumentException("Anahtar boş olamaz.");
        }
        if (icerirMi(anahtar)) {
            return false;
        }
        // Yük oranı adet / kovaSayisi > 0.75 olacaksa önce tabloyu büyüt
        if ((adet + 1) * 4 > kovalar.length * 3) {
            buyut();
        }
        int no = kovaNo(anahtar, kovalar.length);
        kovalar[no] = new Dugum(anahtar, kovalar[no]); // zincirin başına ekle
        adet++;
        return true;
    }

    /** Kova sayısını ikiye katlar ve tüm anahtarları yeni tabloya yeniden dağıtır. */
    private void buyut() {
        Dugum[] eski = kovalar;
        Dugum[] yeni = new Dugum[eski.length * 2];

        for (int i = 0; i < eski.length; i++) {
            Dugum d = eski[i];
            while (d != null) {
                Dugum sonraki = d.sonraki;                 // bağlantı bozulmadan önce sakla
                int no = kovaNo(d.anahtar, yeni.length);   // yeni tabloya göre kova
                d.sonraki = yeni[no];
                yeni[no] = d;
                d = sonraki;
            }
        }
        kovalar = yeni;
    }

    public int adet() {
        return adet;
    }

    public int kovaSayisi() {
        return kovalar.length;
    }

    public int enUzunZincir() {
        int enUzun = 0;
        for (int i = 0; i < kovalar.length; i++) {
            int uzunluk = 0;
            Dugum d = kovalar[i];
            while (d != null) {
                uzunluk++;
                d = d.sonraki;
            }
            if (uzunluk > enUzun) {
                enUzun = uzunluk;
            }
        }
        return enUzun;
    }
}
