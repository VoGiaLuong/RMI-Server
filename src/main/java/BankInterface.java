import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote Interface cho Bank Service
 * File này phải GIỐNG HỆT ở cả Server và Client
 */
public interface BankInterface extends Remote {

    /**
     * Đăng nhập tài khoản
     * @param accountNumber Số tài khoản
     * @param password Mật khẩu
     * @return true nếu đăng nhập thành công
     */
    boolean login(String accountNumber, String password) throws RemoteException;

    /**
     * Lấy thông tin tài khoản
     * @param accountNumber Số tài khoản
     * @return Thông tin tài khoản
     */
    AccountInfo getAccountInfo(String accountNumber) throws RemoteException;

    /**
     * Nạp tiền vào tài khoản
     * @param accountNumber Số tài khoản
     * @param amount Số tiền nạp
     * @return true nếu thành công
     */
    boolean deposit(String accountNumber, double amount) throws RemoteException;

    /**
     * Rút tiền từ tài khoản
     * @param accountNumber Số tài khoản
     * @param amount Số tiền rút
     * @return true nếu thành công
     */
    boolean withdraw(String accountNumber, double amount) throws RemoteException;

    /**
     * Chuyển khoản giữa 2 tài khoản
     * @param fromAccount Tài khoản nguồn
     * @param toAccount Tài khoản đích
     * @param amount Số tiền chuyển
     * @return true nếu thành công
     */
    boolean transfer(String fromAccount, String toAccount, double amount) throws RemoteException;

    /**
     * Đăng ký callback để nhận thông báo
     * @param accountNumber Số tài khoản
     * @param callback Interface callback của client
     */
    void registerCallback(String accountNumber, ClientCallbackInterface callback) throws RemoteException;

    /**
     * Hủy đăng ký callback
     * @param accountNumber Số tài khoản
     */
    void unregisterCallback(String accountNumber) throws RemoteException;
}