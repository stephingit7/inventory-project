package service;

import exception.ResourceNotFoundException;
import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesService {

    private final SalesRepository salesRepository;
    private final ProductRepository productRepository;

    // Constructor injection
    public SalesService(SalesRepository salesRepository,
                        ProductRepository productRepository) {
        this.salesRepository = salesRepository;
        this.productRepository = productRepository;
    }

    // ─── Add Sales Data ───────────────────────────────────────────
    public SalesData addSalesData(SalesData salesData) {
        // Validate that the referenced product actually exists
        Long productId = salesData.getProduct().getId();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cannot add sales record — Product not found with ID: " + productId));

        salesData.setProduct(product); // attach the full managed entity
        return salesRepository.save(salesData);
    }

    // ─── Get Sales by Product ─────────────────────────────────────
    public List<SalesData> getSalesByProduct(Long productId) {
        // Verify product exists before querying sales
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException(
                    "Product not found with ID: " + productId);
        }
        return salesRepository.findByProductId(productId);
    }
}