package otopark.islemler;

//import java.time.LocalDate;
import java.time.LocalDateTime;


import otopark.yonetim.OtoparkYonetici;
import otopark.yapilar.BagliListe;
import otopark.model.GirisKaydi;
import otopark.model.ParkYeri;

public class SorgulIslemleri{

    private final OtoparkYonetici yonetici;

    public SorgulIslemleri(OtoparkYonetici yonetici){
        this.yonetici = yonetici;
    }

    public GirisKaydi plakaIleBul(String plaka){
        if(plaka==null || plaka.trim().isEmpty()){
            return null;
        }
        return yonetici.aktifKayitBul(plaka);
    }

    public BagliListe<GirisKaydi>icerdekiAraclar(){
        return yonetici.getAktifGirisler();
    }
    ////////////PARK YERİ İLE BULMA
    public ParkYeri parkYeriIleBul(String yerNo){
        if(yerNo == null || yerNo.trim().isEmpty()){
            return null;
        }
        String aranan = yerNo.trim().toUpperCase();

        for(GirisKaydi kayit : yonetici.getAktifGirisler()){
            if(kayit.getParkYeri().getYerNo().equals(aranan)){
                return kayit.getParkYeri();
            }

        }
        return null;
    }

    //Tarih aralığı ile Sorgulama
    public BagliListe<GirisKaydi> tarihAraligi(LocalDateTime bas,LocalDateTime bit){
        BagliListe<GirisKaydi> sonuc = new BagliListe<>();

        if(bas == null || bit == null || bas.isAfter(bit)){
            return sonuc;
        }
        
        araliktakileriEkle(yonetici.getTamamlananlar(),bas,bit,sonuc);
        araliktakileriEkle(yonetici.getAktifGirisler(),bas,bit,sonuc);
        return sonuc;

        
    }
    
    private void araliktakileriEkle(BagliListe<GirisKaydi> kaynak,LocalDateTime bas,LocalDateTime bit, BagliListe<GirisKaydi> sonuc){
        for(GirisKaydi kayit : kaynak){
            LocalDateTime giris = kayit.getGirisZamani();
            if(!giris.isBefore(bas)&&!giris.isAfter(bit)){
                sonuc.sonaEkle(kayit);
            }
        }

    
    }

    
}