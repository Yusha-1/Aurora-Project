package otopark.kutuphane;

import java.time.LocalDateTime;

public final class Sure {
    private final long toplamSaniye;

    private Sure(long toplamSaniye) {
        this.toplamSaniye = toplamSaniye;
    }

    //baslangic'tan bitis'e geçen süre. bitis, baslangic'tan önceyse süre negatif olur. 
    public static Sure arasinda(LocalDateTime baslangic, LocalDateTime bitis) {
        if (baslangic == null || bitis == null) {
            throw new IllegalArgumentException("Zamanlar boş olamaz.");
        }
        return new Sure(epokSaniye(bitis) - epokSaniye(baslangic));
    }

    public static Sure dakikaOlarak(long dakika) {
        return new Sure(dakika * 60);
    }

    public static Sure saatOlarak(long saat) {
        return new Sure(saat * 3600);
    }

    public long toplamSaniye() {
        return toplamSaniye;
    }

    //Toplam dakika; artan saniyeler atılır (75 dk 59 sn -> 75). 
    public long toplamDakika() {
        return toplamSaniye / 60;
    }

    public long toplamSaat() {
        return toplamSaniye / 3600;
    }

    public boolean negatifMi() {
        return toplamSaniye < 0;
    }

    // Takvim hesabı (iki zamanı aynı sayı doğrusuna koymak için) 

    private static boolean artikYilMi(int yil) {
        return (yil % 4 == 0 && yil % 100 != 0) || yil % 400 == 0;
    }

    private static int yilinGunSayisi(int yil) {
        return artikYilMi(yil) ? 366 : 365;
    }

    private static int ayinGunSayisi(int yil, int ay) {
        switch (ay) {
            case 2:
                return artikYilMi(yil) ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }

    // 1 Ocak 0001 00:00:00'dan bu zamana kadar geçen toplam saniye.
    private static long epokSaniye(LocalDateTime t) {
        int yil = t.getYear();
        if (yil < 1) {
            throw new IllegalArgumentException("Yil 1 veya sonrasi olmali.");
        }
        long gunler = 0;
        for (int y = 1; y < yil; y++) {
            gunler += yilinGunSayisi(y);
        }
        for (int a = 1; a < t.getMonthValue(); a++) {
            gunler += ayinGunSayisi(yil, a);
        }
        gunler += t.getDayOfMonth() - 1;
        return gunler * 86400L + t.getHour() * 3600L + t.getMinute() * 60L + t.getSecond();
    }

    @Override
    public String toString() {
        boolean negatif = toplamSaniye < 0;
        long m = negatif ? -toplamSaniye : toplamSaniye;
        return (negatif ? "-" : "") + (m / 3600) + " sa " + ((m % 3600) / 60) + " dk " + (m % 60) + " sn";
    }
}
