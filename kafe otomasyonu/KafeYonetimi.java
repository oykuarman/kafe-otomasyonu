import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class KafeYonetimi {
    private VeritabaniBaglanti vtBaglanti;
    private List<Urun> menu;
    private Map<Integer, MasaSiparis> masalar;

    public KafeYonetimi(int masaSayisi) {
        this.vtBaglanti = new VeritabaniBaglanti();
        this.vtBaglanti.veritabaniHazirla();
        this.menu = vtBaglanti.tumUrunleriGetir();
        this.masalar = vtBaglanti.aktifSiparisleriYukle(masaSayisi);
    }

    public List<Urun> getMenu() {
        return menu;
    }

    public void menuyuYenile() {
        this.menu = vtBaglanti.tumUrunleriGetir();
    }

    public boolean menuyeYeniUrunEkle(String ad, double fiyat) {
        if (ad == null || ad.trim().isEmpty() || fiyat <= 0) {
            return false;
        }
        boolean eklendi = vtBaglanti.yeniUrunEkle(ad.trim(), fiyat);
        if (eklendi) {
            menuyuYenile();
        }
        return eklendi;
    }

    public boolean urunFiyatiGuncelle(int urunId, double yeniFiyat) {
        if (yeniFiyat <= 0) {
            return false;
        }
        boolean guncellendi = vtBaglanti.urunFiyatGuncelle(urunId, yeniFiyat);
        if (guncellendi) {
            menuyuYenile();
        }
        return guncellendi;
    }

    public boolean menudenUrunSil(int urunId) {
        boolean silindi = vtBaglanti.urunSil(urunId);
        if (silindi) {
            menuyuYenile();
        }
        return silindi;
    }

    public MasaSiparis getMasaSiparis(int masaNo) {
        return masalar.get(masaNo);
    }

    public int masaSayisiGetir() {
        return masalar.size();
    }

    public String masayaUrunEkle(int masaNo, Urun urun, String not) {
        return masayaCokluUrunEkle(masaNo, urun, not, 1);
    }

    public String masayaCokluUrunEkle(int masaNo, Urun urun, String not, int adet) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || urun == null || adet <= 0) {
            return "Masa, urun veya adet gecersiz.";
        }

        String malzeme = urun.getMalzemeAdi();
        int mevcutStok = vtBaglanti.malzemeStoguGetir(malzeme);

        if (mevcutStok <= 0) {
            return "Uyari: '" + malzeme + "' malzemesi bitti! Once tedarikciden malzeme isteyin.";
        }
        if (mevcutStok < adet) {
            return "Uyari: '" + malzeme + "' icin stok yetersiz (Mevcut: " + mevcutStok + ", Istenen: " + adet + ").";
        }

        boolean stokDustu = vtBaglanti.malzemeStokDegistir(malzeme, -adet);
        if (!stokDustu) {
            return "Stok dusulemedi. Lutfen tekrar deneyin.";
        }

        for (int i = 0; i < adet; i++) {
            Urun eklenecekUrun = urun.kopyaOlustur(not);
            siparis.urunEkle(eklenecekUrun);
            vtBaglanti.siparisKaydet(masaNo, eklenecekUrun, siparis.getDurum().getEtiket());
        }

        int kalanStok = vtBaglanti.malzemeStoguGetir(malzeme);
        if (kalanStok == 0) {
            return "Urun eklendi, ancak '" + malzeme + "' stokta 0 kaldi! Tedarikciden siparis verin.";
        }
        if (kalanStok <= 5) {
            return "Urun eklendi. Dikkat: '" + malzeme + "' kritik seviyede (" + kalanStok + " kaldi).";
        }
        return "OK";
    }

    public boolean masadanUrunSil(int masaNo, int urunIndex) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null) {
            return false;
        }
        Urun silinen = siparis.urunSil(urunIndex);
        if (silinen == null) {
            return false;
        }
        vtBaglanti.tekSiparisKaydiniSil(masaNo, silinen);
        vtBaglanti.malzemeStokDegistir(silinen.getMalzemeAdi(), 1);
        return true;
    }

    public boolean masayaYuzdeIndirimUygula(int masaNo, double yuzde) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || siparis.getUrunler().isEmpty() || yuzde < 0 || yuzde > 100) {
            return false;
        }
        if (yuzde == 0) {
            siparis.indirimSifirla();
            return true;
        }
        double indirim = Math.round((siparis.araToplamHesapla() * yuzde / 100.0) * 100.0) / 100.0;
        siparis.indirimUygula(indirim, "%" + (int) yuzde);
        return true;
    }

    public boolean masayaTutarIndirimUygula(int masaNo, double tutar) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || siparis.getUrunler().isEmpty() || tutar < 0) {
            return false;
        }
        if (tutar == 0) {
            siparis.indirimSifirla();
            return true;
        }
        double uygulanacak = Math.min(tutar, siparis.araToplamHesapla());
        siparis.indirimUygula(uygulanacak, String.format("%.0f TL", uygulanacak));
        return true;
    }

    public boolean siparisiOnaylaVeMutfagaGonder(int masaNo) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || siparis.getUrunler().isEmpty()) {
            return false;
        }
        siparis.siparisiOnayla();
        vtBaglanti.siparisDurumuGuncelle(masaNo, siparis.getDurum().getEtiket());
        return true;
    }

    public String masaSiparisOzeti(int masaNo) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null) {
            return "Masa bulunamadi.";
        }
        return siparis.siparisOzetiOlustur();
    }

    public String masaAdisyonFisi(int masaNo) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null) {
            return "Masa bulunamadi.";
        }
        return siparis.adisyonFisiOlustur();
    }

    public String masaQrKoduMetni(int masaNo) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null) {
            return "CAFE_QR|MASA:" + masaNo;
        }
        return siparis.qrMetniOlustur();
    }

    public boolean seciliUrunuAyriOde(int masaNo, int urunIndex, String odemeYontemi) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || urunIndex < 0 || urunIndex >= siparis.getUrunler().size()) {
            return false;
        }
        Urun odenenUrun = siparis.urunSil(urunIndex);
        if (odenenUrun == null) {
            return false;
        }

        double tutar = odenenUrun.getFiyat();
        siparis.setOdemeYontemi(odemeYontemi);
        siparis.setOdenenTutar(siparis.getOdenenTutar() + tutar);

        boolean masaBittiMi = siparis.getUrunler().isEmpty();
        if (masaBittiMi) {
            siparis.setDurum(MasaSiparis.SiparisDurumu.ODENDI);
        } else {
            siparis.setDurum(MasaSiparis.SiparisDurumu.KISMI_ODENDI);
        }

        vtBaglanti.ayriOdemeKaydet(masaNo, tutar, odemeYontemi, odenenUrun, false);
        if (masaBittiMi) {
            siparis.siparisiTemizle();
        }
        return true;
    }

    public boolean odemeAlVeMasayiKapat(int masaNo, String odemeYontemi) {
        MasaSiparis siparis = masalar.get(masaNo);
        if (siparis == null || siparis.getUrunler().isEmpty()) {
            return false;
        }
        double toplam = siparis.toplamHesapla();
        vtBaglanti.ayriOdemeKaydet(masaNo, toplam, odemeYontemi, null, true);
        siparis.siparisiTemizle();
        return true;
    }

    public boolean masaTasi(int kaynakMasa, int hedefMasa) {
        if (kaynakMasa == hedefMasa) {
            return false;
        }
        MasaSiparis kaynak = masalar.get(kaynakMasa);
        MasaSiparis hedef = masalar.get(hedefMasa);
        if (kaynak == null || hedef == null || kaynak.getUrunler().isEmpty()) {
            return false;
        }

        for (Urun u : kaynak.getUrunler()) {
            hedef.urunEkle(u);
        }
        hedef.setDurum(kaynak.getDurum());
        hedef.setOdenenTutar(hedef.getOdenenTutar() + kaynak.getOdenenTutar());
        hedef.setOdemeYontemi(kaynak.getOdemeYontemi());
        if (kaynak.getIndirimTutari() > 0) {
            hedef.indirimUygula(hedef.getIndirimTutari() + kaynak.getIndirimTutari(), kaynak.getIndirimAciklama());
        }

        kaynak.siparisiTemizle();
        vtBaglanti.masaSiparisleriniTasi(kaynakMasa, hedefMasa);
        return true;
    }

    public List<String> tumStoklariGetir() {
        return vtBaglanti.tumStoklariGetir();
    }

    public List<String> malzemeAdlariniGetir() {
        return vtBaglanti.malzemeAdlariniGetir();
    }

    public void tedarikcidenMalzemeIste(String tedarikciAdi, String malzemeAdi, int miktar) {
        vtBaglanti.tedarikTalebiOlusturVeStokEkle(tedarikciAdi, malzemeAdi, miktar);
    }

    public List<String> tedarikGecmisiniGetir() {
        return vtBaglanti.tedarikGecmisiniGetir();
    }

    public double gunlukCiroGetir() {
        return vtBaglanti.gunlukCiroGetir();
    }

    public int acikMasaSayisiGetir() {
        int sayac = 0;
        for (MasaSiparis ms : masalar.values()) {
            if (!ms.getUrunler().isEmpty()) {
                sayac++;
            }
        }
        return sayac;
    }

    public void bugunuKapat() {
        vtBaglanti.gunuKapatVeCiroSifirla();
    }

    public String zRaporuOlustur() {
        double toplamCiro = vtBaglanti.gunlukCiroGetir();
        int islemSayisi = vtBaglanti.gunlukIslemSayisiGetir();
        Map<String, Double> dagilim = vtBaglanti.gunlukOdemeDagilimiGetir();

        int aktifMasaSayisi = 0;
        double acikMasaTutari = 0.0;
        for (MasaSiparis ms : masalar.values()) {
            if (!ms.getUrunler().isEmpty()) {
                aktifMasaSayisi++;
                acikMasaTutari += ms.toplamHesapla();
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("          GUN SONU Z-RAPORU OZETI           \n");
        sb.append("============================================\n");
        sb.append("Tarih                 : ").append(LocalDate.now()).append("\n");
        sb.append("Tamamlanan Odeme Adedi: ").append(islemSayisi).append("\n");
        sb.append("--------------------------------------------\n");
        sb.append("ODEME YONTEMI DAGILIMI:\n");
        for (Map.Entry<String, Double> entry : dagilim.entrySet()) {
            sb.append(String.format("  - %-16s : %10.2f TL\n", entry.getKey(), entry.getValue()));
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("BUGUNKU TOPLAM CIRO   : %10.2f TL\n", toplamCiro));
        sb.append("--------------------------------------------\n");
        sb.append("ACIK MASALAR DURUMU:\n");
        sb.append("  - Dolu Masa Sayisi  : ").append(aktifMasaSayisi).append(" / ").append(masalar.size()).append("\n");
        sb.append(String.format("  - Bekleyen Hesap    : %10.2f TL\n", acikMasaTutari));
        sb.append("============================================\n");
        return sb.toString();
    }

    public List<String> sonOdemeleriGetir() {
        return vtBaglanti.sonOdemeleriGetir();
    }
}