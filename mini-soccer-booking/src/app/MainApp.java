package app;

import java.util.ArrayList;
import java.util.Scanner;
import model.Admin;
import model.Booking;
import model.Customer;
import model.Field;
import model.TimeSlot;
import model.User;
import payment.BankTransferPayment;
import payment.PaymentMethod;
import payment.QrisPayment;
import service.BookingService;

public class MainApp {
    private BookingService service;
    private Scanner input;

    public MainApp() {
        this.service = new BookingService();
        this.input = new Scanner(System.in);
    }

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.showAuthMenu();
    }

    private void showAuthMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n==========================================");
            System.out.println("  SISTEM RESERVASI LAPANGAN MINI SOCCER");
            System.out.println("==========================================");
            System.out.println("1. Login (Admin / Customer)");
            System.out.println("2. Daftar Akun Customer Baru");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            int choice = input.nextInt();
            input.nextLine(); // bersihkan enter

            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    handleRegisterCustomer();
                    break;
                case 0:
                    System.out.println("Terima kasih telah menggunakan aplikasi.");
                    running = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String username = input.nextLine();
        System.out.print("Password: ");
        String password = input.nextLine();

        User loggedInUser = service.login(username, password);
        if (loggedInUser == null) {
            System.out.println("Login gagal! Username atau password salah.");
            return;
        }

        // Virtual Method Invocation (Dynamic Dispatch)
        loggedInUser.displayDashboardHeader();
        System.out.println("Berhasil login sebagai: " + loggedInUser.getRoleLabel());

        // Penggunaan instanceof dan casting object
        if (loggedInUser instanceof Admin) {
            Admin admin = (Admin) loggedInUser;
            handleAdminMenu(admin);
        } else if (loggedInUser instanceof Customer) {
            Customer customer = (Customer) loggedInUser;
            handleCustomerMenu(customer);
        }
    }

    private void handleRegisterCustomer() {
        System.out.println("\n--- Registrasi Customer Baru ---");
        System.out.print("Nama Lengkap : ");
        String name = input.nextLine();
        System.out.print("Username     : ");
        String username = input.nextLine();
        System.out.print("Password     : ");
        String password = input.nextLine();
        System.out.print("No. Telepon  : ");
        String phone = input.nextLine();

        Customer newCustomer = service.registerCustomer(name, username, password, phone);
        if (newCustomer != null) {
            System.out.println("Registrasi berhasil! ID Akun: " + newCustomer.getUserId());
        } else {
            System.out.println("Registrasi gagal! Username sudah digunakan.");
        }
    }

    // ==================== MENU ADMIN ====================
    private void handleAdminMenu(Admin admin) {
        boolean active = true;
        while (active) {
            admin.displayDashboardHeader();
            System.out.println("1. Lihat Daftar Lapangan");
            System.out.println("2. Tambah Lapangan Baru");
            System.out.println("3. Ubah Status / Hapus Lapangan");
            System.out.println("4. Lihat Semua Transaksi & Pendapatan");
            System.out.println("0. Logout");
            System.out.print("Pilih menu Admin: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    printFieldList(service.getFields());
                    break;
                case 2:
                    addNewFieldFlow();
                    break;
                case 3:
                    updateFieldStatusFlow();
                    break;
                case 4:
                    printRevenueReport();
                    break;
                case 0:
                    System.out.println("Logout berhasil.");
                    active = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void addNewFieldFlow() {
        System.out.println("\n--- Tambah Lapangan Baru ---");
        System.out.print("Nama Lapangan          : ");
        String name = input.nextLine();
        System.out.print("Jenis Permukaan        : ");
        String surface = input.nextLine();
        System.out.print("Tarif Sewa per Jam (Rp): ");
        double baseRate = input.nextDouble();
        input.nextLine();

        service.addField(name, surface, baseRate);
        System.out.println("Lapangan baru berhasil ditambahkan.");
    }

    private void updateFieldStatusFlow() {
        ArrayList<Field> fields = service.getFields();
        if (fields.isEmpty()) {
            System.out.println("Daftar lapangan kosong.");
            return;
        }

        printFieldList(fields);
        System.out.print("Masukkan ID Lapangan: ");
        String fieldId = input.nextLine();
        Field field = service.findFieldById(fieldId);

        if (field == null) {
            System.out.println("Lapangan tidak ditemukan.");
            return;
        }

        System.out.println("1. Set AKTIF");
        System.out.println("2. Set MAINTENANCE");
        System.out.println("3. Hapus Lapangan (DELETE)");
        System.out.print("Pilih aksi: ");
        int statusChoice = input.nextInt();
        input.nextLine();

        if (statusChoice == 1) {
            service.updateFieldStatus(fieldId, true);
            System.out.println("Status lapangan diubah menjadi AKTIF.");
        } else if (statusChoice == 2) {
            service.updateFieldStatus(fieldId, false);
            System.out.println("Status lapangan diubah menjadi MAINTENANCE.");
        } else if (statusChoice == 3) {
            System.out.print("Yakin ingin menghapus lapangan " + field.getFieldName() + "? (y/n): ");
            String confirm = input.nextLine();
            if (confirm.equalsIgnoreCase("y")) {
                if (service.deleteField(fieldId)) {
                    System.out.println("Lapangan berhasil dihapus.");
                } else {
                    System.out.println("Gagal menghapus! Lapangan masih memiliki booking aktif (PAID).");
                }
            } else {
                System.out.println("Penghapusan dibatalkan.");
            }
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    private void printRevenueReport() {
        ArrayList<Booking> list = service.getBookings();
        System.out.println("\n--- LAPORAN TRANSAKSI VENUE ---");
        if (list.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            Booking b = list.get(i);
            System.out.println((i + 1) + ". [" + b.getBookingId() + "] "
                    + b.getCustomer().getName() + " | "
                    + b.getField().getFieldName() + " | "
                    + b.getTimeSlot().getInfo() + " | "
                    + b.getStatus() + " | Rp " + (long) b.getTotalAmount());
        }
        System.out.println("------------------------------------------");
        System.out.println("TOTAL PENDAPATAN (PAID): Rp " + (long) service.calculateTotalRevenue());
    }

    // ==================== MENU CUSTOMER ====================
    private void handleCustomerMenu(Customer customer) {
        boolean active = true;
        while (active) {
            customer.displayDashboardHeader();
            System.out.println("1. Lihat Daftar Lapangan & Tarif");
            System.out.println("2. Buat Reservasi Lapangan");
            System.out.println("3. Lihat Riwayat Reservasi Saya");
            System.out.println("4. Batalkan Reservasi (Refund)");
            System.out.println("0. Logout");
            System.out.print("Pilih menu Customer: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    printFieldList(service.getFields());
                    break;
                case 2:
                    createBookingFlow(customer);
                    break;
                case 3:
                    printCustomerBookings(customer);
                    break;
                case 4:
                    cancelBookingFlow(customer);
                    break;
                case 0:
                    System.out.println("Logout berhasil.");
                    active = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void createBookingFlow(Customer customer) {
        ArrayList<Field> fields = service.getFields();
        if (fields.isEmpty()) {
            System.out.println("Belum ada lapangan yang tersedia.");
            return;
        }

        printFieldList(fields);
        System.out.print("Masukkan ID Lapangan: ");
        String fieldId = input.nextLine();
        Field field = service.findFieldById(fieldId);

        if (field == null) {
            System.out.println("Lapangan tidak ditemukan.");
            return;
        }
        if (!field.isAvailable()) {
            System.out.println("Maaf, lapangan sedang Maintenance.");
            return;
        }

        System.out.print("Tanggal Main (YYYY-MM-DD) : ");
        String date = input.nextLine();
        System.out.print("Jam Mulai (6 - 22)        : ");
        int startHour = input.nextInt();
        System.out.print("Durasi Sewa (jam)         : ");
        int duration = input.nextInt();
        input.nextLine();

        TimeSlot previewSlot = new TimeSlot(date, startHour, duration);
        if (!previewSlot.isValid()) {
            System.out.println("Jadwal tidak valid! Jam operasional 06:00 - 23:00.");
            return;
        }
        if (!service.isSlotAvailable(field.getFieldId(), previewSlot)) {
            System.out.println("Jadwal bentrok! Sudah dipesan pada jam tersebut.");
            return;
        }

        double total = field.calculateCost(previewSlot);
        System.out.println("\nEstimasi Biaya : Rp " + (long) total);

        System.out.println("Pilih Metode Pembayaran:");
        System.out.println("1. QRIS");
        System.out.println("2. Transfer Bank (Virtual Account)");
        System.out.print("Pilihan: ");
        int payChoice = input.nextInt();
        input.nextLine();

        PaymentMethod payment;
        if (payChoice == 1) {
            payment = new QrisPayment("MS-ARENA-01");
        } else if (payChoice == 2) {
            payment = new BankTransferPayment("BCA", "880123456789");
        } else {
            System.out.println("Metode pembayaran tidak valid.");
            return;
        }

        Booking booking = service.createBooking(customer, field, date, startHour, duration, payment);
        if (booking != null) {
            printReceipt(booking);
        } else {
            System.out.println("Reservasi gagal diproses.");
        }
    }

    private void printCustomerBookings(Customer customer) {
        ArrayList<Booking> myBookings = service.getBookingsByCustomer(customer);
        System.out.println("\n--- RIWAYAT RESERVASI SAYA ---");
        if (myBookings.isEmpty()) {
            System.out.println("Belum ada reservasi.");
            return;
        }

        for (int i = 0; i < myBookings.size(); i++) {
            Booking b = myBookings.get(i);
            System.out.println((i + 1) + ". [" + b.getBookingId() + "] "
                    + b.getField().getFieldName() + " | "
                    + b.getTimeSlot().getInfo() + " | "
                    + b.getStatus() + " | Rp " + (long) b.getTotalAmount());
        }
    }

    private void cancelBookingFlow(Customer customer) {
        printCustomerBookings(customer);
        System.out.print("\nMasukkan ID Booking yang ingin dibatalkan: ");
        String bookingId = input.nextLine();

        Booking target = service.findBookingById(bookingId);
        if (target == null || !target.getCustomer().getUserId().equals(customer.getUserId())) {
            System.out.println("Booking tidak ditemukan pada akun Anda.");
            return;
        }

        System.out.print("Berapa jam lagi menuju jadwal main? ");
        int hoursBefore = input.nextInt();
        input.nextLine();

        double refund = service.cancelBooking(bookingId, hoursBefore);
        if (refund >= 0) {
            System.out.println("\n--- STRUK PEMBATALAN ---");
            System.out.println("Kode Booking   : " + target.getBookingId());
            System.out.println("Status Baru    : " + target.getStatus());
            System.out.println("Nominal Refund : Rp " + (long) refund);
        } else {
            System.out.println("Pembatalan ditolak! Pastikan status PAID dan minimal 6 jam sebelum main.");
        }
    }

    // ==================== HELPER TAMPILAN ====================
    private void printFieldList(ArrayList<Field> fields) {
        System.out.println("\n--- DAFTAR LAPANGAN ---");
        if (fields.isEmpty()) {
            System.out.println("Belum ada data lapangan.");
            return;
        }
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            String statusText = f.isAvailable() ? "AKTIF" : "MAINTENANCE";
            System.out.println((i + 1) + ". [" + f.getFieldId() + "] "
                    + f.getFieldName() + " | " + f.getSurfaceType()
                    + " | Rp " + (long) f.getBaseRatePerHour() + "/jam"
                    + " | " + statusText);
        }
    }

    private void printReceipt(Booking booking) {
        System.out.println("\n=========== STRUK RESERVASI ===========");
        System.out.println("Kode Booking : " + booking.getBookingId());
        System.out.println("Customer     : " + booking.getCustomer().getName());
        System.out.println("Lapangan     : " + booking.getField().getFieldName());
        System.out.println("Jadwal Main  : " + booking.getTimeSlot().getInfo());
        System.out.println("Pembayaran   : " + booking.getPaymentMethodName());
        System.out.println("Status       : " + booking.getStatus());
        System.out.println("Total Bayar  : Rp " + (long) booking.getTotalAmount());
        System.out.println("=======================================");
    }
}
