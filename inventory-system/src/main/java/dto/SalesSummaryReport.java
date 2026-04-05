package dto;

public class SalesSummaryReport {

    private Long   productId;
    private String productName;
    private int    totalSalesCount;
    private int    totalQuantitySold;
    private double averageQuantitySold;
    private String latestSaleDate;

    public SalesSummaryReport(Long productId,
                               String productName,
                               int totalSalesCount,
                               int totalQuantitySold,
                               double averageQuantitySold,
                               String latestSaleDate) {
        this.productId          = productId;
        this.productName        = productName;
        this.totalSalesCount    = totalSalesCount;
        this.totalQuantitySold  = totalQuantitySold;
        this.averageQuantitySold = averageQuantitySold;
        this.latestSaleDate     = latestSaleDate;
    }

    public Long   getProductId()           { return productId; }
    public String getProductName()         { return productName; }
    public int    getTotalSalesCount()     { return totalSalesCount; }
    public int    getTotalQuantitySold()   { return totalQuantitySold; }
    public double getAverageQuantitySold() { return averageQuantitySold; }
    public String getLatestSaleDate()      { return latestSaleDate; }
}