import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VeritabaniBaglanti {
    private static final String SUNUCU_URL = "jdbc:mysql://localhost:3306/";
    private static final String VERITABANI_URL = "jdbc:mysql://localhost:3306/cafe_db";
    private static final String KULLANICI = "root";
    private static final String SIFRE = "       ";

    private static final Object[][] VARSAYILAN_URUNLER = {
        {"Cay", 30.0},
        {"Fincan Cay", 50.0},
        {"Ihlamur", 60.0},
        {"Ada Cayi", 60.0},
        {"Kis Cayi", 70.0},
        {"Melisa Cayi", 65.0},
        {"Kusburnu Cayi", 65.0},
        {"Chai Tea Latte", 135.0},
        {"Matcha Latte", 145.0},

        {"Turk Kahvesi", 70.0},
        {"Double Turk Kahvesi", 85.0},
        {"Menengic Kahvesi", 80.0},
        {"Dibek Kahvesi", 80.0},
        {"Sahlepli Turk Kahvesi", 90.0},
        {"Espresso", 75.0},
        {"Double Espresso", 90.0},
        {"Filtre Kahve", 90.0},
        {"Sutlu Filtre Kahve", 100.0},
        {"Americano", 110.0},
        {"Cortado", 120.0},
        {"Flat White", 130.0},
        {"Latte", 130.0},
        {"Cappuccino", 130.0},
        {"Mocha", 140.0},
        {"White Chocolate Mocha", 150.0},
        {"Caramel Macchiato", 150.0},
        {"Sicak Cikolata", 150.0},
        {"Salep", 140.0},

        {"Ice Americano", 115.0},
        {"Ice Latte", 135.0},
        {"Ice Mocha", 145.0},
        {"Ice White Chocolate Mocha", 155.0},
        {"Ice Caramel Macchiato", 155.0},
        {"Cold Brew", 135.0},
        {"Coffee Frappe", 150.0},
        {"Oreo Milkshake", 160.0},
        {"Cilekli Milkshake", 160.0},
        {"Orman Meyveli Frozen", 155.0},
        {"Limonata", 140.0},
        {"Cilekli Limonata", 150.0},
        {"Portakal Suyu", 140.0},
        {"Ice Tea Seftali", 75.0},
        {"Ice Tea Limon", 75.0},
        {"Soda", 60.0},
        {"Meyveli Soda", 70.0},
        {"Su", 20.0},

        {"Brownie", 140.0},
        {"Cheesecake", 145.0},
        {"San Sebastian Cheesecake", 170.0},
        {"Lotus Cheesecake", 165.0},
        {"Tiramisu", 145.0},
        {"Magnolia", 135.0},
        {"Profiterol", 135.0},
        {"Cookie", 90.0},
        {"Mozaik Pasta", 130.0},
        {"Sufle", 160.0},
        {"Waffle", 185.0},
        {"Kruvasan", 110.0},

        {"Kasarli Tost", 120.0},
        {"Karisik Tost", 140.0},
        {"Patates Kizartmasi Sepeti", 115.0},
        {"Baharatli Elma Dilim Patates", 125.0},
        {"Sosis Sepeti (Patatesli)", 165.0},
        {"Citir Tavuk Sepeti (Nugget & Patates)", 185.0},
        {"Citir Tavuk Parmaklari (Tender)", 190.0},
        {"Sogan Halkasi & Mozzarella Stick", 155.0},
        {"Kombo Atistirmalik Sepeti (Tavuk, Sosis, Patates)", 230.0},
        {"Sigara Boregi Tabagi (6 Adet)", 120.0}
    };

    private static final Object[][] VARSAYILAN_MALZEMELER = {
        {"Cay & Bitki Yapragi", 40, "porsiyon", 10},
        {"Kahve Cekirdegi & Sut", 45, "porsiyon", 10},
        {"Kakao / Salep Tozu & Sut", 25, "porsiyon", 6},
        {"Taze Narenciye", 20, "porsiyon", 5},
        {"Maden Suyu / Aroma", 30, "adet", 8},
        {"Sise Su", 50, "adet", 12},
        {"Tatli & Pastane Malzemesi", 30, "dilim", 8},
        {"Atistirmalik & Kizartma Malzemesi", 35, "porsiyon", 8},
        {"Genel Kafe Malzemesi", 30, "adet", 5}
    };

    private final List<Urun> yedekMenu = new ArrayList<>();
    private final Map<String, Integer> yedekStoklar = new LinkedHashMap<>();
    private final Map<String, String> yedekBirimler = new LinkedHashMap<>();
    private final Map<String, Integer> yedekKritik = new LinkedHashMap<>();
    private final List<String> yedekTedarikGecmisi = new ArrayList<>();
    private final List<String> yedekOdemeGecmisi = new ArrayList<>();
    private double yedekNakitCiro = 0.0;
    private double yedekKartCiro = 0.0;
    private int yedekIslemSayisi = 0;

    public VeritabaniBaglanti() {
        for (int i = 0; i < VARSAYILAN_URUNLER.length; i++) {
            yedekMenu.add(new Urun(
                i + 1,
                (String) VARSAYILAN_URUNLER[i][0],
                (Double) VARSAYILAN_URUNLER[i][1]
            ));
        }
        for (Object[] m : VARSAYILAN_MALZEMELER) {
            String ad = (String) m[0];
            yedekStoklar.put(ad, (Integer) m[1]);
            yedekBirimler.put(ad, (String) m[2]);
            yedekKritik.put(ad, (Integer) m[3]);
        }
    }

    public void veritabaniHazirla() {
        String dbSorgu = "CREATE DATABASE IF NOT EXISTS cafe_db";
        String urunTabloSorgu = "CREATE TABLE IF NOT EXISTS products ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "price DOUBLE NOT NULL)";
        String siparisTabloSorgu = "CREATE TABLE IF NOT EXISTS orders ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "table_no INT NOT NULL, "
                + "product_name VARCHAR(100) NOT NULL, "
                + "price DOUBLE NOT NULL, "
                + "note VARCHAR(255) DEFAULT '', "
                + "status VARCHAR(30) DEFAULT 'Onay Bekliyor')";
        String gecmisTabloSorgu = "CREATE TABLE IF NOT EXISTS completed_orders ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "table_no INT NOT NULL, "
                + "total_amount DOUBLE NOT NULL, "
                + "payment_method VARCHAR(30) NOT NULL, "
                + "day_closed TINYINT(1) DEFAULT 0, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String stokTabloSorgu = "CREATE TABLE IF NOT EXISTS ingredients ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "material_name VARCHAR(120) UNIQUE NOT NULL, "
                + "stock_qty INT NOT NULL, "
                + "unit VARCHAR(30) NOT NULL, "
                + "min_qty INT NOT NULL)";
        String tedarikTabloSorgu = "CREATE TABLE IF NOT EXISTS supplier_requests ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "supplier_name VARCHAR(120) NOT NULL, "
                + "material_name VARCHAR(120) NOT NULL, "
                + "requested_qty INT NOT NULL, "
                + "status VARCHAR(30) NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        try (Connection sunucuBaglanti = DriverManager.getConnection(SUNUCU_URL, KULLANICI, SIFRE);
             Statement sunucuKomut = sunucuBaglanti.createStatement()) {
            sunucuKomut.executeUpdate(dbSorgu);
        } catch (SQLException e) {
            System.err.println("MySQL sunucu baglanti uyarisi: " + e.getMessage());
        }

        try (Connection dbBaglanti = DriverManager.getConnection(VERITABANI_URL, KULLANICI, SIFRE);
             Statement dbKomut = dbBaglanti.createStatement()) {
            dbKomut.executeUpdate(urunTabloSorgu);
            dbKomut.executeUpdate(siparisTabloSorgu);
            dbKomut.executeUpdate(gecmisTabloSorgu);
            dbKomut.executeUpdate(stokTabloSorgu);
            dbKomut.executeUpdate(tedarikTabloSorgu);
            tabloKolonlariniGuncelle(dbBaglanti);
            varsayilanUrunleriEkle(dbBaglanti);
            varsayilanMalzemeleriEkle(dbBaglanti);
        } catch (SQLException e) {
            System.err.println("cafe_db hazirlama uyarisi: " + e.getMessage());
        }
    }

    private void tabloKolonlariniGuncelle(Connection baglanti) {
        try (Statement komut = baglanti.createStatement()) {
            komut.executeUpdate("ALTER TABLE orders ADD COLUMN note VARCHAR(255) DEFAULT ''");
        } catch (SQLException ignored) {
        }

        try (Statement komut = baglanti.createStatement()) {
            komut.executeUpdate("ALTER TABLE orders ADD COLUMN status VARCHAR(30) DEFAULT 'Onay Bekliyor'");
        } catch (SQLException ignored) {
        }

        try (Statement komut = baglanti.createStatement()) {
            komut.executeUpdate("ALTER TABLE completed_orders ADD COLUMN day_closed TINYINT(1) DEFAULT 0");
        } catch (SQLException ignored) {
        }
    }

    private void varsayilanUrunleriEkle(Connection baglanti) throws SQLException {
        Set<String> mevcutAdlar = new HashSet<>();
        try (Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery("SELECT name FROM products")) {
            while (sonuc.next()) {
                mevcutAdlar.add(sonuc.getString("name").toLowerCase());
            }
        }

        String ekleSorgu = "INSERT INTO products (name, price) VALUES (?, ?)";
        try (PreparedStatement hazirKomut = baglanti.prepareStatement(ekleSorgu)) {
            for (Object[] satir : VARSAYILAN_URUNLER) {
                String ad = (String) satir[0];
                if (!mevcutAdlar.contains(ad.toLowerCase())) {
                    hazirKomut.setString(1, ad);
                    hazirKomut.setDouble(2, (Double) satir[1]);
                    hazirKomut.executeUpdate();
                }
            }
        }
    }

    private void varsayilanMalzemeleriEkle(Connection baglanti) throws SQLException {
        Set<String> mevcutMalzemeler = new HashSet<>();
        try (Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery("SELECT material_name FROM ingredients")) {
            while (sonuc.next()) {
                mevcutMalzemeler.add(sonuc.getString("material_name").toLowerCase());
            }
        }

        String ekleSorgu = "INSERT INTO ingredients (material_name, stock_qty, unit, min_qty) VALUES (?, ?, ?, ?)";
        try (PreparedStatement hazirKomut = baglanti.prepareStatement(ekleSorgu)) {
            for (Object[] satir : VARSAYILAN_MALZEMELER) {
                String ad = (String) satir[0];
                if (!mevcutMalzemeler.contains(ad.toLowerCase())) {
                    hazirKomut.setString(1, ad);
                    hazirKomut.setInt(2, (Integer) satir[1]);
                    hazirKomut.setString(3, (String) satir[2]);
                    hazirKomut.setInt(4, (Integer) satir[3]);
                    hazirKomut.executeUpdate();
                }
            }
        }
    }

    private Connection baglan() throws SQLException {
        return DriverManager.getConnection(VERITABANI_URL, KULLANICI, SIFRE);
    }

    public List<Urun> tumUrunleriGetir() {
        List<Urun> urunler = new ArrayList<>();
        String sorgu = "SELECT id, name, price FROM products ORDER BY id ASC";

        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {

            while (sonuc.next()) {
                urunler.add(new Urun(
                    sonuc.getInt("id"),
                    sonuc.getString("name"),
                    sonuc.getDouble("price")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Urunler yedek listeden yukleniyor: " + e.getMessage());
        }

        if (urunler.isEmpty()) {
            return new ArrayList<>(yedekMenu);
        }
        return urunler;
    }

    public boolean yeniUrunEkle(String ad, double fiyat) {
        int yeniId = yedekMenu.size() + 1;
        yedekMenu.add(new Urun(yeniId, ad, fiyat));

        String sorgu = "INSERT INTO products (name, price) VALUES (?, ?)";
        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {
            hazirKomut.setString(1, ad);
            hazirKomut.setDouble(2, fiyat);
            return hazirKomut.executeUpdate() > 0;
        } catch (SQLException ignored) {
        }
        return true;
    }

    public boolean urunFiyatGuncelle(int urunId, double yeniFiyat) {
        for (Urun u : yedekMenu) {
            if (u.getId() == urunId) {
                u.setFiyat(yeniFiyat);
                break;
            }
        }

        String sorgu = "UPDATE products SET price = ? WHERE id = ?";
        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {
            hazirKomut.setDouble(1, yeniFiyat);
            hazirKomut.setInt(2, urunId);
            return hazirKomut.executeUpdate() > 0;
        } catch (SQLException ignored) {
        }
        return true;
    }

    public boolean urunSil(int urunId) {
        yedekMenu.removeIf(u -> u.getId() == urunId);

        String sorgu = "DELETE FROM products WHERE id = ?";
        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {
            hazirKomut.setInt(1, urunId);
            return hazirKomut.executeUpdate() > 0;
        } catch (SQLException ignored) {
        }
        return true;
    }

    public int malzemeStoguGetir(String malzemeAdi) {
        String sorgu = "SELECT stock_qty FROM ingredients WHERE material_name = ?";
        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {
            hazirKomut.setString(1, malzemeAdi);
            try (ResultSet sonuc = hazirKomut.executeQuery()) {
                if (sonuc.next()) {
                    return sonuc.getInt("stock_qty");
                }
            }
        } catch (SQLException ignored) {
        }
        return yedekStoklar.getOrDefault(malzemeAdi, 0);
    }

    public boolean malzemeStokDegistir(String malzemeAdi, int degisimMiktari) {
        String sorgu = "UPDATE ingredients SET stock_qty = stock_qty + ? WHERE material_name = ? AND (stock_qty + ?) >= 0";
        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {
            hazirKomut.setInt(1, degisimMiktari);
            hazirKomut.setString(2, malzemeAdi);
            hazirKomut.setInt(3, degisimMiktari);
            if (hazirKomut.executeUpdate() > 0) {
                int yeni = Math.max(0, yedekStoklar.getOrDefault(malzemeAdi, 0) + degisimMiktari);
                yedekStoklar.put(malzemeAdi, yeni);
                return true;
            }
        } catch (SQLException ignored) {
        }

        int mevcut = yedekStoklar.getOrDefault(malzemeAdi, 0);
        if (mevcut + degisimMiktari >= 0) {
            yedekStoklar.put(malzemeAdi, mevcut + degisimMiktari);
            return true;
        }
        return false;
    }

    public List<String> tumStoklariGetir() {
        List<String> stokListesi = new ArrayList<>();
        String sorgu = "SELECT material_name, stock_qty, unit, min_qty FROM ingredients ORDER BY material_name ASC";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            while (sonuc.next()) {
                int stok = sonuc.getInt("stock_qty");
                int kritik = sonuc.getInt("min_qty");
                String uyari = (stok == 0) ? " [BITTI!]" : ((stok <= kritik) ? " [KRITIK!]" : " [YETERLI]");
                stokListesi.add(
                    sonuc.getString("material_name")
                    + " -> " + stok + " " + sonuc.getString("unit")
                    + " (Kritik: " + kritik + ")" + uyari
                );
            }
        } catch (SQLException ignored) {
        }

        if (stokListesi.isEmpty()) {
            for (String ad : yedekStoklar.keySet()) {
                int stok = yedekStoklar.get(ad);
                int kritik = yedekKritik.getOrDefault(ad, 5);
                String birim = yedekBirimler.getOrDefault(ad, "adet");
                String uyari = (stok == 0) ? " [BITTI!]" : ((stok <= kritik) ? " [KRITIK!]" : " [YETERLI]");
                stokListesi.add(ad + " -> " + stok + " " + birim + " (Kritik: " + kritik + ")" + uyari);
            }
        }
        return stokListesi;
    }

    public List<String> malzemeAdlariniGetir() {
        List<String> adlar = new ArrayList<>();
        String sorgu = "SELECT material_name FROM ingredients ORDER BY material_name ASC";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            while (sonuc.next()) {
                adlar.add(sonuc.getString("material_name"));
            }
        } catch (SQLException ignored) {
        }

        if (adlar.isEmpty()) {
            adlar.addAll(yedekStoklar.keySet());
        }
        return adlar;
    }

    public void tedarikTalebiOlusturVeStokEkle(String tedarikciAdi, String malzemeAdi, int miktar) {
        String talepSorgu = "INSERT INTO supplier_requests (supplier_name, material_name, requested_qty, status) VALUES (?, ?, ?, 'Teslim Alindi & Stoklandi')";
        String stokSorgu = "UPDATE ingredients SET stock_qty = stock_qty + ? WHERE material_name = ?";

        yedekStoklar.put(malzemeAdi, yedekStoklar.getOrDefault(malzemeAdi, 0) + miktar);
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        yedekTedarikGecmisi.add(0, "[" + zaman + "] " + tedarikciAdi + " -> " + malzemeAdi + " (+" + miktar + ") | Teslim Alindi & Stoklandi");

        try (Connection baglanti = baglan()) {
            baglanti.setAutoCommit(false);
            try (PreparedStatement talepKomut = baglanti.prepareStatement(talepSorgu);
                 PreparedStatement stokKomut = baglanti.prepareStatement(stokSorgu)) {

                talepKomut.setString(1, tedarikciAdi);
                talepKomut.setString(2, malzemeAdi);
                talepKomut.setInt(3, miktar);
                talepKomut.executeUpdate();

                stokKomut.setInt(1, miktar);
                stokKomut.setString(2, malzemeAdi);
                stokKomut.executeUpdate();

                baglanti.commit();
            } catch (SQLException hata) {
                baglanti.rollback();
                throw hata;
            } finally {
                baglanti.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
        }
    }

    public List<String> tedarikGecmisiniGetir() {
        List<String> kayitlar = new ArrayList<>();
        String sorgu = "SELECT supplier_name, material_name, requested_qty, status, created_at FROM supplier_requests ORDER BY id DESC LIMIT 20";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            while (sonuc.next()) {
                kayitlar.add(
                    "[" + sonuc.getTimestamp("created_at") + "] "
                    + sonuc.getString("supplier_name") + " -> "
                    + sonuc.getString("material_name") + " (+"
                    + sonuc.getInt("requested_qty") + ") | "
                    + sonuc.getString("status")
                );
            }
        } catch (SQLException ignored) {
        }

        if (kayitlar.isEmpty()) {
            kayitlar.addAll(yedekTedarikGecmisi);
        }
        return kayitlar;
    }

    public Map<Integer, MasaSiparis> aktifSiparisleriYukle(int masaSayisi) {
        Map<Integer, MasaSiparis> masalar = new LinkedHashMap<>();
        for (int i = 1; i <= masaSayisi; i++) {
            masalar.put(i, new MasaSiparis(i));
        }

        String sorgu = "SELECT id, table_no, product_name, price, note, status FROM orders ORDER BY id ASC";

        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {

            while (sonuc.next()) {
                int masaNo = sonuc.getInt("table_no");
                MasaSiparis siparis = masalar.get(masaNo);
                if (siparis != null) {
                    String not = sonuc.getString("note");
                    Urun urun = new Urun(
                        sonuc.getInt("id"),
                        sonuc.getString("product_name"),
                        sonuc.getDouble("price"),
                        not
                    );
                    siparis.urunEkle(urun);

                    String durumMetni = sonuc.getString("status");
                    if ("Mutfaga Gonderildi".equals(durumMetni)) {
                        siparis.setDurum(MasaSiparis.SiparisDurumu.MUTFAKTA);
                    } else if ("Kismi Odendi".equals(durumMetni)) {
                        siparis.setDurum(MasaSiparis.SiparisDurumu.KISMI_ODENDI);
                    } else if ("Onay Bekliyor".equals(durumMetni)) {
                        siparis.setDurum(MasaSiparis.SiparisDurumu.TASLAK);
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return masalar;
    }

    public void siparisKaydet(int masaNo, Urun urun, String durumEtiketi) {
        String sorgu = "INSERT INTO orders (table_no, product_name, price, note, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {

            hazirKomut.setInt(1, masaNo);
            hazirKomut.setString(2, urun.getAd());
            hazirKomut.setDouble(3, urun.getFiyat());
            hazirKomut.setString(4, urun.getNot());
            hazirKomut.setString(5, durumEtiketi);
            hazirKomut.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public void tekSiparisKaydiniSil(int masaNo, Urun urun) {
        String sorgu = "DELETE FROM orders WHERE id = ("
                + "SELECT id FROM ("
                + "SELECT id FROM orders WHERE table_no = ? AND product_name = ? AND price = ? AND note = ? ORDER BY id ASC LIMIT 1"
                + ") AS alt)";

        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {

            hazirKomut.setInt(1, masaNo);
            hazirKomut.setString(2, urun.getAd());
            hazirKomut.setDouble(3, urun.getFiyat());
            hazirKomut.setString(4, urun.getNot());
            hazirKomut.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public void siparisDurumuGuncelle(int masaNo, String yeniDurumEtiketi) {
        String sorgu = "UPDATE orders SET status = ? WHERE table_no = ?";

        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {

            hazirKomut.setString(1, yeniDurumEtiketi);
            hazirKomut.setInt(2, masaNo);
            hazirKomut.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public void masaSiparisleriniTasi(int kaynakMasa, int hedefMasa) {
        String sorgu = "UPDATE orders SET table_no = ? WHERE table_no = ?";

        try (Connection baglanti = baglan();
             PreparedStatement hazirKomut = baglanti.prepareStatement(sorgu)) {

            hazirKomut.setInt(1, hedefMasa);
            hazirKomut.setInt(2, kaynakMasa);
            hazirKomut.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public void ayriOdemeKaydet(int masaNo, double odenenMiktar, String odemeYontemi, Urun odenenUrun, boolean masayiTamKapat) {
        String gecmisSorgu = "INSERT INTO completed_orders (table_no, total_amount, payment_method, day_closed) VALUES (?, ?, ?, 0)";
        String urunSilSorgu = "DELETE FROM orders WHERE id = ("
                + "SELECT id FROM ("
                + "SELECT id FROM orders WHERE table_no = ? AND product_name = ? AND price = ? AND note = ? ORDER BY id ASC LIMIT 1"
                + ") AS alt)";
        String masaSilSorgu = "DELETE FROM orders WHERE table_no = ?";

        if ("Nakit".equals(odemeYontemi)) {
            yedekNakitCiro += odenenMiktar;
        } else {
            yedekKartCiro += odenenMiktar;
        }
        yedekIslemSayisi++;
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        yedekOdemeGecmisi.add(0, "[" + zaman + "] Masa " + masaNo + " -> " + String.format("%.2f", odenenMiktar) + " TL (" + odemeYontemi + ")");

        try (Connection baglanti = baglan()) {
            baglanti.setAutoCommit(false);
            try (PreparedStatement gecmisKomut = baglanti.prepareStatement(gecmisSorgu)) {

                gecmisKomut.setInt(1, masaNo);
                gecmisKomut.setDouble(2, odenenMiktar);
                gecmisKomut.setString(3, odemeYontemi);
                gecmisKomut.executeUpdate();

                if (odenenUrun != null) {
                    try (PreparedStatement urunSilKomut = baglanti.prepareStatement(urunSilSorgu)) {
                        urunSilKomut.setInt(1, masaNo);
                        urunSilKomut.setString(2, odenenUrun.getAd());
                        urunSilKomut.setDouble(3, odenenUrun.getFiyat());
                        urunSilKomut.setString(4, odenenUrun.getNot());
                        urunSilKomut.executeUpdate();
                    }
                } else if (masayiTamKapat) {
                    try (PreparedStatement masaSilKomut = baglanti.prepareStatement(masaSilSorgu)) {
                        masaSilKomut.setInt(1, masaNo);
                        masaSilKomut.executeUpdate();
                    }
                }

                baglanti.commit();
            } catch (SQLException hata) {
                baglanti.rollback();
                throw hata;
            } finally {
                baglanti.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
        }
    }

    public double gunlukCiroGetir() {
        String sorgu = "SELECT COALESCE(SUM(total_amount), 0) AS ciro FROM completed_orders WHERE DATE(created_at) = CURDATE() AND day_closed = 0";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            if (sonuc.next()) {
                return sonuc.getDouble("ciro");
            }
        } catch (SQLException ignored) {
        }
        return yedekNakitCiro + yedekKartCiro;
    }

    public Map<String, Double> gunlukOdemeDagilimiGetir() {
        Map<String, Double> dagilim = new LinkedHashMap<>();
        dagilim.put("Nakit", 0.0);
        dagilim.put("Kredi Karti", 0.0);

        String sorgu = "SELECT payment_method, COALESCE(SUM(total_amount), 0) AS toplam "
                + "FROM completed_orders WHERE DATE(created_at) = CURDATE() AND day_closed = 0 GROUP BY payment_method";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            while (sonuc.next()) {
                String yontem = sonuc.getString("payment_method");
                double toplam = sonuc.getDouble("toplam");
                dagilim.put(yontem, dagilim.getOrDefault(yontem, 0.0) + toplam);
            }
            return dagilim;
        } catch (SQLException ignored) {
        }

        dagilim.put("Nakit", yedekNakitCiro);
        dagilim.put("Kredi Karti", yedekKartCiro);
        return dagilim;
    }

    public int gunlukIslemSayisiGetir() {
        String sorgu = "SELECT COUNT(*) AS adet FROM completed_orders WHERE DATE(created_at) = CURDATE() AND day_closed = 0";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            if (sonuc.next()) {
                return sonuc.getInt("adet");
            }
        } catch (SQLException ignored) {
        }
        return yedekIslemSayisi;
    }

    public void gunuKapatVeCiroSifirla() {
        yedekNakitCiro = 0.0;
        yedekKartCiro = 0.0;
        yedekIslemSayisi = 0;

        String sorgu = "UPDATE completed_orders SET day_closed = 1 WHERE day_closed = 0";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement()) {
            komut.executeUpdate(sorgu);
        } catch (SQLException ignored) {
        }
    }

    public List<String> sonOdemeleriGetir() {
        List<String> liste = new ArrayList<>();
        String sorgu = "SELECT table_no, total_amount, payment_method, created_at FROM completed_orders ORDER BY id DESC LIMIT 15";
        try (Connection baglanti = baglan();
             Statement komut = baglanti.createStatement();
             ResultSet sonuc = komut.executeQuery(sorgu)) {
            while (sonuc.next()) {
                liste.add(
                    "[" + sonuc.getTimestamp("created_at") + "] "
                    + "Masa " + sonuc.getInt("table_no")
                    + " -> " + String.format("%.2f", sonuc.getDouble("total_amount")) + " TL ("
                    + sonuc.getString("payment_method") + ")"
                );
            }
        } catch (SQLException ignored) {
        }

        if (liste.isEmpty()) {
            liste.addAll(yedekOdemeGecmisi);
        }
        return liste;
    }
}