package ua.com.javarush.cat.m5.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiClientImpl;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;
import ua.com.javarush.cat.m5.service.CryptoPriceService;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Binance cryptocurrency price fetcher.
 * <p>
 * <b>WHAT ARE INTEGRATION TESTS?</b>
 * <ul>
 *   <li>Test the COMPLETE system with REAL dependencies (no mocks!)</li>
 *   <li>Make actual HTTP calls to Binance API</li>
 *   <li>Verify the entire flow works end-to-end</li>
 *   <li>Catch issues that unit tests might miss (API changes, network config, etc.)</li>
 * </ul>
 * <p>
 * <b>UNIT TESTS vs INTEGRATION TESTS:</b>
 * <table border="1">
 *   <tr>
 *     <th>Aspect</th>
 *     <th>Unit Tests (CryptoPriceServiceTest)</th>
 *     <th>Integration Tests (this class)</th>
 *   </tr>
 *   <tr>
 *     <td>Speed</td>
 *     <td>FAST (milliseconds)</td>
 *     <td>SLOWER (network latency, seconds)</td>
 *   </tr>
 *   <tr>
 *     <td>Dependencies</td>
 *     <td>Mocked (no real API)</td>
 *     <td>Real (actual Binance API)</td>
 *   </tr>
 *   <tr>
 *     <td>Reliability</td>
 *     <td>Very reliable (no external factors)</td>
 *     <td>Can fail due to network/API issues</td>
 *   </tr>
 *   <tr>
 *     <td>Purpose</td>
 *     <td>Test business logic in isolation</td>
 *     <td>Test full system integration</td>
 *   </tr>
 *   <tr>
 *     <td>When to run</td>
 *     <td>Every build (mvn test)</td>
 *     <td>Separately (mvn verify)</td>
 *   </tr>
 * </table>
 * <p>
 * <b>WHY SEPARATE UNIT AND INTEGRATION TESTS?</b>
 * <ul>
 *   <li><b>Speed:</b> Unit tests run in CI/CD on every commit (must be fast!)</li>
 *   <li><b>Reliability:</b> Integration tests can fail due to external factors (API down, no internet)</li>
 *   <li><b>Focus:</b> Unit tests find logic bugs, integration tests find integration issues</li>
 *   <li><b>Cost:</b> Integration tests may hit rate limits or cost money (API quotas)</li>
 * </ul>
 * <p>
 * <b>HOW TO RUN:</b>
 * <ul>
 *   <li><b>Unit tests only:</b> {@code mvn test} (excludes integration tests)</li>
 *   <li><b>Integration tests only:</b> {@code mvn verify} or {@code mvn test -Dgroups=integration}</li>
 *   <li><b>All tests:</b> {@code mvn verify}</li>
 *   <li><b>In IDE:</b> Right-click on this class and "Run"</li>
 * </ul>
 * <p>
 * <b>@Tag("integration")</b> marks this as an integration test.
 * The Maven Surefire plugin is configured to exclude these from regular test runs.
 * <p>
 * <b>Educational note:</b> Students should compare:
 * <ul>
 *   <li>How fast unit tests run vs integration tests</li>
 *   <li>How unit tests use mocks vs integration tests use real objects</li>
 *   <li>What kinds of bugs each type catches</li>
 * </ul>
 */
@Tag("integration")  // Marks this as an integration test (excluded from regular 'mvn test')
class BinanceIntegrationTest {

    // ===== REAL OBJECTS (No Mocks!) =====
    private BinanceApiClient apiClient;
    private CryptoPriceService service;

    /**
     * Setup - creates REAL objects (not mocks).
     * <p>
     * Compare this to the unit tests where we use @Mock!
     * Here we instantiate real implementations.
     */
    @BeforeEach
    void setUp() {
        // Create REAL API client (will make actual HTTP calls)
        apiClient = new BinanceApiClientImpl();

        // Create REAL service with REAL client
        service = new CryptoPriceService(apiClient);
    }

    // ==================== API CLIENT INTEGRATION TESTS ====================

    /**
     * Integration test: Fetch real Bitcoin price from Binance.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>HTTP connection to Binance works</li>
     *   <li>SSL/TLS certificates are valid</li>
     *   <li>JSON parsing works with real API response</li>
     *   <li>Our code handles real data correctly</li>
     * </ul>
     * <p>
     * <b>Note:</b> This test requires internet connection and Binance API to be available.
     */
    @Test
    void shouldFetchRealBitcoinPrice() throws BinanceApiException {
        // ===== ACT =====
        // Make a REAL API call to Binance!
        CryptoPrice btcPrice = apiClient.getCurrentPrice("BTCUSDT");

        // ===== ASSERT =====
        assertNotNull(btcPrice, "Price should not be null");
        assertEquals("BTCUSDT", btcPrice.symbol(), "Symbol should match");

        // Price should be positive and reasonable (BTC is expensive!)
        assertTrue(btcPrice.price().compareTo(BigDecimal.ZERO) > 0,
            "Price should be positive");
        assertTrue(btcPrice.price().compareTo(new BigDecimal("1000")) > 0,
            "Bitcoin price should be above $1000 (sanity check)");

        // Timestamp should be recent (within last minute)
        Instant now = Instant.now();
        Duration timeSinceFetch = Duration.between(btcPrice.timestamp(), now);
        assertTrue(timeSinceFetch.getSeconds() < 60,
            "Timestamp should be recent (within 60 seconds)");

        // Print for manual verification
        System.out.println("✓ Real BTC price fetched: " + btcPrice.toFormattedString());
    }

    /**
     * Integration test: Fetch multiple real cryptocurrency prices.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Multiple API calls work correctly</li>
     *   <li>Different trading pairs are supported</li>
     *   <li>API rate limiting doesn't block us (for small requests)</li>
     * </ul>
     */
    @Test
    void shouldFetchMultipleRealPrices() throws BinanceApiException {
        // ===== ACT =====
        CryptoPrice btc = apiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice eth = apiClient.getCurrentPrice("ETHUSDT");
        CryptoPrice bnb = apiClient.getCurrentPrice("BNBUSDT");

        // ===== ASSERT =====
        assertNotNull(btc, "BTC price should not be null");
        assertNotNull(eth, "ETH price should not be null");
        assertNotNull(bnb, "BNB price should not be null");

        // All should have positive prices
        assertTrue(btc.price().compareTo(BigDecimal.ZERO) > 0, "BTC price should be positive");
        assertTrue(eth.price().compareTo(BigDecimal.ZERO) > 0, "ETH price should be positive");
        assertTrue(bnb.price().compareTo(BigDecimal.ZERO) > 0, "BNB price should be positive");

        // Bitcoin is typically more expensive than Ethereum (sanity check)
        // Note: This could theoretically fail if crypto markets change dramatically!
        assertTrue(btc.price().compareTo(eth.price()) > 0,
            "Bitcoin should be more expensive than Ethereum (usually)");

        System.out.println("✓ Multiple real prices fetched:");
        System.out.println("  " + btc.toFormattedString());
        System.out.println("  " + eth.toFormattedString());
        System.out.println("  " + bnb.toFormattedString());
    }

    /**
     * Integration test: Invalid symbol returns error from real API.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Error handling works with real API errors</li>
     *   <li>Our exception wrapping is correct</li>
     *   <li>Error messages are informative</li>
     * </ul>
     */
    @Test
    void shouldThrowExceptionForInvalidSymbol() {
        // ===== ACT & ASSERT =====
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice("INVALIDXYZ"),
            "Should throw exception for invalid symbol"
        );

        // Error message should be informative
        assertNotNull(exception.getMessage(), "Exception should have a message");
        assertTrue(exception.getMessage().contains("400") ||
                exception.getMessage().contains("Invalid"),
            "Error message should mention the error: " + exception.getMessage());

        System.out.println("✓ Invalid symbol correctly rejected: " + exception.getMessage());
    }

    // ==================== SERVICE INTEGRATION TESTS ====================

    /**
     * Integration test: Service with real API client.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Service layer works with real API client</li>
     *   <li>Full stack integration (Service -> Client -> HTTP -> Binance)</li>
     * </ul>
     */
    @Test
    void shouldFetchPriceThroughService() throws BinanceApiException {
        // ===== ACT =====
        CryptoPrice price = service.getPrice("ETHUSDT");

        // ===== ASSERT =====
        assertNotNull(price, "Price should not be null");
        assertEquals("ETHUSDT", price.symbol());
        assertTrue(price.price().compareTo(BigDecimal.ZERO) > 0, "Price should be positive");

        System.out.println("✓ Price fetched through service: " + price.toFormattedString());
    }

    /**
     * Integration test: Batch price fetching through service.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Multiple real API calls through service layer</li>
     *   <li>Service correctly aggregates results</li>
     * </ul>
     */
    @Test
    void shouldFetchMultiplePricesThroughService() {
        // ===== ARRANGE =====
        List<String> symbols = List.of("BTCUSDT", "ETHUSDT", "BNBUSDT", "ADAUSDT");

        // ===== ACT =====
        List<CryptoPrice> prices = service.getPrices(symbols);

        // ===== ASSERT =====
        assertFalse(prices.isEmpty(), "Should return at least some prices");
        assertTrue(prices.size() <= symbols.size(), "Should not return more than requested");

        // All returned prices should have positive values
        for (CryptoPrice price : prices) {
            assertTrue(price.price().compareTo(BigDecimal.ZERO) > 0,
                price.symbol() + " should have positive price");
        }

        System.out.println("✓ Batch fetch successful: " + prices.size() + " prices retrieved");
        prices.forEach(p -> System.out.println("  " + p.toFormattedString()));
    }

    /**
     * Integration test: Price comparison with real data.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Business logic works with real API data</li>
     *   <li>Comparison logic handles real BigDecimal values</li>
     * </ul>
     */
    @Test
    void shouldCheckPriceThresholdWithRealData() throws BinanceApiException {
        // ===== ARRANGE =====
        // Set a very low threshold - Bitcoin is expensive!
        BigDecimal lowThreshold = new BigDecimal("100");

        // ===== ACT =====
        boolean isAbove = service.isPriceAbove("BTCUSDT", lowThreshold);

        // ===== ASSERT =====
        assertTrue(isAbove,
            "Bitcoin price should be above $100 (sanity check - BTC is expensive!)");

        System.out.println("✓ Price comparison with real data works");
    }

    /**
     * Integration test: Portfolio calculation with real prices.
     * <p>
     * <b>What this tests:</b>
     * <ul>
     *   <li>Complex business logic with multiple real API calls</li>
     *   <li>Calculations work with real market data</li>
     *   <li>Full end-to-end flow</li>
     * </ul>
     */
    @Test
    void shouldCalculatePortfolioValueWithRealPrices() {
        // ===== ARRANGE =====
        // Small portfolio for testing
        List<CryptoPriceService.PortfolioEntry> portfolio = List.of(
            new CryptoPriceService.PortfolioEntry("BTCUSDT", new BigDecimal("0.01")),  // 0.01 BTC
            new CryptoPriceService.PortfolioEntry("ETHUSDT", new BigDecimal("0.1"))    // 0.1 ETH
        );

        // ===== ACT =====
        BigDecimal totalValue = service.calculatePortfolioValue(portfolio);

        // ===== ASSERT =====
        assertNotNull(totalValue, "Total value should not be null");
        assertTrue(totalValue.compareTo(BigDecimal.ZERO) > 0,
            "Portfolio value should be positive");

        // Sanity check: 0.01 BTC + 0.1 ETH should be at least $100 (usually much more)
        assertTrue(totalValue.compareTo(new BigDecimal("100")) > 0,
            "Portfolio should be worth at least $100");

        System.out.println("✓ Portfolio value calculated: $" +
            String.format("%,.2f", totalValue));
    }

    /**
     * Integration test: Formatted price output.
     */
    @Test
    void shouldReturnFormattedPriceWithRealData() throws BinanceApiException {
        // ===== ACT =====
        String formatted = service.getPriceFormatted("BTCUSDT");

        // ===== ASSERT =====
        assertNotNull(formatted, "Formatted string should not be null");
        assertTrue(formatted.contains("BTCUSDT"), "Should contain symbol");
        assertTrue(formatted.contains("$"), "Should contain dollar sign");

        System.out.println("✓ Formatted price: " + formatted);
    }

    // ==================== PERFORMANCE COMPARISON ====================

    /**
     * Performance comparison: Measure how long integration tests take.
     * <p>
     * <b>Educational purpose:</b> Compare this timing with unit tests to see
     * why we separate them. Unit tests are MUCH faster!
     * <p>
     * Run this test and the equivalent unit test, then compare execution times.
     */
    @Test
    void performanceComparison_MeasureApiCallTime() throws BinanceApiException {
        // ===== MEASURE TIME =====
        long startTime = System.currentTimeMillis();

        // Make 5 API calls
        for (int i = 0; i < 5; i++) {
            apiClient.getCurrentPrice("BTCUSDT");
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // ===== REPORT =====
        System.out.println("\n=== Performance Comparison ===");
        System.out.println("5 real API calls took: " + duration + " ms");
        System.out.println("Compare this to unit tests (usually < 10 ms for 5 calls)");
        System.out.println("This is WHY we use mocks in unit tests - SPEED!\n");

        // Assert it completed (even if slow)
        assertTrue(duration > 0, "Should take some measurable time");
    }
}
