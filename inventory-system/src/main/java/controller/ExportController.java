package controller;

import service.ExportService;
import exception.ResourceNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * ExportController
 *
 * Base URL : /api/export
 *
 * GET /products            → products-report.csv
 * GET /low-stock           → low-stock-report.csv
 * GET /sales/{productId}   → sales-report-{id}.csv
 * GET /forecast/{productId}→ forecast-report-{id}.csv
 * GET /alerts              → alerts-report.csv
 */
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    // ─── A. Export Products Report ────────────────────────────────
    @GetMapping("/products")
    public ResponseEntity<byte[]> exportProducts() {
        byte[] csv = exportService.exportProductsCsv();
        return buildCsvResponse(csv, "products-report");
    }

    // ─── B. Export Low Stock Report ───────────────────────────────
    @GetMapping("/low-stock")
    public ResponseEntity<byte[]> exportLowStock() {
        byte[] csv = exportService.exportLowStockCsv();
        return buildCsvResponse(csv, "low-stock-report");
    }

    // ─── C. Export Sales Report for One Product ───────────────────
    @GetMapping("/sales/{productId}")
    public ResponseEntity<byte[]> exportSales(
            @PathVariable Long productId) {
        try {
            byte[] csv = exportService.exportSalesCsv(productId);
            return buildCsvResponse(csv, "sales-report-" + productId);
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage());
        }
    }

    // ─── D. Export Forecast Report for One Product ────────────────
    @GetMapping("/forecast/{productId}")
    public ResponseEntity<byte[]> exportForecast(
            @PathVariable Long productId) {
        try {
            byte[] csv = exportService.exportForecastCsv(productId);
            return buildCsvResponse(csv, "forecast-report-" + productId);
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage());
        }
    }

    // ─── E. Export Alerts Report ──────────────────────────────────
    @GetMapping("/alerts")
    public ResponseEntity<byte[]> exportAlerts() {
        byte[] csv = exportService.exportAlertsCsv();
        return buildCsvResponse(csv, "alerts-report");
    }

    // ─── Shared: build CSV download response ──────────────────────
    private ResponseEntity<byte[]> buildCsvResponse(byte[] csv,
                                                     String filenameBase) {
        // Append today's date to filename: e.g. products-report-2025-01-15.csv
        String filename = filenameBase + "-" + LocalDate.now() + ".csv";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", filename);
        headers.setCacheControl("no-cache, no-store, must-revalidate");
        headers.setContentLength(csv.length);

        return new ResponseEntity<>(csv, headers, HttpStatus.OK);
    }

    // ─── Shared: build plain-text error response ──────────────────
    private ResponseEntity<byte[]> buildErrorResponse(String message) {
        byte[] body = message.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        return new ResponseEntity<>(body, headers, HttpStatus.NOT_FOUND);
    }
}