package otopark.islemler;

import otopark.model.GirisKaydi;
import otopark.yapilar.BagliListe;

public class SiralamaIslemleri {

    // Giris saatine gore (Merge Sort, O(n log n), stabil)

    public static BagliListe<GirisKaydi> girisSaatineGore(BagliListe<GirisKaydi> kayitlar) {
        GirisKaydi[] dizi = diziyeCevir(kayitlar);
        mergeSort(dizi, 0, dizi.length - 1);
        return BagliListe.diziden(dizi);
    }

    // Ucrete gore (Quick Sort, ortalama O(n log n))
    
    public static BagliListe<GirisKaydi> toplamUcretineGore(BagliListe<GirisKaydi> kayitlar) {
        GirisKaydi[] dizi = diziyeCevir(kayitlar);
        quickSort(dizi, 0, dizi.length - 1);
        return BagliListe.diziden(dizi);
    }

    private static GirisKaydi[] diziyeCevir(BagliListe<GirisKaydi> kayitlar) {
        GirisKaydi[] dizi = new GirisKaydi[kayitlar.boyut()];
        kayitlar.diziyeAktar(dizi);
        return dizi;
    }

    private static void mergeSort(GirisKaydi[] dizi, int sol, int sag) {
        if (sol >= sag) return;
        int orta = sol + (sag - sol) / 2;
        mergeSort(dizi, sol, orta);
        mergeSort(dizi, orta + 1, sag);
        birlestir(dizi, sol, orta, sag);
    }

    private static void birlestir(GirisKaydi[] dizi, int sol, int orta, int sag) {
        GirisKaydi[] gecici = new GirisKaydi[sag - sol + 1];
        int i = sol, j = orta + 1, k = 0;
        while (i <= orta && j <= sag) {
            if (dizi[i].getGirisZamani().compareTo(dizi[j].getGirisZamani()) <= 0) {
                gecici[k++] = dizi[i++];
            } else {
                gecici[k++] = dizi[j++];
            }
        }
        while (i <= orta) gecici[k++] = dizi[i++];
        while (j <= sag) gecici[k++] = dizi[j++];
        System.arraycopy(gecici, 0, dizi, sol, gecici.length);
    }

    private static void quickSort(GirisKaydi[] dizi, int dusuk, int yuksek) {
        if (dusuk >= yuksek) return;
        int p = bol(dizi, dusuk, yuksek);
        quickSort(dizi, dusuk, p - 1);
        quickSort(dizi, p + 1, yuksek);
    }

    private static int bol(GirisKaydi[] dizi, int dusuk, int yuksek) {
        int orta = dusuk + (yuksek - dusuk) / 2;
        if (dizi[orta].getUcret() < dizi[dusuk].getUcret()) takas(dizi, orta, dusuk);
        if (dizi[yuksek].getUcret() < dizi[dusuk].getUcret()) takas(dizi, yuksek, dusuk);
        if (dizi[yuksek].getUcret() < dizi[orta].getUcret()) takas(dizi, yuksek, orta);
        takas(dizi, orta, yuksek);

        double pivot = dizi[yuksek].getUcret();
        int i = dusuk - 1;
        for (int j = dusuk; j < yuksek; j++) {
            if (dizi[j].getUcret() <= pivot) {
                i++;
                takas(dizi, i, j);
            }
        }
        takas(dizi, i + 1, yuksek);
        return i + 1;
    }

    private static void takas(GirisKaydi[] dizi, int a, int b) {
        GirisKaydi t = dizi[a];
        dizi[a] = dizi[b];
        dizi[b] = t;
    }
}