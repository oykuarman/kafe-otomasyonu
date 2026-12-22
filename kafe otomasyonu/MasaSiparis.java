import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MasaSiparis {
    public enum SiparisDurumu {
        BOS("Bos"),
        TASLAK("Onay Bekliyor"),
        MUTFAKTA("Mutfaga Gonderildi"),
        KISMI_ODENDI("Kismi Odendi"),
        ODENDI("Odendi");

        private final String etiket;

        SiparisDurumu(String etiket) {
            this.etiket = etiket;
        }

        public String getEtiket() {
            return etiket;
        }
    }

    private int masaNo;
    private List<Urun> urunler;
    private SiparisDurumu durum;
    private double odenenTutar;
    private String odemeYontemi;
    private double indirimTutari;
    private String indirimAciklama;

    public MasaSiparis(int masaNo) {
        this.masaNo = masaNo;
        this.urunler = new ArrayList<>();
        this.durum = SiparisDurumu.BOS;
        this.odenenTutar = 0.0;
        this.odemeYontemi = "-";
        this.indirimTutari = 0.0;
        this.indirimAciklama = "";
    }

    public int getMasaNo() {
        return masaNo;
    }

    public List<Urun> getUrunler() {
        return urunler;
    }

    public SiparisDurumu getDurum() {
        return durum;
    }

    public void setDurum(SiparisDurumu durum) {
        this.durum = durum;
    }

    public double getOdenenTutar() {
        return odenenTutar;
    }

    public void setOdenenTutar(double odenenTutar) {
        this.odenenTutar = odenenTutar;
    }

    public String getOdemeYontemi() {
        return odemeYontemi;
    }

    public void setOdemeYontemi(String odemeYontemi) {
        this.odemeYontemi = odemeYontemi;
    }

    public double getIndirimTutari() {
        return indirimTutari;
    }

    public String getIndirimAciklama() {
        return indirimAciklama;
    }

    public void indirimUygula(double tutar, String aciklama) {
        this.indirimTutari = Math.max(0.0, tutar);
        this.indirimAciklama = (aciklama == null) ? "" : aciklama;
    }

    public void indirimSifirla() {
        this.indirimTutari = 0.0;
        this.indirimAciklama = "";
    }

    public void urunEkle(Urun urun) {
        urunler.add(urun);
        if (durum == SiparisDurumu.BOS || durum == SiparisDurumu.ODENDI) {
            durum = SiparisDurumu.TASLAK;
        }
    }

    public Urun urunSil(int indeks) {
        if (indeks < 0 || indeks >= urunler.size()) {
            return null;
        }
        Urun silinen = urunler.remove(indeks);
        if (urunler.isEmpty()) {
            durum = (odenenTutar > 0) ? SiparisDurumu.ODENDI : SiparisDurumu.BOS;
            indirimSifirla();
        }
        return silinen;
    }

    public void siparisiOnayla() {
        if (!urunler.isEmpty()) {
            durum = SiparisDurumu.MUTFAKTA;
        }
    }

    public double araToplamHesapla() {
        double toplam = 0.0;
        for (Urun u : urunler) {
            toplam += u.getFiyat();
        }
        return toplam;
    }

    public double toplamHesapla() {
        double araToplam = araToplamHesapla();
        return Math.max(0.0, araToplam - indirimTutari);
    }

    public String siparisOzetiOlustur() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MASA ").append(masaNo).append(" SIPARIS OZETI ===\n");
        sb.append("Durum: ").append(durum.getEtiket()).append("\n");
        sb.append("----------------------------------\n");
        if (urunler.isEmpty()) {
            sb.append("Aktif siparis bulunmuyor.\n");
        } else {
            for (int i = 0; i < urunler.size(); i++) {
                sb.append(i + 1).append(". ").append(urunler.get(i).toString()).append("\n");
            }
        }
        sb.append("----------------------------------\n");
        sb.append("Ara Toplam : ").append(String.format("%.2f", araToplamHesapla())).append(" TL\n");
        if (indirimTutari > 0) {
            sb.append("Indirim (").append(indirimAciklama).append("): -")
              .append(String.format("%.2f", indirimTutari)).append(" TL\n");
        }
        sb.append("Odenen     : ").append(String.format("%.2f", odenenTutar)).append(" TL (").append(odemeYontemi).append(")\n");
        sb.append("Kalan Tutar: ").append(String.format("%.2f", toplamHesapla())).append(" TL\n");
        return sb.toString();
    }

    public String adisyonFisiOlustur() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("          KAFE OTOMASYONU POS           \n");
        sb.append("             ADISYON FISI               \n");
        sb.append("========================================\n");
        sb.append("Tarih : ").append(LocalDateTime.now().format(fmt)).append("\n");
        sb.append("Masa  : MASA ").append(masaNo).append("\n");
        sb.append("Durum : ").append(durum.getEtiket()).append("\n");
        sb.append("----------------------------------------\n");
        if (urunler.isEmpty()) {
            sb.append("  Urun bulunmuyor.\n");
        } else {
            for (int i = 0; i < urunler.size(); i++) {
                Urun u = urunler.get(i);
                sb.append(String.format("  %-26s %8.2f TL\n", kisalt(u.getAd(), 26), u.getFiyat()));
                if (u.getNot() != null && !u.getNot().trim().isEmpty()) {
                    sb.append("     * Not: ").append(u.getNot()).append("\n");
                }
            }
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("  ARA TOPLAM               : %8.2f TL\n", araToplamHesapla()));
        if (indirimTutari > 0) {
            sb.append(String.format("  INDIRIM (%-10s)     : -%7.2f TL\n", indirimAciklama, indirimTutari));
        }
        sb.append(String.format("  ODENEN                   : %8.2f TL\n", odenenTutar));
        sb.append(String.format("  ODENECEK KALAN TUTAR     : %8.2f TL\n", toplamHesapla()));
        sb.append("========================================\n");
        sb.append("         Bizi tercih ettiginiz          \n");
        sb.append("           icin tesekkur ederiz!        \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    public String qrMetniOlustur() {
        return "CAFE_POS|MASA:" + masaNo
                + "|TUTAR:" + String.format("%.2f", toplamHesapla()) + "TL"
                + "|DURUM:" + durum.name();
    }

    public void siparisiTemizle() {
        urunler.clear();
        durum = SiparisDurumu.BOS;
        odenenTutar = 0.0;
        odemeYontemi = "-";
        indirimSifirla();
    }

    private String kisalt(String metin, int max) {
        if (metin == null) {
            return "";
        }
        if (metin.length() <= max) {
            return metin;
        }
        return metin.substring(0, max - 2) + "..";
    }
}