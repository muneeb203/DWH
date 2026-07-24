package com.metro.meshjoin;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            // Extract Phase
            TransactionReader transactionReader = new TransactionReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/transactions.csv");
            List<Transaction> transactions = transactionReader.readTransactions(); // Read as a List<Transaction>

            ProductReader productReader = new ProductReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/products_data.csv");
            List<Product> products = productReader.readProducts(); // Read as a List<Product>

            TimeDimensionReader timeReader = new TimeDimensionReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/time_data.csv");
            List<TimeDimension> timeDimensions = timeReader.readTimeDimensions(); // Read as a List<TimeDimension>

            // Perform Transformation (MESHJOIN)
            try (Connection connection = DatabaseConnection.getConnection()) {
                // Create MeshJoinProcessor
                MeshJoinProcessor processor = new MeshJoinProcessor(transactions, products, timeDimensions, connection);

                // Perform the ETL process
                processor.performETL();

                // Load Data into Sales_Fact
                DatabaseLoader loader = new DatabaseLoader(connection);
                loader.loadSalesFact(transactions); // Pass enriched transactions to the loader
            }

            System.out.println("ETL process completed successfully.");
        } catch (SQLException e) {
            System.err.println("Error during ETL process: " + e.getMessage());
            e.printStackTrace();
        }
    }
}