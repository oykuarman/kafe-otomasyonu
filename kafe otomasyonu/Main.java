import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboPopup;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final int TOPLAM_MASA_SAYISI = 10;

    private static final Color RENK_ARKA_PLAN = new Color(247, 241, 232);
    private static final Color RENK_KART = new Color(255, 252, 247);
    private static final Color RENK_ESPRESSO = new Color(62, 39, 35);
    private static final Color RENK_KAHVE_ORTA = new Color(109, 76, 65);
    private static final Color RENK_KARAMEL = new Color(216, 122, 40);
    private static final Color RENK_YESIL = new Color(46, 125, 50);
    private static final Color RENK_MAVI = new Color(25, 118, 210);
    private static final Color RENK_MOR = new Color(123, 31, 162);
    private static final Color RENK_KIRMIZI = new Color(198, 40, 40);
    private static final Color RENK_KENARLIK = new Color(215, 204, 192);

    private static class SiparisSatiri {
        final int indeks;
        final String metin;
        boolean secili;

        SiparisSatiri(int indeks, String metin, boolean secili) {
            this.indeks = indeks;
            this.metin = metin;
            this.secili = secili;
        }
    }

    private static String odemeYontemiSor(JFrame anaPencere, int masaNo, double tutar) {
        String[] secenekler = {"Nakit", "Kredi Karti"};
        int secim = JOptionPane.showOptionDialog(
                anaPencere,
                "Masa " + masaNo + " - Odenecek Tutar: " + String.format("%.2f", tutar) + " TL\n\nOdeme yontemini secin:",
                "Odeme Yontemi Secimi",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                secenekler,
                secenekler[0]
        );
        if (secim == 0) {
            return "Nakit";
        }
        if (secim == 1) {
            return "Kredi Karti";
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                KafeYonetimi kafeYonetimi = new KafeYonetimi(TOPLAM_MASA_SAYISI);

                JFrame pencere = new JFrame("Kafe Kasa Otomasyonu POS (" + TOPLAM_MASA_SAYISI + " Masa)");
                pencere.setSize(1240, 760);
                pencere.setMinimumSize(new Dimension(1080, 690));
                pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                pencere.setLayout(new BorderLayout(10, 10));
                pencere.getContentPane().setBackground(RENK_ARKA_PLAN);

                JPanel ustKapsayici = new JPanel(new BorderLayout());
                ustKapsayici.setBackground(RENK_ARKA_PLAN);

                JPanel baslikBari = new JPanel(new BorderLayout());
                baslikBari.setBackground(RENK_ESPRESSO);
                baslikBari.setBorder(new EmptyBorder(10, 16, 10, 16));

                JLabel markaEtiketi = new JLabel("KAFE KASA OTOMASYONU  |  POS & STOK YONETIMI");
                markaEtiketi.setForeground(new Color(255, 248, 238));
                markaEtiketi.setFont(new Font("SansSerif", Font.BOLD, 16));

                JLabel saatEtiketi = new JLabel();
                saatEtiketi.setForeground(new Color(235, 218, 198));
                saatEtiketi.setFont(new Font("Monospaced", Font.BOLD, 14));
                DateTimeFormatter saatFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
                saatEtiketi.setText("Saat: " + LocalTime.now().format(saatFmt));
                new Timer(1000, ev -> saatEtiketi.setText("Saat: " + LocalTime.now().format(saatFmt))).start();

                baslikBari.add(markaEtiketi, BorderLayout.WEST);
                baslikBari.add(saatEtiketi, BorderLayout.EAST);

                JPanel ustKontrolAlani = new JPanel(new GridLayout(2, 1, 2, 6));
                ustKontrolAlani.setBackground(RENK_KART);
                ustKontrolAlani.setBorder(new CompoundBorder(
                        new LineBorder(RENK_KENARLIK, 1),
                        new EmptyBorder(6, 10, 6, 10)
                ));

                JPanel ustSatir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                ustSatir1.setBackground(RENK_KART);

                Integer[] masaNumaralari = new Integer[TOPLAM_MASA_SAYISI];
                for (int i = 0; i < TOPLAM_MASA_SAYISI; i++) {
                    masaNumaralari[i] = i + 1;
                }

                JComboBox<Integer> masaSecim = new JComboBox<>(masaNumaralari);
                masaSecim.setFont(new Font("SansSerif", Font.BOLD, 13));
                masaSecim.setPreferredSize(new Dimension(62, 32));

                String[] kategoriler = {"Tumu", "Sicak Icecek & Kahve", "Soguk Icecek", "Tatli & Atistirmalik"};
                JComboBox<String> kategoriSecim = new JComboBox<>(kategoriler);
                kategoriSecim.setFont(new Font("SansSerif", Font.PLAIN, 13));
                kategoriSecim.setPreferredSize(new Dimension(175, 32));

                JTextField urunAramaAlani = new JTextField(10);
                urunAramaAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
                urunAramaAlani.setPreferredSize(new Dimension(120, 32));
                urunAramaAlani.setToolTipText("Urun adi ile hizli filtrele...");

                JComboBox<Urun> urunSecim = new JComboBox<>();
                urunSecim.setFont(new Font("SansSerif", Font.BOLD, 14));
                urunSecim.setPreferredSize(new Dimension(440, 34));
                urunSecim.setMaximumRowCount(14);

                urunSecim.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                        JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                        lbl.setBorder(new EmptyBorder(4, 8, 4, 12));
                        if (value != null) {
                            lbl.setToolTipText(value.toString());
                        }
                        return lbl;
                    }
                });

                urunSecim.addActionListener(e -> {
                    Object secilen = urunSecim.getSelectedItem();
                    urunSecim.setToolTipText(secilen != null ? secilen.toString() : null);
                });

                Object popupChild = urunSecim.getUI().getAccessibleChild(urunSecim, 0);
                if (popupChild instanceof BasicComboPopup) {
                    BasicComboPopup popup = (BasicComboPopup) popupChild;
                    JList<?> popupList = popup.getList();
                    Container parent = popupList.getParent();
                    if (parent != null && parent.getParent() instanceof JScrollPane) {
                        JScrollPane scroll = (JScrollPane) parent.getParent();
                        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                    }
                }

                Runnable urunListesiniFiltrele = () -> {
                    String seciliKategori = (String) kategoriSecim.getSelectedItem();
                    String aranan = urunAramaAlani.getText().trim().toLowerCase();
                    urunSecim.removeAllItems();
                    for (Urun u : kafeYonetimi.getMenu()) {
                        boolean kategoriUygun = "Tumu".equals(seciliKategori) || u.getKategori().equals(seciliKategori);
                        boolean aramaUygun = aranan.isEmpty() || u.getAd().toLowerCase().contains(aranan);
                        if (kategoriUygun && aramaUygun) {
                            urunSecim.addItem(u);
                        }
                    }
                };
                urunListesiniFiltrele.run();

                kategoriSecim.addActionListener(e -> urunListesiniFiltrele.run());
                urunAramaAlani.getDocument().addDocumentListener(new DocumentListener() {
                    @Override public void insertUpdate(DocumentEvent e) { urunListesiniFiltrele.run(); }
                    @Override public void removeUpdate(DocumentEvent e) { urunListesiniFiltrele.run(); }
                    @Override public void changedUpdate(DocumentEvent e) { urunListesiniFiltrele.run(); }
                });

                ustSatir1.add(etiketOlustur("Masa:"));
                ustSatir1.add(masaSecim);
                ustSatir1.add(etiketOlustur("Kategori:"));
                ustSatir1.add(kategoriSecim);
                ustSatir1.add(etiketOlustur("Ara:"));
                ustSatir1.add(urunAramaAlani);
                ustSatir1.add(etiketOlustur("Urun:"));
                ustSatir1.add(urunSecim);

                JPanel ustSatir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                ustSatir2.setBackground(RENK_KART);

                JSpinner adetSecim = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
                adetSecim.setFont(new Font("SansSerif", Font.BOLD, 13));
                adetSecim.setPreferredSize(new Dimension(58, 30));

                JTextField notAlani = new JTextField(18);
                notAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
                notAlani.setPreferredSize(new Dimension(200, 30));
                notAlani.setToolTipText("Ornek: Az sekerli, sutsuz, ilik, bol kopuklu...");

                JComboBox<Integer> hedefMasaSecim = new JComboBox<>(masaNumaralari);
                hedefMasaSecim.setPreferredSize(new Dimension(62, 30));
                JButton masaTasiButonu = stilButonOlustur("Masayi Tasi", RENK_KAHVE_ORTA, Color.WHITE);

                ustSatir2.add(etiketOlustur("Adet:"));
                ustSatir2.add(adetSecim);
                ustSatir2.add(etiketOlustur("Siparis Notu:"));
                ustSatir2.add(notAlani);
                ustSatir2.add(new JLabel("   |   "));
                ustSatir2.add(etiketOlustur("Hedef Masa:"));
                ustSatir2.add(hedefMasaSecim);
                ustSatir2.add(masaTasiButonu);

                ustKontrolAlani.add(ustSatir1);
                ustKontrolAlani.add(ustSatir2);

                ustKapsayici.add(baslikBari, BorderLayout.NORTH);
                ustKapsayici.add(ustKontrolAlani, BorderLayout.SOUTH);

                JPanel solMasaPaneli = new JPanel(new BorderLayout(6, 6));
                solMasaPaneli.setPreferredSize(new Dimension(300, 0));
                solMasaPaneli.setBackground(RENK_KART);
                solMasaPaneli.setBorder(new CompoundBorder(
                        new LineBorder(RENK_KENARLIK, 1),
                        new EmptyBorder(10, 10, 10, 10)
                ));

                JLabel haritaBaslik = new JLabel("SALON MASA DURUMU (" + TOPLAM_MASA_SAYISI + " MASA)", SwingConstants.CENTER);
                haritaBaslik.setFont(new Font("SansSerif", Font.BOLD, 13));
                haritaBaslik.setForeground(RENK_ESPRESSO);
                haritaBaslik.setBorder(new EmptyBorder(0, 0, 4, 0));

                JPanel masaGridPanel = new JPanel(new GridLayout(5, 2, 7, 7));
                masaGridPanel.setBackground(RENK_KART);

                Map<Integer, JButton> masaKartButonlari = new LinkedHashMap<>();
                for (int m = 1; m <= TOPLAM_MASA_SAYISI; m++) {
                    final int masaNo = m;
                    JButton kart = new JButton();
                    kart.setFocusPainted(false);
                    kart.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    kart.setFont(new Font("SansSerif", Font.BOLD, 11));
                    kart.addActionListener(e -> masaSecim.setSelectedItem(masaNo));
                    masaKartButonlari.put(masaNo, kart);
                    masaGridPanel.add(kart);
                }

                JLabel renkAciklama = new JLabel(
                        "<html><center>Yesil: Bos &nbsp;|&nbsp; Turuncu: Onay Bekliyor<br>Mavi: Mutfakta &nbsp;|&nbsp; Mor: Kismi Odendi</center></html>",
                        SwingConstants.CENTER
                );
                renkAciklama.setFont(new Font("SansSerif", Font.PLAIN, 11));
                renkAciklama.setForeground(RENK_KAHVE_ORTA);

                solMasaPaneli.add(haritaBaslik, BorderLayout.NORTH);
                solMasaPaneli.add(masaGridPanel, BorderLayout.CENTER);
                solMasaPaneli.add(renkAciklama, BorderLayout.SOUTH);

                JPanel ortaPanel = new JPanel(new BorderLayout(8, 8));
                ortaPanel.setBackground(RENK_KART);
                ortaPanel.setBorder(new CompoundBorder(
                        new LineBorder(RENK_KENARLIK, 1),
                        new EmptyBorder(10, 10, 10, 10)
                ));

                JPanel ortaUstBilgi = new JPanel(new BorderLayout());
                ortaUstBilgi.setBackground(RENK_KART);

                JLabel durumEtiketi = new JLabel("Masa 1 Durum: Bos");
                durumEtiketi.setFont(new Font("SansSerif", Font.BOLD, 15));
                durumEtiketi.setForeground(RENK_ESPRESSO);

                JPanel secimYardimPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                secimYardimPanel.setBackground(RENK_KART);
                JButton tumunuSecButonu = stilButonOlustur("Tumunu Sec", new Color(236, 226, 214), RENK_ESPRESSO);
                JButton secimiTemizleButonu = stilButonOlustur("Secimi Temizle", new Color(236, 226, 214), RENK_ESPRESSO);
                secimYardimPanel.add(tumunuSecButonu);
                secimYardimPanel.add(secimiTemizleButonu);

                ortaUstBilgi.add(durumEtiketi, BorderLayout.WEST);
                ortaUstBilgi.add(secimYardimPanel, BorderLayout.EAST);

                DefaultListModel<SiparisSatiri> listeModeli = new DefaultListModel<>();
                JList<SiparisSatiri> siparisListesi = new JList<>(listeModeli);
                siparisListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                siparisListesi.setFont(new Font("SansSerif", Font.PLAIN, 14));
                siparisListesi.setFixedCellHeight(30);
                siparisListesi.setBackground(new Color(255, 254, 251));

                siparisListesi.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
                    JCheckBox kutu = new JCheckBox(value.metin, value.secili);
                    kutu.setBorder(new EmptyBorder(2, 8, 2, 12));
                    kutu.setToolTipText(value.metin);
                    if (value.secili) {
                        kutu.setBackground(new Color(255, 236, 214));
                    } else if (index % 2 == 0) {
                        kutu.setBackground(new Color(255, 253, 249));
                    } else {
                        kutu.setBackground(new Color(249, 244, 236));
                    }
                    kutu.setForeground(RENK_ESPRESSO);
                    kutu.setFont(list.getFont());
                    return kutu;
                });

                siparisListesi.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        int tiklananIndex = siparisListesi.locationToIndex(e.getPoint());
                        if (tiklananIndex >= 0 && tiklananIndex < listeModeli.size()) {
                            SiparisSatiri satir = listeModeli.getElementAt(tiklananIndex);
                            satir.secili = !satir.secili;
                            siparisListesi.repaint(siparisListesi.getCellBounds(tiklananIndex, tiklananIndex));
                        }
                    }
                });

                JScrollPane kaydirmaPaneli = new JScrollPane(siparisListesi);
                kaydirmaPaneli.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                kaydirmaPaneli.setBorder(new LineBorder(RENK_KENARLIK, 1));

                ortaPanel.add(ortaUstBilgi, BorderLayout.NORTH);
                ortaPanel.add(kaydirmaPaneli, BorderLayout.CENTER);

                JPanel altPanel = new JPanel(new GridLayout(4, 1, 6, 6));
                altPanel.setBackground(RENK_KART);
                altPanel.setBorder(new CompoundBorder(
                        new LineBorder(RENK_KENARLIK, 1),
                        new EmptyBorder(8, 10, 8, 10)
                ));

                JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                satir1.setBackground(RENK_KART);
                JButton ekleButonu = stilButonOlustur("+ Urun Ekle", RENK_YESIL, Color.WHITE);
                JButton seciliSilButonu = stilButonOlustur("Secili Urunleri Sil", RENK_KIRMIZI, Color.WHITE);
                JButton onaylaMutfakButonu = stilButonOlustur("Siparisi Onayla & Mutfaga Gonder", RENK_MAVI, Color.WHITE);
                JButton ozetButonu = stilButonOlustur("Siparis Ozeti", RENK_KAHVE_ORTA, Color.WHITE);
                JButton adisyonFisiButonu = stilButonOlustur("Adisyon Fisi", RENK_KAHVE_ORTA, Color.WHITE);
                satir1.add(ekleButonu);
                satir1.add(seciliSilButonu);
                satir1.add(onaylaMutfakButonu);
                satir1.add(ozetButonu);
                satir1.add(adisyonFisiButonu);

                JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                satir2.setBackground(RENK_KART);
                JButton seciliAyriOdeButonu = stilButonOlustur("Secili Urunleri Ayri Ode", RENK_KARAMEL, Color.WHITE);
                JButton tumHesabiOdeButonu = stilButonOlustur("Tum Hesabi Ode & Kapat", RENK_ESPRESSO, Color.WHITE);
                JButton indirimButonu = stilButonOlustur("Indirim / Ikram", RENK_MOR, Color.WHITE);
                JButton qrButonu = stilButonOlustur("Masa QR Kodu", RENK_KAHVE_ORTA, Color.WHITE);
                satir2.add(seciliAyriOdeButonu);
                satir2.add(tumHesabiOdeButonu);
                satir2.add(indirimButonu);
                satir2.add(qrButonu);

                JPanel satir3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                satir3.setBackground(RENK_KART);
                JButton stokVeTedarikButonu = stilButonOlustur("Stok & Tedarikciden Malzeme Iste", RENK_KAHVE_ORTA, Color.WHITE);
                JButton kasaGecmisiButonu = stilButonOlustur("Kasa & Tedarik Gecmisi", RENK_KAHVE_ORTA, Color.WHITE);
                JButton zRaporuButonu = stilButonOlustur("Gun Sonu Z-Raporu", RENK_ESPRESSO, Color.WHITE);
                JButton bugunuKapatButonu = stilButonOlustur("Bugunu Kapat", RENK_KIRMIZI, Color.WHITE);
                JButton menuYonetimButonu = stilButonOlustur("Menu Yonetimi (Tum Urunler)", RENK_KAHVE_ORTA, Color.WHITE);
                satir3.add(stokVeTedarikButonu);
                satir3.add(kasaGecmisiButonu);
                satir3.add(zRaporuButonu);
                satir3.add(bugunuKapatButonu);
                satir3.add(menuYonetimButonu);

                JPanel satir4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
                satir4.setBackground(new Color(242, 233, 221));
                satir4.setBorder(new LineBorder(RENK_KENARLIK, 1));
                JLabel toplamEtiketi = new JLabel("Kalan Tutar: 0.00 TL");
                toplamEtiketi.setFont(new Font("SansSerif", Font.BOLD, 15));
                toplamEtiketi.setForeground(RENK_KIRMIZI);
                JLabel indirimEtiketi = new JLabel("Indirim: 0.00 TL");
                indirimEtiketi.setFont(new Font("SansSerif", Font.BOLD, 13));
                indirimEtiketi.setForeground(RENK_MOR);
                JLabel odenenEtiketi = new JLabel("Odenen: 0.00 TL");
                odenenEtiketi.setFont(new Font("SansSerif", Font.BOLD, 13));
                odenenEtiketi.setForeground(RENK_ESPRESSO);
                JLabel ciroEtiketi = new JLabel("Bugunku Ciro: 0.00 TL");
                ciroEtiketi.setFont(new Font("SansSerif", Font.BOLD, 14));
                ciroEtiketi.setForeground(RENK_YESIL);
                satir4.add(toplamEtiketi);
                satir4.add(indirimEtiketi);
                satir4.add(odenenEtiketi);
                satir4.add(ciroEtiketi);

                altPanel.add(satir1);
                altPanel.add(satir2);
                altPanel.add(satir3);
                altPanel.add(satir4);

                Runnable ekraniYenile = () -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    MasaSiparis siparis = kafeYonetimi.getMasaSiparis(seciliMasa);
                    listeModeli.clear();
                    if (siparis != null) {
                        durumEtiketi.setText("Masa " + seciliMasa + "  |  Durum: " + siparis.getDurum().getEtiket()
                                + "  (" + siparis.getUrunler().size() + " urun)");
                        for (int i = 0; i < siparis.getUrunler().size(); i++) {
                            Urun u = siparis.getUrunler().get(i);
                            String etiket = (i + 1) + ". " + u.toString();
                            listeModeli.addElement(new SiparisSatiri(i, etiket, false));
                        }
                        toplamEtiketi.setText("Kalan Tutar: " + String.format("%.2f", siparis.toplamHesapla()) + " TL");
                        indirimEtiketi.setText("Indirim: " + String.format("%.2f", siparis.getIndirimTutari()) + " TL");
                        odenenEtiketi.setText("Odenen: " + String.format("%.2f", siparis.getOdenenTutar()) + " TL");
                    }
                    ciroEtiketi.setText("Bugunku Ciro: " + String.format("%.2f", kafeYonetimi.gunlukCiroGetir()) + " TL");

                    for (Map.Entry<Integer, JButton> entry : masaKartButonlari.entrySet()) {
                        int mNo = entry.getKey();
                        JButton kart = entry.getValue();
                        MasaSiparis ms = kafeYonetimi.getMasaSiparis(mNo);
                        MasaSiparis.SiparisDurumu d = ms.getDurum();

                        Color kartBg;
                        if (d == MasaSiparis.SiparisDurumu.BOS) {
                            kartBg = new Color(232, 245, 233);
                        } else if (d == MasaSiparis.SiparisDurumu.TASLAK) {
                            kartBg = new Color(255, 243, 224);
                        } else if (d == MasaSiparis.SiparisDurumu.MUTFAKTA) {
                            kartBg = new Color(227, 242, 253);
                        } else {
                            kartBg = new Color(243, 229, 245);
                        }

                        kart.setBackground(kartBg);
                        kart.setForeground(RENK_ESPRESSO);
                        if (mNo == seciliMasa) {
                            kart.setBorder(new LineBorder(RENK_ESPRESSO, 3));
                        } else {
                            kart.setBorder(new LineBorder(RENK_KENARLIK, 1));
                        }

                        kart.setText("<html><center><b>MASA " + mNo + "</b><br>"
                                + d.getEtiket() + "<br><b>"
                                + String.format("%.2f TL", ms.toplamHesapla()) + "</b></center></html>");
                    }
                };

                tumunuSecButonu.addActionListener(e -> {
                    for (int i = 0; i < listeModeli.size(); i++) {
                        listeModeli.getElementAt(i).secili = true;
                    }
                    siparisListesi.repaint();
                });

                secimiTemizleButonu.addActionListener(e -> {
                    for (int i = 0; i < listeModeli.size(); i++) {
                        listeModeli.getElementAt(i).secili = false;
                    }
                    siparisListesi.repaint();
                });

                masaSecim.addActionListener(e -> ekraniYenile.run());

                ekleButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    Urun seciliUrun = (Urun) urunSecim.getSelectedItem();
                    if (seciliUrun == null) {
                        JOptionPane.showMessageDialog(pencere, "Secili filtreye uygun urun bulunamadi.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int adet = (Integer) adetSecim.getValue();
                    String notMetni = notAlani.getText().trim();

                    String sonuc = kafeYonetimi.masayaCokluUrunEkle(seciliMasa, seciliUrun, notMetni, adet);
                    if (!"OK".equals(sonuc)) {
                        JOptionPane.showMessageDialog(pencere, sonuc, "Stok / Siparis Bilgilendirme", JOptionPane.WARNING_MESSAGE);
                    }
                    notAlani.setText("");
                    adetSecim.setValue(1);
                    ekraniYenile.run();
                });

                notAlani.addActionListener(e -> ekleButonu.doClick());

                seciliSilButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    List<Integer> seciliIndeksler = new ArrayList<>();
                    for (int i = 0; i < listeModeli.size(); i++) {
                        SiparisSatiri satir = listeModeli.getElementAt(i);
                        if (satir.secili) {
                            seciliIndeksler.add(satir.indeks);
                        }
                    }

                    if (seciliIndeksler.isEmpty()) {
                        JOptionPane.showMessageDialog(pencere, "Lutfen listeden silinecek en az bir urun isaretleyin.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    int silinenSayisi = 0;
                    for (int i = seciliIndeksler.size() - 1; i >= 0; i--) {
                        if (kafeYonetimi.masadanUrunSil(seciliMasa, seciliIndeksler.get(i))) {
                            silinenSayisi++;
                        }
                    }

                    if (silinenSayisi > 0) {
                        ekraniYenile.run();
                    }
                });

                masaTasiButonu.addActionListener(e -> {
                    int kaynakMasa = (Integer) masaSecim.getSelectedItem();
                    int hedefMasa = (Integer) hedefMasaSecim.getSelectedItem();
                    boolean tasindi = kafeYonetimi.masaTasi(kaynakMasa, hedefMasa);
                    if (!tasindi) {
                        JOptionPane.showMessageDialog(pencere, "Masa tasinamadi. Kaynak masada siparis oldugundan ve hedef masanin farkli oldugundan emin olun.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    masaSecim.setSelectedItem(hedefMasa);
                    ekraniYenile.run();
                });

                onaylaMutfakButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    boolean onaylandi = kafeYonetimi.siparisiOnaylaVeMutfagaGonder(seciliMasa);
                    if (!onaylandi) {
                        JOptionPane.showMessageDialog(pencere, "Onaylanacak aktif siparis bulunamadi.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    MasaSiparis siparis = kafeYonetimi.getMasaSiparis(seciliMasa);
                    StringBuilder mutfakFisi = new StringBuilder();
                    mutfakFisi.append("MUTFAK FISI - MASA ").append(seciliMasa).append("\n");
                    mutfakFisi.append("--------------------------------\n");
                    for (Urun u : siparis.getUrunler()) {
                        mutfakFisi.append("* ").append(u.toString()).append("\n");
                    }
                    JOptionPane.showMessageDialog(pencere, mutfakFisi.toString(), "Siparis Onaylandi - Mutfaga Gonderildi", JOptionPane.INFORMATION_MESSAGE);
                    ekraniYenile.run();
                });

                ozetButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    String ozet = kafeYonetimi.masaSiparisOzeti(seciliMasa);
                    JTextArea ozetAlani = new JTextArea(ozet);
                    ozetAlani.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    ozetAlani.setEditable(false);
                    JOptionPane.showMessageDialog(pencere, new JScrollPane(ozetAlani), "Masa " + seciliMasa + " Siparis Ozeti", JOptionPane.INFORMATION_MESSAGE);
                });

                adisyonFisiButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    String fis = kafeYonetimi.masaAdisyonFisi(seciliMasa);
                    JTextArea fisAlani = new JTextArea(fis);
                    fisAlani.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    fisAlani.setEditable(false);
                    JScrollPane sp = new JScrollPane(fisAlani);
                    sp.setPreferredSize(new Dimension(380, 360));
                    JOptionPane.showMessageDialog(pencere, sp, "Masa " + seciliMasa + " Adisyon Fisi", JOptionPane.PLAIN_MESSAGE);
                });

                indirimButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    MasaSiparis siparis = kafeYonetimi.getMasaSiparis(seciliMasa);
                    if (siparis == null || siparis.getUrunler().isEmpty()) {
                        JOptionPane.showMessageDialog(pencere, "Indirim uygulanacak aktif siparis yok.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    String[] secenekler = {"%10 Indirim", "%20 Indirim", "Sabit TL Indirim", "Indirimi Kaldir"};
                    int secim = JOptionPane.showOptionDialog(
                            pencere,
                            "Masa " + seciliMasa + " (Ara Toplam: " + String.format("%.2f", siparis.araToplamHesapla()) + " TL) icin indirim secin:",
                            "Indirim / Ikram Uygula",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            secenekler,
                            secenekler[0]
                    );

                    if (secim == 0) {
                        kafeYonetimi.masayaYuzdeIndirimUygula(seciliMasa, 10);
                    } else if (secim == 1) {
                        kafeYonetimi.masayaYuzdeIndirimUygula(seciliMasa, 20);
                    } else if (secim == 2) {
                        String giris = JOptionPane.showInputDialog(pencere, "Indirim tutarini (TL) girin:", "20");
                        if (giris != null) {
                            try {
                                double tl = Double.parseDouble(giris.trim());
                                kafeYonetimi.masayaTutarIndirimUygula(seciliMasa, tl);
                            } catch (NumberFormatException ex) {
                                JOptionPane.showMessageDialog(pencere, "Gecersiz tutar girdiniz.", "Hata", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    } else if (secim == 3) {
                        kafeYonetimi.masayaYuzdeIndirimUygula(seciliMasa, 0);
                    }
                    ekraniYenile.run();
                });

                seciliAyriOdeButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();

                    List<Integer> seciliIndeksler = new ArrayList<>();
                    for (int i = 0; i < listeModeli.size(); i++) {
                        SiparisSatiri satir = listeModeli.getElementAt(i);
                        if (satir.secili) {
                            seciliIndeksler.add(satir.indeks);
                        }
                    }

                    if (seciliIndeksler.isEmpty()) {
                        JOptionPane.showMessageDialog(pencere, "Ayri odemek istediginiz en az bir urunu isaretleyin.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    MasaSiparis siparis = kafeYonetimi.getMasaSiparis(seciliMasa);
                    if (siparis == null) {
                        return;
                    }

                    double seciliToplam = 0.0;
                    for (int idx : seciliIndeksler) {
                        if (idx >= 0 && idx < siparis.getUrunler().size()) {
                            seciliToplam += siparis.getUrunler().get(idx).getFiyat();
                        }
                    }

                    String seciliOdeme = odemeYontemiSor(pencere, seciliMasa, seciliToplam);
                    if (seciliOdeme == null) {
                        return;
                    }

                    double toplamOdenen = 0.0;
                    int odenenAdet = 0;
                    StringBuilder odenenUrunlerMetni = new StringBuilder();

                    for (int i = seciliIndeksler.size() - 1; i >= 0; i--) {
                        int idx = seciliIndeksler.get(i);
                        if (idx >= 0 && idx < siparis.getUrunler().size()) {
                            Urun hedefUrun = siparis.getUrunler().get(idx);
                            double fiyat = hedefUrun.getFiyat();
                            String ad = hedefUrun.getAd();
                            if (kafeYonetimi.seciliUrunuAyriOde(seciliMasa, idx, seciliOdeme)) {
                                toplamOdenen += fiyat;
                                odenenAdet++;
                                if (odenenUrunlerMetni.length() > 0) {
                                    odenenUrunlerMetni.append(", ");
                                }
                                odenenUrunlerMetni.append(ad);
                            }
                        }
                    }

                    if (odenenAdet > 0) {
                        JOptionPane.showMessageDialog(
                            pencere,
                            "Masa " + seciliMasa + " icin " + odenenAdet + " urun (" + odenenUrunlerMetni + ") - Toplam "
                                    + String.format("%.2f", toplamOdenen) + " TL (" + seciliOdeme + ") ayri olarak odendi.",
                            "Ayri Odeme Alindi",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        ekraniYenile.run();
                    }
                });

                tumHesabiOdeButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    MasaSiparis siparis = kafeYonetimi.getMasaSiparis(seciliMasa);
                    if (siparis == null || siparis.getUrunler().isEmpty()) {
                        JOptionPane.showMessageDialog(pencere, "Odeme alinacak aktif siparis bulunamadi.", "Uyari", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    double tutar = siparis.toplamHesapla();
                    String seciliOdeme = odemeYontemiSor(pencere, seciliMasa, tutar);
                    if (seciliOdeme == null) {
                        return;
                    }

                    boolean odendi = kafeYonetimi.odemeAlVeMasayiKapat(seciliMasa, seciliOdeme);
                    if (odendi) {
                        JOptionPane.showMessageDialog(
                            pencere,
                            "Masa " + seciliMasa + " icin " + String.format("%.2f", tutar) + " TL (" + seciliOdeme + ") odeme alindi ve masa kapatildi.",
                            "Odeme Basarili",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        ekraniYenile.run();
                    }
                });

                qrButonu.addActionListener(e -> {
                    int seciliMasa = (Integer) masaSecim.getSelectedItem();
                    String qrMetni = kafeYonetimi.masaQrKoduMetni(seciliMasa);
                    JPanel qrPanel = qrMatrisPaneliOlustur(seciliMasa, qrMetni);
                    JOptionPane.showMessageDialog(pencere, qrPanel, "Masa " + seciliMasa + " QR Kodu", JOptionPane.PLAIN_MESSAGE);
                });

                stokVeTedarikButonu.addActionListener(e -> stokVeTedarikPenceresiAc(pencere, kafeYonetimi, ekraniYenile));

                kasaGecmisiButonu.addActionListener(e -> kasaVeTedarikGecmisiAc(pencere, kafeYonetimi));

                zRaporuButonu.addActionListener(e -> {
                    JTextArea raporAlani = new JTextArea(kafeYonetimi.zRaporuOlustur());
                    raporAlani.setFont(new Font("Monospaced", Font.PLAIN, 13));
                    raporAlani.setEditable(false);
                    JScrollPane sp = new JScrollPane(raporAlani);
                    sp.setPreferredSize(new Dimension(430, 320));
                    JOptionPane.showMessageDialog(pencere, sp, "Gun Sonu Z-Raporu", JOptionPane.INFORMATION_MESSAGE);
                });

                bugunuKapatButonu.addActionListener(e -> {
                    int acikMasa = kafeYonetimi.acikMasaSayisiGetir();
                    double kapatilacakCiro = kafeYonetimi.gunlukCiroGetir();

                    String mesaj = "Bugunku Toplam Ciro: " + String.format("%.2f", kapatilacakCiro) + " TL\n";
                    if (acikMasa > 0) {
                        mesaj += "Dikkat: Su anda " + acikMasa + " adet acik masa bulunuyor!\n";
                    }
                    mesaj += "\nGunu kapatmak ve gunluk ciro sayacini sifirlamak istediginize emin misiniz?";

                    int onay = JOptionPane.showConfirmDialog(
                            pencere,
                            mesaj,
                            "Gun Sonu Kapanisi (Bugunu Kapat)",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

                    if (onay == JOptionPane.YES_OPTION) {
                        String sonRapor = kafeYonetimi.zRaporuOlustur();
                        kafeYonetimi.bugunuKapat();
                        ekraniYenile.run();

                        JTextArea raporAlani = new JTextArea(sonRapor + "\n[GUN KAPATILDI - YENI GUN CIROSU: 0.00 TL]");
                        raporAlani.setFont(new Font("Monospaced", Font.PLAIN, 13));
                        raporAlani.setEditable(false);
                        JScrollPane sp = new JScrollPane(raporAlani);
                        sp.setPreferredSize(new Dimension(440, 340));
                        JOptionPane.showMessageDialog(pencere, sp, "Gun Sonu Kapanis Ozeti", JOptionPane.INFORMATION_MESSAGE);
                    }
                });

                menuYonetimButonu.addActionListener(e -> menuYonetimPenceresiAc(pencere, kafeYonetimi, urunListesiniFiltrele));

                pencere.add(ustKapsayici, BorderLayout.NORTH);
                pencere.add(solMasaPaneli, BorderLayout.WEST);
                pencere.add(ortaPanel, BorderLayout.CENTER);
                pencere.add(altPanel, BorderLayout.SOUTH);

                pencere.setLocationRelativeTo(null);
                ekraniYenile.run();
                pencere.setVisible(true);
            } catch (Exception hata) {
                hata.printStackTrace();
                JOptionPane.showMessageDialog(
                    null,
                    "Uygulama baslatilirken hata olustu. MySQL servisini ve baglanti bilgilerini kontrol et.",
                    "Baglanti Hatasi",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static JButton stilButonOlustur(String metin, Color arkaPlan, Color yaziRengi) {
        JButton btn = new JButton(metin);
        btn.setBackground(arkaPlan);
        btn.setForeground(yaziRengi);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(arkaPlan.darker(), 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    private static JLabel etiketOlustur(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(RENK_ESPRESSO);
        return lbl;
    }

    private static void menuYonetimPenceresiAc(JFrame anaPencere, KafeYonetimi yonetim, Runnable anaMenuYenile) {
        JDialog dialog = new JDialog(anaPencere, "Menu Yonetimi (Yeni Urun, Fiyat & Silme)", true);
        dialog.setSize(580, 460);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(RENK_ARKA_PLAN);

        DefaultListModel<String> menuListeModel = new DefaultListModel<>();
        JList<String> menuListesi = new JList<>(menuListeModel);
        menuListesi.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JComboBox<Urun> mevcutUrunCombo = new JComboBox<>();

        Runnable listeleriGuncelle = () -> {
            menuListeModel.clear();
            mevcutUrunCombo.removeAllItems();
            for (Urun u : yonetim.getMenu()) {
                menuListeModel.addElement("[" + u.getKategori() + "]  " + u.toString());
                mevcutUrunCombo.addItem(u);
            }
            anaMenuYenile.run();
        };
        listeleriGuncelle.run();

        JScrollPane listeScroll = new JScrollPane(menuListesi);
        listeScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        listeScroll.setBorder(BorderFactory.createTitledBorder("Mevcut Menu (" + yonetim.getMenu().size() + " Urun)"));

        JPanel altFormlar = new JPanel(new GridLayout(2, 1, 8, 8));
        altFormlar.setBackground(RENK_ARKA_PLAN);

        JPanel yeniUrunPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        yeniUrunPanel.setBackground(RENK_KART);
        yeniUrunPanel.setBorder(BorderFactory.createTitledBorder("Menuye Yeni Urun Ekle"));
        JTextField yeniAdAlani = new JTextField();
        JTextField yeniFiyatAlani = new JTextField();
        JButton yeniUrunEkleBtn = stilButonOlustur("Menuye Ekle", RENK_YESIL, Color.WHITE);

        yeniUrunPanel.add(etiketOlustur("Yeni Urun Adi:"));
        yeniUrunPanel.add(yeniAdAlani);
        yeniUrunPanel.add(etiketOlustur("Satis Fiyati (TL):"));
        yeniUrunPanel.add(yeniFiyatAlani);
        yeniUrunPanel.add(new JLabel(""));
        yeniUrunPanel.add(yeniUrunEkleBtn);

        JPanel guncelleSilPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        guncelleSilPanel.setBackground(RENK_KART);
        guncelleSilPanel.setBorder(BorderFactory.createTitledBorder("Urun Fiyati Guncelle veya Sil"));
        JTextField guncelFiyatAlani = new JTextField();
        JPanel islemButonPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        islemButonPanel.setBackground(RENK_KART);
        JButton fiyatGuncelleBtn = stilButonOlustur("Guncelle", RENK_MAVI, Color.WHITE);
        JButton urunSilBtn = stilButonOlustur("Urunu Sil", RENK_KIRMIZI, Color.WHITE);
        islemButonPanel.add(fiyatGuncelleBtn);
        islemButonPanel.add(urunSilBtn);

        guncelleSilPanel.add(etiketOlustur("Urun Secin:"));
        guncelleSilPanel.add(mevcutUrunCombo);
        guncelleSilPanel.add(etiketOlustur("Yeni Fiyat (TL):"));
        guncelleSilPanel.add(guncelFiyatAlani);
        guncelleSilPanel.add(new JLabel(""));
        guncelleSilPanel.add(islemButonPanel);

        yeniUrunEkleBtn.addActionListener(e -> {
            try {
                String ad = yeniAdAlani.getText().trim();
                double fiyat = Double.parseDouble(yeniFiyatAlani.getText().trim());
                if (yonetim.menuyeYeniUrunEkle(ad, fiyat)) {
                    listeleriGuncelle.run();
                    listeScroll.setBorder(BorderFactory.createTitledBorder("Mevcut Menu (" + yonetim.getMenu().size() + " Urun)"));
                    yeniAdAlani.setText("");
                    yeniFiyatAlani.setText("");
                    JOptionPane.showMessageDialog(dialog, "'" + ad + "' menuye eklendi.", "Basarili", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gecerli bir urun adi ve fiyat girin.", "Uyari", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Fiyat alanina gecerli bir sayi girin.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        fiyatGuncelleBtn.addActionListener(e -> {
            try {
                Urun secili = (Urun) mevcutUrunCombo.getSelectedItem();
                double yeniFiyat = Double.parseDouble(guncelFiyatAlani.getText().trim());
                if (secili != null && yonetim.urunFiyatiGuncelle(secili.getId(), yeniFiyat)) {
                    listeleriGuncelle.run();
                    guncelFiyatAlani.setText("");
                    JOptionPane.showMessageDialog(dialog, "Urun fiyati guncellendi.", "Basarili", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gecerli bir fiyat girin.", "Uyari", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Fiyat alanina gecerli bir sayi girin.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        urunSilBtn.addActionListener(e -> {
            Urun secili = (Urun) mevcutUrunCombo.getSelectedItem();
            if (secili != null && yonetim.menudenUrunSil(secili.getId())) {
                listeleriGuncelle.run();
                listeScroll.setBorder(BorderFactory.createTitledBorder("Mevcut Menu (" + yonetim.getMenu().size() + " Urun)"));
                JOptionPane.showMessageDialog(dialog, "'" + secili.getAd() + "' menuden silindi.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        altFormlar.add(yeniUrunPanel);
        altFormlar.add(guncelleSilPanel);

        dialog.add(listeScroll, BorderLayout.CENTER);
        dialog.add(altFormlar, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(anaPencere);
        dialog.setVisible(true);
    }

    private static void stokVeTedarikPenceresiAc(JFrame anaPencere, KafeYonetimi yonetim, Runnable ekraniYenile) {
        JDialog dialog = new JDialog(anaPencere, "Malzeme Stogu & Tedarikci Istegi", true);
        dialog.setSize(560, 410);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.getContentPane().setBackground(RENK_ARKA_PLAN);

        DefaultListModel<String> stokModel = new DefaultListModel<>();
        for (String satir : yonetim.tumStoklariGetir()) {
            stokModel.addElement(satir);
        }
        JList<String> stokListesi = new JList<>(stokModel);
        stokListesi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane stokScroll = new JScrollPane(stokListesi);
        stokScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        dialog.add(stokScroll, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 6, 6));
        formPanel.setBackground(RENK_KART);
        formPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        List<String> malzemeler = yonetim.malzemeAdlariniGetir();
        JComboBox<String> malzemeSecim = new JComboBox<>(malzemeler.toArray(new String[0]));

        String[] tedarikciler = {
            "Anadolu Kahve & Gida Tedarik",
            "Ege Pastane & Tatli Tedarik",
            "Marmara Icecek & Su Dagitim"
        };
        JComboBox<String> tedarikciSecim = new JComboBox<>(tedarikciler);
        JTextField miktarAlani = new JTextField("20");
        JButton isteButonu = stilButonOlustur("Tedarikciden Malzeme Iste", RENK_YESIL, Color.WHITE);

        formPanel.add(etiketOlustur("Malzeme:"));
        formPanel.add(malzemeSecim);
        formPanel.add(etiketOlustur("Tedarikci Firma:"));
        formPanel.add(tedarikciSecim);
        formPanel.add(etiketOlustur("Istenen Miktar:"));
        formPanel.add(miktarAlani);
        formPanel.add(new JLabel(""));
        formPanel.add(isteButonu);

        isteButonu.addActionListener(e -> {
            try {
                int miktar = Integer.parseInt(miktarAlani.getText().trim());
                if (miktar <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Miktar 0'dan buyuk olmalidir.", "Uyari", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String seciliMalzeme = (String) malzemeSecim.getSelectedItem();
                String seciliTedarikci = (String) tedarikciSecim.getSelectedItem();

                yonetim.tedarikcidenMalzemeIste(seciliTedarikci, seciliMalzeme, miktar);

                stokModel.clear();
                for (String satir : yonetim.tumStoklariGetir()) {
                    stokModel.addElement(satir);
                }
                ekraniYenile.run();

                JOptionPane.showMessageDialog(
                    dialog,
                    seciliTedarikci + " firmasindan '" + seciliMalzeme + "' icin +" + miktar + " adet malzeme istendi ve stoga eklendi.",
                    "Tedarik Talebi Tamamlandi",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Lutfen gecerli bir sayi girin.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(formPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(anaPencere);
        dialog.setVisible(true);
    }

    private static void kasaVeTedarikGecmisiAc(JFrame anaPencere, KafeYonetimi yonetim) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SON TAMAMLANAN ODEMELER ===\n");
        for (String o : yonetim.sonOdemeleriGetir()) {
            sb.append("- ").append(o).append("\n");
        }
        sb.append("\n=== SON TEDARIK TALEPLERI ===\n");
        for (String t : yonetim.tedarikGecmisiniGetir()) {
            sb.append("- ").append(t).append("\n");
        }

        JTextArea alan = new JTextArea(sb.toString());
        alan.setFont(new Font("Monospaced", Font.PLAIN, 12));
        alan.setEditable(false);
        JScrollPane kaydirma = new JScrollPane(alan);
        kaydirma.setPreferredSize(new Dimension(560, 360));

        JOptionPane.showMessageDialog(anaPencere, kaydirma, "Kasa & Tedarik Gecmisi", JOptionPane.INFORMATION_MESSAGE);
    }

    private static JPanel qrMatrisPaneliOlustur(int masaNo, String qrMetni) {
        int boyut = 21;
        boolean[][] matris = new boolean[boyut][boyut];

        koseDeseniEkle(matris, 0, 0);
        koseDeseniEkle(matris, 0, boyut - 7);
        koseDeseniEkle(matris, boyut - 7, 0);

        int hash = qrMetni.hashCode();
        for (int r = 0; r < boyut; r++) {
            for (int c = 0; c < boyut; c++) {
                boolean koseBolgesi =
                        (r < 8 && c < 8) ||
                        (r < 8 && c >= boyut - 8) ||
                        (r >= boyut - 8 && c < 8);
                if (!koseBolgesi) {
                    int deger = (r * 31 + c * 17 + masaNo * 13) ^ hash;
                    matris[r][c] = (Math.abs(deger) % 2 == 0);
                }
            }
        }

        JPanel cizimAlani = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int hucreBoyutu = 10;
                int baslangicX = (getWidth() - boyut * hucreBoyutu) / 2;
                int baslangicY = 10;

                g.setColor(Color.WHITE);
                g.fillRect(baslangicX - 6, baslangicY - 6, boyut * hucreBoyutu + 12, boyut * hucreBoyutu + 12);

                g.setColor(Color.BLACK);
                for (int r = 0; r < boyut; r++) {
                    for (int c = 0; c < boyut; c++) {
                        if (matris[r][c]) {
                            g.fillRect(
                                baslangicX + c * hucreBoyutu,
                                baslangicY + r * hucreBoyutu,
                                hucreBoyutu,
                                hucreBoyutu
                            );
                        }
                    }
                }
            }
        };
        cizimAlani.setPreferredSize(new Dimension(250, 230));

        JPanel anaPanel = new JPanel(new BorderLayout(6, 6));
        anaPanel.add(cizimAlani, BorderLayout.CENTER);

        JLabel metinEtiketi = new JLabel(qrMetni, SwingConstants.CENTER);
        metinEtiketi.setFont(new Font("Monospaced", Font.PLAIN, 11));
        anaPanel.add(metinEtiketi, BorderLayout.SOUTH);

        return anaPanel;
    }

    private static void koseDeseniEkle(boolean[][] matris, int basSatir, int basSutun) {
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean disCerceve = (r == 0 || r == 6 || c == 0 || c == 6);
                boolean icKare = (r >= 2 && r <= 4 && c >= 2 && c <= 4);
                matris[basSatir + r][basSutun + c] = disCerceve || icKare;
            }
        }
    }
}