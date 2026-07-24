	CREATE DATABASE dwh_proj;
	USE dwh_proj;

	-- Drop existing schema if it existssales_fact
	DROP TABLE IF EXISTS Sales_Fact;
	DROP TABLE IF EXISTS Customers_Dim;
	DROP TABLE IF EXISTS Products_Dim;
	DROP TABLE IF EXISTS Time_Dim;

	-- Create Customers Dimension Table
	CREATE TABLE Customers_Dim (
		CustomerID INT PRIMARY KEY,
		CustomerName VARCHAR(255),
		Gender VARCHAR(50)
	);

	-- Create Products Dimension Table
	CREATE TABLE Products_Dim (
		ProductID INT PRIMARY KEY,
		ProductName VARCHAR(255),
		ProductPrice DECIMAL(10, 2),
		SupplierID INT,
		SupplierName VARCHAR(255),
		StoreID INT,
		StoreName VARCHAR(255)
	);

	-- Create Time Dimension Table
	CREATE TABLE Time_Dim (
		TimeID INT AUTO_INCREMENT PRIMARY KEY,
		OrderDate DATE,
		OrderTime TIME,
		DayOfWeek VARCHAR(10),
		Month INT,
		Year INT,
		Quarter INT
	);


	-- Create Sales Fact Table
	CREATE TABLE Sales_Fact (
		OrderID INT PRIMARY KEY,
		ProductID INT,
		CustomerID INT,
		TimeID INT,
		Quantity INT,
		TotalSale DECIMAL(15, 2),
		FOREIGN KEY (ProductID) REFERENCES Products_Dim(ProductID),
		FOREIGN KEY (CustomerID) REFERENCES Customers_Dim(CustomerID),
		FOREIGN KEY (TimeID) REFERENCES Time_Dim(TimeID)
	);

	-- Load data into Customers_Dim
	LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/customers_data.csv'
	INTO TABLE Customers_Dim
	FIELDS TERMINATED BY ','
	ENCLOSED BY '"'
	LINES TERMINATED BY '\n'
	IGNORE 1 ROWS
	(CustomerID, CustomerName, Gender);

	-- Load data into Products_Dim
	LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/products_data.csv'
	INTO TABLE Products_Dim
	FIELDS TERMINATED BY ','
	ENCLOSED BY '"'
	LINES TERMINATED BY '\n'
	IGNORE 1 ROWS
	(ProductID, ProductName, @price, SupplierID, SupplierName, StoreID, StoreName)
	SET ProductPrice = REPLACE(@price, '$', '');

	-- Load data into Time_Dim
	-- Assuming `transactions.csv` contains a column for TimeID or can be derived
	LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/transactions.csv'
	INTO TABLE Time_Dim
	FIELDS TERMINATED BY ','
	ENCLOSED BY '"'
	LINES TERMINATED BY '\n'
	IGNORE 1 ROWS
	(@Unused1, @OrderDateTime, @Unused3, @Unused4, @Unused5, @Unused6)
	SET 
		OrderDate = STR_TO_DATE(SUBSTRING_INDEX(@OrderDateTime, ' ', 1), '%Y-%m-%d'),
		OrderTime = SUBSTRING_INDEX(@OrderDateTime, ' ', -1),
		DayOfWeek = DAYNAME(OrderDate),
		Month = MONTH(OrderDate),
		Year = YEAR(OrderDate),
		Quarter = QUARTER(OrderDate);





	LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 9.1/Uploads/transactions.csv'
	INTO TABLE Time_Dim
	FIELDS TERMINATED BY ','
	ENCLOSED BY '"'
	LINES TERMINATED BY '\n'
	IGNORE 1 ROWS
	(@Unused1, @OrderDateTime, @Unused3, @Unused4, @Unused5, @Unused6)
	SET 
		OrderDate = STR_TO_DATE(SUBSTRING_INDEX(@OrderDateTime, ' ', 1), '%Y-%m-%d'),
		OrderTime = SUBSTRING_INDEX(@OrderDateTime, ' ', -1),
		DayOfWeek = DAYNAME(OrderDate),
		Month = MONTH(OrderDate),
		Year = YEAR(OrderDate),
		Quarter = QUARTER(OrderDate);










-- Q1: Top Revenue-Generating Products on Weekdays and Weekends with Monthly Drill-Down
SELECT 
    p.ProductName,
    CASE 
        WHEN DAYOFWEEK(td.OrderDate) IN (1, 7) THEN 'Weekend' 
        ELSE 'Weekday' 
    END AS SalesType,
    MONTH(td.OrderDate) AS SaleMonth,
    SUM(sf.TotalSale) AS TotalRevenue
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
WHERE 
    YEAR(td.OrderDate) = 2023 -- Replace 2023 with your desired year
GROUP BY 
    p.ProductName, SalesType, SaleMonth
ORDER BY 
    TotalRevenue DESC
LIMIT 5; -- Top 5 products







-- Q2: Trend Analysis of Store Revenue Growth Rate Quarterly for 2017
SELECT 
    s.StoreName,
    QUARTER(td.OrderDate) AS SaleQuarter,
    SUM(sf.TotalSale) AS TotalRevenue,
    (SUM(sf.TotalSale) - LAG(SUM(sf.TotalSale)) OVER (PARTITION BY s.StoreName ORDER BY QUARTER(td.OrderDate))) / 
    NULLIF(LAG(SUM(sf.TotalSale)) OVER (PARTITION BY s.StoreName ORDER BY QUARTER(td.OrderDate)), 0) * 100 AS RevenueGrowthRate
FROM 
    Sales_Fact sf
JOIN 
    Stores_Dim s ON sf.StoreID = s.StoreID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
WHERE 
    YEAR(td.OrderDate) = 2017
GROUP BY 
    s.StoreName, SaleQuarter
ORDER BY 
    s.StoreName, SaleQuarter;








-- Q3: Detailed Supplier Sales Contribution by Store and Product Name
SELECT 
    st.StoreName,
    p.SupplierName,
    SUM(sf.TotalSale) AS TotalSales
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Stores_Dim st ON sf.StoreID = st.StoreID
GROUP BY 
    st.StoreName, p.SupplierName
ORDER BY 
    st.StoreName, p.SupplierName;







-- Q4: Seasonal Analysis of Product Sales Using Dynamic Drill-Down
SELECT 
    p.ProductName,
    SUM(sf.TotalSale) AS TotalSales,
    CASE 
        WHEN MONTH(td.OrderDate) IN (3, 4, 5) THEN 'Spring'
        WHEN MONTH(td.OrderDate) IN (6, 7, 8) THEN 'Summer'
        WHEN MONTH(td.OrderDate) IN (9, 10, 11) THEN 'Fall'
        WHEN MONTH(td.OrderDate) IN (12, 1, 2) THEN 'Winter'
    END AS Season
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
GROUP BY 
    p.ProductName, Season
ORDER BY 
    Season, TotalSales DESC;











-- Q5: Store-Wise and Supplier-Wise Monthly Revenue Volatility
SELECT 
    st.StoreName,
    p.SupplierName,
    MONTH(td.OrderDate) AS SaleMonth,
    YEAR(td.OrderDate) AS SaleYear,
    SUM(sf.TotalSale) AS TotalSales,
    (SUM(sf.TotalSale) - LAG(SUM(sf.TotalSale)) OVER (PARTITION BY st.StoreName, p.SupplierName ORDER BY YEAR(td.OrderDate), MONTH(td.OrderDate))) / 
    NULLIF(LAG(SUM(sf.TotalSale)) OVER (PARTITION BY st.StoreName, p.SupplierName ORDER BY YEAR(td.OrderDate), MONTH(td.OrderDate)), 0) * 100 AS RevenueVolatility
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Stores_Dim st ON sf.StoreID = st.StoreID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
GROUP BY 
    st.StoreName, p.SupplierName, SaleMonth, SaleYear
ORDER BY 
    st.StoreName, p.SupplierName, SaleYear, SaleMonth;








-- Q6: Top 5 Products Purchased Together Across Multiple Orders (Product Affinity Analysis)
SELECT 
    sf1.ProductID AS Product1,
    sf2.ProductID AS Product2,
    COUNT(*) AS PurchaseCount
FROM 
    Sales_Fact sf1
JOIN 
    Sales_Fact sf2 ON sf1.OrderID = sf2.OrderID AND sf1.ProductID < sf2.ProductID
GROUP BY 
    sf1.ProductID, sf2.ProductID
ORDER BY 
    PurchaseCount DESC
LIMIT 5; -- Top 5 product pairs












-- Q7: Yearly Revenue Trends by Store, Supplier, and Product with ROLLUP
SELECT 
    st.StoreName,
    p.SupplierName,
    p.ProductName,
    YEAR(td.OrderDate) AS SaleYear,
    SUM(sf.TotalSale) AS TotalRevenue
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Stores_Dim st ON sf.StoreID = st.StoreID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
GROUP BY 
    st.StoreName, p.SupplierName, p.ProductName, SaleYear WITH ROLLUP
ORDER BY 
    st.StoreName, p.SupplierName, p.ProductName, SaleYear;













-- Q8: Revenue and Volume-Based Sales Analysis for Each Product for H1 and H2
SELECT 
    p.ProductName,
    SUM(CASE WHEN MONTH(td.OrderDate) <= 6 THEN sf.TotalSale ELSE 0 END) AS H1_TotalRevenue,
    SUM(CASE WHEN MONTH(td.OrderDate) > 6 THEN sf.TotalSale ELSE 0 END) AS H2_TotalRevenue,
    SUM(sf.TotalSale) AS AnnualTotalRevenue
FROM 
    Sales_Fact sf
JOIN 
    Products_Dim p ON sf.ProductID = p.ProductID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
GROUP BY 
    p.ProductName;










-- Q9: Identify High Revenue Spikes in Product Sales and Highlight Outliers
WITH DailyAverage AS (
    SELECT 
        ProductID,
        AVG(TotalSale) AS AvgSales
    FROM 
        Sales_Fact
    GROUP BY 
        ProductID
),
SalesWithSpike AS (
    SELECT 
        sf.ProductID,
        td.OrderDate,
        SUM(sf.TotalSale) AS DailyTotalSale,
        da.AvgSales,
        (SUM(sf.TotalSale) - da.AvgSales) / da.AvgSales * 100 AS SpikePercentage
    FROM 
        Sales_Fact sf
    JOIN 
        DailyAverage da ON sf.ProductID = da.ProductID
    JOIN 
        Time_Dim td ON sf.TimeID = td.TimeID
    GROUP BY 
        sf.ProductID, td.OrderDate
)
SELECT 
    *
FROM 
    SalesWithSpike
WHERE 
    SpikePercentage > 100; -- Flagging spikes where sales exceed twice the average












-- Q10: Create a View STORE_QUARTERLY_SALES for Optimized Sales Analysis
CREATE VIEW STORE_QUARTERLY_SALES AS
SELECT 
    st.StoreName,
    QUARTER(td.OrderDate) AS SaleQuarter,
    YEAR(td.OrderDate) AS SaleYear,
    SUM(sf.TotalSale) AS TotalRevenue
FROM 
    Sales_Fact sf
JOIN 
    Stores_Dim st ON sf.StoreID = st.StoreID
JOIN 
    Time_Dim td ON sf.TimeID = td.TimeID
GROUP BY 
    st.StoreName, SaleQuarter, SaleYear
ORDER BY 
    st.StoreName, SaleYear, SaleQuarter;