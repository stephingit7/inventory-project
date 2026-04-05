package exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a forecast result cannot be retrieved for a product.
 * Maps automatically to HTTP 422 Unprocessable Entity — the product exists
 * but the system cannot produce a decision without forecast data.
 */
@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class ForecastUnavailableException extends RuntimeException {

    public ForecastUnavailableException(String message) {
        super(message);
    }
}