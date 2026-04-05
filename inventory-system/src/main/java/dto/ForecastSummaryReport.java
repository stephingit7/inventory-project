package dto;

public class ForecastSummaryReport {

    private Long   productId;
    private String productName;
    private long   predictedDemand;
    private String forecastMethod;
    private String source;

    public ForecastSummaryReport(Long productId,
                                  String productName,
                                  long predictedDemand,
                                  String forecastMethod,
                                  String source) {
        this.productId      = productId;
        this.productName    = productName;
        this.predictedDemand = predictedDemand;
        this.forecastMethod  = forecastMethod;
        this.source          = source;
    }

    public Long   getProductId()       { return productId; }
    public String getProductName()     { return productName; }
    public long   getPredictedDemand() { return predictedDemand; }
    public String getForecastMethod()  { return forecastMethod; }
    public String getSource()          { return source; }
}