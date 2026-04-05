package util;

/**
 * CsvBuilder
 *
 * Lightweight utility for building CSV content in memory.
 * Handles commas and quotes inside values automatically.
 *
 * Extension point:
 *   To add Excel export later, create an ExcelBuilder with the same
 *   addHeader() / addRow() / build() contract — ExportService needs
 *   no changes, just swap the builder.
 */
public class CsvBuilder {

    private final StringBuilder sb = new StringBuilder();

    // ─── Add header row ───────────────────────────────────────────
    public CsvBuilder addHeader(String... columns) {
        return addRow(columns);
    }

    // ─── Add a data row ───────────────────────────────────────────
    public CsvBuilder addRow(Object... values) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) row.append(",");
            row.append(escape(values[i]));
        }
        sb.append(row).append("\n");
        return this;
    }

    // ─── Build final CSV string ───────────────────────────────────
    public String build() {
        return sb.toString();
    }

    // ─── Build as UTF-8 byte array (for HTTP response) ───────────
    public byte[] buildBytes() {
        return build().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    // ─── Escape commas and quotes inside a cell value ─────────────
    private String escape(Object value) {
        if (value == null) return "";
        String str = value.toString();
        // Wrap in quotes if value contains comma, quote, or newline
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            str = "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }
}