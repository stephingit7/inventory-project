package service;

import dto.AlertItem;
import dto.AlertResponse;
import dto.LowStockReport;
import exception.ResourceNotFoundException;
import model.Product;
import model.SalesData;
import repository.ProductRepository;
import repository.SalesRepository;
import util.CsvBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * ExportService
 *
 * Generates downloadable CSV reports by reusing existing services.
 * All business logic stays in the originating service —
 * ExportService only formats data into CSV rows.
 *
 * Extension points:
 *   - PDF  : inject a PdfBuilder and add exportXxxAsPdf() methods
 *   - Excel: inject an ExcelBuilder and add exportXxxAsExcel() methods
 *   - Scheduled: call these methods from a @Scheduled task and
 *                write bytes to disk or email as attachment
 */
@Service
public class ExportService {

    private final ProductRepository productRepository;
    private final SalesRepository   salesRepository;
    private final ReportingService  reportingService;
    private final ForecastService   forecastService;
    private final AlertService      alertService;

    public ExportService(ProductRepository productRepository,
                         SalesRepository   salesRepository,
                         ReportingService  reportingService,
                         ForecastService   forecastService,
                         AlertService      alertService) {
        this.productRepository = productRepository;
        this.salesRepository   = salesRepository;
        this.reportingService  = reportingService;
        this.forecastService   = forecastService;
        this.alertService      = alertService;
    }

    // ─── A. Products Report ───────────────────────────────────────
    public byte[] exportProductsCsv() {

        List<Product> products = productRepository.findAll();

        CsvBuilder csv = new CsvBuilder()
                .addHeader("productId", "productName", "currentStock", "leadTime");

        if (products.isEmpty()) {
            csv.addRow("No products found", "", "", "");
        } else {
            for (Product p : products) {
                csv.addRow(
                        p.getId(),
                        p.getName(),
                        p.getCurrentStock(),
                        p.getLeadTime()
                );
            }
        }

        return csv.buildBytes();
    }

    // ─── B. Low Stock Report ──────────────────────────────────────
    public byte[] exportLowStockCsv() {

        List<LowStockReport> lowStock = reportingService.getLowStockReport();

        CsvBuilder csv = new CsvBuilder()
                .addHeader("productId", "productName", "currentStock",
                           "reorderPoint", "reorderQuantity", "status");

        if (lowStock.isEmpty()) {
            csv.addRow("No low stock products found", "", "", "", "", "");
        } else {
            for (LowStockReport r : lowStock) {
                csv.addRow(
                        r.getProductId(),
                        r.getProductName(),
                        r.getCurrentStock(),
                        r.getReorderPoint(),
                        r.getReorderQuantity(),
                        r.getStatus()
                );
            }
        }

        return csv.buildBytes();
    }

    // ─── C. Sales Report for One Product ─────────────────────────
    public byte[] exportSalesCsv(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        List<SalesData> sales =
                salesRepository.findByProductOrderByDateAsc(product);

        CsvBuilder csv = new CsvBuilder()
                .addHeader("saleId", "date", "quantitySold");

        if (sales == null || sales.isEmpty()) {
            csv.addRow("No sales data found for: " + product.getName(), "", "");
        } else {
            for (SalesData s : sales) {
                csv.addRow(
                        s.getId(),
                        s.getDate().toString(),
                        s.getQuantitySold()
                );
            }
        }

        return csv.buildBytes();
    }

    // ─── D. Forecast Report for One Product ──────────────────────
    public byte[] exportForecastCsv(Long productId) {

        // Validate product exists first
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + productId));

        CsvBuilder csv = new CsvBuilder()
                .addHeader("productId", "productName",
                           "predictedDemand", "method", "source");

        try {
            Map<String, Object> forecast =
                    forecastService.predictDemand(productId);

            csv.addRow(
                    productId,
                    product.getName(),
                    forecast.getOrDefault("predictedDemand", "N/A"),
                    forecast.getOrDefault("method",          "N/A"),
                    forecast.getOrDefault("source",          "N/A")
            );

        } catch (Exception e) {
            csv.addRow(productId, product.getName(),
                       "Forecast unavailable", e.getMessage(), "ERROR");
        }

        return csv.buildBytes();
    }

    // ─── E. Alerts Report — All Products ─────────────────────────
    public byte[] exportAlertsCsv() {

        List<AlertResponse> allAlerts = alertService.getAllAlerts();

        CsvBuilder csv = new CsvBuilder()
                .addHeader("productId", "productName",
                           "alertType", "message", "severity");

        if (allAlerts.isEmpty()) {
            csv.addRow("No alerts found", "", "", "", "");
        } else {
            for (AlertResponse response : allAlerts) {
                List<AlertItem> items = response.getAlerts();
                if (items == null || items.isEmpty()) continue;

                for (AlertItem alert : items) {
                    csv.addRow(
                            response.getProductId(),
                            response.getProductName(),
                            
                            alert.getType(),
                            alert.getMessage(),
                            alert.getSeverity()
                    );
                }
            }
        }

        return csv.buildBytes();
    }
}