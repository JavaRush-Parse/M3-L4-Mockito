package ua.com.javarush.cat.m5.examples;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ПОКРОКОВИЙ ПОСІБНИК З MOCKITO
 * =============================
 *
 * Цей клас містить ДУЖЕ ПРОСТІ приклади використання Mockito.
 * Кожен тест демонструє ОДНУ концепцію, починаючи з найпростішої.
 *
 * ЩО ТАКЕ MOCKITO?
 * ----------------
 * Mockito - це бібліотека для створення "підробок" (mocks) об'єктів у тестах.
 *
 * НАВІЩО ПОТРІБНІ MOCK-ОБ'ЄКТИ?
 * -----------------------------
 * Уявіть: ви тестуєте клас, який використовує базу даних або API.
 * Ви НЕ хочете робити справжні запити до бази чи API під час тестів, тому що:
 * - Це повільно ⏱️
 * - Потрібен інтернет 🌐
 * - Можуть бути помилки мережі 🔌
 * - Важко тестувати помилки ❌
 *
 * РІШЕННЯ: Замість справжнього об'єкта використовуємо MOCK (підробку)!
 * Mock - це "фейковий" об'єкт, який поводиться так, як ми йому скажемо.
 *
 * ПОЧИНАЄМО З НАЙПРОСТІШИХ ПРИКЛАДІВ! 👇
 */
@ExtendWith(MockitoExtension.class)  // Це вмикає Mockito в JUnit 5
class MockitoStepByStepTest {

    // ==================== КРОК 1: СТВОРЕННЯ MOCK-ОБ'ЄКТА ====================

    /**
     * @Mock - це анотація, яка створює "підроблений" об'єкт.
     *
     * mockApiClient - це НЕ справжній клієнт API.
     * Це "фейковий" об'єкт, який нічого не робить сам по собі.
     * Ми будемо навчати його, що повертати за допомогою Mockito.
     */
    @Mock
    private BinanceApiClient mockApiClient;

    // Тестові дані - будемо використовувати в усіх тестах
    private CryptoPrice testPrice;

    /**
     * Цей метод виконується ПЕРЕД кожним тестом.
     * Тут ми створюємо тестові дані.
     */
    @BeforeEach
    void setUp() {
        // Створюємо тестову ціну Bitcoin
        testPrice = new CryptoPrice(
            "BTCUSDT",                      // символ
            new BigDecimal("50000.00"),     // ціна
            Instant.now()                    // час
        );
    }

    // ==================== КРОК 2: ПЕРШИЙ ПРОСТИЙ ТЕСТ ====================

    /**
     * НАЙПРОСТІШИЙ ПРИКЛАД: Перевіряємо, що mock створений
     *
     * Цей тест просто перевіряє, що Mockito створив наш mock-об'єкт.
     */
    @Test
    void test01_MockОбєктСтворено() {
        // Перевіряємо: mock-об'єкт не є null
        assertNotNull(mockApiClient, "Mock об'єкт має бути створений");

        System.out.println("✓ Mock створено успішно!");
        System.out.println("  Тип об'єкта: " + mockApiClient.getClass().getName());
        System.out.println("  Це НЕ справжній клієнт, а mock від Mockito");
    }

    // ==================== КРОК 3: STUBBING - НАВЧАЄМО MOCK ЩО ПОВЕРТАТИ ====================

    /**
     * STUBBING (заглушка) - це коли ми НАВЧАЄМО mock, що повертати.
     *
     * Синтаксис: when(mock.метод()).thenReturn(значення)
     * Означає: "Коли хтось викличе цей метод, поверни це значення"
     *
     * ЦЕ ОСНОВА MOCKITO! Дуже важливо зрозуміти цей приклад!
     */
    @Test
    void test02_ПростийStubbing() throws BinanceApiException {
        // НАВЧАЄМО mock:
        // "Коли хтось викличе getCurrentPrice("BTCUSDT"), поверни testPrice"
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(testPrice);

        // Тепер ВИКЛИКАЄМО метод
        CryptoPrice result = mockApiClient.getCurrentPrice("BTCUSDT");

        // ПЕРЕВІРЯЄМО: отримали те, що очікували
        assertEquals(testPrice, result, "Mock має повернути testPrice");

        System.out.println("✓ Stubbing працює!");
        System.out.println("  Ми навчили mock повертати testPrice");
        System.out.println("  І він справді повернув: " + result.symbol() + " = $" + result.price());
    }

    /**
     * ЩО БУДЕ, ЯКЩО НЕ ЗРОБИТИ STUBBING?
     *
     * Якщо ми не навчили mock що повертати, він поверне NULL або порожнє значення.
     */
    @Test
    void test03_MockБезStubbingПовертаєNull() throws BinanceApiException {
        // Ми НЕ робили stubbing (не викликали when...thenReturn)

        // Викликаємо метод
        CryptoPrice result = mockApiClient.getCurrentPrice("BTCUSDT");

        // Mock поверне NULL, бо ми його не навчили
        assertNull(result, "Без stubbing mock повертає null");

        System.out.println("✓ Без stubbing mock повертає null");
        System.out.println("  Тому ЗАВЖДИ треба робити stubbing перед викликом!");
    }

    // ==================== КРОК 4: VERIFICATION - ПЕРЕВІРКА, ЩО МЕТОД ВИКЛИКАЛИ ====================

    /**
     * VERIFICATION (перевірка) - це коли ми ПЕРЕВІРЯЄМО, чи викликали метод.
     *
     * Синтаксис: verify(mock).метод()
     * Означає: "Перевір, що цей метод був викликаний"
     *
     * НАВІЩО ЦЕ ПОТРІБНО?
     * Іноді важливо не тільки ЩО повертає метод, але й ЧИ він був викликаний взагалі.
     */
    @Test
    void test04_Перша_Verification() throws BinanceApiException {
        // STUBBING: навчаємо mock
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(testPrice);

        // ВИКЛИКАЄМО метод
        mockApiClient.getCurrentPrice("BTCUSDT");

        // VERIFICATION: перевіряємо, що метод був викликаний
        verify(mockApiClient).getCurrentPrice("BTCUSDT");

        System.out.println("✓ Verification пройшла успішно!");
        System.out.println("  Метод getCurrentPrice був викликаний з аргументом 'BTCUSDT'");
    }

    /**
     * ЩО БУДЕ, ЯКЩО МЕТОД НЕ ВИКЛИКАЛИ?
     *
     * Якщо ми перевіряємо метод, який НЕ викликали, тест ПРОВАЛИТЬСЯ.
     */
    @Test
    void test05_VerificationПровалюється_ЯкщоМетодНеВикликали() {
        // Ми НЕ викликали жодного методу

        // Намагаємося перевірити, що метод був викликаний
        // Це ПРОВАЛИТЬСЯ, тому обгортаємо в assertThrows
        assertThrows(AssertionError.class, () -> {
            verify(mockApiClient).getCurrentPrice("BTCUSDT");
        });

        System.out.println("✓ Verification правильно провалилась");
        System.out.println("  Бо метод не був викликаний");
    }

    // ==================== КРОК 5: STUBBING З РІЗНИМИ АРГУМЕНТАМИ ====================

    /**
     * Можна навчити mock повертати РІЗНІ значення для РІЗНИХ аргументів.
     */
    @Test
    void test06_РізніВідповіді_ДляРізнихАргументів() throws BinanceApiException {
        // Створюємо ще одну тестову ціну для Ethereum
        CryptoPrice ethPrice = new CryptoPrice(
            "ETHUSDT",
            new BigDecimal("3000.00"),
            Instant.now()
        );

        // STUBBING для Bitcoin
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(testPrice);

        // STUBBING для Ethereum
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);

        // Перевіряємо Bitcoin
        CryptoPrice btc = mockApiClient.getCurrentPrice("BTCUSDT");
        assertEquals("BTCUSDT", btc.symbol());

        // Перевіряємо Ethereum
        CryptoPrice eth = mockApiClient.getCurrentPrice("ETHUSDT");
        assertEquals("ETHUSDT", eth.symbol());

        System.out.println("✓ Mock повертає різні значення для різних аргументів:");
        System.out.println("  BTC: $" + btc.price());
        System.out.println("  ETH: $" + eth.price());
    }

    // ==================== КРОК 6: STUBBING EXCEPTION (ПОМИЛКИ) ====================

    /**
     * STUBBING EXCEPTION - навчаємо mock КИДАТИ помилку.
     *
     * Синтаксис: when(mock.метод()).thenThrow(exception)
     * Означає: "Коли викличуть цей метод, кинь виключення"
     *
     * НАВІЩО?
     * Щоб тестувати, як наш код обробляє помилки!
     */
    @Test
    void test07_StubbingException() throws BinanceApiException {
        // STUBBING: навчаємо mock кидати помилку
        when(mockApiClient.getCurrentPrice("INVALID"))
            .thenThrow(new BinanceApiException("Невірний символ"));

        // Перевіряємо, що помилка дійсно кидається
        BinanceApiException exception = assertThrows(
            BinanceApiException.class,
            () -> mockApiClient.getCurrentPrice("INVALID")
        );

        // Перевіряємо текст помилки
        assertEquals("Невірний символ", exception.getMessage());

        System.out.println("✓ Mock правильно кинув помилку");
        System.out.println("  Текст помилки: " + exception.getMessage());
    }

    // ==================== КРОК 7: ARGUMENT MATCHERS - ГНУЧКІ АРГУМЕНТИ ====================

    /**
     * ARGUMENT MATCHERS - це спеціальні "заповнювачі" для аргументів.
     *
     * any() - означає "будь-який аргумент"
     * anyString() - означає "будь-яка строка"
     *
     * НАВІЩО?
     * Іноді не важливо, який КОНКРЕТНО аргумент, важливо, що метод викликали.
     */
    @Test
    void test08_ArgumentMatchers() throws BinanceApiException {
        // STUBBING з anyString(): для БУДЬ-ЯКОЇ строки повертай testPrice
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(testPrice);

        // Тепер можемо викликати з будь-яким аргументом
        CryptoPrice result1 = mockApiClient.getCurrentPrice("BTCUSDT");
        CryptoPrice result2 = mockApiClient.getCurrentPrice("ETHUSDT");
        CryptoPrice result3 = mockApiClient.getCurrentPrice("що завгодно");
        CryptoPrice result4 = mockApiClient.getCurrentPrice(null);

        // Всі повернуть testPrice
        assertEquals(testPrice, result1);
        assertEquals(testPrice, result2);
        assertEquals(testPrice, result3);
        assertEquals(testPrice, result4);

        System.out.println("✓ anyString() працює!");
        System.out.println("  Mock повертає testPrice для БУДЬ-ЯКОГО аргумента");
    }

    // ==================== КРОК 8: VERIFICATION З TIMES - СКІЛЬКИ РАЗІВ ВИКЛИКАЛИ ====================

    /**
     * VERIFICATION з times() - перевіряємо, СКІЛЬКИ РАЗІВ викликали метод.
     *
     * verify(mock, times(n)).метод() - перевіряє, що метод викликали рівно n разів
     */
    @Test
    void test09_VerificationТimes() throws BinanceApiException {
        // STUBBING
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(testPrice);

        // Викликаємо метод 3 рази
        mockApiClient.getCurrentPrice("BTCUSDT");
        mockApiClient.getCurrentPrice("ETHUSDT");
        mockApiClient.getCurrentPrice("BNBUSDT");

        // VERIFICATION: перевіряємо, що викликали рівно 3 рази
        verify(mockApiClient, times(3)).getCurrentPrice(anyString());

        System.out.println("✓ Метод був викликаний рівно 3 рази");
    }

    /**
     * VERIFICATION з never() - перевіряємо, що метод НЕ викликали.
     */
    @Test
    void test10_VerificationNever() throws BinanceApiException {
        // Ми НЕ викликаємо жодного методу

        // VERIFICATION: перевіряємо, що метод НЕ викликали
        verify(mockApiClient, never()).getCurrentPrice(anyString());

        System.out.println("✓ Метод НЕ був викликаний (що й очікувалось)");
    }

    // ==================== КРОК 9: ARGUMENT CAPTOR - ЗАХОПЛЕННЯ АРГУМЕНТІВ ====================

    /**
     * ARGUMENT CAPTOR - "захоплює" аргументи, з якими викликали метод.
     *
     * НАВІЩО?
     * Іноді нам потрібно перевірити, з ЯКИМИ ТОЧНО аргументами викликали метод,
     * і потім щось з ними зробити (перевірити, вивести тощо).
     */
    @Test
    void test11_ArgumentCaptor() throws BinanceApiException {
        // Створюємо ArgumentCaptor для String
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        // STUBBING
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(testPrice);

        // Викликаємо метод
        mockApiClient.getCurrentPrice("BTCUSDT");

        // VERIFICATION з захопленням аргумента
        verify(mockApiClient).getCurrentPrice(captor.capture());

        // Тепер можемо отримати захоплений аргумент
        String capturedSymbol = captor.getValue();

        // Перевіряємо, що це була саме ця строка
        assertEquals("BTCUSDT", capturedSymbol);

        System.out.println("✓ ArgumentCaptor захопив аргумент: " + capturedSymbol);
    }

    /**
     * ARGUMENT CAPTOR з кількома викликами - захоплює ВСІ аргументи.
     */
    @Test
    void test12_ArgumentCaptorБагатоВикликів() throws BinanceApiException {
        // Створюємо captor
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        // STUBBING
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(testPrice);

        // Викликаємо 3 рази з різними аргументами
        mockApiClient.getCurrentPrice("BTCUSDT");
        mockApiClient.getCurrentPrice("ETHUSDT");
        mockApiClient.getCurrentPrice("BNBUSDT");

        // VERIFICATION: перевіряємо 3 виклики І захоплюємо аргументи
        verify(mockApiClient, times(3)).getCurrentPrice(captor.capture());

        // getAllValues() повертає ВСІ захоплені аргументи
        var allSymbols = captor.getAllValues();

        // Перевіряємо всі три
        assertEquals(3, allSymbols.size());
        assertTrue(allSymbols.contains("BTCUSDT"));
        assertTrue(allSymbols.contains("ETHUSDT"));
        assertTrue(allSymbols.contains("BNBUSDT"));

        System.out.println("✓ Захоплено всі аргументи: " + allSymbols);
    }

    // ==================== КРОК 10: РЕАЛЬНИЙ ПРИКЛАД ====================

    /**
     * РЕАЛЬНИЙ ПРИКЛАД: Тестуємо метод, який використовує API клієнт.
     *
     * Уявімо, що у нас є метод getFormattedPrice(), який:
     * 1. Отримує ціну через API клієнт
     * 2. Форматує її у строку
     *
     * Ми хочемо протестувати цей метод БЕЗ справжнього API!
     */
    @Test
    void test13_РеальнийПриклад_ТестуванняМетодуЗMock() throws BinanceApiException {
        // STUBBING: навчаємо mock повертати тестову ціну
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(testPrice);

        // Викликаємо наш "справжній" метод (він використовує mock всередині)
        // В реальному коді це був би метод з класу, який ми тестуємо
        CryptoPrice price = mockApiClient.getCurrentPrice("BTCUSDT");
        String formatted = price.toFormattedString();

        // ASSERTIONS: перевіряємо результат
        assertNotNull(formatted);
        assertTrue(formatted.contains("BTCUSDT"));
        assertTrue(formatted.contains("50000"));

        // VERIFICATION: перевіряємо, що API клієнт був викликаний
        verify(mockApiClient).getCurrentPrice("BTCUSDT");

        System.out.println("✓ Реальний приклад працює!");
        System.out.println("  Форматована ціна: " + formatted);
        System.out.println("  І ми НЕ робили справжній HTTP запит!");
    }

    // ==================== ПІДСУМОК ====================

    /**
     * ПІДСУМОК: ОСЬ ВСЕ, ЩО ВИ ВИВЧИЛИ! 🎓
     */
    @Test
    void test14_ПІДСУМОК_ВсіКонцепціїРазом() throws BinanceApiException {
        System.out.println("\n=== MOCKITO: ВСІ ОСНОВНІ КОНЦЕПЦІЇ ===\n");

        // 1. @Mock - створення mock-об'єкта
        System.out.println("1. @Mock - створює підроблений об'єкт");
        assertNotNull(mockApiClient);

        // 2. when().thenReturn() - навчаємо mock що повертати
        System.out.println("2. when().thenReturn() - stubbing (навчання mock)");
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(testPrice);

        // 3. Виклик методу - працює як з справжнім об'єктом
        System.out.println("3. Викликаємо метод (він використовує stubbing)");
        CryptoPrice result = mockApiClient.getCurrentPrice("BTCUSDT");
        assertEquals(testPrice, result);

        // 4. verify() - перевіряємо, що метод викликали
        System.out.println("4. verify() - перевірка, що метод викликали");
        verify(mockApiClient).getCurrentPrice("BTCUSDT");

        // 5. ArgumentCaptor - захоплюємо аргументи
        System.out.println("5. ArgumentCaptor - захоплення аргументів");
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockApiClient).getCurrentPrice(captor.capture());
        assertEquals("BTCUSDT", captor.getValue());

        System.out.println("\n✓ ВСІ КОНЦЕПЦІЇ ПРАЦЮЮТЬ РАЗОМ!\n");

        System.out.println("=== НАВІЩО ВСЕ ЦЕ? ===");
        System.out.println("✅ ШВИДКІ тести (не чекаємо на мережу)");
        System.out.println("✅ НАДІЙНІ тести (не залежать від інтернету)");
        System.out.println("✅ КОНТРОЛЬОВАНІ тести (можемо симулювати помилки)");
        System.out.println("✅ ІЗОЛЬОВАНІ тести (тестуємо тільки наш код)");
        System.out.println("\n=== ВИ ГОТОВІ ВИКОРИСТОВУВАТИ MOCKITO! 🚀 ===\n");
    }
}
