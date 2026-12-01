package judge;

import java.util.List;
import javax.jws.WebService;
import vn.medianews.*;

public final class SoapEndpoints {
    private SoapEndpoints() { }

    @WebService(endpointInterface = "vn.medianews.DataService", serviceName = "DataService",
            portName = "DataServicePort", targetNamespace = "http://medianews.vn/")
    public static final class Data implements DataService {
        private final RpcSession.Dispatch session;
        Data(RpcSession.Dispatch session) { this.session = session; }
        @SuppressWarnings("unchecked")
        @Override public List<Integer> getData(String studentCode, String qCode) {
            return (List<Integer>) session.invoke("DataService", "getData", studentCode, qCode, null);
        }
        @Override public void submitDataInt(String studentCode, String qCode, int data) {
            session.submit("DataService", "submitDataInt", studentCode, qCode, data);
        }
        @Override public double getDataDouble(String studentCode, String qCode) {
            return (double) session.invoke("DataService", "getDataDouble", studentCode, qCode, null);
        }
        @Override public void submitDataString(String studentCode, String qCode, String data) {
            session.submit("DataService", "submitDataString", studentCode, qCode, data);
        }
        @Override public void submitDataIntArray(String studentCode, String qCode, List<Integer> data) {
            session.submit("DataService", "submitDataIntArray", studentCode, qCode, data);
        }
        @Override public void submitDataStringArray(String studentCode, String qCode, List<String> data) {
            session.submit("DataService", "submitDataStringArray", studentCode, qCode, data);
        }
    }

    @WebService(endpointInterface = "vn.medianews.CharacterService", serviceName = "CharacterService",
            portName = "CharacterServicePort", targetNamespace = "http://medianews.vn/")
    public static final class Character implements CharacterService {
        private final RpcSession.Dispatch session;
        Character(RpcSession.Dispatch session) { this.session = session; }
        @SuppressWarnings("unchecked")
        @Override public List<Integer> requestCharacter(String studentCode, String qCode) {
            return (List<Integer>) session.invoke("CharacterService", "requestCharacter", studentCode, qCode, null);
        }
        @Override public String requestString(String studentCode, String qCode) {
            return (String) session.invoke("CharacterService", "requestString", studentCode, qCode, null);
        }
        @Override public void submitCharacterString(String studentCode, String qCode, String data) {
            session.submit("CharacterService", "submitCharacterString", studentCode, qCode, data);
        }
        @Override public void submitCharacterCharArray(String studentCode, String qCode, List<Integer> data) {
            session.submit("CharacterService", "submitCharacterCharArray", studentCode, qCode, data);
        }
        @Override public void submitCharacterStringArray(String studentCode, String qCode, List<String> data) {
            session.submit("CharacterService", "submitCharacterStringArray", studentCode, qCode, data);
        }
        @SuppressWarnings("unchecked")
        @Override public List<String> requestStringArray(String studentCode, String qCode) {
            return (List<String>) session.invoke("CharacterService", "requestStringArray", studentCode, qCode, null);
        }
    }

    @WebService(endpointInterface = "vn.medianews.ObjectService", serviceName = "ObjectService",
            portName = "ObjectServicePort", targetNamespace = "http://medianews.vn/")
    public static final class Objects implements ObjectService {
        private final RpcSession.Dispatch session;
        Objects(RpcSession.Dispatch session) { this.session = session; }
        @Override public void submitEmployee(String studentCode, String qCode, Employee object) {
            session.submit("ObjectService", "submitEmployee", studentCode, qCode, object);
        }
        @Override public void submitProductY(String studentCode, String qCode, ProductY object) {
            session.submit("ObjectService", "submitProductY", studentCode, qCode, object);
        }
        @Override public void submitListOrder(String studentCode, String qCode, List<Order> object) {
            session.submit("ObjectService", "submitListOrder", studentCode, qCode, object);
        }
        @Override public Employee requestEmployee(String studentCode, String qCode) {
            return (Employee) session.invoke("ObjectService", "requestEmployee", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<Order> requestListOrder(String studentCode, String qCode) {
            return (List<Order>) session.invoke("ObjectService", "requestListOrder", studentCode, qCode, null);
        }
        @Override public void submitListOrderY(String studentCode, String qCode, List<OrderY> object) {
            session.submit("ObjectService", "submitListOrderY", studentCode, qCode, object);
        }
        @Override public ProductY requestProductY(String studentCode, String qCode) {
            return (ProductY) session.invoke("ObjectService", "requestProductY", studentCode, qCode, null);
        }
        @Override public void submitListCustomerY(String studentCode, String qCode, List<CustomerY> object) {
            session.submit("ObjectService", "submitListCustomerY", studentCode, qCode, object);
        }
        @SuppressWarnings("unchecked")
        @Override public List<StudentY> requestListStudentY(String studentCode, String qCode) {
            return (List<StudentY>) session.invoke("ObjectService", "requestListStudentY", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<Student> requestListStudent(String studentCode, String qCode) {
            return (List<Student>) session.invoke("ObjectService", "requestListStudent", studentCode, qCode, null);
        }
        @Override public void submitListProject(String studentCode, String qCode, List<Project> object) {
            session.submit("ObjectService", "submitListProject", studentCode, qCode, object);
        }
        @Override public void submitListStudent(String studentCode, String qCode, List<Student> object) {
            session.submit("ObjectService", "submitListStudent", studentCode, qCode, object);
        }
        @Override public void submitListCustomer(String studentCode, String qCode, List<Customer> object) {
            session.submit("ObjectService", "submitListCustomer", studentCode, qCode, object);
        }
        @SuppressWarnings("unchecked")
        @Override public List<CustomerY> requestListCustomerY(String studentCode, String qCode) {
            return (List<CustomerY>) session.invoke("ObjectService", "requestListCustomerY", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<Project> requestListProject(String studentCode, String qCode) {
            return (List<Project>) session.invoke("ObjectService", "requestListProject", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<EmployeeY> requestListEmployeeY(String studentCode, String qCode) {
            return (List<EmployeeY>) session.invoke("ObjectService", "requestListEmployeeY", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<Customer> requestListCustomer(String studentCode, String qCode) {
            return (List<Customer>) session.invoke("ObjectService", "requestListCustomer", studentCode, qCode, null);
        }
        @SuppressWarnings("unchecked")
        @Override public List<OrderY> requestListOrderY(String studentCode, String qCode) {
            return (List<OrderY>) session.invoke("ObjectService", "requestListOrderY", studentCode, qCode, null);
        }
        @Override public void submitListStudentY(String studentCode, String qCode, List<StudentY> object) {
            session.submit("ObjectService", "submitListStudentY", studentCode, qCode, object);
        }
        @Override public void submitListEmployeeY(String studentCode, String qCode, List<EmployeeY> object) {
            session.submit("ObjectService", "submitListEmployeeY", studentCode, qCode, object);
        }
    }
}
