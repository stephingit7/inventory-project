package model;

/**
 * Enum representing the category of an alert.
 * Add new alert types here as the module grows
 * (e.g. EXPIRY_WARNING, OVERSTOCK, SUPPLIER_DELAY).
 */
public enum AlertType {
    CRITICAL_STOCK,
    LOW_STOCK,
    HIGH_DEMAND,
    INSUFFICIENT_DATA,
    REORDER_REQUIRED
}