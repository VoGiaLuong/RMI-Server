import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Main Server Application
 * CHỈ CÓ Ở SERVER PROJECT
 */
public class BankServer {
    public static void main(String[] args) {
        try {
            System.out.println("========================================");
            System.out.println("  BANK RMI SERVER");
            System.out.println("========================================");
            System.out.println("Đang khởi động server...\n");

            // Tạo đối tượng server implementation
            BankServerImpl bankServer = new BankServerImpl();

            // Tạo RMI registry trên port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            System.out.println("✓ RMI Registry đã được tạo trên port 1099");

            // Đăng ký đối tượng với tên "BankService"
            registry.rebind("BankService", bankServer);
            System.out.println("✓ Service 'BankService' đã được đăng ký");

            System.out.println("\n========================================");
            System.out.println("  SERVER ĐÃ SẴN SÀNG");
            System.out.println("========================================");
            System.out.println("Port: 1099");
            System.out.println("Service Name: BankService");
            System.out.println("URL: rmi://localhost:1099/BankService");

            System.out.println("\n📋 TÀI KHOẢN MẪU:");
            System.out.println("┌─────────┬──────────┬──────────────────┬──────────────────┐");
            System.out.println("│ TK      │ MK       │ Chủ TK           │ Số dư            │");
            System.out.println("├─────────┼──────────┼──────────────────┼──────────────────┤");
            System.out.println("│ 01234   │ 123456   │ Nguyễn Văn A     │ 5,000,000 VND    │");
            System.out.println("│ 01235   │ 123456   │ Trần Thị B       │ 10,000,000 VND   │");
            System.out.println("│ 01236   │ 123456   │ Lê Văn C         │ 15,000,000 VND   │");
            System.out.println("└─────────┴──────────┴──────────────────┴──────────────────┘");

            System.out.println("\n🔍 LOG HOẠT ĐỘNG:");
            System.out.println("----------------------------------------\n");

            // Giữ server chạy
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("✗ LỖI KHỞI ĐỘNG SERVER:");
            System.err.println("  " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
