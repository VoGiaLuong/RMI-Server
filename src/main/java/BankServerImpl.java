import java.io.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Implementation của BankInterface - chứa logic nghiệp vụ
 * CHỈ CÓ Ở SERVER PROJECT
 */
public class BankServerImpl extends UnicastRemoteObject implements BankInterface {
    private Map<String, Account> accounts;
    private Map<String, ClientCallbackInterface> callbacks;
    private final String DATA_FILE = "accounts.csv";

    // Lớp nội bộ để lưu thông tin tài khoản đầy đủ
    private static class Account {
        String accountNumber;
        String password;
        String accountHolder;
        double balance;

        Account(String accountNumber, String password, String accountHolder, double balance) {
            this.accountNumber = accountNumber;
            this.password = password;
            this.accountHolder = accountHolder;
            this.balance = balance;
        }
    }

    public BankServerImpl() throws RemoteException {
        super();
        accounts = new HashMap<>();
        callbacks = new HashMap<>();
        loadAccounts();
    }

    /**
     * Đọc dữ liệu tài khoản từ file CSV
     */
    private void loadAccounts() {
        try {
            File file = new File(DATA_FILE);
            if (!file.exists()) {
                System.out.println("File không tồn tại. Tạo dữ liệu mẫu...");
                createSampleData();
                return;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            br.readLine(); // Bỏ qua dòng header

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    Account acc = new Account(data[0], data[1], data[2], Double.parseDouble(data[3]));
                    accounts.put(acc.accountNumber, acc);
                }
            }
            br.close();
            System.out.println("✓ Đã tải " + accounts.size() + " tài khoản từ file " + DATA_FILE);

        } catch (Exception e) {
            System.err.println("✗ Lỗi đọc file: " + e.getMessage());
            createSampleData();
        }
    }

    /**
     * Tạo dữ liệu mẫu
     */
    private void createSampleData() {
        accounts.put("01234", new Account("01234", "123456", "Nguyễn Văn A", 5000000));
        accounts.put("01235", new Account("01235", "123456", "Trần Thị B", 10000000));
        accounts.put("01236", new Account("01236", "123456", "Lê Văn C", 15000000));
        saveAccounts();
        System.out.println("✓ Đã tạo dữ liệu mẫu với 3 tài khoản");
    }

    /**
     * Lưu dữ liệu vào file CSV
     */
    private void saveAccounts() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE));
            pw.println("AccountNumber,Password,AccountHolder,Balance");

            for (Account acc : accounts.values()) {
                pw.println(acc.accountNumber + "," + acc.password + "," +
                        acc.accountHolder + "," + acc.balance);
            }
            pw.close();

        } catch (IOException e) {
            System.err.println("✗ Lỗi ghi file: " + e.getMessage());
        }
    }

    @Override
    public synchronized boolean login(String accountNumber, String password) throws RemoteException {
        Account acc = accounts.get(accountNumber);
        if (acc != null && acc.password.equals(password)) {
            System.out.println("✓ Đăng nhập thành công: " + accountNumber + " - " + acc.accountHolder);
            return true;
        }
        System.out.println("✗ Đăng nhập thất bại: " + accountNumber);
        return false;
    }

    @Override
    public synchronized AccountInfo getAccountInfo(String accountNumber) throws RemoteException {
        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            System.out.println("✗ Không tìm thấy tài khoản: " + accountNumber);
            return null;
        }

        AccountInfo info = new AccountInfo(acc.accountNumber, acc.accountHolder, acc.balance);
        System.out.println("ℹ Văn tin tài khoản: " + accountNumber + " - Số dư: " +
                String.format("%,.0f", acc.balance) + " VND");
        return info;
    }

    @Override
    public synchronized boolean deposit(String accountNumber, double amount) throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Số tiền nạp không hợp lệ: " + amount);
            return false;
        }

        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            System.out.println("✗ Không tìm thấy tài khoản: " + accountNumber);
            return false;
        }

        double oldBalance = acc.balance;
        acc.balance += amount;
        saveAccounts();

        String time = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy").format(new Date());
        System.out.println("💰 NẠP TIỀN: " + accountNumber + " | Số tiền: +" +
                String.format("%,.0f", amount) + " VND | " +
                "Số dư: " + String.format("%,.0f", oldBalance) + " → " +
                String.format("%,.0f", acc.balance) + " | " + time);
        return true;
    }

    @Override
    public synchronized boolean withdraw(String accountNumber, double amount) throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Số tiền rút không hợp lệ: " + amount);
            return false;
        }

        Account acc = accounts.get(accountNumber);
        if (acc == null) {
            System.out.println("✗ Không tìm thấy tài khoản: " + accountNumber);
            return false;
        }

        if (acc.balance < amount) {
            System.out.println("✗ Số dư không đủ: " + accountNumber + " | Cần: " +
                    String.format("%,.0f", amount) + " | Có: " +
                    String.format("%,.0f", acc.balance));
            return false;
        }

        double oldBalance = acc.balance;
        acc.balance -= amount;
        saveAccounts();

        String time = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy").format(new Date());
        System.out.println("💳 RÚT TIỀN: " + accountNumber + " | Số tiền: -" +
                String.format("%,.0f", amount) + " VND | " +
                "Số dư: " + String.format("%,.0f", oldBalance) + " → " +
                String.format("%,.0f", acc.balance) + " | " + time);
        return true;
    }

    @Override
    public synchronized boolean transfer(String fromAccount, String toAccount, double amount)
            throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Số tiền chuyển không hợp lệ: " + amount);
            return false;
        }

        Account from = accounts.get(fromAccount);
        Account to = accounts.get(toAccount);

        if (from == null) {
            System.out.println("✗ Không tìm thấy tài khoản nguồn: " + fromAccount);
            return false;
        }

        if (to == null) {
            System.out.println("✗ Không tìm thấy tài khoản đích: " + toAccount);
            return false;
        }

        if (from.balance < amount) {
            System.out.println("✗ Số dư không đủ: " + fromAccount + " | Cần: " +
                    String.format("%,.0f", amount) + " | Có: " +
                    String.format("%,.0f", from.balance));
            return false;
        }

        // Thực hiện chuyển khoản
        double fromOldBalance = from.balance;
        double toOldBalance = to.balance;
        from.balance -= amount;
        to.balance += amount;
        saveAccounts();

        String time = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy").format(new Date());
        System.out.println("💸 CHUYỂN KHOẢN: " + fromAccount + " → " + toAccount +
                " | Số tiền: " + String.format("%,.0f", amount) + " VND | " + time);
        System.out.println("  └─ Người gửi: " + String.format("%,.0f", fromOldBalance) +
                " → " + String.format("%,.0f", from.balance) + " VND");
        System.out.println("  └─ Người nhận: " + String.format("%,.0f", toOldBalance) +
                " → " + String.format("%,.0f", to.balance) + " VND");

        // Gửi thông báo callback cho người nhận (nếu đang online)
        ClientCallbackInterface callback = callbacks.get(toAccount);
        if (callback != null) {
            try {
                String message = "Bạn nhận được " + String.format("%,.0f", amount) +
                        " VND từ TK: " + fromAccount +
                        "\nNgười gửi: " + from.accountHolder +
                        "\nThời gian: " + time;
                callback.notifyTransfer(message);
                System.out.println("  └─ ✓ Đã gửi callback đến " + toAccount);
            } catch (Exception e) {
                System.err.println("  └─ ✗ Lỗi gửi callback: " + e.getMessage());
                callbacks.remove(toAccount);
            }
        } else {
            System.out.println("  └─ ℹ Người nhận offline, không gửi callback");
        }

        return true;
    }

    @Override
    public void registerCallback(String accountNumber, ClientCallbackInterface callback)
            throws RemoteException {
        callbacks.put(accountNumber, callback);
        System.out.println("🔔 Đăng ký callback cho TK: " + accountNumber +
                " (Tổng: " + callbacks.size() + " client online)");
    }

    @Override
    public void unregisterCallback(String accountNumber) throws RemoteException {
        callbacks.remove(accountNumber);
        System.out.println("🔕 Hủy callback cho TK: " + accountNumber +
                " (Còn: " + callbacks.size() + " client online)");
    }
}