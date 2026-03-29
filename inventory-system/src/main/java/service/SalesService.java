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

    public SalesService(SalesRepository salesRepository,
                        ProductRepository productRepository) {
        this.salesRepository = salesRepository;
        this.productRepository = productRepository;
    }

    // ─── Add Sales by Product ID ──────────────────────────────────
    public SalesData addSalesDataById(Long productId, SalesData salesData) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));
        salesData.setProduct(product);
        return salesRepository.save(salesData);
    }

    // ─── Add Sales by Product Name (case-insensitive) ─────────────
    public SalesData addSalesDataByName(String productName, SalesData salesData) {
        Product product = productRepository.findByNameIgnoreCase(productName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with name: " + productName));
        salesData.setProduct(product);
        return salesRepository.save(salesData);
    }

    // ─── Get Sales by Product ID ──────────────────────────────────
    public List<SalesData> getSalesByProductId(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));
        return salesRepository.findByProductOrderByDateAsc(product);
    }

    // ─── Get Sales by Product Name (case-insensitive) ─────────────
    public List<SalesData> getSalesByProductName(String productName) {
        Product product = productRepository.findByNameIgnoreCase(productName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with name: " + productName));
        return salesRepository.findByProductOrderByDateAsc(product);
    }
}