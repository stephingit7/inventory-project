package controller;

import exception.ResourceNotFoundException;
import service.ForecastService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/forecast")
public class ForecastController {

    private final ForecastService forecastService;

    public ForecastController(ForecastService forecastService) {
        this.forecastService = forecastService;
    }

    // ─── GET /api/forecast/{productId} ────────────────────────────
    @GetMapping("/{productId}")
    public ResponseEntity<?> predictDemand(
            @PathVariable Long productId) {

        try {
            Map<String, Object> result =
                    forecastService.predictDemand(productId);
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