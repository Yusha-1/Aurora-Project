package otopark.arayuz;

import java.time.LocalDateTime;
import otopark.model.Tarife;
import otopark.yonetim.OtoparkYonetici;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class AnaPencere {
    public static void main(String[] args){
        
        OtoparkYonetici yonetici = new OtoparkYonetici(new Tarife(50.0,30));
        veriyukle(yonetici);
         
        //Arayüz nesneleri.
        JFrame frame = new JFrame();
        JTabbedPane sekmeler = new JTabbedPane();
        //JTabbedPane oluşturulan sekmeleri en üstte ekler.
        
        
        //TASARIM EKLEMELERİ 
        frame.setSize(800,600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//pencere kapandığında program biter
        frame.setLocationRelativeTo(null); //ekranın ortasında başlatır pencereyi
        frame.setVisible(true);

        sekmeler.addTab("OTOPARK DURUMU",new JPanel());
        sekmeler.addTab("Giriş/Çıkış", new JPanel()); //addTabb bir sekme eklemeye yarar
        sekmeler.addTab("Güncelle/sil", new JPanel());   //
        sekmeler.addTab("Sıralama", new JPanel());
        sekmeler.addTab("Sorgulama",new JPanel());
        
        frame.add(sekmeler);
        frame.setVisible(true);//EN SON ÇAĞRILMASI ÖNEMLİ ÖNCE SEKME ÜRETİLİR SONRA GÖRÜNÜR HALE GELİR
    }

    private static void veriyukle(OtoparkYonetici yonetici){
        for(int i=1;i<=12;i++){
            yonetici.parkYeriEkle("A"+i);
        }

        yonetici.aracEkle("44AIS888","Ahmet","05556664444");
        yonetici.aracEkle("44AIS777","Mehmet","05556664445");
        yonetici.aracEkle("44AIS999","Kemal","05556664446");

        yonetici.girisYap("44AIS888", LocalDateTime.now());
        yonetici.girisYap("44AIS999", LocalDateTime.now());
        yonetici.girisYap("44AIS77", LocalDateTime.now());
    }
}
