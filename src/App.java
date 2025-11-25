import java.io.IOException;
import java.util.Scanner;

public class App {

    private static Scanner scanner = new Scanner(System.in);
    private static MenuResto menuResto = new MenuResto();

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka. Coba lagi.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka (boleh desimal). Coba lagi.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Input tidak boleh kosong.");
        }
    }

    private static void muatMenuAwal() {
        try {
            menuResto.muatDariFile("menu.txt");
            if (menuResto.getDaftarMenu().isEmpty()) {
                System.out.println("menu.txt tidak ada / kosong. Isi menu default...");
                menuResto.tambahMenu(new Makanan("Nasi Goreng", 15000, "berat"));
                menuResto.tambahMenu(new Makanan("Mie Ayam", 12000, "berat"));
                menuResto.tambahMenu(new Minuman("Es Teh", 5000, "dingin"));
                menuResto.tambahMenu(new Minuman("Es Jeruk", 7000, "dingin"));
                menuResto.tambahMenu(new Diskon("Diskon Spesial 10%", 10.0));
                menuResto.simpanKeFile("menu.txt");
            } else {
                System.out.println("Menu berhasil dimuat dari file.");
            }
        } catch (IOException e) {
            System.out.println("Gagal memuat menu dari file: " + e.getMessage());
        }
    }

    private static void simpanMenuKeFile() {
        try {
            menuResto.simpanKeFile("menu.txt");
            System.out.println("Menu disimpan ke menu.txt");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan menu: " + e.getMessage());
        }
    }


    private static void tambahItemBaru() {
        System.out.println("\n=== Tambah Item Baru ===");
        System.out.println("1. Makanan");
        System.out.println("2. Minuman");
        System.out.println("3. Diskon");
        int pilihan = readInt("Pilih jenis item [1-3]: ");

        String nama = readNonEmptyString("Nama item: ");

        switch (pilihan) {
            case 1: {
                double harga = readDouble("Harga: ");
                String jenisMakanan = readNonEmptyString("Jenis makanan (berat/ringan/utama dll): ");
                menuResto.tambahMenu(new Makanan(nama, harga, jenisMakanan));
                System.out.println("Makanan berhasil ditambahkan.");
                break;
            }
            case 2: {
                double harga = readDouble("Harga: ");
                String jenisMinuman = readNonEmptyString("Jenis minuman (dingin/panas dll): ");
                menuResto.tambahMenu(new Minuman(nama, harga, jenisMinuman));
                System.out.println("Minuman berhasil ditambahkan.");
                break;
            }
            case 3: {
                double diskonPersen = readDouble("Persentase diskon (misal 10 untuk 10%): ");
                menuResto.tambahMenu(new Diskon(nama, diskonPersen));
                System.out.println("Diskon berhasil ditambahkan.");
                break;
            }
            default:
                System.out.println("Pilihan tidak valid.");
                return;
        }

        simpanMenuKeFile();
    }

    private static void kelolaMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== MENU PENGELOLAAN RESTORAN ===");
            System.out.println("1. Tampilkan menu");
            System.out.println("2. Tambah item baru");
            System.out.println("3. Simpan menu ke file");
            System.out.println("4. Kembali ke menu utama");
            int pilih = readInt("Pilih [1-4]: ");

            switch (pilih) {
                case 1:
                    menuResto.tampilMenu();
                    break;
                case 2:
                    tambahItemBaru();
                    break;
                case 3:
                    simpanMenuKeFile();
                    break;
                case 4:
                    back = true;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenal.");
            }
        }
    }

    private static void prosesPesanan() {
        if (menuResto.getDaftarMenu().isEmpty()) {
            System.out.println("Belum ada menu. Tambah dulu di menu pengelolaan.");
            return;
        }

        Pesanan pesanan = new Pesanan();
        boolean selesai = false;

        System.out.println("\n=== PEMESANAN PELANGGAN ===");

        while (!selesai) {
            menuResto.tampilMenuDenganNomor();
            int nomor = readInt("Pilih nomor menu (0 untuk selesai): ");

            if (nomor == 0) {
                selesai = true;
                break;
            }

            try {
                MenuItem dipilih = menuResto.getMenuItemByIndex(nomor - 1);
                if ("Diskon".equalsIgnoreCase(dipilih.getKategori())) {
                    Diskon d = (Diskon) dipilih;
                    pesanan.setDiskonAktif(d);
                    System.out.println("Diskon " + d.getNama() + " (" + d.getPersenDiskon() + "%) diterapkan.");
                } else {
                    int jumlah = readInt("Jumlah: ");
                    if (jumlah <= 0) {
                        System.out.println("Jumlah harus > 0.");
                        continue;
                    }
                    pesanan.tambahPesanan(dipilih, jumlah);
                    System.out.println("Item ditambahkan ke pesanan.");
                }
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Nomor menu tidak valid. Coba lagi.");
            }
        }

        if (pesanan.isKosong()) {
            System.out.println("Tidak ada pesanan yang dicatat.");
            return;
        }

        String struk = pesanan.generateStruk();
        System.out.println("\n" + struk);

        // Simpan struk ke file
        String namaFile = "struk_" + System.currentTimeMillis() + ".txt";
        try {
            pesanan.simpanStrukKeFile(namaFile);
            System.out.println("Struk disimpan ke file: " + namaFile);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan struk: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        muatMenuAwal();

        boolean exit = false;
        while (!exit) {
            System.out.println("\n========= APLIKASI MANAJEMEN RESTORAN =========");
            System.out.println("1. Kelola menu restoran");
            System.out.println("2. Tampilkan menu restoran");
            System.out.println("3. Buat pesanan pelanggan");
            System.out.println("4. Keluar");
            int pilihan = readInt("Pilih [1-4]: ");

            switch (pilihan) {
                case 1:
                    kelolaMenu();
                    break;
                case 2:
                    menuResto.tampilMenu();
                    break;
                case 3:
                    prosesPesanan();
                    break;
                case 4:
                    exit = true;
                    System.out.println("Program selesai. Terima kasih.");
                    break;
                default:
                    System.out.println("Pilihan tidak dikenal.");
            }
        }

        scanner.close();
    }
}
