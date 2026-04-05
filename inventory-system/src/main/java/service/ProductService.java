package service;

import exception.ResourceNotFoundException;
import model.Product;
import repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Constructor injection
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ─── Add Product ─────────────────────────────────────────────
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // ─── Get All Products ─────────────────────────────────────────
    public List<Product> getAllProducts() {	
        return productRepository.findAll();
    }

    // ─── Get Product by ID ────────────────────────────────────────
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id));
    }
}