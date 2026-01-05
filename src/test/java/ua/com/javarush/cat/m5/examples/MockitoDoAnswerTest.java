package ua.com.javarush.cat.m5.examples;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * MOCKITO: doAnswer() - ПРОСУНУТА ТЕХНІКА
 * ========================================
 *
 * ЩО ТАКЕ doAnswer()?
 * -------------------
 * doAnswer() дозволяє створити СКЛАДНУ ЛОГІКУ для mock-об'єкта.
 *
 * РІЗНИЦЯ МІЖ thenReturn() та doAnswer():
 *
 * when().thenReturn(value)  →  Завжди повертає ОДНЕ значення
 * when().doAnswer(...)      →  Може виконувати ЛОГІКУ і повертати різні значення
 *
 * КОЛИ ВИКОРИСТОВУВАТИ doAnswer()?
 * --------------------------------
 * ✓ Коли потрібна СКЛАДНА логіка (не просто повернути значення)
 * ✓ Коли відповідь залежить від АРГУМЕНТІВ
 * ✓ Коли потрібно ЗМІНИТИ СТАН під час виклику
 * ✓ Коли потрібно ОБЧИСЛИТИ значення динамічно
 * ✓ Коли потрібно ЗАПИСАТИ щось (логування, підрахунок викликів)
 *
 * УВАГА: doAnswer() складніше, ніж thenReturn()!
 * Використовуйте тільки коли thenReturn() не підходить.
 */
@ExtendWith(MockitoExtension.class)
class MockitoDoAnswerTest {

    @Mock
    private BinanceApiClient mockApiClient;

    @Mock
    private SimpleCalculator mockCalculator;

    private Map<String, BigDecimal> priceDatabase;

    @BeforeEach
    void setUp() {
        // Створюємо "базу даних" цін для прикладів
        priceDatabase = new HashMap<>();
        priceDatabase.put("BTCUSDT", new BigDecimal("50000"));
        priceDatabase.put("ETHUSDT", new BigDecimal("3000"));
        priceDatabase.put("BNBUSDT", new BigDecimal("400"));
    }

    // ==================== ПРИКЛАД 1: БАЗОВЕ ВИКОРИСТАННЯ doAnswer() ====================

    /**
     * ПРИКЛАД 1: Найпростіший doAnswer() - повертає фіксоване значення
     *
     * Це еквівалентно thenReturn(), але показує базовий синтаксис doAnswer()
     */
    @Test
    void приклад01_БазовийDoAnswer() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: doAnswer з простою логікою
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            // Цей код виконується КОЖНОГО РАЗУ, коли викликають метод
            return new CryptoPrice("BTCUSDT", new BigDecimal("50000"), Instant.now());
        });

        // ⚡ ДІЯ
        CryptoPrice price = mockApiClient.getCurrentPrice("BTCUSDT");

        // ✅ ПЕРЕВІРКА
        assertEquals(new BigDecimal("50000"), price.price());

        System.out.println("✓ Базовий doAnswer працює");
        System.out.println("  Повернув ціну: $" + price.price());
    }

    // ==================== ПРИКЛАД 2: ВІДПОВІДЬ ЗАЛЕЖИТЬ ВІД АРГУМЕНТІВ ====================

    /**
     * ПРИКЛАД 2: doAnswer() використовує АРГУМЕНТИ методу
     *
     * ОСЬ ДЛЯ ЧОГО doAnswer() СПРАВДІ ПОТРІБЕН!
     * Ми можемо отримати аргументи виклику і використати їх у логіці.
     */
    @Test
    void приклад02_ВідповідьЗалежитьВідАргументів() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: doAnswer з логікою на основі аргументів
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            // invocation - це об'єкт, який містить інформацію про виклик

            // Отримуємо перший аргумент (symbol)
            String symbol = invocation.getArgument(0);

            // Логіка на основі аргумента!
            if (symbol.equals("BTCUSDT")) {
                return new CryptoPrice(symbol, new BigDecimal("50000"), Instant.now());
            } else if (symbol.equals("ETHUSDT")) {
                return new CryptoPrice(symbol, new BigDecimal("3000"), Instant.now());
            } else {
                throw new BinanceApiException("Невідомий символ: " + symbol);
            }
        });

        // ⚡ ДІЯ: викликаємо з різними аргументами
        CryptoPrice btc = mockApiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice eth = mockApiClient.getCurrentPrice("ETHUSDT");

        // ✅ ПЕРЕВІРКА
        assertEquals(new BigDecimal("50000"), btc.price());
        assertEquals(new BigDecimal("3000"), eth.price());

        // Перевіряємо виключення для невідомого символу
        assertThrows(BinanceApiException.class, () -> {
            mockApiClient.getCurrentPrice("UNKNOWN");
        });

        System.out.println("✓ doAnswer використовує аргументи!");
        System.out.println("  BTC: $" + btc.price());
        System.out.println("  ETH: $" + eth.price());
    }

    // ==================== ПРИКЛАД 3: ВИКОРИСТАННЯ "БАЗИ ДАНИХ" ====================

    /**
     * ПРИКЛАД 3: doAnswer() працює з Map як "базою даних"
     *
     * Це демонструє РЕАЛІСТИЧНИЙ випадок:
     * Mock повертає дані з Map, як справжня БД!
     */
    @Test
    void приклад03_DoAnswerЗБазоюДаних() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: doAnswer використовує нашу "базу даних"
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            String symbol = invocation.getArgument(0);

            // Шукаємо в "базі даних"
            BigDecimal price = priceDatabase.get(symbol);

            if (price == null) {
                throw new BinanceApiException("Символ не знайдено в БД: " + symbol);
            }

            return new CryptoPrice(symbol, price, Instant.now());
        });

        // ⚡ ДІЯ
        CryptoPrice btc = mockApiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice eth = mockApiClient.getCurrentPrice("ETHUSDT");
        CryptoPrice bnb = mockApiClient.getCurrentPrice("BNBUSDT");

        // ✅ ПЕРЕВІРКА
        assertEquals(new BigDecimal("50000"), btc.price());
        assertEquals(new BigDecimal("3000"), eth.price());
        assertEquals(new BigDecimal("400"), bnb.price());

        // Невідомий символ викидає помилку
        assertThrows(BinanceApiException.class, () -> {
            mockApiClient.getCurrentPrice("NOTFOUND");
        });

        System.out.println("✓ doAnswer працює як база даних!");
        System.out.println("  Дані взяті з Map: " + priceDatabase);
    }

    // ==================== ПРИКЛАД 4: ПІДРАХУНОК ВИКЛИКІВ ====================

    /**
     * ПРИКЛАД 4: doAnswer() може ПІДРАХОВУВАТИ виклики
     *
     * Це демонструє, що doAnswer() може робити ПОБІЧНІ ДІЇ (side effects).
     */
    @Test
    void приклад04_ПідрахунокВикликів() throws BinanceApiException {
        // Лічильник викликів
        AtomicInteger callCount = new AtomicInteger(0);

        // 🔧 НАЛАШТУВАННЯ: doAnswer підраховує виклики
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            // Збільшуємо лічильник кожного разу
            int count = callCount.incrementAndGet();

            System.out.println("  [doAnswer] Виклик #" + count);

            String symbol = invocation.getArgument(0);
            return new CryptoPrice(symbol, new BigDecimal("1000"), Instant.now());
        });

        // ⚡ ДІЯ: викликаємо 5 разів
        mockApiClient.getCurrentPrice("BTC");
        mockApiClient.getCurrentPrice("ETH");
        mockApiClient.getCurrentPrice("BNB");
        mockApiClient.getCurrentPrice("ADA");
        mockApiClient.getCurrentPrice("SOL");

        // ✅ ПЕРЕВІРКА: лічильник = 5
        assertEquals(5, callCount.get());

        System.out.println("✓ doAnswer підрахував виклики: " + callCount.get());
    }

    // ==================== ПРИКЛАД 5: РІЗНІ ВІДПОВІДІ ДЛЯ ПОСЛІДОВНИХ ВИКЛИКІВ ====================

    /**
     * ПРИКЛАД 5: doAnswer() повертає різні значення при кожному виклику
     *
     * Симулюємо "зміну ціни" - кожен виклик повертає іншу ціну!
     */
    @Test
    void приклад05_РізніВідповідіДляПослідовнихВикликів() throws BinanceApiException {
        // Лічильник для різних відповідей
        AtomicInteger callNumber = new AtomicInteger(0);

        // Масив цін, які будемо повертати
        BigDecimal[] prices = {
            new BigDecimal("50000"),
            new BigDecimal("51000"),
            new BigDecimal("49000")
        };

        // 🔧 НАЛАШТУВАННЯ: кожен виклик повертає іншу ціну
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenAnswer(invocation -> {
            int index = callNumber.getAndIncrement();
            BigDecimal price = prices[index % prices.length];
            return new CryptoPrice("BTCUSDT", price, Instant.now());
        });

        // ⚡ ДІЯ: викликаємо 3 рази
        CryptoPrice price1 = mockApiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice price2 = mockApiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice price3 = mockApiClient.getCurrentPrice("BTCUSDT");

        // ✅ ПЕРЕВІРКА: різні ціни!
        assertEquals(new BigDecimal("50000"), price1.price());
        assertEquals(new BigDecimal("51000"), price2.price());
        assertEquals(new BigDecimal("49000"), price3.price());

        System.out.println("✓ doAnswer повертає різні значення:");
        System.out.println("  Виклик 1: $" + price1.price());
        System.out.println("  Виклик 2: $" + price2.price());
        System.out.println("  Виклик 3: $" + price3.price());
    }

    // ==================== ПРИКЛАД 6: ОБЧИСЛЕННЯ НА ОСНОВІ АРГУМЕНТІВ ====================

    /**
     * ПРИКЛАД 6: doAnswer() для калькулятора - реальне обчислення
     *
     * Mock калькулятора НАСПРАВДІ виконує операції!
     */
    @Test
    void приклад06_РеальнеОбчисленняВDoAnswer() {
        // 🔧 НАЛАШТУВАННЯ: mock калькулятора РЕАЛЬНО додає числа!
        when(mockCalculator.add(anyInt(), anyInt())).thenAnswer(invocation -> {
            // Отримуємо обидва аргументи
            int a = invocation.getArgument(0);
            int b = invocation.getArgument(1);

            // Виконуємо РЕАЛЬНЕ додавання!
            int result = a + b;

            System.out.println("  [doAnswer] Обчислення: " + a + " + " + b + " = " + result);

            return result;
        });

        // ⚡ ДІЯ
        int result1 = mockCalculator.add(2, 3);
        int result2 = mockCalculator.add(10, 20);
        int result3 = mockCalculator.add(100, 200);

        // ✅ ПЕРЕВІРКА: результати правильні!
        assertEquals(5, result1);
        assertEquals(30, result2);
        assertEquals(300, result3);

        System.out.println("✓ Mock калькулятор РЕАЛЬНО обчислює!");
    }

    // ==================== ПРИКЛАД 7: УМОВНЕ ВИКИДАННЯ ВИКЛЮЧЕНЬ ====================

    /**
     * ПРИКЛАД 7: doAnswer() викидає виключення залежно від умови
     *
     * Складна логіка: іноді повертає значення, іноді викидає помилку
     */
    @Test
    void приклад07_УмовнеВикиданняВиключень() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: помилка для від'ємних чисел
        when(mockCalculator.divide(anyInt(), anyInt())).thenAnswer(invocation -> {
            int a = invocation.getArgument(0);
            int b = invocation.getArgument(1);

            // УМОВНА ЛОГІКА
            if (b == 0) {
                throw new ArithmeticException("Ділення на нуль!");
            }
            if (a < 0 || b < 0) {
                throw new IllegalArgumentException("Від'ємні числа не підтримуються");
            }

            return a / b;
        });

        // ⚡ ДІЯ і ✅ ПЕРЕВІРКА

        // Нормальне ділення
        assertEquals(5, mockCalculator.divide(10, 2));

        // Ділення на нуль → помилка
        assertThrows(ArithmeticException.class, () -> {
            mockCalculator.divide(10, 0);
        });

        // Від'ємні числа → помилка
        assertThrows(IllegalArgumentException.class, () -> {
            mockCalculator.divide(-10, 2);
        });

        System.out.println("✓ doAnswer з умовною логікою працює!");
    }

    // ==================== ПРИКЛАД 8: ЗАТРИМКА (СИМУЛЯЦІЯ ПОВІЛЬНОЇ ОПЕРАЦІЇ) ====================

    /**
     * ПРИКЛАД 8: doAnswer() може додати затримку
     *
     * Симулюємо повільний API запит!
     */
    @Test
    void приклад08_СимуляціяЗатримки() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: затримка 100ms
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            // Симулюємо затримку мережі
            Thread.sleep(100);

            String symbol = invocation.getArgument(0);
            return new CryptoPrice(symbol, new BigDecimal("1000"), Instant.now());
        });

        // ⚡ ДІЯ: вимірюємо час
        long start = System.currentTimeMillis();
        mockApiClient.getCurrentPrice("BTCUSDT");
        long end = System.currentTimeMillis();

        long duration = end - start;

        // ✅ ПЕРЕВІРКА: виклик зайняв ~100ms
        assertTrue(duration >= 100, "Затримка має бути хоча б 100ms");

        System.out.println("✓ doAnswer додав затримку: " + duration + "ms");
    }

    // ==================== ПРИКЛАД 9: ЛОГУВАННЯ ВИКЛИКІВ ====================

    /**
     * ПРИКЛАД 9: doAnswer() логує всі виклики
     *
     * Корисно для дебагу тестів!
     */
    @Test
    void приклад09_ЛогуванняВикликів() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: логуємо кожен виклик
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(invocation -> {
            String symbol = invocation.getArgument(0);

            // ЛОГУВАННЯ
            System.out.println("  [LOG] getCurrentPrice був викликаний з: " + symbol);
            System.out.println("  [LOG] Час виклику: " + Instant.now());

            return new CryptoPrice(symbol, new BigDecimal("1000"), Instant.now());
        });

        // ⚡ ДІЯ
        mockApiClient.getCurrentPrice("BTCUSDT");
        mockApiClient.getCurrentPrice("ETHUSDT");
        mockApiClient.getCurrentPrice("BNBUSDT");

        System.out.println("✓ Всі виклики залоговані!");
    }

    // ==================== ПРИКЛАД 10: АЛЬТЕРНАТИВНИЙ СИНТАКСИС (Answer інтерфейс) ====================

    /**
     * ПРИКЛАД 10: Альтернативний синтаксис - явний Answer клас
     *
     * Замість лямбди можна створити клас, що реалізує Answer
     */
    @Test
    void приклад10_АльтернативнийСинтаксис() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ: явний Answer клас
        when(mockApiClient.getCurrentPrice(anyString())).thenAnswer(new Answer<CryptoPrice>() {
            @Override
            public CryptoPrice answer(InvocationOnMock invocation) throws Throwable {
                String symbol = invocation.getArgument(0);
                return new CryptoPrice(symbol, new BigDecimal("9999"), Instant.now());
            }
        });

        // ⚡ ДІЯ
        CryptoPrice price = mockApiClient.getCurrentPrice("BTCUSDT");

        // ✅ ПЕРЕВІРКА
        assertEquals(new BigDecimal("9999"), price.price());

        System.out.println("✓ Альтернативний синтаксис працює!");
        System.out.println("  Але лямбда-синтаксис коротший і зручніший");
    }

    // ==================== ПОРІВНЯННЯ: thenReturn vs doAnswer ====================

    /**
     * ПОРІВНЯННЯ: Коли використовувати thenReturn(), а коли doAnswer()?
     */
    @Test
    void приклад11_ПОРІВНЯННЯ_ThenReturnVsDoAnswer() throws BinanceApiException {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║  ПОРІВНЯННЯ: thenReturn() vs doAnswer()      ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ===== ПРИКЛАД А: thenReturn() - ПРОСТИЙ =====
        System.out.println("1. thenReturn() - ПРОСТИЙ спосіб:");
        when(mockCalculator.add(2, 3)).thenReturn(5);
        System.out.println("   ✓ Швидко і зрозуміло");
        System.out.println("   ✓ Використовуйте у 90% випадків\n");

        // ===== ПРИКЛАД Б: doAnswer() - СКЛАДНИЙ =====
        System.out.println("2. doAnswer() - СКЛАДНА логіка:");
        when(mockCalculator.add(anyInt(), anyInt())).thenAnswer(inv -> {
            int a = inv.getArgument(0);
            int b = inv.getArgument(1);
            System.out.println("   → Обчислення: " + a + " + " + b);
            return a + b;  // Реальна логіка!
        });
        mockCalculator.add(10, 20);
        System.out.println("   ✓ Може виконувати логіку");
        System.out.println("   ✓ Використовуйте коли thenReturn() не підходить\n");

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  ПРАВИЛО: Спочатку пробуйте thenReturn()!   ║");
        System.out.println("║  doAnswer() тільки коли ДІЙСНО потрібно      ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");
    }

    // ==================== ПІДСУМОК ====================

    /**
     * ПІДСУМОК: Що ми вивчили про doAnswer()
     */
    @Test
    void приклад12_ПІДСУМОК() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║        ПІДСУМОК: doAnswer()                ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("ЩО МОЖЕ doAnswer():");
        System.out.println("  ✓ Використовувати аргументи виклику");
        System.out.println("  ✓ Виконувати складну логіку");
        System.out.println("  ✓ Повертати різні значення для різних аргументів");
        System.out.println("  ✓ Викидати виключення залежно від умов");
        System.out.println("  ✓ Підраховувати виклики");
        System.out.println("  ✓ Логувати інформацію");
        System.out.println("  ✓ Додавати затримки");
        System.out.println("  ✓ Симулювати базу даних\n");

        System.out.println("КОЛИ ВИКОРИСТОВУВАТИ:");
        System.out.println("  ✓ Відповідь залежить від аргументів");
        System.out.println("  ✓ Потрібна складна логіка");
        System.out.println("  ✓ Потрібні побічні ефекти (логування, підрахунок)\n");

        System.out.println("КОЛИ НЕ ВИКОРИСТОВУВАТИ:");
        System.out.println("  ✗ Коли підходить простий thenReturn()");
        System.out.println("  ✗ Коли не потрібна складна логіка\n");

        System.out.println("СИНТАКСИС:");
        System.out.println("  when(mock.method()).thenAnswer(invocation -> {");
        System.out.println("      // Ваша логіка тут");
        System.out.println("      String arg = invocation.getArgument(0);");
        System.out.println("      return computedValue;");
        System.out.println("  });\n");

        System.out.println("═════════════════════════════════════════════");
        System.out.println("  ВИ ОСВОЇЛИ doAnswer()! 🎓");
        System.out.println("═════════════════════════════════════════════\n");
    }
}
