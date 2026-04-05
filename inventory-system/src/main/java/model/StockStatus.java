package model;

/**
 * Represents the stock health of a product.
 *
 * SAFE     → currentStock >= reorderPoint
 * LOW      → 0 < currentStock < reorderPoint
 * CRITICAL → currentStock <= 0
 *
 * Keeping this as an enum allows future modules (alerts, dashboards)
 * to switch on status cleanly without string comparisons.
 */
public enum StockStatus {
    SAFE,
    LOW,
    CRITICAL,
}