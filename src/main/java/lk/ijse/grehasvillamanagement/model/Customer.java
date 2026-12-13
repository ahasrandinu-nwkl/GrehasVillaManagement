package lk.ijse.grehasvillamanagement.model;

public class Customer {

    private int customerId;
    private String fullName;
    private String idType;
    private String idNumber;
    private String contactNo;
    private String email;

    // Default Constructor
    public Customer() {
    }

    // Parameterized Constructor
    public Customer(int customerId, String fullName, String idType,
                    String idNumber, String contactNo, String email) {

        this.customerId = customerId;
        this.fullName = fullName;
        this.idType = idType;
        this.idNumber = idNumber;
        this.contactNo = contactNo;
        this.email = email;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}