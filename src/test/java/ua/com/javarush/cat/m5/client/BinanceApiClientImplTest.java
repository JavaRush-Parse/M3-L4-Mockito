package ua.com.javarush.cat.m5.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BinanceApiClientImpl.
 * <p>
 * <b>MOCKITO CONCEPTS DEMONSTRATED IN THIS TEST CLASS:</b>
 * <ol>
 *   <li><b>@ExtendWith(MockitoExtension.class)</b> - Integrates Mockito with JUnit 5</li>
 *   <li><b>@Mock annotation</b> - Creates mock objects automatically</li>
 *   <li><b>when().thenReturn()</b> - Stubs method calls to return specific values</li>
 *   <li><b>when().thenThrow()</b> - Stubs method calls to throw exceptions</li>
 *   <li><b>verify()</b> - Verifies that methods were called on mocks</li>
 *   <li><b>any() matcher</b> - Matches any argument of a given type</li>
 *   <li><b>eq() matcher</b> - Matches exact argument value</li>
 * </ol>
 * <p>
 * <b>WHY MOCK HttpClient?</b>
 * <ul>
 *   <li><b>Speed:</b> Real HTTP calls are slow (network latency). Mocks are instant.</li>
 *   <li><b>Reliability:</b> Tests won't fail if the internet is down or API is unavailable</li>
 *   <li><b>Control:</b> We can test specific scenarios (errors, timeouts) that are hard to reproduce with real API</li>
 *   <li><b>Isolation:</b> We're testing OUR code, not Binance's API</li>
 * </ul>
 * <p>
 * <b>Educational note:</b> This class demonstrates testing code that has external dependencies.
 * By mocking HttpClient, we can test our parsing logic, error handling, and business rules
 * without making actual network calls.
 */
@ExtendWith(MockitoExtension.class)  // This enables Mockito in JUnit 5
class BinanceApiClientImplTest {

    // ===== MOCKED DEPENDENCIES =====
    // The @Mock annotation tells Mockito to create a mock object
    // These mocks will be used instead of real objects in our tests

    @Mock
    private HttpClient mockHttpClient;  // Mock HTTP client - won't make real network calls

    @Mock
    private HttpResponse<String> mockHttpResponse;  // Mock HTTP response

    // ===== TEST SUBJECT =====
    // The object we're actually testing
    private BinanceApiClientImpl apiClient;

    // Real ObjectMapper - we don't mock this because it's simple and has no external dependencies
    private ObjectMapper objectMapper;

    /**
     * Setup method that runs before each test.
     * <p>
     * <b>@BeforeEach:</b> JUnit 5 annotation that marks this method to run before every test method.
     * This ensures each test starts with a fresh, clean state.
     * <p>
     * <b>Why create a new instance for each test?</b>
     * - Tests should be independent and not affect each other
     * - Fresh mocks for each test prevent interference
     */
    @BeforeEach
    void setUp() {
        // Create a real ObjectMapper (we're not mocking it because it's simple and deterministic)
        objectMapper = new ObjectMapper();

        // Create our test subject, injecting the MOCK HttpClient and REAL ObjectMapper
        // This is dependency injection for testing!
        apiClient = new BinanceApiClientImpl(mockHttpClient, objectMapper);
    }

    /**
     * Test: Successful API call returns correct CryptoPrice.
     * <p>
     * <b>MOCKITO CONCEPTS:</b>
     * <ul>
     *   <li>when().thenReturn() - Stub the method to return our mock response</li>
     *   <li>Chaining mocks - mockHttpResponse.statusCode() and .body()</li>
     *   <li>any() matcher - Accepts any HttpRequest, any BodyHandler</li>
     * </ul>
     * <p>
     * <b>AAA PATTERN (Arrange-Act-Assert):</b>
     * <ol>
     *   <li><b>Arrange:</b> Set up test data and configure mocks</li>
     *   <li><b>Act:</b> Call the method we're testing</li>
     *   <li><b>Assert:</b> Verify the results are correct</li>
     * </ol>
     */
    @Test
    void shouldReturnCryptoPriceWhenApiCallSucceeds() throws Exception {
        // ===== ARRANGE (Given) =====
        // Prepare test data
        String symbol = "BTCUSDT";
        String jsonResponse = "{\"symbol\":\"BTCUSDT\",\"price\":\"45123.45\"}";

        // Configure the mock response
        // when(...).thenReturn(...) is the basic Mockito stubbing syntax
        when(mockHttpResponse.statusCode()).thenReturn(200);  // HTTP 200 = Success
        when(mockHttpResponse.body()).thenReturn(jsonResponse);  // Return our test JSON

        // Configure the mock HTTP client to return our mock response
        // any(HttpRequest.class) means "any HttpRequest object"
        // any(HttpResponse.BodyHandler.class) means "any BodyHandler"
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockHttpResponse);

        // ===== ACT (When) =====
        // Call the method we're testing
        CryptoPrice result = apiClient.getCurrentPrice(symbol);

        // ===== ASSERT (Then) =====
        // Verify the result is correct
        assertNotNull(result, "Result should not be null");
        assertEquals(symbol, result.symbol(), "Symbol should match");
        assertEquals(new BigDecimal("45123.45"), result.price(), "Price should match");
        assertNotNull(result.timestamp(), "Timestamp should not be null");

        // BONUS: Verify that our mock was actually called
        // This ensures the method is using the HttpClient as expected
        verify(mockHttpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    /**
     * Test: API returns HTTP error status code.
     * <p>
     * <b>MOCKITO CONCEPT:</b> Testing error scenarios by stubbing error responses.
     * <p>
     * <b>Why test error cases?</b>
     * - Most bugs happen in error handling paths
     * - Ensures our code fails gracefully
     * - Documents expected behavior when things go wrong
     */
    @Test
    void shouldThrowExceptionWhenApiReturnsErrorStatus() throws Exception {
        // ===== ARRANGE =====
        String symbol = "INVALID";
        String errorResponse = "{\"code\":-1121,\"msg\":\"Invalid symbol.\"}";

        // Stub the response to return HTTP 400 (Bad Request)
        when(mockHttpResponse.statusCode()).thenReturn(400);
        when(mockHttpResponse.body()).thenReturn(errorResponse);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockHttpResponse);

        // ===== ACT & ASSERT =====
        // assertThrows verifies that the code throws the expected exception
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice(symbol),
            "Should throw BinanceApiException for error status"
        );

        // Verify the exception message contains useful information
        assertTrue(exception.getMessage().contains("400"), "Error message should include status code");
        assertTrue(exception.getMessage().contains(symbol), "Error message should include symbol");
    }

    /**
     * Test: Network failure (IOException) is properly wrapped.
     * <p>
     * <b>MOCKITO CONCEPT:</b> when().thenThrow() - Stub a method to throw an exception
     * <p>
     * <b>Why this test matters:</b>
     * - Network failures happen in real life
     * - Verifies our code wraps low-level exceptions in domain-specific ones
     * - Ensures error messages are helpful for debugging
     */
    @Test
    void shouldWrapIOExceptionInBinanceApiException() throws Exception {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        IOException networkError = new IOException("Connection refused");

        // Stub the send() method to throw IOException
        // when().thenThrow() is used to simulate error conditions
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(networkError);

        // ===== ACT & ASSERT =====
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice(symbol),
            "Should wrap IOException in BinanceApiException"
        );

        // Verify the exception chain is preserved (cause)
        assertEquals(networkError, exception.getCause(), "Original exception should be preserved as cause");
        assertTrue(exception.getMessage().contains(symbol), "Error message should mention the symbol");
    }

    /**
     * Test: Invalid JSON response throws exception.
     * <p>
     * <b>MOCKITO CONCEPT:</b> Testing data parsing errors
     * <p>
     * <b>Why this matters:</b>
     * - APIs can return malformed data
     * - Our code should handle parsing errors gracefully
     * - Prevents NullPointerException or other cryptic errors
     */
    @Test
    void shouldThrowExceptionWhenResponseHasInvalidJson() throws Exception {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        String invalidJson = "This is not JSON!";

        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn(invalidJson);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockHttpResponse);

        // ===== ACT & ASSERT =====
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice(symbol),
            "Should throw exception for invalid JSON"
        );

        assertTrue(exception.getMessage().contains("parse"), "Error message should mention parsing");
    }

    /**
     * Test: JSON missing required 'price' field.
     * <p>
     * <b>Why this matters:</b>
     * - API contracts can change
     * - Required fields might be missing
     * - Validates our assumptions about response format
     */
    @Test
    void shouldThrowExceptionWhenResponseMissingPriceField() throws Exception {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        String jsonWithoutPrice = "{\"symbol\":\"BTCUSDT\"}";  // Missing "price" field!

        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn(jsonWithoutPrice);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockHttpResponse);

        // ===== ACT & ASSERT =====
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice(symbol),
            "Should throw exception when 'price' field is missing"
        );

        assertTrue(exception.getMessage().contains("price"), "Error should mention missing price field");
    }

    /**
     * Test: Null or blank symbol throws IllegalArgumentException.
     * <p>
     * <b>Why test input validation?</b>
     * - Fail fast with clear errors
     * - Prevent waste of resources (network calls with invalid input)
     * - Documents API contract (what inputs are valid)
     */
    @Test
    void shouldThrowIllegalArgumentExceptionForNullSymbol() throws IOException, InterruptedException {
        // ===== ACT & ASSERT =====
        // No arrange needed - we're testing with invalid input directly

        assertThrows(
            IllegalArgumentException.class,
            () -> apiClient.getCurrentPrice(null),
            "Should throw IllegalArgumentException for null symbol"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> apiClient.getCurrentPrice(""),
            "Should throw IllegalArgumentException for empty symbol"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> apiClient.getCurrentPrice("   "),
            "Should throw IllegalArgumentException for blank symbol"
        );

        // Verify that HttpClient was NEVER called (fail fast!)
        // verify with never() ensures method was not invoked
        verify(mockHttpClient, never()).send(any(), any());
    }

    /**
     * Test: Interrupted exception is properly handled.
     * <p>
     * <b>Advanced concept:</b> Thread interruption handling
     * <p>
     * <b>Why this matters:</b>
     * - Shows how to test thread interruption
     * - Demonstrates proper interrupt flag restoration
     * - Important for applications that need graceful shutdown
     */
    @Test
    void shouldHandleInterruptedException() throws Exception {
        // ===== ARRANGE =====
        String symbol = "BTCUSDT";
        InterruptedException interruptedException = new InterruptedException("Thread interrupted");

        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(interruptedException);

        // ===== ACT & ASSERT =====
        assertThrows(
            BinanceApiException.class,
            () -> apiClient.getCurrentPrice(symbol),
            "Should wrap InterruptedException in BinanceApiException"
        );

        // Verify that the interrupt flag was restored
        // This is important for proper thread interruption handling
        assertTrue(Thread.interrupted(), "Thread interrupt flag should be set");
    }
}
