package ITSD.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String passwordHash;

    @Column(unique = true, nullable = false)
    private String email;

    private String address1;
    private String address2;
    private String city;
    private String province;
    private String postalCode;

    public Customer() {}

    public int getId() {return id;}
    public void setId(int  id) {this.id = id;}

    public String getCustomerName() {return customerName;}
    public void setCustomerName(String username) {this.customerName = username;}

    public String getPasswordHash() {return passwordHash;}
    public void setPasswordHash(String password) {this.passwordHash = password;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public String getAddress1() {return address1;}
    public void setAddress1(String address1) {this.address1 = address1;}

    public String getAddress2() {return address2;}
    public void setAddress2(String address2) {this.address2 = address2;}

    public String getCity() {return city;}
    public void setCity(String city) {this.city = city;}

    public String getProvince() {return province;}
    public void setProvince(String province) {this.province = province;}

    public String getPostalCode() {return postalCode;}
    public void setPostalCode(String postalCode) {this.postalCode = postalCode;}

    @Override
    public String toString() {
        return "Customer{" +
                "CustomerName='" + customerName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}