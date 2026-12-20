package otopark.arayuz;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Gorunum{
    public static final Color ZEMIN = new Color(243,245,249);
    public static final Color CIZGI = new Color(229,231,235);
    public static final Color SIYAH = new Color(17,24,39);
    public static final Color GRI =   new Color(107,114,128);
    public static final Color MAVI =  new Color(137,200,235);
    public static final Color YESIL = new Color(22,163,74);
    public static final Color KIRMIZI = new Color(220,38,38);
    
    public static Font font(int boyut,boolean kalin){
        return new Font("Segoe UI",kalin? Font.BOLD:Font.PLAIN,boyut);

    }

    public static JLabel yazi(String metin,int boyut,boolean kalin,Color renk){
        JLabel l = new JLabel(metin);
        l.setFont(font(boyut,kalin));
        l.setForeground(renk);
        return l;
    }

    public static JButton buton(String metin,Color zemin){
        JButton b = new JButton(metin);
        b.setBackground(zemin);
        b.setForeground(Color.WHITE);
        b.setFont(font(13,true));
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(10,16,10,16));
        b.setFocusPainted(false);
        return b;
    }

    public static JScrollPane tablo(DefaultTableModel model){
        JTable t = new JTable(model);
        t.setFont(font(13,false));
        t.setRowHeight(28);
        t.setShowVerticalLines(false);
        t.setGridColor(CIZGI);
        t.getTableHeader().setFont(font(12,true));
        t.getTableHeader().setBackground(ZEMIN);
        t.getTableHeader().setForeground(GRI);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tablo, Object deger,
                    boolean secili, boolean odak, int satir, int sutun) {
                super.getTableCellRendererComponent(tablo, deger, secili, odak, satir, sutun);
                setBorder(new EmptyBorder(0, 8, 0, 0));
                setForeground("İçeride".equals(deger) ? YESIL : SIYAH);
                return this;
            }
        });
        JScrollPane kaydirma = new JScrollPane(t);
        kaydirma.setBorder(BorderFactory.createLineBorder(CIZGI));
        kaydirma.getViewport().setBackground(Color.WHITE);
        return kaydirma;
    }

    public static class Kart extends JPanel{
        public Kart(LayoutManager duzen){
            super(duzen);
            setOpaque(false);
            setBorder(new EmptyBorder(14,18,14,18));
        }

        @Override
        protected void paintComponent(Graphics g){
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(CIZGI);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    public static class ParkKutusu extends JButton{
        private final String kod;
        private final String plaka;
        private final boolean dolu;

        public ParkKutusu(String kod,String plaka,boolean dolu){
            this.kod = kod;
            this.plaka = plaka;
            this.dolu = dolu;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color renk = dolu ? KIRMIZI : YESIL;
            int w = getWidth(), h = getHeight();

            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            g2.setColor(dolu ? new Color(253, 236, 236) : new Color(232, 246, 237));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setColor(renk);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setFont(font(13, true));
            g2.drawString(kod, 8, 17);

            if (dolu) {
                int x = w / 2, y = h / 2 - 13;
                g2.fillRoundRect(x - 13, y, 26, 16, 10, 10);
                g2.fillRoundRect(x - 23, y + 8, 46, 14, 8, 8);
                g2.fillOval(x - 18, y + 16, 11, 11);
                g2.fillOval(x + 7, y + 16, 11, 11);
                g2.setColor(Color.WHITE);
                g2.fillRect(x - 9, y + 3, 8, 6);
                g2.fillRect(x + 1, y + 3, 8, 6);
                g2.setColor(SIYAH);
                g2.setFont(font(11, true));
            } else {
                g2.setFont(font(15, true));
            }
            int genislik = g2.getFontMetrics().stringWidth(plaka);
            g2.drawString(plaka, (w - genislik) / 2, dolu ? h - 7 : h / 2 + 10);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
        }
    }







}