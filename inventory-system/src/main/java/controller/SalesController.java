package controller;

import model.SalesData;
import service.SalesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    // ─── POST /api/sales ─────────────────────────────────────────
    @PostMapping
    public ResponseEntity<SalesData> addSalesData(@RequestBody SalesData salesData) {
        SalesData saved = salesService.addSalesData(salesData);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);   // 201
    }

    // ─── GET /api/sales/product/{productId} ───────────────────────
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<SalesData>> getSalesByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(salesService.getSalesByProduct(productId));
    }
}