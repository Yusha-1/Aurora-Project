package otopark.kutuphane;
import otopark.yapilar.CiftHashTablosu;

public class IdUretici {
    private static final String KARAKTERLER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int UZUNLUK = 8;

    private static long durum = tohumUret();

    private static final CiftHashTablosu<String, Boolean> kullanilanlar = new CiftHashTablosu<>();

    private IdUretici(){}

  // Her çalıştırmada farklı bir başlangıç değeri: saat bilgilerinden türetilir. 
    private static long tohumUret() {
        long t = System.nanoTime() ^ (System.currentTimeMillis() << 17);
        if (t == 0) {
            t = 88172645463325252L; // xorshift'in sıfırla çalışmaması için
        }
        return t;
    }
       private static long sonrakiSayi() {
        long x = durum;
        x ^= (x << 13);
        x ^= (x >>> 7);
        x ^= (x << 17);
        durum = x;
        return x;
    }
   private static String adayUret() {
        char[] harfler = new char[UZUNLUK];
        for (int i = 0; i < UZUNLUK; i++) {
            int sira = (int) ((sonrakiSayi() >>> 1) % KARAKTERLER.length());
            harfler[i] = KARAKTERLER.charAt(sira);
        }
        return new String(harfler);
    }

    // Hem en az bir harf hem en az bir rakam var mı? ("harf-sayı karışık" şartı) 
    private static boolean harfVeRakamVarMi(String id) {
        boolean harfVar = false;
        boolean rakamVar = false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c >= '0' && c <= '9') {
                rakamVar = true;
            } else {
                harfVar = true;
            }
        }
        return harfVar && rakamVar;
    }

    // Yeni, benzersiz bir id üretir. 
     public static synchronized String uret() {
        while (true) {
            String aday = adayUret();
            // ekle(): id yoksa ekler ve true döner, varsa false döner (kontrol + ekleme tek adımda)
            if (harfVeRakamVarMi(aday) && !kullanilanlar.iceriyor(aday)) {
                kullanilanlar.koy(aday, true);
                return aday;
            }
        }
     }
     public static synchronized void kullanildi(String id){
        kullanilanlar.koy(id,true);
     }
    }

