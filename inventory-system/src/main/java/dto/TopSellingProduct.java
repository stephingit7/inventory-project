package dto;

public class TopSellingProduct {

    private Long   productId;
    private String productName;
    private int    totalQuantitySold;
    private int    rank;

    public TopSellingProduct(Long productId,
                              String productName,
                              int totalQuantitySold,
                              int rank) {
        this.productId        = productId;
        this.productName      = productName;
        this.totalQuantitySold = totalQuantitySold;
        this.rank             = rank;
    }

    public Long   getProductId()          { return productId; }
    public String getProductName()        { return productName; }
    public int    getTotalQuantitySold()  { return totalQuantitySold; }
    public int    getRank()               { return rank; }
}