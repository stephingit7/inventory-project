package dto;

public class LowStockReport {

    private Long   productId;
    private String productName;
    private double currentStock;
    private double reorderPoint;
    private double reorderQuantity;
    private String status;

    public LowStockReport(Long productId,
                           String productName,
                           double currentStock,
                           double reorderPoint,
                           double reorderQuantity,
                           String status) {
        this.productId       = productId;
        this.productName     = productName;
        this.currentStock    = currentStock;
        this.reorderPoint    = reorderPoint;
        this.reorderQuantity = reorderQuantity;
        this.status          = status;
    }

    public Long   getProductId()        { return productId; }
    public String getProductName()      { return productName; }
    public double getCurrentStock()     { return currentStock; }
    public double getReorderPoint()     { return reorderPoint; }
    public double getReorderQuantity()  { return reorderQuantity; }
    public String getStatus()           { return status; }
}