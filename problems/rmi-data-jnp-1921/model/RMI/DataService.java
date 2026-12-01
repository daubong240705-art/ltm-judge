package RMI;
import java.rmi.*;
public interface DataService extends Remote {
    public java.lang.Object requestData(String studentCode, String qCode) throws RemoteException;
    public void submitData(String studentCode, String qCode, java.lang.Object data) throws RemoteException;
}
