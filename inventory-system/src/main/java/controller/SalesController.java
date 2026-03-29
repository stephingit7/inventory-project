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

    // ─── POST /api/sales/id/{productId} ───────────────────────────
    @PostMapping("/id/{productId}")
    public ResponseEntity<SalesData> addSalesByProductId(
            @PathVariable Long productId,
            @RequestBody SalesData salesData) {

        SalesData saved = salesService.addSalesDataById(productId, salesData);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);   // 201
    }

    // ─── POST /api/sales/name/{productName} ───────────────────────
    @PostMapping("/name/{productName}")
    public ResponseEntity<SalesData> addSalesByProductName(
            @PathVariable String productName,
            @RequestBody SalesData salesData) {

        SalesData saved = salesService.addSalesDataByName(productName, salesData);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);   // 201
    }

    // ─── GET /api/sales/id/{productId} ────────────────────────────
    @GetMapping("/id/{productId}")
    public ResponseEntity<List<SalesData>> getSalesByProductId(
            @PathVariable Long productId) {

        return ResponseEntity.ok(salesService.getSalesByProductId(productId));
    }

    // ─── GET /api/sales/name/{productName} ────────────────────────
    @GetMapping("/name/{productName}")
    public ResponseEntity<List<SalesData>> getSalesByProductName(
            @PathVariable String productName) {

        return ResponseEntity.ok(salesService.getSalesByProductName(productName));
    }
}