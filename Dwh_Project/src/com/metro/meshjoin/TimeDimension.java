package com.metro.meshjoin;

public class TimeDimension {
    private int timeId;          // Unique ID for the time dimension
    private String orderDate;    // Order date (e.g., "2023-10-01")
    private String orderTime;    // Order time (e.g., "15:30:00")
    private String dayOfWeek;    // Name of the day (e.g., "Monday")
    private int month;           // Month number (e.g., 10 for October)
    private int year;            // Year number (e.g., 2023)
    private int quarter;         // Quarter number (e.g., 1 for Q1, 2 for Q2)

    // Constructor matching the arguments in TimeDimensionReader
    public TimeDimension(int timeId, String orderDate, String orderTime, String dayOfWeek, int month, int year, int quarter) {
        this.timeId = timeId;
        this.orderDate = orderDate;
        this.orderTime = orderTime;
        this.dayOfWeek = dayOfWeek;
        this.month = month;
        this.year = year;
        this.quarter = quarter;
    }

    // Getters
    public int getTimeId() {
        return timeId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public int getQuarter() {
        return quarter;
    }

    @Override
    public String toString() {
        return "TimeDimension{" +
                "timeId=" + timeId +
                ", orderDate='" + orderDate + '\'' +
                ", orderTime='" + orderTime + '\'' +
                ", dayOfWeek='" + dayOfWeek + '\'' +
                ", month=" + month +
                ", year=" + year +
                ", quarter=" + quarter +
                '}';
    }
}