package com.example.ricestore.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.math.BigDecimal;

@DynamoDbBean
public class RiceBag {
    private String id;            // partition key
    private String name;
    private String description;
    private int weightKg;
    private BigDecimal price;     // INR per bag

    public RiceBag() {}

    public RiceBag(String id, String name, String description, int weightKg, String price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.weightKg = weightKg;
        this.price = new BigDecimal(price);
    }

    @DynamoDbPartitionKey
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getWeightKg() { return weightKg; }
    public void setWeightKg(int weightKg) { this.weightKg = weightKg; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
