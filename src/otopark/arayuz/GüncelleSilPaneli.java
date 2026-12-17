package otopark.arayuz;

import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.Locale;
import javax.swing.*;

import otopark.yonetim.OtoparkYonetici;

public class GüncelleSilPaneli extends JPanel {
    private final JPanel form = new Gorunum.Kart(new GridLayout(0, 2, 10, 8));

    public GüncelleSilPaneli(OtoparkYonetici yonetici) {
        setBackground(Gorunum.ZEMIN);

        JTextField plaka = alan("Plaka:");
        JTextField ad = alan("Yeni sahip adı:");
        JTextField telefon = alan("Yeni telefon:");
        
        dugme("Sahip Güncelle", Gorunum.MAVI,
                () -> yonetici.sahipGuncelle(plaka.getText(), ad.getText(), telefon.getText()));
        dugme("Araç Sil", Gorunum.KIRMIZI, () -> yonetici.aracSil(plaka.getText()));

        JTextField yerNo = alan("Park yeri no (ör. 1A11):");
        dugme("Yer Ekle", Gorunum.YESIL, () -> yonetici.parkYeriEkle(yerNo.getText()));
        dugme("Yer Sil", Gorunum.KIRMIZI, () -> yonetici.parkYeriSil(yerNo.getText()));

        JTextField ucret = alan("Saatlik ücret:");
        JTextField dakika = alan("Ücretsiz dakika:");
        dugme("Tarife Güncelle", Gorunum.MAVI, () -> yonetici.tarifeGuncelle(
                Double.parseDouble(ucret.getText().trim()),
                Integer.parseInt(dakika.getText().trim())));
        form.add(new JLabel());

        JTextField kayitId = alan("Kayıt ID:");
        JTextField yeniCikis = alan("Yeni çıkış (gg.aa.yyyy ss:dd):");
        dugme("Çıkış Zamanı Güncelle", Gorunum.MAVI, () -> yonetici.cikisZamaniGuncelle(
                kayitId.getText().trim().toUpperCase(Locale.ROOT),
                LocalDateTime.parse(yeniCikis.getText().trim(), Yardimci.BICIM)));

        add(form);
    }

    private JTextField alan(String etiket) {
        JTextField kutu = new JTextField(15);
        form.add(new JLabel(etiket));
        form.add(kutu);
        return kutu;
    }

    private void dugme(String metin, Color renk, Runnable islem) {
        JButton b = Gorunum.buton(metin, renk);
        b.addActionListener(e -> Yardimci.calistir(this, () -> {
            islem.run();
            JOptionPane.showMessageDialog(this, "İşlem tamam.");
        }));
        form.add(b);
    }
}
