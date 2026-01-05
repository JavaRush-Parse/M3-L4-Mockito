package ua.com.javarush.cat.m5;

import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiClientImpl;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;
import ua.com.javarush.cat.m5.service.CryptoPriceService;
import ua.com.javarush.cat.m5.service.CryptoPriceService.PortfolioEntry;

import java.math.BigDecimal;
import java.util.List;

/**
 * Main application demonstrating the Binance Crypto Price Fetcher.
 * <p>
 * This application shows:
 * <ul>
 *   <li>How to manually wire dependencies (dependency injection without a framework)</li>
 *   <li>How to use the service layer to fetch cryptocurrency prices</li>
 *   <li>Various operations: single price, multiple prices, price comparison, portfolio value</li>
 * </ul>
 * <p>
 * <b>Educational note:</b> This is a simple demonstration application. In production:
 * <ul>
 *   <li>You'd use a proper DI framework (Spring, Guice, etc.)</li>
 *   <li>You'd have proper logging instead of System.out.println</li>
 *   <li>You'd handle errors more gracefully with user-friendly messages</li>
 *   <li>You might add a CLI parser for arguments</li>
 * </ul>
 * <p>
 * <b>To run this application:</b>
 * <pre>
 * mvn clean compile exec:java -Dexec.mainClass="ua.com.javarush.cat.m5.Main"
 * </pre>
 * Or simply run the main method in your IDE.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Binance Cryptocurrency Price Fetcher ===");
        System.out.println("Educational project demonstrating Mockito testing\n");

        // ===== DEPENDENCY INJECTION (Manual Wiring) =====
        // In production, a DI framework like Spring would do this automatically
        // For this educational project, we wire dependencies manually to show the concept

        // Step 1: Create the API client (the lowest layer - talks to Binance)
        BinanceApiClient apiClient = new BinanceApiClientImpl();

        // Step 2: Create the service (business logic layer - uses the API client)
        CryptoPriceService priceService = new CryptoPriceService(apiClient);

        // Now we can use the service to perform various operations
        System.out.println("Service initialized with real Binance API client\n");

        // ===== DEMONSTRATION 1: Fetch a Single Price =====
        demonstrateSinglePrice(priceService);

        // ===== DEMONSTRATION 2: Fetch Multiple Prices =====
        demonstrateMultiplePrices(priceService);

        // ===== DEMONSTRATION 3: Price Comparison =====
        demonstratePriceComparison(priceService);

        // ===== DEMONSTRATION 4: Portfolio Value Calculation =====
        demonstratePortfolioCalculation(priceService);

        System.out.println("\n=== Demo Complete ===");
        System.out.println("\nTo see how this is tested with Mockito, check out:");
        System.out.println("  - src/test/java/.../CryptoPriceServiceTest.java (unit tests with mocks)");
        System.out.println("  - src/test/java/.../BinanceIntegrationTest.java (integration tests with real API)");
    }

    /**
     * Demonstrates fetching a single cryptocurrency price.
     */
    private static void demonstrateSinglePrice(CryptoPriceService service) {
        System.out.println("--- Demo 1: Fetching Single Price ---");
        try {
            // Fetch Bitcoin price
            CryptoPrice btcPrice = service.getPrice("BTCUSDT");
            System.out.println("Bitcoin (BTC/USDT): $" + btcPrice.price());
            System.out.println("Fetched at: " + btcPrice.timestamp());

            // Fetch Ethereum price
            CryptoPrice ethPrice = service.getPrice("ETHUSDT");
            System.out.println("Ethereum (ETH/USDT): $" + ethPrice.price());

            System.out.println("✓ Successfully fetched individual prices\n");
        } catch (BinanceApiException e) {
            System.err.println("✗ Error fetching price: " + e.getMessage());
            System.err.println("  (This might happen if you're offline or Binance API is down)\n");
        }
    }

    /**
     * Demonstrates fetching multiple cryptocurrency prices at once.
     */
    private static void demonstrateMultiplePrices(CryptoPriceService service) {
        System.out.println("--- Demo 2: Fetching Multiple Prices ---");

        // Create a list of symbols we want to fetch
        List<String> symbols = List.of("BTCUSDT", "ETHUSDT", "BNBUSDT", "ADAUSDT", "SOLUSDT");

        System.out.println("Fetching prices for: " + String.join(", ", symbols));

        // Fetch all prices
        List<CryptoPrice> prices = service.getPrices(symbols);

        // Display results
        System.out.println("\nResults:");
        for (CryptoPrice price : prices) {
            System.out.println(price.toFormattedString());
        }

        System.out.println("\n✓ Successfully fetched " + prices.size() + " out of " + symbols.size() + " prices\n");
    }

    /**
     * Demonstrates checking if a price is above a threshold.
     * Useful for price alerts or trading bots.
     */
    private static void demonstratePriceComparison(CryptoPriceService service) {
        System.out.println("--- Demo 3: Price Comparison (Alert System) ---");

        try {
            // Set a threshold for Bitcoin
            BigDecimal threshold = new BigDecimal("30000");
            String symbol = "BTCUSDT";

            System.out.println("Checking if " + symbol + " is above $" + threshold);

            boolean isAbove = service.isPriceAbove(symbol, threshold);

            if (isAbove) {
                System.out.println("✓ YES! Bitcoin is trading above $" + threshold);
                System.out.println("  (This would trigger a 'buy' alert in a real trading bot)");
            } else {
                System.out.println("✗ NO. Bitcoin is currently below $" + threshold);
                System.out.println("  (No alert triggered)");
            }

            System.out.println();
        } catch (BinanceApiException e) {
            System.err.println("✗ Error in price comparison: " + e.getMessage() + "\n");
        }
    }

    /**
     * Demonstrates calculating total portfolio value.
     * Shows how the service can orchestrate multiple API calls and perform calculations.
     */
    private static void demonstratePortfolioCalculation(CryptoPriceService service) {
        System.out.println("--- Demo 4: Portfolio Value Calculation ---");

        // Create a sample portfolio
        // In a real app, this would come from a database or user input
        List<PortfolioEntry> portfolio = List.of(
            new PortfolioEntry("BTCUSDT", new BigDecimal("0.5")),    // 0.5 BTC
            new PortfolioEntry("ETHUSDT", new BigDecimal("2.0")),    // 2.0 ETH
            new PortfolioEntry("BNBUSDT", new BigDecimal("10.0"))    // 10.0 BNB
        );

        System.out.println("Portfolio:");
        for (PortfolioEntry entry : portfolio) {
            System.out.println("  - " + entry.amount() + " of " + entry.symbol());
        }

        // Calculate total value
        BigDecimal totalValue = service.calculatePortfolioValue(portfolio);

        System.out.println("\nTotal Portfolio Value: $" + String.format("%,.2f", totalValue));
        System.out.println("✓ Successfully calculated portfolio value\n");
    }
}
