package ua.com.javarush.cat.m5.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents the current price of a cryptocurrency.
 * <p>
 * This is a simple immutable data class (record) that holds cryptocurrency price information
 * fetched from the Binance API.
 * <p>
 * <b>Why use a record?</b>
 * - Immutable by default (all fields are final)
 * - Automatic equals(), hashCode(), and toString() methods
 * - Concise syntax (Java 14+ feature)
 * - Perfect for data transfer objects (DTOs)
 * <p>
 * <b>Educational note:</b> Records are ideal for simple data containers in modern Java.
 * They reduce boilerplate code while maintaining immutability, which is important
 * for thread safety and predictable testing.
 *
 * @param symbol The trading pair symbol (e.g., "BTCUSDT", "ETHUSDT")
 * @param price  The current price as a BigDecimal (we use BigDecimal for financial data to avoid floating-point precision issues)
 * @param timestamp The time when this price was fetched
 */
public record CryptoPrice(
    String symbol,
    BigDecimal price,
    Instant timestamp
) {
    /**
     * Compact constructor for validation.
     * <p>
     * This validates input while the record is being created.
     * Records allow "compact constructors" for validation without repeating all parameters.
     *
     * @throws IllegalArgumentException if any parameter is null or if price is negative
     */
    public CryptoPrice {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol cannot be null or blank");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
    }

    /**
     * Formats the price information as a readable string.
     * <p>
     * Example output: "BTCUSDT: $45,123.45 (at 2025-01-05T12:00:00Z)"
     *
     * @return Formatted price string
     */
    public String toFormattedString() {
        return String.format("%s: $%,.2f (at %s)", symbol, price, timestamp);
    }
}
