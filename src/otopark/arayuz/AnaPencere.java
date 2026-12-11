package otopark.arayuz;
import otopark.yonetim.OtoparkYonetici;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class AnaPencere {
    public static void main(String[] args){
        JFrame frame = new JFrame();
        JTabbedPane sekmeler = new JTabbedPane();
        //JTabbedPane oluşturulan sekmeleri en üstte ekler.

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

    }
}
