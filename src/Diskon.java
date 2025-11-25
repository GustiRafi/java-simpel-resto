public class Diskon extends MenuItem {
    private double persenDiskon;

    public Diskon(String nama, double persenDiskon) {
        super(nama, 0.0, "Diskon");
        this.persenDiskon = persenDiskon;
    }

    public double getPersenDiskon() {
        return persenDiskon;
    }

    public void setPersenDiskon(double persenDiskon) {
        this.persenDiskon = persenDiskon;
    }

    @Override
    public void tampilMenu() {
        System.out.println("Diskon: " + getNama() + ", Harga: " + getHarga() + ", Kategori: " + getKategori() + ", Persen Diskon: " + persenDiskon + "%");
    }

    @Override
    public String toFileString() {
        return "Diskon," + getNama() + "," + getHarga() + "," + getKategori() + "," + persenDiskon;
    }
    
}
