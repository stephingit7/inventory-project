package service;

import dto.InventoryDecisionDTO;
import exception.ForecastUnavailableException;
import exception.ResourceNotFoundException;
import model.Product;
import model.StockStatus;
import repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DecisionService {

    private final ProductRepository productRepository;
    private final ForecastService   forecastService;

    public DecisionService(ProductRepository productRepository,
                           ForecastService forecastService) {
        this.productRepository = productRepository;
        this.forecastService   = forecastService;
    }

    // ─── Main Entry Point — returns DTO ──────────────────────────
    public InventoryDecisionDTO evaluate(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        double  predictedDemand  = getPredictedDemand(productId);
        double  currentStock     = product.getCurrentStock();
        int     leadTime         = product.getLeadTime();
        double  reorderPoint     = predictedDemand * leadTime;
        boolean reorderRequired  = currentStock < reorderPoint;
        double  reorderQuantity  = reorderRequired ? reorderPoint - currentStock : 0;
        String  status           = determineStatus(currentStock, reorderPoint);

        return InventoryDecisionDTO.builder()
                .productId(product.getId())
                .productName(product.getName())
                .currentStock(currentStock)
                .leadTime(leadTime)
                .predictedDemand(predictedDemand)
                .reorderPoint(reorderPoint)
                .reorderRequired(reorderRequired)
                .reorderQuantity(reorderQuantity)
                .status(status)
                .build();
    }

    // ─── Used by ReportingService — returns Map<String, Object> ──
    public Map<String, Object> evaluateAsMap(Long productId) {

        InventoryDecisionDTO dto = evaluate(productId);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("productId",       dto.getProductId());
        map.put("productName",     dto.getProductName());
        map.put("currentStock",    dto.getCurrentStock());
        map.put("leadTime",        dto.getLeadTime());
        map.put("predictedDemand", dto.getPredictedDemand());
        map.put("reorderPoint",    dto.getReorderPoint());
        map.put("reorderRequired", dto.isReorderRequired());
        map.put("reorderQuantity", dto.getReorderQuantity());
        map.put("status",          dto.getStatus());
        return map;
    }

    // ─── Extract predictedDemand from ForecastService Map ────────
    private double getPredictedDemand(Long productId) {
        try {
            Map<String, Object> forecast = forecastService.predictDemand(productId);

            if (forecast == null || !forecast.containsKey("predictedDemand")) {
                throw new ForecastUnavailableException(
                        "Forecast result missing 'predictedDemand' for product id: "
                        + productId);
            }

            return ((Number) forecast.get("predictedDemand")).doubleValue();

        } catch (ForecastUnavailableException e) {
            throw e;
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ForecastUnavailableException(
                    "Failed to retrieve forecast for product id: " + productId
                    + " — " + e.getMessage());
        }
    }

    // ─── Determine Stock Status ───────────────────────────────────
    private String determineStatus(double currentStock, double reorderPoint) {
        if (currentStock <= 0) {
            return StockStatus.CRITICAL.name();
        } else if (currentStock < reorderPoint) {
            return StockStatus.LOW.name();
        } else {
            return StockStatus.SAFE.name();
        }
    }
}