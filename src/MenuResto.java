import java.util.ArrayList;
import java.util.List;
import java.io.*;

public class MenuResto {
    private List<MenuItem> daftarMenu = new ArrayList<>();


    public void tambahMenu(MenuItem item){
        daftarMenu.add(item);
    }

    public List<MenuItem> getDaftarMenu() {
        return daftarMenu;
    }


    public void tampilMenu(){
        if(daftarMenu.isEmpty()){
            System.out.println("Belum ada menu tersedia.");
            return;
        }

        System.out.println("=== Daftar Menu Resto ===");
        int index = 1;
        for(MenuItem item : daftarMenu){
            System.out.print(index + ". ");
            item.tampilMenu();
            index++;
        }
    }

    public void tampilMenuDenganNomor(){
        tampilMenu();
        System.out.println("Pilih nomor menu, atau 0 untuk kembali:");
    }


    public MenuItem getMenuItemByIndex(int index) throws IndexOutOfBoundsException {
        if(index < 0 || index >= daftarMenu.size()){
            throw new IndexOutOfBoundsException("Index menu tidak valid.");
        }

        return daftarMenu.get(index);
    }

    public void simpanKeFile(String namaFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(namaFile))) {
            for (MenuItem item : daftarMenu) {
                writer.println(item.toFileString());
            }
        }
    }

    public void muatDariFile(String namaFile) throws IOException {
        daftarMenu.clear();
        File file = new File(namaFile);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 2) {
                    String tipe = parts[0];
                    if ("Makanan".equalsIgnoreCase(tipe) && parts.length == 4) {
                        String nama = parts[1];
                        double harga = Double.parseDouble(parts[2]);
                        String jenisMakanan = parts[3];
                        tambahMenu(new Makanan(nama, harga, jenisMakanan));
                    } else if ("Minuman".equalsIgnoreCase(tipe) && parts.length == 4) {
                        String nama = parts[1];
                        double harga = Double.parseDouble(parts[2]);
                        String jenisMinuman = parts[3];
                        tambahMenu(new Minuman(nama, harga, jenisMinuman));
                    } else if ("Diskon".equalsIgnoreCase(tipe) && parts.length == 3) {
                        String nama = parts[1];
                        double diskonPersen = Double.parseDouble(parts[2]);
                        tambahMenu(new Diskon(nama, diskonPersen));
                    }
                }
            }
        }
    }

}
