package otopark.islemler;

import java.time.LocalDateTime;

import otopark.model.BagliListe;
import otopark.model.GirisKaydi;

public class SiralamaIslemleri {

    // ---------- Giriş saatine göre: Merge Sort (stabil) ----------
    public static BagliListe<GirisKaydi> girisSaatineGore(BagliListe<GirisKaydi> kayitlar) {
        GirisKaydi[] dizi = diziyeCevir(kayitlar);
        if (dizi.length > 1) {
            mergeSort(dizi, new GirisKaydi[dizi.length], 0, dizi.length - 1);
        }
        return listeyeCevir(dizi);
    }

    private static void mergeSort(GirisKaydi[] d, GirisKaydi[] gecici, int sol, int sag) {
        if (sol >= sag) return;
        int orta = sol + (sag - sol) / 2;
        mergeSort(d, gecici, sol, orta);
        mergeSort(d, gecici, orta + 1, sag);

        int i = sol, j = orta + 1, k = sol;
        while (i <= orta && j <= sag) {
            LocalDateTime a = d[i].getGirisZamani();
            LocalDateTime b = d[j].getGirisZamani();
            if (a.compareTo(b) <= 0) gecici[k++] = d[i++];
            else                     gecici[k++] = d[j++];
        }
        while (i <= orta) gecici[k++] = d[i++];
        while (j <= sag)  gecici[k++] = d[j++];
        for (k = sol; k <= sag; k++) d[k] = gecici[k];
    }

    // ---------- Toplam ücrete göre: Quick Sort ----------
    public static BagliListe<GirisKaydi> toplamUcretineGore(BagliListe<GirisKaydi> kayitlar) {
        GirisKaydi[] dizi = diziyeCevir(kayitlar);
        if (dizi.length > 1) {
            quickSort(dizi, 0, dizi.length - 1);
        }
        return listeyeCevir(dizi);
    }

    private static void quickSort(GirisKaydi[] d, int dusuk, int yuksek) {
        if (dusuk >= yuksek) return;
        int p = bol(d, dusuk, yuksek);
        quickSort(d, dusuk, p - 1);
        quickSort(d, p + 1, yuksek);
    }

    private static int bol(GirisKaydi[] d, int dusuk, int yuksek) {
        // median-of-three: sıralı veride O(n^2) durumunu önler
        int orta = dusuk + (yuksek - dusuk) / 2;
        if (d[orta].getUcret()   < d[dusuk].getUcret()) swap(d, orta, dusuk);
        if (d[yuksek].getUcret() < d[dusuk].getUcret()) swap(d, yuksek, dusuk);
        if (d[yuksek].getUcret() < d[orta].getUcret())  swap(d, yuksek, orta);
        swap(d, orta, yuksek);

        double pivot = d[yuksek].getUcret();
        int i = dusuk - 1;
        for (int j = dusuk; j < yuksek; j++) {
            if (d[j].getUcret() <= pivot) {
                i++;
                swap(d, i, j);
            }
        }
        swap(d, i + 1, yuksek);
        return i + 1;
    }

    private static void swap(GirisKaydi[] d, int a, int b) {
        GirisKaydi t = d[a];
        d[a] = d[b];
        d[b] = t;
    }

    // ---------- BagliListe <-> dizi ----------
    private static GirisKaydi[] diziyeCevir(BagliListe<GirisKaydi> liste) {
        GirisKaydi[] dizi = new GirisKaydi[liste.boyut()];
        for (int i = 0; i < dizi.length; i++) {
            dizi[i] = liste.get(i);
        }
        return dizi;
    }

    private static BagliListe<GirisKaydi> listeyeCevir(GirisKaydi[] dizi) {
        BagliListe<GirisKaydi> yeni = new BagliListe<>();
        for (GirisKaydi g : dizi) {
            yeni.ekle(g);
        }
        return yeni;
    }
}