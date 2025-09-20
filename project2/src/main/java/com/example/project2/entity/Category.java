package com.example.project2.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

@Entity
@Table(name="categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "category")
    private Set<com.example.project2.entity.Product> products;

    public Category() {}

    public Category(String name) {
        this.name = name;
    }

    // геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<com.example.project2.entity.Product> getProducts() { return products; }
    public void setProducts(Set<com.example.project2.entity.Product> products) { this.products = products; }
}

