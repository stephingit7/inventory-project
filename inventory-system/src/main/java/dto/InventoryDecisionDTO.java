package dto;
public class InventoryDecisionDTO {

    private Long productId;
    private String productName;
    private double currentStock;
    private int leadTime;
    private double predictedDemand;
    private double reorderPoint;
    private boolean reorderRequired;
    private double reorderQuantity;
    private String status;

    // Private constructor — use Builder
    private InventoryDecisionDTO() {}

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final InventoryDecisionDTO dto = new InventoryDecisionDTO();

        public Builder productId(Long productId) {
            dto.productId = productId;
            return this;
        }

        public Builder productName(String productName) {
            dto.productName = productName;
            return this;
        }

        public Builder currentStock(double currentStock) {
            dto.currentStock = currentStock;
            return this;
        }

        public Builder leadTime(int leadTime) {
            dto.leadTime = leadTime;
            return this;
        }

        public Builder predictedDemand(double predictedDemand) {
            dto.predictedDemand = predictedDemand;
            return this;
        }

        public Builder reorderPoint(double reorderPoint) {
            dto.reorderPoint = reorderPoint;
            return this;
        }

        public Builder reorderRequired(boolean reorderRequired) {
            dto.reorderRequired = reorderRequired;
            return this;
        }

        public Builder reorderQuantity(double reorderQuantity) {
            dto.reorderQuantity = reorderQuantity;
            return this;
        }

        public Builder status(String status) {
            dto.status = status;
            return this;
        }

        public InventoryDecisionDTO build() {
            return dto;
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------
    public Long getProductId()           { return productId; }
    public String getProductName()       { return productName; }
    public double getCurrentStock()      { return currentStock; }
    public int getLeadTime()             { return leadTime; }
    public double getPredictedDemand()   { return predictedDemand; }
    public double getReorderPoint()      { return reorderPoint; }
    public boolean isReorderRequired()   { return reorderRequired; }
    public double getReorderQuantity()   { return reorderQuantity; }
    public String getStatus()            { return status; }
}