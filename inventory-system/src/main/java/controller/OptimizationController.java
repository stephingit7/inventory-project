package controller;

import exception.ResourceNotFoundException;
import service.OptimizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/optimize")
public class OptimizationController {

    private final OptimizationService optimizationService;

    public OptimizationController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    // ─── GET /api/optimize/{productId} ────────────────────────────
    @GetMapping("/{productId}")
    public ResponseEntity<?> getOptimization(
            @PathVariable Long productId) {

        try {
            Map<String, Object> result =
                    optimizationService.getOptimization(productId);
            return ResponseEntity.ok(result);

        } catch (ResourceNotFoundException ex) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status",  404);
            error.put("error",   "Not Found");
            error.put("message", ex.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);

        } catch (Exception ex) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status",  500);
            error.put("error",   "Internal Server Error");
            error.put("message", ex.getMessage());
            return new ResponseEntity<>(error,
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}