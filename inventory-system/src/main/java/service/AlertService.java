package service;

import dto.AlertItem;
import dto.AlertResponse;
import exception.ResourceNotFoundException;
import model.AlertSeverity;
import model.AlertType;
import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AlertService {

    // ─── Configurable thresholds ──────────────────────────────────
    private static final int    SALES_DATA_MINIMUM    = 3;
    private static final double HIGH_DEMAND_THRESHOLD = 50.0;

    private final ProductRepository productRepository;
    private final SalesRepository   salesRepository;
    private final ForecastService   forecastService;
    private final DecisionService   decisionService;

    public AlertService(ProductRepository productRepository,
                        SalesRepository   salesRepository,
                        ForecastService   forecastService,
                        DecisionService   decisionService) {
        this.productRepository = productRepository;
        this.salesRepository   = salesRepository;
        this.forecastService   = forecastService;
        this.decisionService   = decisionService;
    }

    // ─── Alerts for a single product ─────────────────────────────
    public AlertResponse getAlertsForProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        List<AlertItem> alerts = generateAlerts(product);

        return new AlertResponse(product.getId(), product.getName(), alerts);
    }

    // ─── Alerts for all products ──────────────────────────────────
    public List<AlertResponse> getAllAlerts() {

        List<Product> all = productRepository.findAll();
        List<AlertResponse> responses = new ArrayList<>();

        for (Product product : all) {
            List<AlertItem> alerts = generateAlerts(product);
            // Only include products that have at least one alert
            if (!alerts.isEmpty()) {
                responses.add(new AlertResponse(
                        product.getId(),
                        product.getName(),
                        alerts));
            }
        }

        // Sort: products with the most alerts first
        responses.sort((a, b) -> b.getTotalAlerts() - a.getTotalAlerts());

        return responses;
    }

    // ─── Core alert generation logic ──────────────────────────────
    private List<AlertItem> generateAlerts(Product product) {

        List<AlertItem> alerts = new ArrayList<>();

        checkStockAlerts(product, alerts);
        checkSalesDataAlert(product, alerts);
        checkForecastAlerts(product, alerts);

        return alerts;
    }

    // ─── A & B: Stock level alerts ────────────────────────────────
    private void checkStockAlerts(Product product, List<AlertItem> alerts) {

        try {
            Map<String, Object> decision =
                    decisionService.evaluateAsMap(product.getId());

            double currentStock    = ((Number) decision.get("currentStock")).doubleValue();
            double reorderPoint    = ((Number) decision.get("reorderPoint")).doubleValue();
            boolean reorderRequired = (Boolean) decision.get("reorderRequired");

            // A. Critical stock alert
            if (currentStock <= 0) {
                alerts.add(new AlertItem(
                        AlertType.CRITICAL_STOCK,
                        "Critical stock alert: Product is out of stock.",
                        AlertSeverity.CRITICAL));
            }
            // B. Low stock alert
            else if (currentStock < reorderPoint) {
                alerts.add(new AlertItem(
                        AlertType.LOW_STOCK,
                        "Low stock alert: Reorder recommended.",
                        AlertSeverity.HIGH));
            }

            // Reorder required alert (complements LOW_STOCK with quantity detail)
            if (reorderRequired) {
                double reorderQty = ((Number) decision.get("reorderQuantity")).doubleValue();
                alerts.add(new AlertItem(
                        AlertType.REORDER_REQUIRED,
                        "Reorder required: " + (int) reorderQty
                                + " units needed to meet demand.",
                        AlertSeverity.HIGH));
            }

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            // Forecast unavailable — stock alerts cannot be computed
            // Sales data alert will handle the notification below
        }
    }

    // ─── D: Insufficient sales data alert ────────────────────────
    private void checkSalesDataAlert(Product product, List<AlertItem> alerts) {

        List<SalesData> sales =
                salesRepository.findByProductOrderByDateAsc(product);

        int count = (sales == null) ? 0 : sales.size();

        if (count < SALES_DATA_MINIMUM) {
            alerts.add(new AlertItem(
                    AlertType.INSUFFICIENT_DATA,
                    "Insufficient sales data for reliable forecasting. "
                            + "Found " + count + " record(s), minimum required: "
                            + SALES_DATA_MINIMUM + ".",
                    AlertSeverity.LOW));
        }
    }

    // ─── C: High demand alert ─────────────────────────────────────
    private void checkForecastAlerts(Product product, List<AlertItem> alerts) {

        try {
            Map<String, Object> forecast =
                    forecastService.predictDemand(product.getId());

            if (forecast == null || !forecast.containsKey("predictedDemand")) {
                return;
            }

            double predictedDemand =
                    ((Number) forecast.get("predictedDemand")).doubleValue();

            if (predictedDemand > HIGH_DEMAND_THRESHOLD) {
                alerts.add(new AlertItem(
                        AlertType.HIGH_DEMAND,
                        "High demand alert: Predicted demand of "
                                + (int) predictedDemand
                                + " units is above normal level (threshold: "
                                + (int) HIGH_DEMAND_THRESHOLD + ").",
                        AlertSeverity.MEDIUM));
            }

        } catch (Exception e) {
            // Forecast unavailable — skip high demand check silently
            // INSUFFICIENT_DATA alert already covers this scenario
        }
    }
}