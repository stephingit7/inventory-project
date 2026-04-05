package service;

import dto.ForecastSummaryReport;
import dto.LowStockReport;
import dto.ProductSummaryReport;
import dto.SalesSummaryReport;
import dto.TopSellingProduct;
import exception.ResourceNotFoundException;
import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ReportingService {

    private final ProductRepository productRepository;
    private final SalesRepository   salesRepository;
    private final ForecastService   forecastService;
    private final DecisionService   decisionService;

    public ReportingService(ProductRepository productRepository,
                             SalesRepository   salesRepository,
                             ForecastService   forecastService,
                             DecisionService   decisionService) {
        this.productRepository = productRepository;
        this.salesRepository   = salesRepository;
        this.forecastService   = forecastService;
        this.decisionService   = decisionService;
    }

    // ─── A. Product Summary Report ────────────────────────────────
    public ProductSummaryReport getProductSummary() {

        List<Product> all = productRepository.findAll();

        List<Map<String, Object>> productList = all.stream()
                .map(p -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("productId",    p.getId());
                    entry.put("productName",  p.getName());
                    entry.put("currentStock", p.getCurrentStock());
                    entry.put("leadTime",     p.getLeadTime());
                    return entry;
                })
                .collect(Collectors.toList());

        return new ProductSummaryReport(all.size(), productList);
    }

    // ─── B. Low Stock Report ──────────────────────────────────────
    public List<LowStockReport> getLowStockReport() {

        List<Product> all = productRepository.findAll();
        List<LowStockReport> lowStockList = new ArrayList<>();

        for (Product product : all) {
            try {
                // Reuse DecisionService to get status and reorder info
                Map<String, Object> decision =
                        decisionService.evaluateAsMap(product.getId());

                String status = (String) decision.get("status");

                // Include only LOW or CRITICAL products
                if ("LOW".equals(status) || "CRITICAL".equals(status)) {
                    lowStockList.add(new LowStockReport(
                            product.getId(),
                            product.getName(),
                            ((Number) decision.get("currentStock")).doubleValue(),
                            ((Number) decision.get("reorderPoint")).doubleValue(),
                            ((Number) decision.get("reorderQuantity")).doubleValue(),
                            status
                    ));
                }
            } catch (Exception e) {
                // Skip products where forecast is unavailable — don't break the whole report
            }
        }

        // Sort: CRITICAL first, then LOW
        lowStockList.sort(Comparator.comparing(r ->
                "CRITICAL".equals(r.getStatus()) ? 0 : 1));

        return lowStockList;
    }

    // ─── C. Sales Summary by Product ─────────────────────────────
    public SalesSummaryReport getSalesSummary(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        List<SalesData> sales =
                salesRepository.findByProductOrderByDateAsc(product);

        if (sales == null || sales.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No sales data found for product: " + product.getName());
        }

        int totalCount    = sales.size();
        int totalQty      = sales.stream()
                                 .mapToInt(SalesData::getQuantitySold)
                                 .sum();
        double avgQty     = sales.stream()
                                 .mapToInt(SalesData::getQuantitySold)
                                 .average()
                                 .orElse(0.0);
        // Latest date is last entry since list is ordered ASC
        String latestDate = sales.get(sales.size() - 1)
                                 .getDate().toString();

        return new SalesSummaryReport(
                productId,
                product.getName(),
                totalCount,
                totalQty,
                Math.round(avgQty * 100.0) / 100.0,
                latestDate
        );
    }

    // ─── D. Forecast Summary ──────────────────────────────────────
    public ForecastSummaryReport getForecastSummary(Long productId) {

        // Validate product exists first
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        // Reuse ForecastService — returns Map<String, Object>
        Map<String, Object> forecast = forecastService.predictDemand(productId);

        long   predictedDemand = ((Number) forecast.get("predictedDemand")).longValue();
        String method          = (String) forecast.getOrDefault("method", "N/A");
        String source          = (String) forecast.getOrDefault("source", "N/A");

        return new ForecastSummaryReport(
                productId,
                product.getName(),
                predictedDemand,
                method,
                source
        );
    }

    // ─── E. Top Selling Products ──────────────────────────────────
    public List<TopSellingProduct> getTopSellingProducts() {

        List<Product> all = productRepository.findAll();

        // Aggregate total quantity sold per product
        List<Map.Entry<Product, Integer>> aggregated = new ArrayList<>();

        for (Product product : all) {
            List<SalesData> sales =
                    salesRepository.findByProductOrderByDateAsc(product);

            if (sales != null && !sales.isEmpty()) {
                int total = sales.stream()
                                 .mapToInt(SalesData::getQuantitySold)
                                 .sum();
                aggregated.add(Map.entry(product, total));
            }
        }

        // Sort descending by total quantity sold
        aggregated.sort((a, b) -> b.getValue() - a.getValue());

        // Assign rank and map to DTO
        AtomicInteger rank = new AtomicInteger(1);
        return aggregated.stream()
                .map(e -> new TopSellingProduct(
                        e.getKey().getId(),
                        e.getKey().getName(),
                        e.getValue(),
                        rank.getAndIncrement()
                ))
                .collect(Collectors.toList());
    }
}