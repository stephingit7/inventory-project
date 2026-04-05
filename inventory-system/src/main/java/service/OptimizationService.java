package service;

import exception.ResourceNotFoundException;
import model.Product;
import repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class OptimizationService {

    private final ProductRepository productRepository;
    private final ForecastService   forecastService;

    public OptimizationService(ProductRepository productRepository,
                               ForecastService   forecastService) {
        this.productRepository = productRepository;
        this.forecastService   = forecastService;
    }

    // ─── Main Optimization Method ─────────────────────────────────
    public Map<String, Object> getOptimization(Long productId) {

        // 1. Fetch product details
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));

        // 2. Get predicted demand from ForecastService
        Map<String, Object> forecastResult =
                forecastService.predictDemand(productId);

        long predictedDemand = (long) forecastResult
                .get("predictedDemand");

        // 3. Get product details
        int currentStock = product.getCurrentStock();
        int leadTime     = product.getLeadTime();

        // 4. Calculate reorder point
        // Formula: Reorder Point = Predicted Demand × Lead Time
        long reorderPoint = predictedDemand * leadTime;

        // 5. Determine reorder decision
        boolean reorderRequired = currentStock < reorderPoint;

        // 6. Calculate reorder quantity
        long reorderQuantity = reorderRequired
                ? reorderPoint - currentStock : 0;

        // 7. Determine stock status
        String stockStatus = determineStockStatus(
                currentStock, reorderPoint);

        // 8. Build and return response
        return buildResponse(
                productId,
                product.getName(),
                currentStock,
                leadTime,
                predictedDemand,
                reorderPoint,
                reorderRequired,
                reorderQuantity,
                stockStatus,
                forecastResult.get("method").toString()
        );
    }

    // ─── Stock Status ─────────────────────────────────────────────
    private String determineStockStatus(int currentStock,
                                         long reorderPoint) {
        if (currentStock <= 0) {
            return "OUT_OF_STOCK";
        } else if (currentStock < reorderPoint * 0.5) {
            return "CRITICAL";
        } else if (currentStock < reorderPoint) {
            return "LOW";
        } else if (currentStock == reorderPoint) {
            return "AT_REORDER_POINT";
        } else {
            return "SUFFICIENT";
        }
    }

    // ─── Build Response ───────────────────────────────────────────
    private Map<String, Object> buildResponse(Long    productId,
                                               String  productName,
                                               int     currentStock,
                                               int     leadTime,
                                               long    predictedDemand,
                                               long    reorderPoint,
                                               boolean reorderRequired,
                                               long    reorderQuantity,
                                               String  stockStatus,
                                               String  forecastMethod) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productId",       productId);
        response.put("productName",     productName);
        response.put("currentStock",    currentStock);
        response.put("leadTime",        leadTime);
        response.put("predictedDemand", predictedDemand);
        response.put("reorderPoint",    reorderPoint);
        response.put("reorderRequired", reorderRequired);
        response.put("reorderQuantity", reorderQuantity);
        response.put("stockStatus",     stockStatus);
        response.put("forecastMethod",  forecastMethod);

        // ── ML-Ready: future fields placeholder ───────────────────
        response.put("safetyStock",    "Not yet implemented");
        response.put("eoq",            "Not yet implemented");
        response.put("mlOptimization", "Not yet implemented");

        return response;
    }
}