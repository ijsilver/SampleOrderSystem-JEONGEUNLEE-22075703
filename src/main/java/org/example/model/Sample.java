package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Sample {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("yield")
    private double yield;

    @JsonProperty("stock")
    private int stock;

    @JsonProperty("productionCapacity")
    private int productionCapacity;

    @JsonProperty("productionTime")
    private int productionTime;

    public Sample() {}

    public Sample(String name, double yield) {
        this.name = name;
        this.yield = yield;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public double getYield() { return yield; }
    public void setYield(double yield) { this.yield = yield; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getProductionCapacity() { return productionCapacity; }
    public void setProductionCapacity(int productionCapacity) { this.productionCapacity = productionCapacity; }

    public int getProductionTime() { return productionTime; }
    public void setProductionTime(int productionTime) { this.productionTime = productionTime; }

    @Override
    public String toString() {
        return String.format("Sample{id=%d, name='%s', yield=%.2f}", id, name, yield);
    }
}
