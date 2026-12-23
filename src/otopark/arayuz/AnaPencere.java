package otopark.arayuz;

import java.time.LocalDateTime;
import otopark.model.Tarife;
import otopark.yonetim.OtoparkYonetici;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.*;


public class AnaPencere {
    private  static final String DOSYA = "otopark.txt";


    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            OtoparkYonetici yonetici = new OtoparkYonetici(new Tarife(50.0,30));
            try{
                if(Files.exists(Paths.get(DOSYA))){
                    yonetici.dosyadanYukle(DOSYA);
                }else {
                    veriyukle(yonetici);             // ilk çalıştırma: örnek veriler
                }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Kayıt dosyası okunamadı: " + ex.getMessage());
                    return;
            }
            
            //Arayüz nesneleri.
            JFrame frame = new JFrame("Otopark Otomasyonu");
            DurumPaneli durum = new DurumPaneli(yonetici);
            JTabbedPane sekmeler = new JTabbedPane();
            //JTabbedPane oluşturulan sekmeleri en üstte ekler.
            
            
            //TASARIM EKLEMELERİ 

            frame.setSize(1200,780);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//pencere kapandığında program biter
            frame.setLocationRelativeTo(null); //ekranın ortasında başlatır pencereyi
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            

            sekmeler.addTab("OTOPARK DURUMU",durum);
            //sekmeler.addTab("Giriş/Çıkış", new GirisCikisPaneli(yonetici)); //addTabb bir sekme eklemeye yarar
            sekmeler.addTab("Güncelle/sil", new GüncelleSilPaneli(yonetici));   //
            sekmeler.addTab("Sıralama", new SiralamaPaneli(yonetici));
            sekmeler.addTab("Sorgulama",new SorgulamaPaneli(yonetici));
            sekmeler.addChangeListener(e -> {durum.yenile();otomatikKaydet(yonetici);});
            new javax.swing.Timer(3000,e -> otomatikKaydet(yonetici)).start();
            //her 30 saniyede bir otomatik kayıt yapmasını sağlar
            //PENCERE KAPANIRKEN KAYIT İŞLEMİ YAPTIRMA
            frame.addWindowListener(new java.awt.event.WindowAdapter(){
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    try {
                        yonetici.dosyayaKaydet(DOSYA);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "Kayıt yazılamadı: " + ex.getMessage());
                        return;
                    }
                }
            });

            frame.add(sekmeler);
            frame.setVisible(true);//EN SON ÇAĞRILMASI ÖNEMLİ ÖNCE SEKME ÜRETİLİR SONRA GÖRÜNÜR HALE GELİR
        });
            
    }

    private static void otomatikKaydet(OtoparkYonetici yonetici){
        try{
            yonetici.dosyayaKaydet(DOSYA);
        } catch(IOException ex){
            System.err.println("Otomatik kayıt yapılamadı: "+ex.getMessage());
        }
    }

    private static void veriyukle(OtoparkYonetici yonetici){
        for (int kat = 1; kat <= 3; kat++) {
            for (char blok = 'A'; blok <= 'C'; blok++) {
                for (int i = 1; i <= 10; i++) {
                    yonetici.parkYeriEkle(String.format("%d%c%02d", kat, blok, i));
                }
            }
        }


        yonetici.aracEkle("44AIS888","Ahmet","05556664444");
        yonetici.aracEkle("44AIS777","Mehmet","05556664445");
        yonetici.aracEkle("44AIS999","Kemal","05556664446");

        yonetici.girisYap("44AIS888", LocalDateTime.now());
        yonetici.girisYap("44AIS999", LocalDateTime.now());
        yonetici.girisYap("44AIS777", LocalDateTime.now());
    }
}
