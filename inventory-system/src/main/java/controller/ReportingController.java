package controller;

import dto.ForecastSummaryReport;
import dto.LowStockReport;
import dto.ProductSummaryReport;
import dto.SalesSummaryReport;
import dto.TopSellingProduct;
import service.ReportingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ReportingController
 *
 * Base URL : /api/reports
 *
 * GET /products        → product summary report
 * GET /low-stock       → products with LOW or CRITICAL status
 * GET /sales/{id}      → sales summary for a product
 * GET /forecast/{id}   → forecast summary for a product
 * GET /top-selling     → products ranked by quantity sold
 */
@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    // ─── A. Product Summary Report ────────────────────────────────
    @GetMapping("/products")
    public ResponseEntity<ProductSummaryReport> getProductSummary() {
        return ResponseEntity.ok(reportingService.getProductSummary());
    }

    // ─── B. Low Stock Report ──────────────────────────────────────
    @GetMapping("/low-stock")
    public ResponseEntity<List<LowStockReport>> getLowStockReport() {
        return ResponseEntity.ok(reportingService.getLowStockReport());
    }

    // ─── C. Sales Summary by Product ─────────────────────────────
    @GetMapping("/sales/{productId}")
    public ResponseEntity<SalesSummaryReport> getSalesSummary(
            @PathVariable Long productId) {
        return ResponseEntity.ok(reportingService.getSalesSummary(productId));
    }

    // ─── D. Forecast Summary ──────────────────────────────────────
    @GetMapping("/forecast/{productId}")
    public ResponseEntity<ForecastSummaryReport> getForecastSummary(
            @PathVariable Long productId) {
        return ResponseEntity.ok(reportingService.getForecastSummary(productId));
    }

    // ─── E. Top Selling Products ──────────────────────────────────
    @GetMapping("/top-selling")
    public ResponseEntity<List<TopSellingProduct>> getTopSelling() {
        return ResponseEntity.ok(reportingService.getTopSellingProducts());
    }
}