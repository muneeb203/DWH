package com.metro.meshjoin;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TimeDimensionReader {
    private String filePath;

    public TimeDimensionReader(String filePath) {
        this.filePath = "C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/time_data.csv";
    }

    public List<TimeDimension> readTimeDimensions() {
        List<TimeDimension> timeDimensions = new ArrayList<>();
        String line;
        String csvSplitBy = ",";

        try (BufferedReader br = new BufferedReader(new FileReader("C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/time_data.csv"))) {
            // Skip header row
            br.readLine();

            while ((line = br.readLine()) != null) {
                // Split CSV line into values
                String[] values = line.split(csvSplitBy);

                // Ensure the correct number of columns are present
                if (values.length < 7) {
                    System.err.println("Invalid CSV row: " + line);
                    continue; // Skip invalid rows
                }

                // Construct a TimeDimension object
                try {
                    TimeDimension timeDimension = new TimeDimension(
                            Integer.parseInt(values[0]), // TimeID
                            values[1],                  // OrderDate
                            values[2],                  // OrderTime
                            values[3],                  // DayOfWeek
                            Integer.parseInt(values[4]),// Month
                            Integer.parseInt(values[5]),// Year
                            Integer.parseInt(values[6]) // Quarter
                    );
                    timeDimensions.add(timeDimension);
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing row: " + line);
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
            e.printStackTrace();
        }

        return timeDimensions;
    }
}