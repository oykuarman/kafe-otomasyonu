public class Urun {
    private int id;
    private String ad;
    private double fiyat;
    private String not;
    private String malzemeAdi;

    public Urun(int id, String ad, double fiyat) {
        this(id, ad, fiyat, "", varsayilanMalzemeBul(ad));
    }

    public Urun(int id, String ad, double fiyat, String not) {
        this(id, ad, fiyat, not, varsayilanMalzemeBul(ad));
    }

    public Urun(int id, String ad, double fiyat, String not, String malzemeAdi) {
        this.id = id;
        this.ad = ad;
        this.fiyat = fiyat;
        this.not = (not == null) ? "" : not;
        this.malzemeAdi = (malzemeAdi == null || malzemeAdi.trim().isEmpty())
                ? varsayilanMalzemeBul(ad)
                : malzemeAdi;
    }

    public static String varsayilanMalzemeBul(String urunAdi) {
        if (urunAdi == null) {
            return "Genel Kafe Malzemesi";
        }
        String kucuk = urunAdi.toLowerCase();
        if (kucuk.contains("cay") || kucuk.contains("ihlamur") || kucuk.contains("ada")
                || kucuk.contains("melisa") || kucuk.contains("kusburnu") || kucuk.contains("chai")
                || kucuk.contains("matcha") || kucuk.contains("ice tea")) {
            return "Cay & Bitki Yapragi";
        }
        if (kucuk.contains("kahve") || kucuk.contains("americano") || kucuk.contains("latte")
                || kucuk.contains("cappuccino") || kucuk.contains("mocha") || kucuk.contains("macchiato")
                || kucuk.contains("espresso") || kucuk.contains("flat white") || kucuk.contains("cortado")
                || kucuk.contains("cold brew") || kucuk.contains("frappe") || kucuk.contains("menengic")
                || kucuk.contains("dibek")) {
            return "Kahve Cekirdegi & Sut";
        }
        if (kucuk.contains("cikolata") || kucuk.contains("salep") || kucuk.contains("milkshake")) {
            return "Kakao / Salep Tozu & Sut";
        }
        if (kucuk.contains("limonata") || kucuk.contains("portakal") || kucuk.contains("frozen")) {
            return "Taze Narenciye";
        }
        if (kucuk.contains("soda")) {
            return "Maden Suyu / Aroma";
        }
        if (kucuk.contains("su")) {
            return "Sise Su";
        }
        if (kucuk.contains("patates") || kucuk.contains("sepet") || kucuk.contains("tavuk")
                || kucuk.contains("sosis") || kucuk.contains("sogan") || kucuk.contains("boregi")
                || kucuk.contains("tost")) {
            return "Atistirmalik & Kizartma Malzemesi";
        }
        return "Tatli & Pastane Malzemesi";
    }

    public String getKategori() {
        String kucuk = ad.toLowerCase();
        if (kucuk.contains("ice ") || kucuk.contains("cold brew") || kucuk.contains("frappe")
                || kucuk.contains("milkshake") || kucuk.contains("frozen") || kucuk.contains("limonata")
                || kucuk.contains("portakal") || kucuk.contains("soda") || kucuk.equals("su")) {
            return "Soguk Icecek";
        }
        if (kucuk.contains("brownie") || kucuk.contains("cheesecake") || kucuk.contains("tiramisu")
                || kucuk.contains("magnolia") || kucuk.contains("profiterol") || kucuk.contains("cookie")
                || kucuk.contains("pasta") || kucuk.contains("sufle") || kucuk.contains("waffle")
                || kucuk.contains("kruvasan") || kucuk.contains("tost") || kucuk.contains("patates")
                || kucuk.contains("sepet") || kucuk.contains("tavuk") || kucuk.contains("sosis")
                || kucuk.contains("sogan") || kucuk.contains("boregi")) {
            return "Tatli & Atistirmalik";
        }
        return "Sicak Icecek & Kahve";
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public double getFiyat() {
        return fiyat;
    }

    public void setFiyat(double fiyat) {
        this.fiyat = fiyat;
    }

    public String getNot() {
        return not;
    }

    public void setNot(String not) {
        this.not = (not == null) ? "" : not;
    }

    public String getMalzemeAdi() {
        return malzemeAdi;
    }

    public Urun kopyaOlustur(String yeniNot) {
        return new Urun(this.id, this.ad, this.fiyat, yeniNot, this.malzemeAdi);
    }

    @Override
    public String toString() {
        if (not != null && !not.trim().isEmpty()) {
            return ad + " (" + not + ") - " + String.format("%.2f", fiyat) + " TL";
        }
        return ad + " - " + String.format("%.2f", fiyat) + " TL";
    }
}