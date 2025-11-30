import java.util.ArrayList;
import java.util.Scanner;

// Kelas untuk merepresentasikan Menu
class Menu {
    private String nama;
    private double harga;
    private String kategori; // "Makanan" atau "Minuman"

    public Menu(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }

    // Getter dan Setter untuk enkapsulasi
    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public String getKategori() { return kategori; }
}

// Kelas Helper untuk menyimpan item pesanan sementara
class Pesanan {
    Menu menu;
    int jumlah;

    public Pesanan(Menu menu, int jumlah) {
        this.menu = menu;
        this.jumlah = jumlah;
    }
    
    public double getTotalHarga() {
        return menu.getHarga() * jumlah;
    }
}

// Kelas Utama
public class AplikasiRestoran {
    // Menggunakan ArrayList sebagai implementasi Array dinamis untuk menyimpan data menu
    static ArrayList<Menu> daftarMenu = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        inisialisasiMenuAwal(); //

        boolean running = true;
        while (running) {
            System.out.println("\n======================================");
            System.out.println(" APLIKASI RESTORAN SEDERHANA");
            System.out.println("======================================");
            System.out.println("1. Mode Pelanggan (Pesan Makanan)");
            System.out.println("2. Mode Manajemen Menu (Pemilik)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu utama: ");

            String input = scanner.nextLine();

            switch (input) {
                case "1":
                    modePelanggan();
                    break;
                case "2":
                    modeManajemen();
                    break;
                case "3":
                    System.out.println("Terima kasih.");
                    running = false;
                    break;
                default:
                    System.out.println("Input tidak valid.");
            }
        }
    }

    // --- LOGIKA INIT DATA ---
    static void inisialisasiMenuAwal() {
        // Minimal 4 menu per kategori 
        daftarMenu.add(new Menu("Nasi Goreng", 25000, "Makanan"));
        daftarMenu.add(new Menu("Ayam Bakar", 30000, "Makanan"));
        daftarMenu.add(new Menu("Mie Goreng", 20000, "Makanan"));
        daftarMenu.add(new Menu("Sate Ayam", 35000, "Makanan"));
        
        daftarMenu.add(new Menu("Es Teh Manis", 5000, "Minuman"));
        daftarMenu.add(new Menu("Jus Jeruk", 10000, "Minuman"));
        daftarMenu.add(new Menu("Kopi Hitam", 8000, "Minuman"));
        daftarMenu.add(new Menu("Air Mineral", 4000, "Minuman"));
    }

    // --- LOGIKA PELANGGAN ---
    static void modePelanggan() {
        ArrayList<Pesanan> keranjang = new ArrayList<>();
        boolean memesan = true;

        System.out.println("\n--- MODE PELANGGAN ---");
        tampilkanMenu(); 

        // Loop pemesanan
        while (memesan) {
            System.out.print("\nMasukkan nama menu yang ingin dipesan (atau ketik 'selesai'): ");
            String namaMenu = scanner.nextLine();

            if (namaMenu.equalsIgnoreCase("selesai")) {
                if (keranjang.isEmpty()) {
                    System.out.println("Anda belum memesan apapun.");
                    return;
                }
                memesan = false;
            } else {
                // Validasi input menu 
                Menu menuDipilih = cariMenu(namaMenu);
                if (menuDipilih != null) {
                    System.out.print("Masukkan jumlah pesanan: ");
                    try {
                        int jumlah = Integer.parseInt(scanner.nextLine());
                        if (jumlah > 0) {
                            keranjang.add(new Pesanan(menuDipilih, jumlah));
                            System.out.println(jumlah + " x " + menuDipilih.getNama() + " berhasil ditambahkan.");
                        } else {
                            System.out.println("Jumlah harus lebih dari 0.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Input jumlah harus angka.");
                    }
                } else {
                    System.out.println("Menu tidak ditemukan! Silakan input kembali.");
                }
            }
        }

        cetakStruk(keranjang);
    }

    // --- LOGIKA HITUNG & CETAK STRUK ---
    static void cetakStruk(ArrayList<Pesanan> keranjang) {
        double totalBiayaPesanan = 0;
        double diskon = 0;
        String infoDiskon = "";
        
        System.out.println("\n======================================");
        System.out.println("           STRUK PEMBAYARAN           ");
        System.out.println("======================================");

        // Menampilkan item dan menghitung subtotal
        for (Pesanan p : keranjang) {
            double totalItem = p.getTotalHarga();
            totalBiayaPesanan += totalItem;
            System.out.printf("%-15s x%d  : Rp %,.0f%n", p.menu.getNama(), p.jumlah, totalItem);
        }

        // Logika Diskon & Penawaran
        
        // 1. Diskon 10% jika > 100.000 
        if (totalBiayaPesanan > 100000) {
            double diskonNominal = totalBiayaPesanan * 0.10;
            diskon += diskonNominal;
            infoDiskon += "Diskon 10% (Belanja > 100rb)\n";
        }

        // 2. Buy 1 Get 1 Minuman jika > 50.000 
        // Logika: Jika total > 50rb, cari 1 minuman di keranjang, kurangi harganya (gratis 1)
        if (totalBiayaPesanan > 50000) {
            for (Pesanan p : keranjang) {
                if (p.menu.getKategori().equalsIgnoreCase("Minuman")) {
                    diskon += p.menu.getHarga(); // Potong harga 1 item minuman
                    infoDiskon += "Promo Buy 1 Get 1 (" + p.menu.getNama() + " Gratis)\n";
                    break; // Hanya 1 minuman yang gratis
                }
            }
        }

        // Biaya Tambahan
        double biayaPajak = totalBiayaPesanan * 0.10; // Pajak 10% dari total biaya
        double biayaLayanan = 20000;

        double totalAkhir = (totalBiayaPesanan - diskon) + biayaPajak + biayaLayanan;

        System.out.println("--------------------------------------");
        System.out.printf("Total Pesanan    : Rp %,.0f%n", totalBiayaPesanan);
        
        if (diskon > 0) {
            System.out.println("----------------INFO PROMO------------");
            System.out.print(infoDiskon); 
            System.out.printf("Total Diskon     : -Rp %,.0f%n", diskon);
        }
        
        System.out.println("--------------------------------------");
        System.out.printf("Pajak (10%%)      : Rp %,.0f%n", biayaPajak);
        System.out.printf("Biaya Pelayanan  : Rp %,.0f%n", biayaLayanan);
        System.out.println("======================================");
        System.out.printf("TOTAL BAYAR      : Rp %,.0f%n", totalAkhir);
        System.out.println("======================================");
    }

    // --- LOGIKA MANAJEMEN MENU (PEMILIK) ---
    static void modeManajemen() { // 
        boolean manage = true;
        while (manage) {
            System.out.println("\n--- MANAJEMEN MENU ---");
            System.out.println("1. Tambah Menu Baru");
            System.out.println("2. Ubah Harga Menu");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali ke Menu Utama"); // [Source: 23]
            System.out.print("Pilih aksi: ");
            String aksi = scanner.nextLine();

            switch (aksi) {
                case "1":
                    tambahMenu();
                    break;
                case "2":
                    ubahHargaMenu();
                    break;
                case "3":
                    hapusMenu();
                    break;
                case "4":
                    manage = false;
                    break;
                default:
                    System.out.println("Input salah.");
            }
        }
    }

    static void tambahMenu() {
        System.out.print("Masukkan Nama Menu Baru: ");
        String nama = scanner.nextLine();
        System.out.print("Masukkan Harga: ");
        double harga = Double.parseDouble(scanner.nextLine());
        System.out.print("Masukkan Kategori (Makanan/Minuman): ");
        String kat = scanner.nextLine();

        // Konfirmasi
        System.out.print("Simpan menu ini? (Ya/Tidak): ");
        if (scanner.nextLine().equalsIgnoreCase("Ya")) {
            daftarMenu.add(new Menu(nama, harga, kat));
            System.out.println("Menu berhasil ditambahkan.");
        } else {
            System.out.println("Batal menambah menu."); // [Source: 26]
        }
    }

    static void ubahHargaMenu() {
        tampilkanMenuDenganIndex(); 
        System.out.print("Pilih nomor menu yang akan diubah harganya: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine()) - 1;
            if (idx >= 0 && idx < daftarMenu.size()) {
                System.out.print("Masukkan harga baru: ");
                double hargaBaru = Double.parseDouble(scanner.nextLine());
                
                System.out.print("Anda yakin mengubah harga? (Ya/Tidak): "); // [Source: 24]
                if (scanner.nextLine().equalsIgnoreCase("Ya")) {
                    daftarMenu.get(idx).setHarga(hargaBaru);
                    System.out.println("Harga berhasil diubah.");
                } else {
                    System.out.println("Perubahan dibatalkan.");
                }
            } else {
                System.out.println("Nomor menu tidak valid.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input harus angka.");
        }
    }

    static void hapusMenu() {
        tampilkanMenuDenganIndex();
        System.out.print("Pilih nomor menu yang akan dihapus: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine()) - 1;
            if (idx >= 0 && idx < daftarMenu.size()) {
                System.out.print("Anda yakin menghapus menu ini? (Ya/Tidak): "); // [Source: 24]
                if (scanner.nextLine().equalsIgnoreCase("Ya")) {
                    daftarMenu.remove(idx);
                    System.out.println("Menu berhasil dihapus."); // [Source: 25]
                } else {
                    System.out.println("Penghapusan dibatalkan.");
                }
            } else {
                System.out.println("Nomor menu tidak valid.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input harus angka.");
        }
    }

    // --- FUNGSI BANTUAN (UTILITIES) ---

    // Menampilkan menu dikelompokkan berdasarkan kategori
    static void tampilkanMenu() {
        System.out.println("\n--- DAFTAR MAKANAN ---");
        for (Menu m : daftarMenu) {
            if (m.getKategori().equalsIgnoreCase("Makanan")) {
                System.out.printf("- %-20s : Rp %,.0f%n", m.getNama(), m.getHarga());
            }
        }
        System.out.println("\n--- DAFTAR MINUMAN ---");
        for (Menu m : daftarMenu) {
            if (m.getKategori().equalsIgnoreCase("Minuman")) {
                System.out.printf("- %-20s : Rp %,.0f%n", m.getNama(), m.getHarga());
            }
        }
    }

    // Menampilkan menu dengan nomor untuk keperluan Edit/Hapus
    static void tampilkanMenuDenganIndex() {
        System.out.println("\nDaftar Menu Saat Ini:");
        for (int i = 0; i < daftarMenu.size(); i++) {
            Menu m = daftarMenu.get(i);
            System.out.printf("%d. %s (%s) - Rp %,.0f%n", (i + 1), m.getNama(), m.getKategori(), m.getHarga());
        }
    }

    // Mencari objek menu berdasarkan nama (String matching)
    static Menu cariMenu(String nama) {
        for (Menu m : daftarMenu) {
            if (m.getNama().equalsIgnoreCase(nama)) {
                return m;
            }
        }
        return null;
    }
}