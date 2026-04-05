package service;

import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class MLService {

    private final RestTemplate      restTemplate;
    private final SalesRepository   salesRepository;
    private final ProductRepository productRepository;

    // ─── ML API URL (configurable via application.properties) ─────
    @Value("${ml.api.url:http://localhost:5000/predict}")
    private String mlApiUrl;

    public MLService(RestTemplate      restTemplate,
                     SalesRepository   salesRepository,
                     ProductRepository productRepository) {
        this.restTemplate      = restTemplate;
        this.salesRepository   = salesRepository;
        this.productRepository = productRepository;
    }

    // ─── Main ML Prediction Method ────────────────────────────────
    public Map<String, Object> getPrediction(Long productId) {

        // 1. Fetch product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));

        // 2. Fetch sales data
        List<SalesData> salesData =
                salesRepository.findByProductOrderByDateAsc(product);

        if (salesData.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No sales data found for product: "
                    + product.getName());
        }

        // 3. Convert to ML-ready JSON format
        List<Map<String, Object>> payload = buildPayload(salesData);

        // 4. Send to Python ML API and get prediction
        return callMLApi(productId, product.getName(), payload);
    }

    // ─── Build ML Payload ─────────────────────────────────────────
    private List<Map<String, Object>> buildPayload(
            List<SalesData> salesData) {

        List<Map<String, Object>> payload = new ArrayList<>();

        for (SalesData sale : salesData) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("date",     sale.getDate().toString());
            entry.put("quantity", sale.getQuantitySold());
            payload.add(entry);
        }

        return payload;
    }

    // ─── Call Python ML API ───────────────────────────────────────
    private Map<String, Object> callMLApi(Long   productId,
                                           String productName,
                                           List<Map<String, Object>> payload) {

        // Build request body
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("productId",   productId);
        requestBody.put("productName", productName);
        requestBody.put("salesData",   payload);

        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        // Call Python API
        ResponseEntity<Map> response = restTemplate.postForEntity(
                mlApiUrl, request, Map.class);

        // Extract prediction
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("productId",      productId);
        result.put("productName",    productName);
        result.put("predictedDemand",
                response.getBody().get("predictedDemand"));
        result.put("method",         "ML Model");
        result.put("mlApiUrl",       mlApiUrl);

        return result;
    }

    // ─── Check if ML API is available ────────────────────────────
    public boolean isMLServiceAvailable() {
        try {
            String healthUrl = mlApiUrl
                    .replace("/predict", "/health");
            ResponseEntity<String> response =
                    restTemplate.getForEntity(
                            healthUrl, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }
}