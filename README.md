# Cafe Sales – Java + Power BI

Small project: a Java program creates a sales CSV for a 3-outlet cafe,
and a Power BI dashboard reads that CSV.

## Project structure
```
cafe-sales-powerbi/
├── src/CafeSalesExport.java   # Java code (OOP: abstract Order, DrinkOrder, PastryOrder)
├── data/cafe_sales.csv        # output file used by Power BI
├── powerbi/
│   ├── measures.dax           # DAX measures
│   ├── cafe-theme.json        # dashboard colour theme
│   └── CafeSales.pbix         # (add your dashboard file here)
└── README.md
```

## Run the Java code
Needs JDK 11 or above.
```
javac src/CafeSalesExport.java -d out
java -cp out CafeSalesExport
```
(or on JDK 21: `java src/CafeSalesExport.java`)

This writes `data/cafe_sales.csv` (460 orders, 1 Oct – 10 Dec 2026).

## Build the dashboard
1. Power BI Desktop > Get Data > Text/CSV > `data/cafe_sales.csv`
2. Check `order_date` is Date type, `total` / `unit_price` are Decimal.
3. Modeling > New measure: paste from `powerbi/measures.dax`
4. View > Themes > Browse for themes > `powerbi/cafe-theme.json`
5. Add visuals:
   - Cards: Total Revenue, Total Orders, Avg Order Value
   - Line chart: order_date (Month) vs Total Revenue
   - Bar chart: item vs Total Revenue (Top 5)
   - Donut: payment vs Total Orders
   - Clustered column: store vs Total Revenue
   - Slicers: order_date, category
6. Save as `powerbi/CafeSales.pbix`

## Tools
Java, Power BI Desktop, DAX, Git
