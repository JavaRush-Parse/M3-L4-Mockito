package ua.com.javarush.cat.m5.client;

/**
 * Custom exception thrown when Binance API operations fail.
 * <p>
 * This exception wraps various API-related errors such as:
 * <ul>
 *   <li>Network connectivity issues</li>
 *   <li>HTTP errors (4xx, 5xx status codes)</li>
 *   <li>Invalid response format (JSON parsing errors)</li>
 *   <li>Invalid trading pair symbols</li>
 * </ul>
 * <p>
 * <b>Why a custom exception?</b>
 * <ul>
 *   <li><b>Clarity:</b> Immediately tells developers this is an API-specific error</li>
 *   <li><b>Abstraction:</b> Hides implementation details (HTTP, JSON parsing) from calling code</li>
 *   <li><b>Testing:</b> Easy to mock and throw in tests to verify error handling</li>
 * </ul>
 * <p>
 * <b>Educational note:</b> Custom exceptions make your code more readable and testable.
 * In Mockito tests, you'll see how we use when().thenThrow(BinanceApiException.class)
 * to simulate error scenarios.
 */
public class BinanceApiException extends Exception {

    /**
     * Creates a new BinanceApiException with a descriptive message.
     *
     * @param message Error message describing what went wrong
     */
    public BinanceApiException(String message) {
        super(message);
    }

    /**
     * Creates a new BinanceApiException with a message and the underlying cause.
     * <p>
     * This constructor is useful when wrapping other exceptions (like IOException
     * or JsonProcessingException) to preserve the full error chain.
     *
     * @param message Error message describing what went wrong
     * @param cause   The underlying exception that caused this error
     */
    public BinanceApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
