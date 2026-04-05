package model;

/**
 * Enum representing how urgent an alert is.
 *
 * CRITICAL  → immediate action required (out of stock)
 * HIGH      → action needed soon        (low stock / reorder)
 * MEDIUM    → monitor closely           (high demand)
 * LOW       → informational             (insufficient data)
 *
 * Keeping this as an enum makes it easy to filter alerts
 * by severity in a future dashboard or notification pipeline.
 */
public enum AlertSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW
}