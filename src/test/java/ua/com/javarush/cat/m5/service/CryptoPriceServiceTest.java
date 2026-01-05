package ua.com.javarush.cat.m5.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;
import ua.com.javarush.cat.m5.service.CryptoPriceService.PortfolioEntry;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for CryptoPriceService.
 * <p>
 * <b>THIS IS THE MAIN SHOWCASE FOR MOCKITO FEATURES!</b>
 * <p>
 * <b>MOCKITO CONCEPTS DEMONSTRATED:</b>
 * <ol>
 *   <li><b>@Mock</b> - Create mock objects</li>
 *   <li><b>@InjectMocks</b> - Automatically inject mocks into the test subject</li>
 *   <li><b>@Captor</b> - ArgumentCaptor for capturing method arguments</li>
 *   <li><b>when().thenReturn()</b> - Basic stubbing</li>
 *   <li><b>when().thenThrow()</b> - Stubbing exceptions</li>
 *   <li><b>verify()</b> - Verify method calls</li>
 *   <li><b>verify(times(n))</b> - Verify number of invocations</li>
 *   <li><b>verify(never())</b> - Verify method was not called</li>
 *   <li><b>ArgumentCaptor</b> - Capture and assert on arguments</li>
 *   <li><b>Multiple stubbing</b> - Different returns for multiple calls</li>
 *   <li><b>any() matchers</b> - Flexible argument matching</li>
 * </ol>
 * <p>
 * <b>Educational note:</b> This test class demonstrates the DIFFERENCE between:
 * <ul>
 *   <li><b>Unit tests</b> (this class) - Fast, isolated, with mocked dependencies</li>
 *   <li><b>Integration tests</b> (BinanceIntegrationTest) - Slower, uses real API</li>
 * </ul>
 * <p>
 * <b>Best practices demonstrated:</b>
 * <ul>
 *   <li>AAA pattern (Arrange-Act-Assert)</li>
 *   <li>Descriptive test names (should...When...)</li>
 *   <li>One logical assertion per test</li>
 *   <li>Testing both happy paths and error cases</li>
 *   <li>Given-When-Then comments</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)  // Enables Mockito with JUnit 5
class CryptoPriceServiceTest {

    // ===== MOCKITO ANNOTATION SHOWCASE =====

    /**
     * @Mock creates a mock object.
     * <p>
     * This is the dependency our service needs.
     * We mock it because we don't want to make real API calls in unit tests.
     */
    @Mock
    private BinanceApiClient mockApiClient;

    /**
     * @InjectMocks automatically creates the service and injects our mocks.
     * <p>
     * This is equivalent to:
     * service = new CryptoPriceService(mockApiClient);
     * <p>
     * <b>Why use @InjectMocks?</b>
     * - Less boilerplate code
     * - Automatically handles constructor injection
     * - Makes tests cleaner and more readable
     */
    @InjectMocks
    private CryptoPriceService service;

    /**
     * @Captor creates an ArgumentCaptor for capturing method arguments.
     * <p>
     * We'll use this to verify WHAT arguments were passed to mocked methods.
     * This is useful when we care about the exact values, not just that the method was called.
     */
    @Captor
    private ArgumentCaptor<String> symbolCaptor;

    // Test data - reusable across tests
    private CryptoPrice btcPrice;
    private CryptoPrice ethPrice;
    private CryptoPrice bnbPrice;

    /**
     * Setup method - creates test data before each test.
     * <p>
     * <b>@BeforeEach</b> ensures each test starts with fresh data.
     * <p>
     * <b>Why create test data here?</b>
     * - DRY principle (Don't Repeat Yourself)
     * - Consistent test data across all tests
     * - Easy to modify in one place
     */
    @BeforeEach
    void setUp() {
        btcPrice = new CryptoPrice("BTCUSDT", new BigDecimal("45000.00"), Instant.now());
        ethPrice = new CryptoPrice("ETHUSDT", new BigDecimal("2500.00"), Instant.now());
        bnbPrice = new CryptoPrice("BNBUSDT", new BigDecimal("300.00"), Instant.now());
    }

    // ==================== BASIC MOCKITO: Stubbing and Verification ====================

    /**
     * DEMO 1: Basic stubbing with when().thenReturn()
     * <p>
     * <b>Mockito concept:</b> when().thenReturn() - Stub a method to return a specific value
     * <p>
     * <b>What we're testing:</b> The service correctly delegates to the API client
     */
    @Test
    void shouldReturnPriceWhenGetPriceIsCalled() throws BinanceApiException {
        // ===== ARRANGE (Given) =====
        String symbol = "BTCUSDT";

        // STUB: When someone calls getCurrentPrice("BTCUSDT"), return our test price
        // This is the fundamental Mockito syntax!
        when(mockApiClient.getCurrentPrice(symbol)).thenReturn(btcPrice);

        // ===== ACT (When) =====
        CryptoPrice result = service.getPrice(symbol);

        // ===== ASSERT (Then) =====
        assertEquals(btcPrice, result, "Should return the price from API client");

        // VERIFY: Check that the API client was called with the correct symbol
        // verify() ensures our mock was used as expected
        verify(mockApiClient).getCurrentPrice(symbol);
    }

    /**
     * DEMO 2: Testing exception propagation with when().thenThrow()
     * <p>
     * <b>Mockito concept:</b> when().thenThrow() - Stub a method to throw an exception
     * <p>
     * <b>What we're testing:</b> The service properly propagates exceptions from the API client
     */
    @Test
    void shouldPropagateExceptionWhenApiClientFails() throws BinanceApiException {
        // ===== ARRANGE =====
        String symbol = "INVALID";
        BinanceApiException apiException = new BinanceApiException("Invalid symbol");

        // STUB: When getCurrentPrice is called, throw an exception
        when(mockApiClient.getCurrentPrice(symbol)).thenThrow(apiException);

        // ===== ACT & ASSERT =====
        BinanceApiException thrown = assertThrows(
            BinanceApiException.class,
            () -> service.getPrice(symbol),
            "Should propagate exception from API client"
        );

        assertEquals(apiException, thrown, "Should be the same exception");
        verify(mockApiClient).getCurrentPrice(symbol);
    }

    // ==================== ARGUMENT CAPTORS ====================

    /**
     * DEMO 3: Using ArgumentCaptor to capture and verify arguments
     * <p>
     * <b>Mockito concept:</b> ArgumentCaptor - Capture arguments passed to mocked methods
     * <p>
     * <b>Why use ArgumentCaptor?</b>
     * - Verify the EXACT arguments passed to mocks
     * - Useful when arguments are computed or complex
     * - More flexible than exact matching
     */
    @Test
    void shouldCallApiClientWithCorrectSymbol_UsingArgumentCaptor() throws BinanceApiException {
        // ===== ARRANGE =====
        String expectedSymbol = "ETHUSDT";
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(ethPrice);

        // ===== ACT =====
        service.getPrice(expectedSymbol);

        // ===== ASSERT with ArgumentCaptor =====
        // Capture what symbol was passed to getCurrentPrice()
        verify(mockApiClient).getCurrentPrice(symbolCaptor.capture());

        // Now we can assert on the captured value
        String capturedSymbol = symbolCaptor.getValue();
        assertEquals(expectedSymbol, capturedSymbol, "Should call API with correct symbol");
    }

    // ==================== VERIFICATION MODES ====================

    /**
     * DEMO 4: Verify method was called specific number of times
     * <p>
     * <b>Mockito concept:</b> verify(times(n)) - Verify number of invocations
     * <p>
     * <b>What we're testing:</b> Batch operation calls API correct number of times
     */
    @Test
    void shouldCallApiClientForEachSymbolInBatchOperation() throws BinanceApiException {
        // ===== ARRANGE =====
        List<String> symbols = Arrays.asList("BTCUSDT", "ETHUSDT", "BNBUSDT");

        // Stub multiple calls - each symbol returns a different price
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);
        when(mockApiClient.getCurrentPrice("BNBUSDT")).thenReturn(bnbPrice);

        // ===== ACT =====
        List<CryptoPrice> results = service.getPrices(symbols);

        // ===== ASSERT =====
        assertEquals(3, results.size(), "Should return 3 prices");

        // VERIFY: API client was called exactly 3 times
        // times(3) specifies the expected number of invocations
        verify(mockApiClient, times(3)).getCurrentPrice(anyString());

        // VERIFY: Each specific symbol was called exactly once
        verify(mockApiClient, times(1)).getCurrentPrice("BTCUSDT");
        verify(mockApiClient, times(1)).getCurrentPrice("ETHUSDT");
        verify(mockApiClient, times(1)).getCurrentPrice("BNBUSDT");
    }

    /**
     * DEMO 5: Verify method was NEVER called
     * <p>
     * <b>Mockito concept:</b> verify(never()) - Verify method was not invoked
     * <p>
     * <b>What we're testing:</b> Fast-fail behavior (don't waste resources on invalid input)
     */
    @Test
    void shouldNotCallApiClientWhenSymbolListIsEmpty() throws BinanceApiException {
        // ===== ARRANGE =====
        List<String> emptyList = List.of();

        // ===== ACT =====
        List<CryptoPrice> results = service.getPrices(emptyList);

        // ===== ASSERT =====
        assertTrue(results.isEmpty(), "Should return empty list");

        // VERIFY: API client was NEVER called (fast fail!)
        // never() ensures the method was not invoked at all
        verify(mockApiClient, never()).getCurrentPrice(anyString());
    }

    // ==================== PARTIAL SUCCESS SCENARIOS ====================

    /**
     * DEMO 6: Testing partial success (some calls succeed, some fail)
     * <p>
     * <b>Mockito concept:</b> Different stubbing for different arguments
     * <p>
     * <b>What we're testing:</b> Service continues on errors and returns successful results
     */
    @Test
    void shouldReturnSuccessfulPricesEvenWhenSomeFail() throws BinanceApiException {
        // ===== ARRANGE =====
        List<String> symbols = Arrays.asList("BTCUSDT", "INVALID", "ETHUSDT");

        // Stub: First call succeeds, second fails, third succeeds
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);
        when(mockApiClient.getCurrentPrice("INVALID"))
            .thenThrow(new BinanceApiException("Invalid symbol"));
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);

        // ===== ACT =====
        List<CryptoPrice> results = service.getPrices(symbols);

        // ===== ASSERT =====
        // Should return 2 prices (the successful ones), not 3
        assertEquals(2, results.size(), "Should return only successful prices");
        assertTrue(results.contains(btcPrice), "Should include BTC price");
        assertTrue(results.contains(ethPrice), "Should include ETH price");

        // VERIFY: All three symbols were attempted
        verify(mockApiClient).getCurrentPrice("BTCUSDT");
        verify(mockApiClient).getCurrentPrice("INVALID");
        verify(mockApiClient).getCurrentPrice("ETHUSDT");
    }

    // ==================== BUSINESS LOGIC TESTING ====================

    /**
     * DEMO 7: Testing business logic with mocked data
     * <p>
     * <b>Mockito concept:</b> Stub to return specific values to test comparison logic
     * <p>
     * <b>What we're testing:</b> isPriceAbove() comparison logic
     */
    @Test
    void shouldReturnTrueWhenPriceIsAboveThreshold() throws BinanceApiException {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        BigDecimal threshold = new BigDecimal("40000");  // BTC price is 45000

        when(mockApiClient.getCurrentPrice(symbol)).thenReturn(btcPrice);

        // ===== ACT =====
        boolean result = service.isPriceAbove(symbol, threshold);

        // ===== ASSERT =====
        assertTrue(result, "Should return true when price (45000) > threshold (40000)");
        verify(mockApiClient).getCurrentPrice(symbol);
    }

    /**
     * DEMO 8: Testing edge case - price exactly equals threshold
     * <p>
     * <b>What we're testing:</b> Boundary condition (price == threshold should return false)
     */
    @Test
    void shouldReturnFalseWhenPriceEqualsThreshold() throws BinanceApiException {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        BigDecimal threshold = new BigDecimal("45000.00");  // Exact match!

        when(mockApiClient.getCurrentPrice(symbol)).thenReturn(btcPrice);

        // ===== ACT =====
        boolean result = service.isPriceAbove(symbol, threshold);

        // ===== ASSERT =====
        assertFalse(result, "Should return false when price equals threshold (not strictly greater)");
    }

    /**
     * DEMO 9: Testing with threshold below price
     */
    @Test
    void shouldReturnFalseWhenPriceIsBelowThreshold() throws BinanceApiException {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        BigDecimal threshold = new BigDecimal("50000");  // Higher than BTC price (45000)

        when(mockApiClient.getCurrentPrice(symbol)).thenReturn(btcPrice);

        // ===== ACT =====
        boolean result = service.isPriceAbove(symbol, threshold);

        // ===== ASSERT =====
        assertFalse(result, "Should return false when price (45000) < threshold (50000)");
    }

    // ==================== COMPLEX OPERATIONS ====================

    /**
     * DEMO 10: Testing portfolio calculation with multiple mocked calls
     * <p>
     * <b>Mockito concept:</b> Multiple stubbing + ArgumentCaptor + calculation verification
     * <p>
     * <b>What we're testing:</b> Portfolio value calculation aggregates correctly
     */
    @Test
    void shouldCalculatePortfolioValueCorrectly() throws BinanceApiException {
        // ===== ARRANGE =====
        // Portfolio: 0.5 BTC, 2 ETH, 10 BNB
        List<PortfolioEntry> portfolio = Arrays.asList(
            new PortfolioEntry("BTCUSDT", new BigDecimal("0.5")),   // 0.5 * 45000 = 22500
            new PortfolioEntry("ETHUSDT", new BigDecimal("2.0")),   // 2.0 * 2500 = 5000
            new PortfolioEntry("BNBUSDT", new BigDecimal("10.0"))   // 10.0 * 300 = 3000
        );
        // Expected total: 22500 + 5000 + 3000 = 30500

        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);
        when(mockApiClient.getCurrentPrice("BNBUSDT")).thenReturn(bnbPrice);

        // ===== ACT =====
        BigDecimal totalValue = service.calculatePortfolioValue(portfolio);

        // ===== ASSERT =====
        BigDecimal expectedTotal = new BigDecimal("30500.00");
        assertEquals(0, expectedTotal.compareTo(totalValue),
            "Portfolio value should be 30500 (22500 + 5000 + 3000)");

        // VERIFY: Each price was fetched exactly once
        verify(mockApiClient).getCurrentPrice("BTCUSDT");
        verify(mockApiClient).getCurrentPrice("ETHUSDT");
        verify(mockApiClient).getCurrentPrice("BNBUSDT");
    }

    /**
     * DEMO 11: Portfolio calculation with API failure
     * <p>
     * <b>What we're testing:</b> Partial portfolio calculation when some prices fail
     */
    @Test
    void shouldCalculatePartialPortfolioValueWhenSomePricesFail() throws BinanceApiException {
        // ===== ARRANGE =====
        List<PortfolioEntry> portfolio = Arrays.asList(
            new PortfolioEntry("BTCUSDT", new BigDecimal("0.5")),   // Will succeed: 22500
            new PortfolioEntry("INVALID", new BigDecimal("1.0")),   // Will fail: 0
            new PortfolioEntry("ETHUSDT", new BigDecimal("2.0"))    // Will succeed: 5000
        );
        // Expected: 22500 + 0 + 5000 = 27500

        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);
        when(mockApiClient.getCurrentPrice("INVALID"))
            .thenThrow(new BinanceApiException("Invalid"));
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);

        // ===== ACT =====
        BigDecimal totalValue = service.calculatePortfolioValue(portfolio);

        // ===== ASSERT =====
        BigDecimal expected = new BigDecimal("27500.00");
        assertEquals(0, expected.compareTo(totalValue),
            "Should calculate value for successful entries only");
    }

    /**
     * DEMO 12: Empty portfolio
     * <p>
     * <b>What we're testing:</b> Edge case - empty input
     */
    @Test
    void shouldReturnZeroForEmptyPortfolio() throws BinanceApiException {
        // ===== ACT =====
        BigDecimal result = service.calculatePortfolioValue(List.of());

        // ===== ASSERT =====
        assertEquals(BigDecimal.ZERO, result, "Empty portfolio should have zero value");

        // VERIFY: API was never called for empty portfolio
        verify(mockApiClient, never()).getCurrentPrice(anyString());
    }

    // ==================== STRING FORMATTING TESTS ====================

    /**
     * DEMO 13: Testing formatted output
     * <p>
     * <b>What we're testing:</b> Service uses the model's formatting correctly
     */
    @Test
    void shouldReturnFormattedPriceString() throws BinanceApiException {
        // ===== ARRANGE =====
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);

        // ===== ACT =====
        String formatted = service.getPriceFormatted("BTCUSDT");

        // ===== ASSERT =====
        assertNotNull(formatted, "Formatted string should not be null");
        assertTrue(formatted.contains("BTCUSDT"), "Should contain symbol");
        assertTrue(formatted.contains("45"), "Should contain price");

        verify(mockApiClient).getCurrentPrice("BTCUSDT");
    }

    // ==================== INPUT VALIDATION TESTS ====================

    /**
     * DEMO 14: Testing input validation (constructor)
     * <p>
     * <b>What we're testing:</b> Service rejects null dependencies
     * <p>
     * <b>Note:</b> This test doesn't use the @InjectMocks instance,
     * it creates a new instance to test constructor validation
     */
    @Test
    void shouldThrowExceptionWhenCreatedWithNullClient() {
        // ===== ACT & ASSERT =====
        assertThrows(
            IllegalArgumentException.class,
            () -> new CryptoPriceService(null),
            "Should reject null API client"
        );
    }

    /**
     * DEMO 15: Testing input validation (method parameter)
     */
    @Test
    void shouldThrowExceptionForNullThreshold() throws BinanceApiException {
        // ===== ACT & ASSERT =====
        assertThrows(
            IllegalArgumentException.class,
            () -> service.isPriceAbove("BTCUSDT", null),
            "Should reject null threshold"
        );

        // Verify API was never called (fast fail!)
        verify(mockApiClient, never()).getCurrentPrice(anyString());
    }

    /**
     * DEMO 16: Null portfolio handling
     */
    @Test
    void shouldReturnZeroForNullPortfolio() throws BinanceApiException {
        // ===== ACT =====
        BigDecimal result = service.calculatePortfolioValue(null);

        // ===== ASSERT =====
        assertEquals(BigDecimal.ZERO, result, "Null portfolio should return zero");
        verify(mockApiClient, never()).getCurrentPrice(anyString());
    }

    // ==================== USING ArgumentCaptor WITH MULTIPLE CALLS ====================

    /**
     * DEMO 17: Capture multiple arguments across multiple calls
     * <p>
     * <b>Advanced Mockito:</b> ArgumentCaptor.getAllValues() captures all invocations
     */
    @Test
    void shouldCaptureAllSymbolsInBatchOperation() throws BinanceApiException {
        // ===== ARRANGE =====
        List<String> expectedSymbols = Arrays.asList("BTCUSDT", "ETHUSDT", "BNBUSDT");

        when(mockApiClient.getCurrentPrice( anyString() )).thenReturn(btcPrice);

        // ===== ACT =====
        service.getPrices(expectedSymbols);

        // ===== ASSERT with ArgumentCaptor =====
        // Capture ALL calls to getCurrentPrice

        verify(mockApiClient, times(3)).getCurrentPrice(symbolCaptor.capture());

        // getAllValues() returns a list of all captured arguments
        List<String> capturedSymbols = symbolCaptor.getAllValues();

        assertEquals(3, capturedSymbols.size(), "Should capture 3 symbols");
        assertTrue(capturedSymbols.contains("BTCUSDT"), "Should include BTCUSDT");
        assertTrue(capturedSymbols.contains("ETHUSDT"), "Should include ETHUSDT");
        assertTrue(capturedSymbols.contains("BNBUSDT"), "Should include BNBUSDT");
    }
}
