package com.metro.meshjoin;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TransactionReader {
    private String filePath;

    public TransactionReader(String filePath) {
        this.filePath = "C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/transactions.csv";
    }

    public List<Transaction> readTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String line;
        String csvSplitBy = ",";

        try (BufferedReader br = new BufferedReader(new FileReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/transactions.csv"))) {
            // Skip header
            br.readLine();

            while ((line = br.readLine()) != null) {
                // Split CSV line into values
                String[] values = line.split(csvSplitBy);

                // Ensure the correct number of columns are present
                if (values.length < 6) {
                    System.err.println("Invalid CSV row: " + line);
                    continue; // Skip invalid rows
                }

                // Construct a Transaction object
                try {
                    Transaction transaction = new Transaction(
                            Integer.parseInt(values[0]),  // Order ID
                            values[1],                    // Order Date
                            Integer.parseInt(values[2]),  // ProductID
                            Integer.parseInt(values[3]),  // Quantity Ordered
                            Integer.parseInt(values[4]),  // Customer ID
                            Integer.parseInt(values[5])   // Time ID
                    );
                    transactions.add(transaction);
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing row: " + line);
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
            e.printStackTrace();
        }

        return transactions;
    }
}