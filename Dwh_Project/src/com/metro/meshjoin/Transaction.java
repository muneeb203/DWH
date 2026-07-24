package com.metro.meshjoin;

public class Transaction {
    private int orderId;
    private String orderDate; // For simplicity, use String (can be LocalDate or Date if needed)
    private int productId;
    private int quantity;
    private int customerId;
    private int timeId;
    private double totalSale; // Calculated in ETL (MeshJoinProcessor)

    // Constructor matching the parameters provided in TransactionReader
    public Transaction(int orderId, String orderDate, int productId, int quantity, int customerId, int timeId) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.productId = productId;
        this.quantity = quantity;
        this.customerId = customerId;
        this.timeId = timeId;
        this.totalSale = 0.0; // Default value
    }

    // Getters
    public int getOrderId() {
        return orderId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getTimeId() {
        return timeId;
    }

    public double getTotalSale() {
        return totalSale;
    }

    // Setters
    public void setTotalSale(double totalSale) {
        this.totalSale = totalSale;
    }

    public void setTimeId(int timeId) {
        this.timeId = timeId;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "orderId=" + orderId +
                ", orderDate='" + orderDate + '\'' +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", customerId=" + customerId +
                ", timeId=" + timeId +
                ", totalSale=" + totalSale +
                '}';
    }
}