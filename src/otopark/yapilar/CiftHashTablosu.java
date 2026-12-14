package otopark.yapilar;

public class CiftHashTablosu<K, V> {

    private static class Girdi<K, V> {
        final K anahtar;
        V deger;

        Girdi(K anahtar, V deger) {
            this.anahtar = anahtar;
            this.deger = deger;
        }
    }

    private static final Object SILINDI = new Object();
    private static final int BASLANGIC_KAPASITE = 17;
    private static final double YUK_FAKTORU = 0.5;

    private Object[] kovalar;
    private int boyut;

    public CiftHashTablosu() {
        kovalar =  new Object[BASLANGIC_KAPASITE];
    }

    public void koy(K anahtar, V deger) {
        if (anahtar == null) {
            throw new IllegalArgumentException("Anahtar null olamaz.");
        }
        if ((boyut + 1) > kovalar.length * YUK_FAKTORU) {
            genislet();
        }
        int h1 = h1(anahtar, kovalar.length);
        int h2 = h2(anahtar, kovalar.length);
        int ilkBosYer = -1;
        for (int i = 0; i < kovalar.length; i++) {
            int idx = (h1 + i * h2) % kovalar.length;
            Object hucre = kovalar[idx];
            if (hucre == null) {
                int yazilacakYer = (ilkBosYer != -1) ? ilkBosYer : idx;
                kovalar[yazilacakYer] = new Girdi<>(anahtar, deger);
                boyut++;
                return;
            }
            if (hucre == SILINDI) {
                if (ilkBosYer == -1) {
                    ilkBosYer = idx;
                }
                continue;
            }
            @SuppressWarnings("unchecked")
            Girdi<K, V> girdi = (Girdi<K, V>) hucre;
            if (girdi.anahtar.equals(anahtar)) {
                girdi.deger = deger;
                return;
            }
        }
        if (ilkBosYer != -1) {
            kovalar[ilkBosYer] = new Girdi<>(anahtar, deger);
            boyut++;
            return;
        }
        throw new IllegalStateException("Tablo dolu, bu olmamalıydı.");
    }

    public V getir(K anahtar) {
        int idx = bul(anahtar);
        if (idx == -1) {
            return null;
        }
        @SuppressWarnings("unchecked")
        Girdi<K, V> girdi = (Girdi<K, V>) kovalar[idx];
        return girdi.deger;
    }

    public boolean iceriyor(K anahtar) {
        return bul(anahtar) != -1;
    }

    public V sil(K anahtar) {
        int idx = bul(anahtar);
        if (idx == -1) {
            return null;
        }
        @SuppressWarnings("unchecked")
        Girdi<K, V> girdi = (Girdi<K, V>) kovalar[idx];
        kovalar[idx] = SILINDI;
        boyut--;
        return girdi.deger;
    }

    public int boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public BagliListe<V> degerler() {
        BagliListe<V> liste = new BagliListe<>();
        for (Object hucre : kovalar) {
            if (hucre != null && hucre != SILINDI) {
                @SuppressWarnings("unchecked")
                Girdi<K, V> girdi = (Girdi<K, V>) hucre;
                liste.sonaEkle(girdi.deger);
            }
        }
        return liste;
    }

    private int bul(K anahtar) {
        if (anahtar == null) {
            return -1;
        }
        int h1 = h1(anahtar, kovalar.length);
        int h2 = h2(anahtar, kovalar.length);
        for (int i = 0; i < kovalar.length; i++) {
            int idx = (h1 + i * h2) % kovalar.length;
            Object hucre = kovalar[idx];
            if (hucre == null) {
                return -1;
            }
            if (hucre == SILINDI) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Girdi<K, V> girdi = (Girdi<K, V>) hucre;
            if (girdi.anahtar.equals(anahtar)) {
                return idx;
            }
        }
        return -1;
    }

    private int h1(K anahtar, int kapasite) {
        return (anahtar.hashCode() & 0x7fffffff) % kapasite;
    }

    private int h2(K anahtar, int kapasite) {
        return 1 + (anahtar.hashCode() & 0x7fffffff) % (kapasite - 1);
    }

    private void genislet() {
        Object[] eski = kovalar;
        kovalar = new Object[sonrakiAsal(eski.length * 2)];
        boyut = 0;
        for (Object hucre : eski) {
            if (hucre != null && hucre != SILINDI) {
                @SuppressWarnings("unchecked")
                Girdi<K, V> girdi = (Girdi<K, V>) hucre;
                koy(girdi.anahtar, girdi.deger);
            }
        }
    }

    private static boolean asalMi(int n) {
        if (n < 2) return false;
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    private static int sonrakiAsal(int n) {
        if (n % 2 == 0) n++;
        while (!asalMi(n)) {
            n += 2;
        }
        return n;
    }
}

