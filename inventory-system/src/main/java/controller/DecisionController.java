package controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dto.InventoryDecisionDTO;
import service.DecisionService;

/**
 * DecisionController
 *
 * Exposes the Inventory Decision API.
 *
 * Base URL : /api/decision
 *
 * GET /{productId}
 *   → 200 OK   with InventoryDecisionDTO
 *   → 404 Not Found   if product does not exist
 *   → 422 Unprocessable Entity  if forecast is unavailable
 */
@RestController
@RequestMapping("/api/decision")
public class DecisionController {

    private final DecisionService decisionService;

    public DecisionController(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    /**
     * Evaluate and return inventory decision for the given product.
     *
     * @param productId product to evaluate
     * @return {@link InventoryDecisionDTO} wrapped in a 200 response
     */
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryDecisionDTO> getDecision(
            @PathVariable Long productId) {

        InventoryDecisionDTO decision = decisionService.evaluate(productId);
        return ResponseEntity.ok(decision);
    }
}