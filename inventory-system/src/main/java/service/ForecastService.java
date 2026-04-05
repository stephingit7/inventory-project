package service;

import exception.ResourceNotFoundException;
import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ForecastService {

    // ─── Configurable window size ─────────────────────────────────
    private static final int DEFAULT_WINDOW = 3;

    private final SalesRepository   salesRepository;
    private final ProductRepository productRepository;
    private final MLService         mlService;

    public ForecastService(SalesRepository   salesRepository,
                           ProductRepository productRepository,
                           MLService         mlService) {
        this.salesRepository   = salesRepository;
        this.productRepository = productRepository;
        this.mlService         = mlService;
    }

    // ─── Main Forecast Method ─────────────────────────────────────
    public Map<String, Object> predictDemand(Long productId) {

        // ── Try ML Service first ──────────────────────────────────
        if (mlService.isMLServiceAvailable()) {
            try {
                Map<String, Object> mlResult =
                        mlService.getPrediction(productId);
                mlResult.put("source", "ML_MODEL");
                return mlResult;
            } catch (Exception e) {
                // ML call failed — fall through to moving average
                System.out.println(
                        "[ForecastService] ML API call failed: "
                        + e.getMessage()
                        + " → Falling back to Moving Average");
            }
        }

        // ── Fallback: Moving Average ──────────────────────────────
        return movingAverageForecast(productId);
    }

    // ─── Moving Average Forecast (Fallback) ───────────────────────
    private Map<String, Object> movingAverageForecast(Long productId) {

        // 1. Validate product exists
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));

        // 2. Fetch sales data ordered by date
        List<SalesData> salesData =
                salesRepository.findByProductOrderByDateAsc(product);

        // 3. Handle insufficient data
        if (salesData == null || salesData.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No sales data found for product: "
                    + product.getName()
                    + ". Please add sales records first.");
        }

        if (salesData.size() < DEFAULT_WINDOW) {
            throw new ResourceNotFoundException(
                    "Insufficient sales data for product: "
                    + product.getName()
                    + ". Need at least " + DEFAULT_WINDOW
                    + " records, found: " + salesData.size());
        }

        // 4. Take last N entries
        int size           = salesData.size();
        List<SalesData> window = salesData.subList(
                size - DEFAULT_WINDOW, size);

        // 5. Calculate moving average
        double average = window.stream()
                .mapToInt(SalesData::getQuantitySold)
                .average()
                .orElse(0.0);

        long predictedDemand = Math.round(average);

        // 6. Build response
        return buildResponse(productId, product.getName(),
                             predictedDemand, window, salesData);
    }

    // ─── Build Response ───────────────────────────────────────────
    private Map<String, Object> buildResponse(Long productId,
                                               String productName,
                                               long predictedDemand,
                                               List<SalesData> window,
                                               List<SalesData> allData) {

        List<Integer> usedValues = window.stream()
                .map(SalesData::getQuantitySold)
                .toList();

        List<Map<String, Object>> fullHistory = allData.stream()
                .map(s -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("date",         s.getDate().toString());
                    entry.put("quantitySold", s.getQuantitySold());
                    return entry;
                })
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productId",       productId);
        response.put("productName",     productName);
        response.put("predictedDemand", predictedDemand);
        response.put("method",          "Moving Average (last "
                                        + DEFAULT_WINDOW + " entries)");
        response.put("source",          "MOVING_AVERAGE_FALLBACK");
        response.put("windowSize",      DEFAULT_WINDOW);
        response.put("valuesUsed",      usedValues);
        response.put("totalRecords",    allData.size());
        response.put("fullHistory",     fullHistory);

        return response;
    }
}