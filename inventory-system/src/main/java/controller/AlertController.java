package controller;

import dto.AlertResponse;
import service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AlertController
 *
 * Base URL : /api/alerts
 *
 * GET /              → alerts for ALL products (only products with alerts)
 * GET /{productId}   → all alerts for ONE product
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // ─── Alerts for a single product ─────────────────────────────
    @GetMapping("/{productId}")
    public ResponseEntity<AlertResponse> getProductAlerts(
            @PathVariable Long productId) {
        return ResponseEntity.ok(alertService.getAlertsForProduct(productId));
    }

    // ─── Alerts for all products ──────────────────────────────────
    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }
}