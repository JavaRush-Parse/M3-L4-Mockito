package ua.com.javarush.cat.m5.service;

import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for cryptocurrency price operations.
 * <p>
 * This class demonstrates the <b>Service Layer Pattern</b> and <b>Dependency Injection</b>.
 * It sits between the application (Main) and the API client, providing business logic.
 * <p>
 * <b>Why have a service layer?</b>
 * <ul>
 *   <li><b>Separation of concerns:</b> Business logic separated from API communication</li>
 *   <li><b>Reusability:</b> Multiple parts of the app can use the same service</li>
 *   <li><b>Testability:</b> Easy to test business logic by mocking the API client</li>
 *   <li><b>Single point for orchestration:</b> Batch operations, caching, etc.</li>
 * </ul>
 * <p>
 * <b>Educational note:</b> This class is perfect for demonstrating Mockito because:
 * <ol>
 *   <li>It has an injected dependency (BinanceApiClient) that we can mock</li>
 *   <li>It has multiple methods with different behaviors to test</li>
 *   <li>It demonstrates both simple delegating methods and complex business logic</li>
 *   <li>We can test error handling without making real API calls</li>
 * </ol>
 */
public class CryptoPriceService {

    /**
     * The API client dependency.
     * This will be mocked in our unit tests using Mockito!
     */
    private final BinanceApiClient apiClient;

    /**
     * Constructor with dependency injection.
     * <p>
     * <b>Why constructor injection?</b>
     * <ul>
     *   <li>Makes the dependency explicit and required</li>
     *   <li>Allows for immutability (final field)</li>
     *   <li>Makes testing easy - just pass a mock in the constructor</li>
     *   <li>No magic - you can see exactly what this class depends on</li>
     * </ul>
     * <p>
     * <b>In tests, you'll see:</b>
     * <pre>
     * BinanceApiClient mockClient = Mockito.mock(BinanceApiClient.class);
     * CryptoPriceService service = new CryptoPriceService(mockClient);
     * </pre>
     * Or with annotations:
     * <pre>
     * @Mock
     * BinanceApiClient apiClient;
     *
     * @InjectMocks
     * CryptoPriceService service;
     * </pre>
     *
     * @param apiClient The API client to use for fetching prices
     */
    public CryptoPriceService(BinanceApiClient apiClient) {
        if (apiClient == null) {
            throw new IllegalArgumentException("API client cannot be null");
        }
        this.apiClient = apiClient;
    }

    /**
     * Gets the current price for a single cryptocurrency.
     * <p>
     * This is a simple delegating method - it just calls the API client.
     * Even simple methods like this should be tested to ensure proper error handling!
     * <p>
     * <b>In Mockito tests, we'll verify:</b>
     * <ul>
     *   <li>The service calls the client with the correct symbol</li>
     *   <li>The service returns what the client returns</li>
     *   <li>The service properly propagates exceptions</li>
     * </ul>
     *
     * @param symbol The trading pair symbol (e.g., "BTCUSDT")
     * @return The current price information
     * @throws BinanceApiException if fetching the price fails
     */
    public CryptoPrice getPrice(String symbol) throws BinanceApiException {
        // Simple delegation to the API client
        return apiClient.getCurrentPrice(symbol);
    }

    /**
     * Gets current prices for multiple cryptocurrencies.
     * <p>
     * This method demonstrates <b>batch processing</b> - calling the API multiple times
     * and collecting results.
     * <p>
     * <b>Important:</b> This method continues fetching even if one symbol fails.
     * Failed symbols are skipped, and we return prices for successful ones.
     * <p>
     * <b>In Mockito tests, we'll demonstrate:</b>
     * <ul>
     *   <li>Stubbing multiple method calls with different return values</li>
     *   <li>Using ArgumentCaptor to verify all symbols were requested</li>
     *   <li>Verifying the method was called the correct number of times</li>
     *   <li>Testing partial success scenarios (some symbols fail, some succeed)</li>
     * </ul>
     *
     * @param symbols List of trading pair symbols to fetch
     * @return List of successfully fetched prices (may be smaller than input if some failed)
     */
    public List<CryptoPrice> getPrices(List<String> symbols) {
        if (symbols == null || symbols.isEmpty()) {
            return new ArrayList<>();
        }

        List<CryptoPrice> prices = new ArrayList<>();

        // Fetch price for each symbol
        for (String symbol : symbols) {
            try {
                CryptoPrice price = apiClient.getCurrentPrice(symbol);
                prices.add(price);
            } catch (BinanceApiException e) {
                // Log the error but continue with other symbols
                // In a real application, you might want to use a proper logger
                System.err.println("Failed to fetch price for " + symbol + ": " + e.getMessage());
                // Continue with next symbol
            }
        }

        return prices;
    }

    /**
     * Checks if the current price of a cryptocurrency is above a given threshold.
     * <p>
     * This method demonstrates <b>business logic</b> - it's not just delegating to the client,
     * it's making a decision based on the data.
     * <p>
     * <b>Use case:</b> Alert systems, trading bots, price monitoring dashboards.
     * <p>
     * <b>In Mockito tests, we'll demonstrate:</b>
     * <ul>
     *   <li>Stubbing the client to return specific prices</li>
     *   <li>Testing the comparison logic with various thresholds</li>
     *   <li>Testing edge cases (price exactly equals threshold)</li>
     *   <li>Verifying the client is called with the correct symbol</li>
     * </ul>
     *
     * @param symbol    The trading pair symbol to check
     * @param threshold The price threshold to compare against
     * @return true if current price is strictly greater than threshold, false otherwise
     * @throws BinanceApiException if fetching the price fails
     */
    public boolean isPriceAbove(String symbol, BigDecimal threshold) throws BinanceApiException {
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }

        // Get current price from API
        CryptoPrice currentPrice = apiClient.getCurrentPrice(symbol);

        // Compare with threshold
        // compareTo returns: positive if currentPrice > threshold, 0 if equal, negative if less
        return currentPrice.price().compareTo(threshold) > 0;
    }

    /**
     * Formats and returns a summary of the current price for display.
     * <p>
     * This method demonstrates <b>orchestration</b> - fetching data from one component
     * and formatting it for presentation.
     * <p>
     * <b>In Mockito tests, we'll demonstrate:</b>
     * <ul>
     *   <li>Mocking the client to return a specific CryptoPrice</li>
     *   <li>Verifying the service transforms the data correctly</li>
     *   <li>Testing the complete flow from API call to formatted output</li>
     * </ul>
     *
     * @param symbol The trading pair symbol
     * @return A formatted string with price information
     * @throws BinanceApiException if fetching the price fails
     */
    public String getPriceFormatted(String symbol) throws BinanceApiException {
        CryptoPrice price = apiClient.getCurrentPrice(symbol);
        return price.toFormattedString();
    }

    /**
     * Calculates the total value of a portfolio of cryptocurrencies.
     * <p>
     * This demonstrates a more complex business operation that:
     * <ol>
     *   <li>Fetches multiple prices</li>
     *   <li>Performs calculations</li>
     *   <li>Aggregates results</li>
     * </ol>
     * <p>
     * <b>In Mockito tests, we'll demonstrate:</b>
     * <ul>
     *   <li>Stubbing multiple calls with when().thenReturn()</li>
     *   <li>Using ArgumentCaptor to verify each symbol and amount</li>
     *   <li>Testing calculation logic</li>
     *   <li>Testing edge cases (empty portfolio, API failures)</li>
     * </ul>
     *
     * @param portfolio A list of portfolio entries (symbol + amount owned)
     * @return The total portfolio value in USDT
     */
    public BigDecimal calculatePortfolioValue(List<PortfolioEntry> portfolio) {
        if (portfolio == null || portfolio.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalValue = BigDecimal.ZERO;

        for (PortfolioEntry entry : portfolio) {
            try {
                CryptoPrice price = apiClient.getCurrentPrice(entry.symbol());
                // Calculate value: price * amount
                BigDecimal entryValue = price.price().multiply(entry.amount());
                totalValue = totalValue.add(entryValue);
            } catch (BinanceApiException e) {
                System.err.println("Failed to fetch price for " + entry.symbol() +
                    " in portfolio calculation: " + e.getMessage());
                // Continue with other entries
            }
        }

        return totalValue;
    }

    /**
     * Represents a portfolio entry: a cryptocurrency symbol and the amount owned.
     * <p>
     * This is a simple record to demonstrate working with complex data structures in tests.
     *
     * @param symbol The trading pair symbol (e.g., "BTCUSDT")
     * @param amount The amount of this cryptocurrency owned (e.g., 0.5 BTC)
     */
    public record PortfolioEntry(String symbol, BigDecimal amount) {
        public PortfolioEntry {
            if (symbol == null || symbol.isBlank()) {
                throw new IllegalArgumentException("Symbol cannot be null or blank");
            }
            if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
        }
    }
}
