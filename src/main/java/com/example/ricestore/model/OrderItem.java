package com.example.ricestore.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import java.math.BigDecimal;

/** Snapshot of a purchased item (name/price at time of purchase). */
@DynamoDbBean
public class OrderItem {
    private String riceBagId;
    private String name;
    private int weightKg;
    private BigDecimal unitPrice;
    private int quantity;

    public String getRiceBagId() { return riceBagId; }
    public void setRiceBagId(String riceBagId) { this.riceBagId = riceBagId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getWeightKg() { return weightKg; }
    public void setWeightKg(int weightKg) { this.weightKg = weightKg; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @DynamoDbIgnore
    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
