package dto;

import model.AlertSeverity;
import model.AlertType;

/**
 * Represents a single alert for a product.
 * Designed to be nested inside AlertResponse.
 *
 * Extension point: add fields like
 *   - notifiedAt (timestamp)
 *   - notificationChannel (EMAIL / SMS / PUSH)
 *   - acknowledged (boolean)
 * when email/SMS integration is added later.
 */
public class AlertItem {

    private String type;
    private String message;
    private String severity;

    public AlertItem(AlertType type, String message, AlertSeverity severity) {
        this.type     = type.name();
        this.message  = message;
        this.severity = severity.name();
    }

    public String getType()     { return type; }
    public String getMessage()  { return message; }
    public String getSeverity() { return severity; }
}