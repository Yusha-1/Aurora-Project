package otopark.arayuz;

import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.*;

import otopark.model.Tarife;
import otopark.yonetim.OtoparkYonetici;

public class GüncelleSilPaneli extends JPanel {
    private final JPanel form = new Gorunum.Kart(new GridLayout(0, 2, 10, 8));

    public GüncelleSilPaneli(OtoparkYonetici yonetici) {
        setBackground(Gorunum.ZEMIN);

        // ----- ARAÇ -----

        JTextField plaka = alan("Plaka:");
        JTextField ad = alan("Yeni sahip adı:");
        JTextField telefon = alan("Yeni telefon:");
        dugme("Sahip Güncelle", Gorunum.MAVI,
                () -> yonetici.sahipGuncelle(plaka.getText(), ad.getText(), telefon.getText()));
        silDugmesi("Araç Sil", "Bu araç silinsin mi?", () -> yonetici.aracSil(plaka.getText()));

        // ----- PARK YERİ -----

        JTextField yerNo = alan("Park yeri no (ör. 1A11):");
        dugme("Yer Ekle", Gorunum.YESIL, () -> yonetici.parkYeriEkle(yerNo.getText()));
        silDugmesi("Yer Sil", "Bu park yeri silinsin mi?", () -> yonetici.parkYeriSil(yerNo.getText()));

        // ----- TARİFE -----

        form.add(new JLabel("Geçerli tarife:"));
        JLabel gecerli = new JLabel(tarifeYazisi(yonetici));
        form.add(gecerli);
        JTextField ucret = alan("Saatlik ücret (" + (int) Tarife.MIN_SAATLIK + "-" + (int) Tarife.MAX_SAATLIK + " TL):");
        JTextField dakika = alan("Ücretsiz dakika (0-" + Tarife.MAX_UCRETSIZ_DAKIKA + "):");
        dugme("Tarife Güncelle", Gorunum.MAVI, () -> {
            double s;
            int d;
            try {
                if (!ucret.getText().trim().matches("[0-9]+([.,][0-9]{1,2})?")) {
                    throw new NumberFormatException();   // 5d, 1e2 gibi yazıları engeller
                }
                s = Double.parseDouble(ucret.getText().trim().replace(',', '.'));
                d = Integer.parseInt(dakika.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ücret ve dakika alanlarına sadece sayı girin.");
            }
            yonetici.tarifeGuncelle(s, d);   // sınır kontrolünü Tarife sınıfı yapar
            gecerli.setText(tarifeYazisi(yonetici));
        });
        form.add(new JLabel());

        // ----- ÇIKIŞ ZAMANI -----

        JTextField kayitId = alan("Kayıt ID:");
        JTextField yeniCikis = alan("Yeni çıkış (gg.aa.yyyy ss:dd):");
        dugme("Çıkış Zamanı Güncelle", Gorunum.MAVI, () -> {
            LocalDateTime zaman;
            try {
                zaman = LocalDateTime.parse(yeniCikis.getText().trim(), Yardimci.BICIM);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Tarih biçimi hatalı. Örnek: 19.12.2026 18:30");
            }
            yonetici.cikisZamaniGuncelle(kayitId.getText().trim().toUpperCase(Locale.ROOT), zaman);
        });

        add(form);
    }

    private static String tarifeYazisi(OtoparkYonetici yonetici) {
        Tarife t = yonetici.getGuncelTarife();
        return String.format("₺%.2f / saat, ilk %d dk ücretsiz", t.getSaatlikUcret(), t.getUcretsizDakika());
    }

    private JTextField alan(String etiket) {
        JTextField kutu = new JTextField(15);
        form.add(new JLabel(etiket));
        form.add(kutu);
        return kutu;
    }

    private void silDugmesi(String metin, String soru, Runnable islem) {
        JButton b = Gorunum.buton(metin, Gorunum.KIRMIZI);
        b.addActionListener(e -> Yardimci.calistir(this, () -> {
            int cevap = JOptionPane.showConfirmDialog(this, soru, "Onay", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) return;
            islem.run();
            JOptionPane.showMessageDialog(this, "İşlem tamam.");
        }));
        form.add(b);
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