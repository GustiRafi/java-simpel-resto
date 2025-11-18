import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class App {
    static List<Menu> daftarMenu = new ArrayList<>(
        Arrays.asList(
            new Menu("Nasi Goreng", 15000, "Makanan"),
            new Menu("Mie Ayam", 12000, "Makanan"),
            new Menu("Es Teh", 5000, "Minuman"),
            new Menu("Es Jeruk", 5000, "Minuman")
        )
    );

    static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value <= 0) {
                    System.out.println("Input harus lebih dari 0.");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            }
        }
    }

    static int readIntInRange(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Pilihan harus antara " + min + " - " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            }
        }
    }

    static boolean confirm(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (Ya/Tidak): ");
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("ya") || ans.equalsIgnoreCase("y")) {
                return true;
            } else if (ans.equalsIgnoreCase("tidak") || ans.equalsIgnoreCase("t") || ans.equalsIgnoreCase("no")) {
                return false;
            } else {
                System.out.println("Jawaban tidak dikenali. Harap jawab 'Ya' atau 'Tidak'.");
            }
        }
    }

    static void showMenuByCategory(String kategori) {
        System.out.println("\n=== MENU " + kategori.toUpperCase() + " ===");
        int index = 1;

        for (Menu item : daftarMenu) {
            if (item.kategori.equalsIgnoreCase(kategori)) {
                System.out.println(index + ") " + item.nama + " - Rp" + item.harga);
                index++;
            }
        }

        if (index == 1) {
            System.out.println("Tidak ada menu dalam kategori ini.");
        }
    }

    static void showAllMenu() {
        System.out.println("\n=== DAFTAR MENU RESTORAN ===");
        if (daftarMenu.isEmpty()) {
            System.out.println("Belum ada menu.");
            return;
        }
        int index = 1;
        for (Menu item : daftarMenu) {
            System.out.println(index + ". " + item.nama + " - Rp" + item.harga + " (" + item.kategori + ")");
            index++;
        }
    }

    static Menu findByName(String nama) {
        for (Menu item : daftarMenu) {
            if (item.nama.equalsIgnoreCase(nama.trim())) {
                return item;
            }
        }
        return null;
    }

    static int subtotal(List<OrderItem> items) {
        int t = 0;
        for (OrderItem it : items) {
            if (it != null) t += it.total();
        }
        return t;
    }

    static OrderItem cheapestDrink(List<OrderItem> items) {
        OrderItem cand = null;
        for (OrderItem it : items) {
            if (it == null) continue;
            if (!"Minuman".equalsIgnoreCase(it.menuItem.kategori)) continue;
            if (it.quantity <= 0) continue;

            if (cand == null || it.menuItem.harga < cand.menuItem.harga) {
                cand = it;
            }
        }
        return cand;
    }

    static void printInvoice(List<OrderItem> items, int sub, int promoBogo, int diskon, int pajak, int service, int total) {
        System.out.println("\n=========== STRUK PEMBAYARAN ===========");
        for (OrderItem it : items) {
            if (it != null) {
                System.out.println(
                    it.menuItem.nama + " x" + it.quantity +
                    " @Rp" + it.menuItem.harga +
                    " = Rp" + it.total()
                );
            }
        }
        System.out.println("----------------------------------------");
        System.out.println("Subtotal                     : Rp" + sub);
        if (promoBogo > 0) {
            System.out.println("Promo Beli 1 Gratis 1        : -Rp" + promoBogo + " (minuman termurah)");
        }
        if (diskon > 0) {
            System.out.println("Diskon 10% (>100.000)        : -Rp" + diskon);
        }
        int afterPromo = sub - promoBogo - diskon;
        System.out.println("Subtotal Setelah Promo       : Rp" + afterPromo);
        System.out.println("Pajak 10%                    : Rp" + pajak);
        System.out.println("Biaya Pelayanan              : Rp" + service);
        System.out.println("----------------------------------------");
        System.out.println("TOTAL                        : Rp" + total);
        System.out.println("=========== TERIMA KASIH ===============");
    }


    static void customerOrderFlow(Scanner sc) {
        // Tampilkan menu
        showMenuByCategory("Makanan");
        showMenuByCategory("Minuman");

        System.out.println("\nKetik 'selesai' pada nama menu jika tidak ingin menambah pesanan lagi.\n");

        List<OrderItem> items = new ArrayList<>();

        while (true) {
            System.out.print("Nama menu yang dipesan (atau 'selesai'): ");
            String nama = sc.nextLine().trim();

            if (nama.equalsIgnoreCase("selesai")) {
                break;
            }

            Menu menu = findByName(nama);
            if (menu == null) {
                System.out.println("Menu '" + nama + "' tidak ditemukan. Silakan pilih dari daftar di atas.");
                continue;
            }

            int qty = readInt(sc, "Jumlah porsi: ");
            items.add(new OrderItem(menu, qty));
        }

        if (items.isEmpty()) {
            System.out.println("Tidak ada pesanan. Kembali ke menu utama.");
            return;
        }

        int sub = subtotal(items);

        int promoBogo = 0;
        if (sub > 50000) {
            OrderItem cheap = cheapestDrink(items);
            if (cheap != null) {
                promoBogo = cheap.menuItem.harga;
            }
        }

        int afterBogo = sub - promoBogo;

        int diskon = (afterBogo > 100000) ? (int) Math.round(afterBogo * 0.10) : 0;

        int afterPromo = afterBogo - diskon;

        int pajak = (int) Math.round(afterPromo * 0.10);
        int service = 20000;

        int grandTotal = afterPromo + pajak + service;

        printInvoice(items, sub, promoBogo, diskon, pajak, service, grandTotal);
    }

    static void addMenu(Scanner sc) {
        System.out.println("\n=== Tambah Menu Baru ===");
        String nama;
        while (true) {
            System.out.print("Nama menu: ");
            nama = sc.nextLine().trim();
            if (nama.isEmpty()) {
                System.out.println("Nama tidak boleh kosong.");
            } else {
                break;
            }
        }

        int harga = readInt(sc, "Harga (dalam rupiah): ");

        String kategori;
        while (true) {
            System.out.print("Kategori (Makanan/Minuman): ");
            kategori = sc.nextLine().trim();
            if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                break;
            } else {
                System.out.println("Kategori harus 'Makanan' atau 'Minuman'.");
            }
        }

        if (!confirm(sc, "Simpan menu baru?")) {
            System.out.println("Penambahan menu dibatalkan.");
            return;
        }

        daftarMenu.add(new Menu(nama, harga, kategori));
        System.out.println("Menu baru berhasil ditambahkan.");
    }

    static void updateMenuPrice(Scanner sc) {
        System.out.println("\n=== Ubah Harga Menu ===");
        if (daftarMenu.isEmpty()) {
            System.out.println("Belum ada menu.");
            return;
        }

        showAllMenu();
        int idx = readIntInRange(sc, "Masukkan nomor menu yang akan diubah: ", 1, daftarMenu.size());
        Menu menu = daftarMenu.get(idx - 1);

        System.out.println("Anda akan mengubah harga: " + menu.nama + " (harga saat ini Rp" + menu.harga + ")");
        if (!confirm(sc, "Yakin ingin mengubah harga?")) {
            System.out.println("Perubahan dibatalkan.");
            return;
        }

        int hargaBaru = readInt(sc, "Masukkan harga baru: ");
        menu.harga = hargaBaru;
        System.out.println("Harga menu berhasil diubah.");
    }

    static void deleteMenu(Scanner sc) {
        System.out.println("\n=== Hapus Menu ===");
        if (daftarMenu.isEmpty()) {
            System.out.println("Belum ada menu.");
            return;
        }

        showAllMenu();
        int idx = readIntInRange(sc, "Masukkan nomor menu yang akan dihapus: ", 1, daftarMenu.size());
        Menu menu = daftarMenu.get(idx - 1);

        System.out.println("Anda akan menghapus menu: " + menu.nama + " - Rp" + menu.harga + " (" + menu.kategori + ")");
        if (!confirm(sc, "Yakin ingin menghapus menu ini?")) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }

        daftarMenu.remove(idx - 1);
        System.out.println("Menu berhasil dihapus.");
    }

    static void manageMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== MENU PENGELOLAAN RESTORAN ===");
            System.out.println("1. Lihat seluruh menu");
            System.out.println("2. Tambah menu baru");
            System.out.println("3. Ubah harga menu");
            System.out.println("4. Hapus menu");
            System.out.println("5. Kembali ke menu utama");

            int pilih = readIntInRange(sc, "Pilih menu [1-5]: ", 1, 5);

            switch (pilih) {
                case 1:
                    showAllMenu();
                    break;
                case 2:
                    addMenu(sc);
                    break;
                case 3:
                    updateMenuPrice(sc);
                    break;
                case 4:
                    deleteMenu(sc);
                    break;
                case 5:
                    back = true;
                    break;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        boolean exit = false;
        while (!exit) {
            System.out.println("\n========= APLIKASI RESTORAN =========");
            System.out.println("1. Menu Pelanggan (Pemesanan)");
            System.out.println("2. Menu Pengelolaan Restoran");
            System.out.println("3. Keluar");

            int pilihan = readIntInRange(scanner, "Pilih menu [1-3]: ", 1, 3);

            switch (pilihan) {
                case 1:
                    customerOrderFlow(scanner);
                    break;
                case 2:
                    manageMenu(scanner);
                    break;
                case 3:
                    exit = true;
                    System.out.println("Program selesai. Terima kasih.");
                    break;
            }
        }

        scanner.close();
    }
}
