package otopark.arayuz;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import javax.swing.*;
import otopark.model.GirisKaydi;
import otopark.yonetim.OtoparkYonetici;

public class GirisCikisPaneli extends JPanel {
    public GirisCikisPaneli(OtoparkYonetici yonetici){
        setBackground(Gorunum.ZEMIN);
        JTextField plaka = new JTextField(15);
        JTextField  ad = new JTextField(15);
        JTextField telefon = new  JTextField(15);
        JButton kaydet = Gorunum.buton("Araç Kaydet", Gorunum.MAVI);
        JButton giris = Gorunum.buton("Giris Yap", Gorunum.YESIL);
        JButton cikis = Gorunum.buton("Cikis Yap", Gorunum.KIRMIZI);

        JPanel form = new Gorunum.Kart(new GridLayout(0,2,10,20));
        form.add(new JLabel("Plaka:"));
        form.add(plaka);
        form.add(new JLabel("Sahip Adı:"));
        form.add(ad);
        form.add(new JLabel("Telofon:"));
        form.add(telefon);
        form.add(kaydet);
        form.add(new JLabel());
        form.add(giris);
        form.add(cikis);
        add(form);

        kaydet.addActionListener(e -> Yardimci.calistir(this, () ->{
            yonetici.aracEkle(plaka.getText(), ad.getText(), telefon.getText());
            JOptionPane.showMessageDialog(this, "Araç Kaydedildi.");
        }));

         giris.addActionListener(e -> Yardimci.calistir(this, () -> {
            GirisKaydi k = yonetici.girisYap(plaka.getText(), LocalDateTime.now());
            JOptionPane.showMessageDialog(this, "Park yeri: " + k.getParkYeri().getYerNo()
                    + "\nKayıt ID: " + k.getKayitId());
        }));

        cikis.addActionListener(e -> Yardimci.calistir(this, () ->{
            GirisKaydi k = yonetici.cikisYap(plaka.getText(), LocalDateTime.now());  
            JOptionPane.showMessageDialog(this, "Ücret  ₺" + k.getUcret());
        }));
    }
}
