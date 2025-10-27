import java.util.Scanner;

public class App {
    static Menu[] daftarMenu = {
        new Menu("Nasi Goreng", 15000, "Makanan"),
        new Menu("Mie Ayam", 12000, "Makanan"),
        new Menu("Es Teh", 5000, "Minuman"),
        new Menu("Es Jeruk", 5000, "Minuman"),
    };

    static void showMenuByCategory(String kategori) {
        System.out.println("=== MENU " + kategori.toUpperCase() + " ===");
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

    static Menu findByName(String nama) {
        for (Menu item : daftarMenu) {
            if (item.nama.equalsIgnoreCase(nama.trim())) {
                return item;
            }
        }
        return null;
    }

    static OrderItem parseLine(String line) {
        if (line == null) return null;
        line = line.trim();
        if (line.isEmpty()) return null;

        String[] parts = line.split("=");
        if (parts.length != 2) {
            System.out.println("Format salah. Gunakan: Nama Menu = jumlah");
            return null;
        }

        String nama = parts[0].trim();
        String qtyStr = parts[1].trim();

        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                System.out.println("Jumlah harus > 0.");
                return null;
            }
        } catch (NumberFormatException e) {
            System.out.println("Jumlah harus angka.");
            return null;
        }

        Menu menu = findByName(nama);
        if (menu == null) {
            System.out.println("Menu '" + nama + "' tidak ditemukan.");
            return null;
        }

        return new OrderItem(menu, qty);
    }

    // Hitung subtotal
    static int subtotal(OrderItem[] items) {
        int t = 0;
        for (OrderItem it : items) {
            if (it != null) t += it.total();
        }
        return t;
    }


    static OrderItem cheapestDrink(OrderItem[] items) {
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

    static void printInvoice(OrderItem[] items, int sub, int promoBogo, int diskon, int pajak, int service, int total) {
        System.out.println("\n=========== STRUK PEMBAYARAN ===========");
        for (OrderItem it : items) {
            if (it != null) {
                System.out.println(it.menuItem.nama + " x" + it.quantity + " @Rp" + it.menuItem.harga + " = Rp" + it.total());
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


    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in); 

        showMenuByCategory("Makanan");
        showMenuByCategory("Minuman");
        

         System.out.println("Format input: Nama Menu = jumlah (contoh: Nasi Goreng = 2)");
        System.out.println("Maksimal 4 baris pesanan. Tekan Enter pada baris kosong untuk selesai lebih cepat.\n");

        OrderItem[] items = new OrderItem[4];

        System.out.print("Pesanan 1: ");
        items[0] = parseLine(scanner.nextLine());

        System.out.print("Pesanan 2 (boleh kosong): ");
        items[1] = parseLine(scanner.nextLine());

        System.out.print("Pesanan 3 (boleh kosong): ");
        items[2] = parseLine(scanner.nextLine());

        System.out.print("Pesanan 4 (boleh kosong): ");
        items[3] = parseLine(scanner.nextLine());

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

        scanner.close();
    }

}
