package com.metro.meshjoin;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProductReader {
    private String filePath;

    public ProductReader(String filePath) {
        this.filePath = "C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/products_data.csv";
    }

    public List<Product> readProducts() {
        List<Product> products = new ArrayList<>();
        String line;
        String csvSplitBy = ",";

        try (BufferedReader br = new BufferedReader(new FileReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/products_data.csv"))) {
            // Skip header row
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] values = line.split(csvSplitBy);

                // Ensure there are enough columns in the CSV
                if (values.length < 7) {
                    System.err.println("Invalid CSV row: " + line);
                    continue; // Skip invalid rows
                }

                try {
                    // Construct a Product object
                    Product product = new Product(
                        Integer.parseInt(values[0]),  // ProductID
                        values[1],                     // ProductName
                        Double.parseDouble(values[2]), // ProductPrice
                        Integer.parseInt(values[3]),   // SupplierID
                        values[4],                     // SupplierName
                        Integer.parseInt(values[5]),   // StoreID
                        values[6]                      // StoreName
                    );
                    products.add(product);
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing row: " + line);
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
            e.printStackTrace();
        }

        return products;
    }
}