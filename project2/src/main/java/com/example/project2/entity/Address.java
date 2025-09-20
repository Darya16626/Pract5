// Address.java
package com.example.project2.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Улица не должна быть пустой")
    @Size(max = 200, message = "Улица не должна превышать 200 символов")
    private String street;

    @NotBlank(message = "Город не должен быть пустым")
    @Size(max = 100, message = "Город не должен превышать 100 символов")
    private String city;

    @OneToOne(mappedBy = "address", fetch = FetchType.LAZY)
    private CustomerProfile customerProfile;

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public CustomerProfile getCustomerProfile() { return customerProfile; }
    public void setCustomerProfile(CustomerProfile customerProfile) { this.customerProfile = customerProfile; }
}
