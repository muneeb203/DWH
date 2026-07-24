package com.metro.meshjoin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MeshJoinProcessor {
    private List<Transaction> transactions;
    private List<Product> products;
    private Map<Integer, Double> productPrices; // ProductID -> ProductPrice map
    private Map<String, Integer> timeDimension; // OrderDate -> TimeID map
    private Connection connection; // Used for dynamic Time_Dim insertion

    public MeshJoinProcessor(List<Transaction> transactions, List<Product> products, List<TimeDimension> timeDimensions, Connection connection) {
        this.transactions = transactions;
        this.products = products;
        this.connection = connection;

        // Create a map of ProductID -> ProductPrice for fast lookup
        productPrices = new HashMap<>();
        for (Product product : products) {
            productPrices.put(product.getProductId(), product.getProductPrice());
        }

        // Create a map of OrderDate -> TimeID for fast lookup
        timeDimension = new HashMap<>();
        for (TimeDimension timeDim : timeDimensions) {
            timeDimension.put(timeDim.getOrderDate(), timeDim.getTimeId());
        }
    }

    public void performETL() {
        System.out.println("MESHJOIN process started.");

        for (Transaction transaction : transactions) {
            try {
                // Enrich transactions with ProductPrice and compute TotalSale
                double productPrice = productPrices.getOrDefault(transaction.getProductId(), 0.0);
                transaction.setTotalSale(productPrice * transaction.getQuantity());

                // Assign TimeID based on OrderDate
                String orderDate = transaction.getOrderDate();
                int timeId = getOrInsertTimeID(orderDate); // Dynamically handle missing dates
                transaction.setTimeId(timeId);

                System.out.println("Enriched transaction: " + transaction);
            } catch (SQLException e) {
                System.err.println("Error during ETL for transaction: " + transaction);
                e.printStackTrace();
            }
        }

        System.out.println("MESHJOIN process completed.");
    }

    private int getOrInsertTimeID(String orderDate) throws SQLException {
        if (!timeDimension.containsKey(orderDate)) {
            System.out.println("OrderDate " + orderDate + " not found in Time_Dim. Inserting...");
            String insertTimeDimSql = "INSERT INTO Time_Dim (OrderDate) VALUES (?)";
            try (PreparedStatement pstmt = connection.prepareStatement(insertTimeDimSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, orderDate);
                pstmt.executeUpdate();

                // Retrieve the generated TimeID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int generatedTimeId = rs.getInt(1);
                    timeDimension.put(orderDate, generatedTimeId); // Update the map
                    return generatedTimeId;
                } else {
                    throw new SQLException("Failed to retrieve generated TimeID for OrderDate: " + orderDate);
                }
            }
        }

        return timeDimension.get(orderDate);
    }
}