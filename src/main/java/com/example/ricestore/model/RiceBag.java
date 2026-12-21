package com.example.ricestore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "rice_bags")
public class RiceBag {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "weight_kg", nullable = false)
    private int weightKg;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;     // INR per bag

    protected RiceBag() {}        // required by JPA

    public RiceBag(String id, String name, String description, int weightKg, String price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.weightKg = weightKg;
        this.price = new BigDecimal(price);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getWeightKg() { return weightKg; }
    public BigDecimal getPrice() { return price; }
}
