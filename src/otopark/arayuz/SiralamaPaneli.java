package otopark.arayuz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import otopark.islemler.SiralamaIslemleri;
import otopark.yonetim.OtoparkYonetici;


public class SiralamaPaneli extends JPanel{
    public SiralamaPaneli(OtoparkYonetici yonetici) {
        setLayout(new BorderLayout(10, 10));
        setBackground(Gorunum.ZEMIN);
        setBorder(new EmptyBorder(14, 18, 16, 18));


        JComboBox<String> secim = new JComboBox<>(new String[]{"Giriş saatine göre", "Ücrete göre (çıkış yapanlar)"});
        JButton sirala = Gorunum.buton("Sırala", Gorunum.MAVI);
        DefaultTableModel model = Yardimci.tabloModeli();

        JPanel ust = new Gorunum.Kart(new FlowLayout());
        ust.add(secim);
        ust.add(sirala);
        add(ust, BorderLayout.NORTH);
        add(Gorunum.tablo(model), BorderLayout.CENTER);

        // Ücreti belli olmayan (içerideki) araçlar ücret sıralamasına girmez
        Runnable listele = () -> Yardimci.doldur(model,
                secim.getSelectedIndex() == 0
                        ? SiralamaIslemleri.girisSaatineGore(Yardimci.tumKayitlar(yonetici))
                        : SiralamaIslemleri.toplamUcretineGore(yonetici.getTamamlananlar()));

        sirala.addActionListener(e -> Yardimci.calistir(this, listele));

        // Sekme her açıldığında tablo yenilenir, eski bilgi ekranda kalmaz
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                Yardimci.calistir(SiralamaPaneli.this, listele);
            }
        });
    }
}