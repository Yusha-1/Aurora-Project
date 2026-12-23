package otopark.arayuz;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import otopark.islemler.SiralamaIslemleri;
import otopark.kutuphane.Sure;
import otopark.model.GirisKaydi;
import otopark.model.ParkYeri;
import otopark.yapilar.BagliListe;
import otopark.yapilar.MinYigin;
import otopark.yonetim.OtoparkYonetici;


public class DurumPaneli extends JPanel {

    private final OtoparkYonetici yonetici;
    private int kat = 1;

    private final JLabel tarih = Gorunum.yazi("", 14, false, Gorunum.GRI);
    private final JLabel toplam = new JLabel(), toplamAlt = new JLabel();
    private final JLabel dolu = new JLabel(), doluAlt = new JLabel();
    private final JLabel bos = new JLabel(), bosAlt = new JLabel();
    private final JLabel gelir = new JLabel(), gelirAlt = new JLabel();
    private final JLabel bosSayisi = Gorunum.yazi("", 12, true, Gorunum.YESIL);
    private final JLabel doluSayisi = Gorunum.yazi("", 12, true, Gorunum.KIRMIZI);
    private final JButton[] katButonlari = new JButton[3];
    private final JPanel harita = new JPanel(new GridLayout(3, 10, 8, 12));
    private final JTextField plaka = new JTextField(12);
    private final JComboBox<String> yerSecimi = new JComboBox<>();
    private final DefaultTableModel model =
            Yardimci.model("Plaka", "Park Yeri", "Giriş", "Çıkış", "Süre", "Ücret", "Durum");


    public DurumPaneli(OtoparkYonetici yonetici) {
        this.yonetici = yonetici;
        setLayout(new BorderLayout(0,14));
        setBackground(Gorunum.ZEMIN);
        setBorder(new EmptyBorder(14, 18, 16, 18));

        JPanel baslik = new JPanel(new BorderLayout());
        baslik.setOpaque(false);
        baslik.add(Gorunum.yazi("Kontrol Paneli", 24, true, Gorunum.SIYAH), BorderLayout.WEST);
        baslik.add(tarih, BorderLayout.EAST);

        JPanel kartlar = new JPanel(new GridLayout(1, 4, 14, 0));
        kartlar.setOpaque(false);
        kartlar.add(kart("Toplam Kapasite", toplam, toplamAlt, Gorunum.SIYAH));
        kartlar.add(kart("Dolu Alan", dolu, doluAlt, Gorunum.KIRMIZI));
        kartlar.add(kart("Boş Alan", bos, bosAlt, Gorunum.YESIL));
        kartlar.add(kart("Günlük Gelir", gelir, gelirAlt, Gorunum.MAVI));

        JPanel ust = new JPanel(new BorderLayout(0, 12));
        ust.setOpaque(false);
        ust.add(baslik, BorderLayout.NORTH);
        ust.add(kartlar, BorderLayout.CENTER);

        JPanel orta = new JPanel(new BorderLayout(14, 0));
        orta.setOpaque(false);
        orta.add(haritaKarti(), BorderLayout.CENTER);
        orta.add(islemKarti(), BorderLayout.EAST);

        JPanel hareketler = new Gorunum.Kart(new BorderLayout(0, 8));
        hareketler.add(Gorunum.yazi("Son Hareketler", 17, true, Gorunum.SIYAH), BorderLayout.NORTH);
        hareketler.add(Gorunum.tablo(model), BorderLayout.CENTER);
        hareketler.setPreferredSize(new Dimension(0, 150));

        add(ust, BorderLayout.NORTH);
        add(orta, BorderLayout.CENTER);
        add(hareketler, BorderLayout.SOUTH);
        yenile();
    }

    private JPanel kart(String ad, JLabel deger, JLabel alt, Color renk){

        deger.setFont(Gorunum.font(28, true));
        deger.setForeground(renk);
        alt.setFont(Gorunum.font(12, false));
        alt.setForeground(Gorunum.GRI);
        JPanel p = new Gorunum.Kart(new GridLayout(3, 1));
        p.add(Gorunum.yazi(ad, 13, false, Gorunum.GRI));
        p.add(deger);
        p.add(alt);
        return p;
    }

    private JPanel haritaKarti() {
        JPanel katlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        katlar.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            int no = i + 1;
            katButonlari[i] = Gorunum.buton("Kat " + no, Gorunum.MAVI);
            katButonlari[i].addActionListener(e -> {
                kat = no;
                yenile();
            });
            katlar.add(katButonlari[i]);
        }
        
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(Gorunum.yazi("Park Alanı Durumu", 17, true, Gorunum.SIYAH), BorderLayout.WEST);
        bas.add(katlar, BorderLayout.EAST);

        JPanel aciklama = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aciklama.setOpaque(false);
        aciklama.add(bosSayisi);
        aciklama.add(doluSayisi);

        harita.setOpaque(false);
        JPanel p = new Gorunum.Kart(new BorderLayout(0, 12));
        p.add(bas, BorderLayout.NORTH);
        p.add(harita, BorderLayout.CENTER);
        p.add(aciklama, BorderLayout.SOUTH);
        return p;
    }

    private JPanel islemKarti() {
        plaka.setFont(Gorunum.font(18, true));
        plaka.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Gorunum.MAVI, 2), new EmptyBorder(6, 10, 6, 10)));
        yerSecimi.setBackground(Color.WHITE);

        JButton giris = Gorunum.buton("GİRİŞ YAP", Gorunum.YESIL);
        JButton cikis = Gorunum.buton("ÇIKIŞ / ÖDEME", Gorunum.KIRMIZI);
        giris.addActionListener(e -> Yardimci.calistir(this, this::girisIslemi));
        cikis.addActionListener(e -> Yardimci.calistir(this, this::cikisIslemi));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 3));
        form.setOpaque(false);
        form.add(Gorunum.yazi("Hızlı Araç İşlemi", 17, true, Gorunum.SIYAH));
        form.add(Gorunum.yazi("Plaka", 12, false, Gorunum.GRI));
        form.add(plaka);
        form.add(Gorunum.yazi("Park Yeri", 12, false, Gorunum.GRI));
        form.add(yerSecimi);
        form.add(giris);
        form.add(cikis);

        JPanel p = new Gorunum.Kart(new BorderLayout());
        p.add(form, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(270, 0));
        return p;
    }

    private void girisIslemi() {
        if (yerSecimi.getItemCount() == 0){
            throw new IllegalStateException("Bu katta boş yer yok.");
        }
        String yer = (String) yerSecimi.getSelectedItem();
        if (yer == null){
            throw new IllegalStateException("Lütfen bir park yeri seçiniz.");
        }
        String p = OtoparkYonetici.plakaNormalize(plaka.getText());
        if (!OtoparkYonetici.plakaGecerliMi(p)) {
            throw new IllegalArgumentException("Geçersiz plaka: " + p + " (Örnek: 34ABC123)");
        }
        if (yonetici.aracBul(p) == null) {
            String ad = JOptionPane.showInputDialog(this, "Yeni araç. Sahip adı:");
            if (ad == null) return;
            OtoparkYonetici.adKontrol(ad);   // ad hatalıysa telefonu hiç sorma
            String telefon = JOptionPane.showInputDialog(this, "Telefon:");
            if (telefon == null) return;
            yonetici.aracEkle(plaka.getText(), ad, telefon);
        }
        yonetici.girisYap(plaka.getText(), yer, LocalDateTime.now());
        plaka.setText("");
        yenile();
    }

    private void cikisIslemi() {
        GirisKaydi k = yonetici.aktifKayitBul(plaka.getText());
        if (k == null) throw new IllegalStateException("Bu plakayla içeride araç yok.");
        LocalDateTime simdi = LocalDateTime.now();
        double ucret = k.getUygulananTarife()
                .ucretHesapla(Sure.arasinda(k.getGirisZamani(), simdi));
        int cevap = JOptionPane.showConfirmDialog(this,"Ücret: " + String.format("₺%.2f", ucret) + "\nÖdeme alındı mı?", "Ödeme", JOptionPane.YES_NO_OPTION);
        if (cevap != JOptionPane.YES_OPTION) return;
        yonetici.cikisYap(plaka.getText(), simdi);
        plaka.setText("");
        yenile();
    }
    
    public final void yenile() {
        tarih.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern(
                "d MMMM yyyy, EEEE  |  HH:mm", Locale.forLanguageTag("tr-TR"))));

        int tumu = yonetici.toplamYerSayisi();
        int doluAdet = yonetici.doluYerSayisi();
        toplam.setText(String.valueOf(tumu));
        toplamAlt.setText("3 kat, A - B - C blokları");
        dolu.setText(String.valueOf(doluAdet));
        doluAlt.setText("Doluluk oranı %" + (tumu == 0 ? 0 : doluAdet * 100 / tumu));
        bos.setText(String.valueOf(yonetici.bosYerSayisi()));

        double bugun = 0;
        for (GirisKaydi k : yonetici.getTamamlananlar()) {
            if (k.getCikisZamani().toLocalDate().equals(LocalDate.now())) bugun += k.getUcret();
        }
        gelir.setText(String.format("₺%.2f", bugun));

        int girisSayisi = 0;
        for (GirisKaydi k : Yardimci.tumKayitlar(yonetici)) {
            if (k.getGirisZamani().toLocalDate().equals(LocalDate.now())) girisSayisi++;
        }
        gelirAlt.setText("Bugün " + girisSayisi + " araç girişi");

        for (int i = 0; i < 3; i++) {
            boolean secili = kat == i + 1;
            katButonlari[i].setBackground(secili ? Gorunum.MAVI : Gorunum.ZEMIN);
            katButonlari[i].setForeground(secili ? Color.WHITE : Gorunum.SIYAH);
        }

        MinYigin<ParkYeri> yerler =
                new MinYigin<>((a, b) -> a.getYerNo().compareTo(b.getYerNo()));
        for (ParkYeri y : yonetici.getParkYerleri()) {
            if (y.getYerNo().startsWith(String.valueOf(kat))) yerler.ekle(y);
        }
        int yerAdet = yerler.boyut();

        harita.removeAll();
        yerSecimi.removeAllItems();
        int bosAdet = 0;
        while (!yerler.bosMu()) {
            ParkYeri y = yerler.cikar();
            String no = y.getYerNo();
            
            String yazilan = "BOŞ";
            if(y.isDolu()){
                for(GirisKaydi k : yonetici.getAktifGirisler()){
                    if(k.getParkYeri() == y){
                        yazilan = k.getArac().getPlaka();
                        break;
                    }
                }
            }

            String kod = no;
            if (no.length() == 4 && Character.isDigit(no.charAt(2)) && Character.isDigit(no.charAt(3))) {
                kod = no.substring(1, 2) + String.valueOf(Integer.parseInt(no.substring(2)));
            }

            JButton kutu = new Gorunum.ParkKutusu(kod, yazilan, y.isDolu());
            String kutuPlakasi = yazilan;
            kutu.addActionListener(e -> {
                if (y.isDolu()) {
                    plaka.setText(kutuPlakasi);
                } else {
                    yerSecimi.setSelectedItem(no);
                }
            });
            harita.add(kutu);

            if (!y.isDolu()) {
                yerSecimi.addItem(no);
                bosAdet++;
            }
        }
        yerSecimi.setSelectedIndex(-1);
        harita.revalidate();
        harita.repaint();

        bosAlt.setText("Tüm otopark  |  Kat " + kat + "'de " + bosAdet + " boş");
        bosSayisi.setText("● Boş (" + bosAdet + ")  ");
        doluSayisi.setText("● Dolu (" + (yerAdet - bosAdet) + ")  ");

        model.setRowCount(0);   
        BagliListe<GirisKaydi> sirali =
                SiralamaIslemleri.girisSaatineGore(Yardimci.tumKayitlar(yonetici));
        GirisKaydi[] kayitlar = new GirisKaydi[sirali.boyut()];
        sirali.diziyeAktar(kayitlar);
        for (int i = kayitlar.length - 1; i >= 0; i--) {
            GirisKaydi k = kayitlar[i];
            LocalDateTime son = k.isAktif() ? LocalDateTime.now() : k.getCikisZamani();
            long dakika = Sure.arasinda(k.getGirisZamani(), son).toplamDakika();
            model.addRow(new Object[]{
                k.getArac().getPlaka(),
                k.getParkYeri().getYerNo(),
                k.getGirisZamani().format(Yardimci.BICIM),
                k.isAktif() ? "-" : k.getCikisZamani().format(Yardimci.BICIM),
                (dakika / 60) + " sa " + (dakika % 60) + " dk",
                k.isAktif() ? "-" : String.format("₺%.2f", k.getUcret()),
                k.isAktif() ? "İçeride" : "Çıkış yaptı"
            });
        }
    }
}
