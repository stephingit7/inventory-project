package dto;

import java.util.List;
import java.util.Map;

public class ProductSummaryReport {

    private int totalProducts;
    private List<Map<String, Object>> products;

    public ProductSummaryReport(int totalProducts,
                                 List<Map<String, Object>> products) {
        this.totalProducts = totalProducts;
        this.products      = products;
    }

    public int getTotalProducts()               { return totalProducts; }
    public List<Map<String, Object>> getProducts() { return products; }
}