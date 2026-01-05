package ua.com.javarush.cat.m5.client;

import ua.com.javarush.cat.m5.model.CryptoPrice;

/**
 * Interface for interacting with the Binance API to fetch cryptocurrency prices.
 * <p>
 * <b>Why use an interface?</b>
 * <ul>
 *   <li><b>Testability:</b> Interfaces make it easy to create mock implementations for testing.
 *       In our tests, we can mock this interface without needing real HTTP calls.</li>
 *   <li><b>Flexibility:</b> We can swap implementations (e.g., different API providers,
 *       caching layer, rate-limiting wrapper) without changing dependent code.</li>
 *   <li><b>Dependency Inversion Principle:</b> High-level modules (like our service) depend
 *       on abstractions (this interface), not concrete implementations.</li>
 * </ul>
 * <p>
 * <b>Educational note:</b> "Program to an interface, not an implementation" is a fundamental
 * principle in object-oriented design. It's especially important for testing with frameworks
 * like Mockito, which can easily mock interfaces.
 */
public interface BinanceApiClient {

    /**
     * Fetches the current price for a given cryptocurrency trading pair.
     * <p>
     * This method calls the Binance public API endpoint to get real-time price data.
     * No API key is required for this public endpoint.
     * <p>
     * <b>Example symbols:</b>
     * <ul>
     *   <li>"BTCUSDT" - Bitcoin to US Dollar Tether</li>
     *   <li>"ETHUSDT" - Ethereum to US Dollar Tether</li>
     *   <li>"BNBUSDT" - Binance Coin to US Dollar Tether</li>
     * </ul>
     * <p>
     * <b>Important:</b> The symbol must be in UPPERCASE and without any separator
     * (e.g., "BTCUSDT", not "BTC-USDT" or "btcusdt").
     *
     * @param symbol The trading pair symbol (e.g., "BTCUSDT")
     * @return A CryptoPrice object containing the current price and timestamp
     * @throws BinanceApiException if the API call fails (network error, invalid symbol, etc.)
     * @throws IllegalArgumentException if the symbol is null or blank
     */
    CryptoPrice getCurrentPrice(String symbol) throws BinanceApiException;
}
