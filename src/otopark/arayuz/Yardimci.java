package otopark.arayuz;

import java.awt.Component;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import otopark.model.GirisKaydi;
import otopark.yapilar.BagliListe;
import otopark.yonetim.OtoparkYonetici;

public class Yardimci {
    public static final DateTimeFormatter BICIM = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    
    public static void calistir(Component yer,Runnable islem){
        try{
            islem.run();
        } catch(RuntimeException e){
            JOptionPane.showMessageDialog(yer,e.getMessage(),"Hata",JOptionPane.ERROR_MESSAGE);
        }
    }

    public static DefaultTableModel model(String... basliklar){
        return new DefaultTableModel(basliklar,0){
            @Override
            public boolean isCellEditable(int satir,int sutun){
                return  false;
            }
        };
    }


    public static DefaultTableModel tabloModeli(){//SORGULAMA PANELİ İÇİN KATEGORİLER BURAYA YAZILDI
        return model("Kayıt ID","Plaka","İsim","Telefon Numarası","Yer","Giriş","Çıkış","Ücret");
    }

    public static void doldur(DefaultTableModel model,BagliListe<GirisKaydi> kayitlar){
        model.setRowCount(0);
        for(GirisKaydi k : kayitlar){
            model.addRow(new Object[]{//sırası ile model arayüzüne veri gönderir
                k.getKayitId(),
                k.getArac().getPlaka(),
                k.getArac().getSahipAdi(),
                k.getArac().getTelefon(),
                k.getParkYeri().getYerNo(),
                k.getGirisZamani().format(BICIM),
                k.isAktif() ? "-" : k.getCikisZamani().format(BICIM),
                k.isAktif() ? "-" : "TL"+ k.getUcret()
            });
        }
    }   

    public static BagliListe<GirisKaydi> tumKayitlar(OtoparkYonetici yonetici){
        BagliListe<GirisKaydi> liste =yonetici.getAktifGirisler();
        for(GirisKaydi k : yonetici.getTamamlananlar()) liste.sonaEkle(k);
        return liste;
    }





}//Yardimci parantezi
