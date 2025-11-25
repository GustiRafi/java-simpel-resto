import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private List<OrderItem> daftarPesanan = new ArrayList<>();
    private Diskon diskonAktif; // optional

    public void tambahPesanan(MenuItem item, int jumlah) {
        daftarPesanan.add(new OrderItem(item, jumlah));
    }

    public void setDiskonAktif(Diskon diskon) {
        this.diskonAktif = diskon;
    }

    public Diskon getDiskonAktif() {
        return diskonAktif;
    }

    public double hitungSubtotal() {
        double sub = 0;
        for (OrderItem oi : daftarPesanan) {
            sub += oi.getTotal();
        }
        return sub;
    }

    public double hitungPotonganDiskon() {
        if (diskonAktif == null) return 0;
        double subtotal = hitungSubtotal();
        return subtotal * (diskonAktif.getPersenDiskon() / 100.0);
    }

    public double hitungPajak(double setelahDiskon) {
        return setelahDiskon * 0.10; // 10%
    }

    public double hitungBiayaService() {
        return 20000; // tetap
    }

    public double hitungTotalAkhir() {
        double subtotal = hitungSubtotal();
        double potDiskon = hitungPotonganDiskon();
        double setelahDiskon = subtotal - potDiskon;
        double pajak = hitungPajak(setelahDiskon);
        double service = hitungBiayaService();
        return setelahDiskon + pajak + service;
    }

    public String generateStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("=========== STRUK PESANAN ===========\n");
        for (OrderItem oi : daftarPesanan) {
            sb.append(oi.getItem().getNama())
              .append(" x")
              .append(oi.getJumlah())
              .append(" @Rp")
              .append(oi.getItem().getHarga())
              .append(" = Rp")
              .append(oi.getTotal())
              .append("\n");
        }
        double subtotal = hitungSubtotal();
        double potDiskon = hitungPotonganDiskon();
        double setelahDiskon = subtotal - potDiskon;
        double pajak = hitungPajak(setelahDiskon);
        double service = hitungBiayaService();
        double total = hitungTotalAkhir();

        sb.append("-------------------------------------\n");
        sb.append("Subtotal            : Rp").append(subtotal).append("\n");
        if (diskonAktif != null) {
            sb.append("Diskon ")
              .append(diskonAktif.getNama())
              .append(" (")
              .append(diskonAktif.getPersenDiskon())
              .append("%) : -Rp")
              .append(potDiskon)
              .append("\n");
        }
        sb.append("Subtotal setelah diskon : Rp").append(setelahDiskon).append("\n");
        sb.append("Pajak 10%          : Rp").append(pajak).append("\n");
        sb.append("Biaya Service      : Rp").append(service).append("\n");
        sb.append("-------------------------------------\n");
        sb.append("TOTAL              : Rp").append(total).append("\n");
        sb.append("=========== TERIMA KASIH ===========\n");

        return sb.toString();
    }

    public void simpanStrukKeFile(String namaFile) throws IOException {
        String struk = generateStruk();
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.print(struk);
        }
    }

    public boolean isKosong() {
        return daftarPesanan.isEmpty();
    }
}
