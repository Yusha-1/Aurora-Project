package otopark.arayuz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import otopark.islemler.SorgulIslemleri;
import otopark.model.GirisKaydi;
import otopark.model.ParkYeri;
import otopark.yapilar.BagliListe;
import otopark.yonetim.OtoparkYonetici;


public class SorgulamaPaneli extends JPanel {
    public SorgulamaPaneli(OtoparkYonetici yonetici){
        setLayout(new BorderLayout(10,10));
        setBackground(Gorunum.ZEMIN);
        setBorder(new EmptyBorder(14,18,16,18));

        SorgulIslemleri sorgu = new SorgulIslemleri(yonetici);
        DateTimeFormatter gun = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
        JTextField bas = new JTextField(LocalDate.now().format(gun),10);
        JTextField bit = new JTextField(LocalDate.now().format(gun),10);
        JTextField plaka = new JTextField(10);
        JTextField yerNo = new JTextField(6);
        JButton tarihBul =      Gorunum.buton("Tarihe göre ", Gorunum.MAVI);
        JButton plakaBul =      Gorunum.buton("PLAKA Bul",Gorunum.MAVI);
        JButton yerBul   =      Gorunum.buton("Yer Bul",Gorunum.MAVI);
        JButton icerdekiler =   Gorunum.buton("İçerideki Araçlar",Gorunum.KIRMIZI);
        DefaultTableModel model = Yardimci.tabloModeli();
        //Sorgulama panelindeki tarihe göre sorgulamadaki UI`lar
        JPanel ilk = new JPanel(new FlowLayout());
        ilk.setOpaque(false);
        ilk.add(new JLabel("BAŞLANGIÇ:"));
        ilk.add(bas);
        ilk.add(new JLabel(" BİTİŞ:" ));                                
        ilk.add(bit);
        ilk.add(tarihBul);

        //Sorgulama Panelindeki plakaya göre ve park yerine göre Sorgu UI`ları
        JPanel ikinci = new JPanel(new FlowLayout());
        ikinci.setOpaque(false);
        ikinci.add(new JLabel("PLAKA")); 
        ikinci.add(plaka);
        ikinci.add(plakaBul);
        ikinci.add(new JLabel("PARK YERİ: "));
        ikinci.add(yerNo);
        ikinci.add(yerBul);
        ikinci.add(icerdekiler);

        JPanel ust = new Gorunum.Kart(new GridLayout(2, 1));
        ust.add(ilk);
        ust.add(ikinci);
        add(ust, BorderLayout.NORTH);
        add(Gorunum.tablo(model), BorderLayout.CENTER);

        tarihBul.addActionListener(e -> Yardimci.calistir(this, () -> {
            LocalDate b1;
            LocalDate b2;
            try {
                b1 = LocalDate.parse(bas.getText().trim(), gun);
                b2 = LocalDate.parse(bit.getText().trim(), gun);
            } catch (DateTimeParseException ex) { //SORGU panelindeki tarih kısmına farklı yazılmasını önler
                throw new IllegalArgumentException("Tarih hatalı. Örnek: 24.12.2026");
            }
            if (b1.isAfter(b2)) {
                throw new IllegalArgumentException("Başlangıç tarihi bitişten sonra olamaz.");
            }
            Yardimci.doldur(model, sorgu.tarihAraligi(
                    b1.atStartOfDay(), b2.atTime(23, 59, 59, 999_999_999)));
        }));

        plakaBul.addActionListener(e -> Yardimci.calistir(this, () -> {
            GirisKaydi k = sorgu.plakaIleBul(OtoparkYonetici.plakaNormalize(plaka.getText()));
            if (k == null) throw new IllegalStateException("İçeride bu plakayla araç YOK.");
            BagliListe<GirisKaydi> sonuc = new BagliListe<>();
            sonuc.sonaEkle(k);
            Yardimci.doldur(model, sonuc);
        }));

        yerBul.addActionListener(e -> Yardimci.calistir(this, () -> {
            ParkYeri yer = sorgu.parkYeriIleBul(yerNo.getText());
            if (yer == null) throw new IllegalStateException("Bu park yeri boş.");
            BagliListe<GirisKaydi> sonuc = new BagliListe<>();
            for (GirisKaydi k : sorgu.icerdekiAraclar()) {
                if (k.getParkYeri() == yer) sonuc.sonaEkle(k);
            }
            Yardimci.doldur(model, sonuc);
        }));

        icerdekiler.addActionListener(e -> Yardimci.calistir(this,
                () -> Yardimci.doldur(model, sorgu.icerdekiAraclar())));

    
    
    }
}
