package ua.com.javarush.cat.m5.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

/**
 * Implementation of BinanceApiClient that fetches real cryptocurrency prices from Binance.
 * <p>
 * This class demonstrates:
 * <ul>
 *   <li>Using Java's built-in HttpClient (available since Java 11)</li>
 *   <li>Making HTTP GET requests to REST APIs</li>
 *   <li>Parsing JSON responses with Jackson</li>
 *   <li>Proper error handling and exception wrapping</li>
 *   <li>Dependency injection through constructor</li>
 * </ul>
 * <p>
 * <b>Binance API Endpoint:</b> This class uses Binance's public API endpoint:
 * {@code https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT}
 * <p>
 * No API key is required for this public endpoint, making it perfect for educational purposes.
 * <p>
 * <b>Educational note:</b> This class has external dependencies (HttpClient, ObjectMapper)
 * that we inject via constructor. This makes the class easier to test - we can mock
 * these dependencies in our unit tests!
 */
public class BinanceApiClientImpl implements BinanceApiClient {

    /**
     * Base URL for Binance API.
     * We use a constant to make it easy to change or mock in tests.
     */
    private static final String BINANCE_API_BASE_URL = "https://api.binance.com/api/v3";

    /**
     * Specific endpoint for getting current price.
     * Example: /ticker/price?symbol=BTCUSDT
     */
    private static final String PRICE_ENDPOINT = "/ticker/price";

    /**
     * HTTP client for making requests.
     * Injected via constructor for testability.
     */
    private final HttpClient httpClient;

    /**
     * Jackson ObjectMapper for parsing JSON responses.
     * Injected via constructor for testability.
     */
    private final ObjectMapper objectMapper;

    /**
     * Constructor with dependency injection.
     * <p>
     * <b>Why constructor injection?</b>
     * <ul>
     *   <li>Makes dependencies explicit and visible</li>
     *   <li>Ensures object is always in valid state (can't create without dependencies)</li>
     *   <li>Makes testing easy - we can inject mocks</li>
     *   <li>Immutability - dependencies are final, can't be changed after construction</li>
     * </ul>
     *
     * @param httpClient   The HTTP client to use for API requests
     * @param objectMapper The JSON parser to use for response parsing
     */
    public BinanceApiClientImpl(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    /**
     * No-argument constructor that creates default dependencies.
     * <p>
     * This is convenient for production use where you don't need to customize dependencies.
     * For testing, we'll use the constructor above with mocked dependencies.
     */
    public BinanceApiClientImpl() {
        this(
            HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))  // Timeout after 10 seconds
                .build(),
            new ObjectMapper()
        );
    }

    /**
     * Fetches the current price for a given cryptocurrency symbol from Binance.
     * <p>
     * <b>How it works:</b>
     * <ol>
     *   <li>Validates the input symbol</li>
     *   <li>Builds the API URL (e.g., https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT)</li>
     *   <li>Sends HTTP GET request</li>
     *   <li>Checks HTTP status code (200 = success)</li>
     *   <li>Parses JSON response to extract price</li>
     *   <li>Returns CryptoPrice object</li>
     * </ol>
     * <p>
     * <b>Example JSON response from Binance:</b>
     * <pre>
     * {
     *   "symbol": "BTCUSDT",
     *   "price": "45123.45000000"
     * }
     * </pre>
     *
     * @param symbol Trading pair symbol (e.g., "BTCUSDT")
     * @return CryptoPrice object with current price and timestamp
     * @throws BinanceApiException if API call fails or response is invalid
     * @throws IllegalArgumentException if symbol is null or blank
     */
    @Override
    public CryptoPrice getCurrentPrice(String symbol) throws BinanceApiException {
        // Input validation
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol cannot be null or blank");
        }

        try {
            // Step 1: Build the complete URL
            String url = BINANCE_API_BASE_URL + PRICE_ENDPOINT + "?symbol=" + symbol;

            // Step 2: Create HTTP GET request
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(Duration.ofSeconds(10))  // Request timeout
                .build();

            // Step 3: Send request and get response
            // The HttpClient returns HttpResponse<String> with the response body as a String
            HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()  // We want the body as a String
            );

            // Step 4: Check HTTP status code
            // 200 means success, anything else is an error
            if (response.statusCode() != 200) {
                throw new BinanceApiException(
                    String.format("Binance API returned error status: %d for symbol: %s. Response: %s",
                        response.statusCode(), symbol, response.body())
                );
            }

            // Step 5: Parse JSON response
            return parseResponse(response.body(), symbol);

        } catch (IOException e) {
            // Network errors (no internet, DNS failure, etc.)
            throw new BinanceApiException(
                "Failed to connect to Binance API for symbol: " + symbol, e
            );
        } catch (InterruptedException e) {
            // Request was interrupted (e.g., application shutdown)
            Thread.currentThread().interrupt();  // Restore interrupt status
            throw new BinanceApiException(
                "Request interrupted for symbol: " + symbol, e
            );
        }
    }

    /**
     * Parses the JSON response from Binance API into a CryptoPrice object.
     * <p>
     * This is a private helper method to keep the main method clean and focused.
     * It demonstrates the Single Responsibility Principle - each method does one thing.
     * <p>
     * <b>Expected JSON format:</b>
     * <pre>
     * {
     *   "symbol": "BTCUSDT",
     *   "price": "45123.45000000"
     * }
     * </pre>
     *
     * @param jsonResponse The JSON string from Binance API
     * @param symbol       The symbol we requested (for validation and error messages)
     * @return CryptoPrice object
     * @throws BinanceApiException if JSON parsing fails or response format is invalid
     */
    private CryptoPrice parseResponse(String jsonResponse, String symbol) throws BinanceApiException {
        try {
            // Parse JSON string into a JsonNode (Jackson's tree model)
            JsonNode rootNode = objectMapper.readTree(jsonResponse);

            // Extract the "price" field from JSON
            // Example: if JSON is {"symbol":"BTCUSDT","price":"45123.45"}
            // then priceNode will contain "45123.45"
            JsonNode priceNode = rootNode.get("price");

            if (priceNode == null) {
                throw new BinanceApiException(
                    "Invalid response format - 'price' field not found for symbol: " + symbol
                );
            }

            // Convert price string to BigDecimal
            // We use BigDecimal (not double) for financial calculations to avoid precision errors
            BigDecimal price = new BigDecimal(priceNode.asText());

            // Create and return CryptoPrice object
            // We use Instant.now() as the timestamp (when we fetched the price)
            return new CryptoPrice(symbol, price, Instant.now());

        } catch (IOException e) {
            // JSON parsing failed
            throw new BinanceApiException(
                "Failed to parse JSON response for symbol: " + symbol + ". Response was: " + jsonResponse,
                e
            );
        } catch (NumberFormatException e) {
            // Price wasn't a valid number
            throw new BinanceApiException(
                "Invalid price format in response for symbol: " + symbol,
                e
            );
        }
    }
}
