package com.metro.meshjoin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class DatabaseLoader {
    private Connection connection;

    public DatabaseLoader(Connection connection) {
        this.connection = connection;
    }

    public void loadSalesFact(List<Transaction> transactions) throws SQLException {
        String sql = "INSERT INTO Sales_Fact (OrderID, ProductID, CustomerID, TimeID, Quantity, TotalSale) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            for (Transaction transaction : transactions) {
                pstmt.setInt(1, transaction.getOrderId()); // OrderID
                pstmt.setInt(2, transaction.getProductId()); // ProductID
                pstmt.setInt(3, transaction.getCustomerId()); // CustomerID
                pstmt.setInt(4, transaction.getTimeId()); // TimeID
                pstmt.setInt(5, transaction.getQuantity()); // Quantity
                pstmt.setDouble(6, transaction.getTotalSale()); // TotalSale

                pstmt.addBatch();
            }
            pstmt.executeBatch(); // Execute all batches
            System.out.println("Data successfully loaded into Sales_Fact table.");
        } catch (SQLException e) {
            System.err.println("Error loading data into Sales_Fact: " + e.getMessage());
            e.printStackTrace();
        }
    }
}