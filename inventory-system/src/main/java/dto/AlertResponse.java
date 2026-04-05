package dto;

import java.util.List;

/**
 * Full alert response for a single product.
 * Contains all triggered alerts and a summary count.
 *
 * Example JSON:
 * {
 *   "productId"   : 1,
 *   "productName" : "Rice",
 *   "totalAlerts" : 2,
 *   "alerts"      : [ { "type": "LOW_STOCK", ... } ]
 * }
 */
public class AlertResponse {

    private Long           productId;
    private String         productName;
    private int            totalAlerts;
    private List<AlertItem> alerts;

    public AlertResponse(Long productId,
                          String productName,
                          List<AlertItem> alerts) {
        this.productId   = productId;
        this.productName = productName;
        this.alerts      = alerts;
        this.totalAlerts = alerts.size();
    }

    public Long             getProductId()   { return productId; }
    public String           getProductName() { return productName; }
    public int              getTotalAlerts() { return totalAlerts; }
    public List<AlertItem>  getAlerts()      { return alerts; }
}