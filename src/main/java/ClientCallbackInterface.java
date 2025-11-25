import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Callback Interface để Server gọi lại Client
 * File này phải GIỐNG HỆT ở cả Server và Client
 */
public interface ClientCallbackInterface extends Remote {

    /**
     * Server gọi method này để thông báo cho client
     * khi có giao dịch chuyển khoản đến
     * @param message Nội dung thông báo
     */
    void notifyTransfer(String message) throws RemoteException;
}