package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Order {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("sampleId")
    private Long sampleId;

    @JsonProperty("quantity")
    private int quantity;

    @JsonProperty("orderType")
    private String orderType;

    @JsonProperty("customerName")
    private String customerName;

    @JsonProperty("producedQuantity")
    private int producedQuantity;

    @JsonProperty("productionQuantity")
    private int productionQuantity;

    @JsonProperty("status")
    private OrderStatus status;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("productionStartedAt")
    private LocalDateTime productionStartedAt;

    public Order() {}

    public Order(Long sampleId, String customerName, int quantity) {
        this.sampleId = sampleId;
        this.customerName = customerName;
        this.quantity = quantity;
        this.orderType = "일반";
        this.status = OrderStatus.RESERVED;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSampleId() { return sampleId; }
    public void setSampleId(Long sampleId) { this.sampleId = sampleId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getProducedQuantity() { return producedQuantity; }
    public void setProducedQuantity(int producedQuantity) { this.producedQuantity = producedQuantity; }

    public int getProductionQuantity() { return productionQuantity; }
    public void setProductionQuantity(int productionQuantity) { this.productionQuantity = productionQuantity; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) {
        if (status == OrderStatus.PRODUCING && this.productionStartedAt == null) {
            this.productionStartedAt = LocalDateTime.now();
        }
        this.status = status;
    }

    public LocalDateTime getProductionStartedAt() { return productionStartedAt; }
    public void setProductionStartedAt(LocalDateTime productionStartedAt) {
        this.productionStartedAt = productionStartedAt;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("Order{id=%d, sampleId=%d, qty=%d, type='%s', status=%s}",
                id, sampleId, quantity, orderType, status);
    }
}
