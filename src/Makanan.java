public class Makanan extends MenuItem {
    private String jenisMakanan;

    public Makanan(String nama, double harga, String jenisMakanan) {
        super(nama, harga, "Makanan");
        this.jenisMakanan = jenisMakanan;
    }


    public String getJenisMakanan() {
        return jenisMakanan;
    }

    public void setJenisMakanan(String jenisMakanan) {
        this.jenisMakanan = jenisMakanan;
    }

    @Override
    public void tampilMenu() {
        System.out.println("Makanan: " + getNama() + ", Harga: " + getHarga() + ", Kategori: " + getKategori() + ", Jenis: " + jenisMakanan);
    }

    @Override
    public String toFileString() {
        return "Makanan," + getNama() + "," + getHarga() + "," + getKategori() + "," + jenisMakanan;
    }
}