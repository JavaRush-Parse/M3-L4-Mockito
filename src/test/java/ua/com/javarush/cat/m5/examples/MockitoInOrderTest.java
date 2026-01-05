package ua.com.javarush.cat.m5.examples;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.javarush.cat.m5.client.BinanceApiClient;
import ua.com.javarush.cat.m5.client.BinanceApiException;
import ua.com.javarush.cat.m5.model.CryptoPrice;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.*;

/**
 * MOCKITO: InOrder - ПЕРЕВІРКА ПОРЯДКУ ВИКЛИКІВ
 * ==============================================
 *
 * ЩО ТАКЕ InOrder?
 * ----------------
 * InOrder - це механізм Mockito для перевірки, що методи викликались
 * у КОНКРЕТНОМУ ПОРЯДКУ.
 *
 * НАВІЩО ЦЕ ПОТРІБНО?
 * ------------------
 * Іноді порядок викликів ВАЖЛИВИЙ! Наприклад:
 *
 * ✅ ПРАВИЛЬНО:
 *    1. Відкрити файл
 *    2. Записати дані
 *    3. Закрити файл
 *
 * ❌ НЕПРАВИЛЬНО:
 *    1. Записати дані (файл не відкритий!)
 *    2. Відкрити файл
 *    3. Закрити файл
 *
 * ПРИКЛАДИ З РЕАЛЬНОГО ЖИТТЯ:
 * ---------------------------
 * 1. Робота з файлами: open → write → close
 * 2. Транзакції БД: begin → query → commit
 * 3. HTTP запити: authenticate → fetch data → logout
 * 4. Ініціалізація: config → connect → start
 *
 * SYNTAX:
 * -------
 * InOrder inOrder = inOrder(mock1, mock2);
 * inOrder.verify(mock1).method1();
 * inOrder.verify(mock2).method2();
 *
 * ВАЖЛИВО:
 * --------
 * - Звичайний verify() НЕ перевіряє порядок
 * - InOrder verify() перевіряє ТОЧНИЙ порядок
 * - Можна перевіряти кілька mock-об'єктів одночасно
 */
@ExtendWith(MockitoExtension.class)
class MockitoInOrderTest {

    @Mock
    private BinanceApiClient mockApiClient;

    @Mock
    private SimpleCalculator mockCalculator;

    private CryptoPrice btcPrice;
    private CryptoPrice ethPrice;
    private CryptoPrice bnbPrice;

    @BeforeEach
    void setUp() {
        btcPrice = new CryptoPrice("BTCUSDT", new BigDecimal("50000"), Instant.now());
        ethPrice = new CryptoPrice("ETHUSDT", new BigDecimal("3000"), Instant.now());
        bnbPrice = new CryptoPrice("BNBUSDT", new BigDecimal("400"), Instant.now());
    }

    // ==================== ПРИКЛАД 1: БАЗОВИЙ InOrder ====================

    /**
     * ПРИКЛАД 1: Найпростіший InOrder - перевірка порядку двох викликів
     *
     * Перевіряємо, що спочатку викликали method1(), потім method2()
     */
    @Test
    void приклад01_БазовийInOrder() {
        // 🔧 НАЛАШТУВАННЯ
        when(mockCalculator.add(anyInt(), anyInt())).thenReturn(10);
        when(mockCalculator.multiply(anyInt(), anyInt())).thenReturn(20);

        // ⚡ ДІЯ: викликаємо методи у ПЕВНОМУ порядку
        mockCalculator.add(2, 3);          // Перший виклик
        mockCalculator.multiply(4, 5);     // Другий виклик

        // ✅ ПЕРЕВІРКА: перевіряємо порядок
        // Створюємо InOrder для mockCalculator
        InOrder inOrder = inOrder(mockCalculator);

        // Перевіряємо що add був викликаний ПЕРЕД multiply
        inOrder.verify(mockCalculator).add(2, 3);
        inOrder.verify(mockCalculator).multiply(4, 5);

        System.out.println("✓ Методи викликані у правильному порядку:");
        System.out.println("  1. add(2, 3)");
        System.out.println("  2. multiply(4, 5)");
    }

    /**
     * ЩО БУДЕ, ЯКЩО ПОРЯДОК НЕПРАВИЛЬНИЙ?
     *
     * InOrder ПРОВАЛИТЬ тест, якщо порядок не відповідає очікуваному!
     */
    @Test
    void приклад02_НеправильнийПорядокПровалюється() {
        // ⚡ ДІЯ: викликаємо у ЗВОРОТНОМУ порядку
        mockCalculator.multiply(4, 5);     // Спочатку multiply
        mockCalculator.add(2, 3);          // Потім add

        // ✅ ПЕРЕВІРКА: очікуємо інший порядок
        InOrder inOrder = inOrder(mockCalculator);

        // Це ПРОВАЛИТЬСЯ, бо add був викликаний ПІСЛЯ multiply!
        try {
            inOrder.verify(mockCalculator).add(2, 3);        // Очікуємо, що add був першим
            inOrder.verify(mockCalculator).multiply(4, 5);   // А multiply другим
            System.out.println("❌ Тест НЕ повинен був пройти!");
        } catch (AssertionError e) {
            System.out.println("✓ InOrder правильно виявив неправильний порядок!");
            System.out.println("  Очікували: add → multiply");
            System.out.println("  Отримали: multiply → add");
        }
    }

    // ==================== ПРИКЛАД 2: РЕАЛЬНИЙ СЦЕНАРІЙ - ТРАНЗАКЦІЯ ====================

    /**
     * ПРИКЛАД 3: Реальний сценарій - робота з API у певному порядку
     *
     * Уявіть: спочатку треба отримати ціну BTC, потім ETH, потім BNB
     * (наприклад, для розрахунку арбітражу)
     */
    @Test
    void приклад03_РеальнийСценарій_ПослідовніAPIЗапити() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);
        when(mockApiClient.getCurrentPrice("ETHUSDT")).thenReturn(ethPrice);
        when(mockApiClient.getCurrentPrice("BNBUSDT")).thenReturn(bnbPrice);

        // ⚡ ДІЯ: робимо запити у певному порядку
        System.out.println("Робимо API запити у порядку:");
        mockApiClient.getCurrentPrice("BTCUSDT");
        System.out.println("  1. Отримали ціну BTC");

        mockApiClient.getCurrentPrice("ETHUSDT");
        System.out.println("  2. Отримали ціну ETH");

        mockApiClient.getCurrentPrice("BNBUSDT");
        System.out.println("  3. Отримали ціну BNB");

        // ✅ ПЕРЕВІРКА: перевіряємо що порядок правильний
        InOrder inOrder = inOrder(mockApiClient);

        inOrder.verify(mockApiClient).getCurrentPrice("BTCUSDT");
        inOrder.verify(mockApiClient).getCurrentPrice("ETHUSDT");
        inOrder.verify(mockApiClient).getCurrentPrice("BNBUSDT");

        System.out.println("✓ Всі запити виконані у правильній послідовності!");
    }

    // ==================== ПРИКЛАД 3: InOrder З КІЛЬКОМА MOCK-ОБ'ЄКТАМИ ====================

    /**
     * ПРИКЛАД 4: InOrder може перевіряти КІЛЬКА mock-об'єктів одночасно!
     *
     * Уявіть: спочатку робимо розрахунок (Calculator), потім API запит (ApiClient)
     */
    @Test
    void приклад04_InOrderЗКількомаMocks() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ
        when(mockCalculator.add(2, 3)).thenReturn(5);
        when(mockApiClient.getCurrentPrice("BTCUSDT")).thenReturn(btcPrice);

        // ⚡ ДІЯ: викликаємо методи з РІЗНИХ mock-об'єктів
        mockCalculator.add(2, 3);                      // Спочатку калькулятор
        mockApiClient.getCurrentPrice("BTCUSDT");      // Потім API

        // ✅ ПЕРЕВІРКА: InOrder для ОБОХ мокових об'єктів
        InOrder inOrder = inOrder(mockCalculator, mockApiClient);

        // Перевіряємо порядок між різними моками!
        inOrder.verify(mockCalculator).add(2, 3);
        inOrder.verify(mockApiClient).getCurrentPrice("BTCUSDT");

        System.out.println("✓ InOrder працює з кількома mock-об'єктами!");
        System.out.println("  1. mockCalculator.add()");
        System.out.println("  2. mockApiClient.getCurrentPrice()");
    }

    // ==================== ПРИКЛАД 4: InOrder НЕ ВИМАГАЄ ВСІХ ВИКЛИКІВ ====================

    /**
     * ПРИКЛАД 5: InOrder перевіряє тільки ТІ виклики, які ви вказали
     *
     * Якщо були інші виклики - це ОК, поки вказані виклики у правильному порядку
     */
    @Test
    void приклад05_InOrderПеревіряєТількиВказаніВиклики() {
        // ⚡ ДІЯ: робимо 5 викликів
        mockCalculator.add(1, 1);
        mockCalculator.multiply(2, 2);    // ← Цей перевіримо
        mockCalculator.subtract(3, 3);
        mockCalculator.divide(4, 4);      // ← І цей перевіримо
        mockCalculator.isEven(5);

        // ✅ ПЕРЕВІРКА: перевіряємо тільки 2 з 5 викликів
        InOrder inOrder = inOrder(mockCalculator);

        // Перевіряємо тільки multiply і divide (пропускаємо інші)
        inOrder.verify(mockCalculator).multiply(2, 2);
        inOrder.verify(mockCalculator).divide(4, 4);

        // Це пройде, бо multiply БУВ викликаний ПЕРЕД divide
        // Інші виклики (add, subtract, isEven) ігноруються

        System.out.println("✓ InOrder перевіряє тільки вказані виклики:");
        System.out.println("  Перевірили: multiply → divide");
        System.out.println("  Пропустили: add, subtract, isEven");
    }

    // ==================== ПРИКЛАД 5: InOrder З ПОВТОРЮВАНИМИ ВИКЛИКАМИ ====================

    /**
     * ПРИКЛАД 6: InOrder працює з повторюваними викликами того самого методу
     */
    @Test
    void приклад06_InOrderЗПовторюванимиВикликами() throws BinanceApiException {
        // 🔧 НАЛАШТУВАННЯ
        when(mockApiClient.getCurrentPrice(anyString())).thenReturn(btcPrice);

        // ⚡ ДІЯ: викликаємо той самий метод кілька разів
        mockApiClient.getCurrentPrice("BTCUSDT");
        mockApiClient.getCurrentPrice("ETHUSDT");
        mockApiClient.getCurrentPrice("BTCUSDT");   // Повторний виклик для BTC

        // ✅ ПЕРЕВІРКА: перевіряємо порядок всіх викликів
        InOrder inOrder = inOrder(mockApiClient);

        inOrder.verify(mockApiClient).getCurrentPrice("BTCUSDT");   // Перший BTC
        inOrder.verify(mockApiClient).getCurrentPrice("ETHUSDT");   // ETH
        inOrder.verify(mockApiClient).getCurrentPrice("BTCUSDT");   // Другий BTC

        System.out.println("✓ InOrder відстежує повторювані виклики:");
        System.out.println("  1. getCurrentPrice(BTC)");
        System.out.println("  2. getCurrentPrice(ETH)");
        System.out.println("  3. getCurrentPrice(BTC) - повторний");
    }

    // ==================== ПРИКЛАД 6: КОМБІНАЦІЯ InOrder + verify() ====================

    /**
     * ПРИКЛАД 7: Можна комбінувати InOrder з звичайним verify()
     *
     * InOrder - для перевірки порядку
     * verify() - для перевірки що метод взагалі викликався
     */
    @Test
    void приклад07_КомбінаціяInOrderТаVerify() {
        // ⚡ ДІЯ
        mockCalculator.add(1, 2);
        mockCalculator.multiply(3, 4);
        mockCalculator.subtract(5, 6);

        // ✅ ПЕРЕВІРКА 1: InOrder для порядку
        InOrder inOrder = inOrder(mockCalculator);
        inOrder.verify(mockCalculator).add(1, 2);
        inOrder.verify(mockCalculator).multiply(3, 4);

        // ✅ ПЕРЕВІРКА 2: Звичайний verify для підрахунку
        verify(mockCalculator, times(1)).add(1, 2);
        verify(mockCalculator, times(1)).multiply(3, 4);
        verify(mockCalculator, times(1)).subtract(5, 6);

        System.out.println("✓ InOrder + verify() працюють разом:");
        System.out.println("  InOrder перевірив порядок");
        System.out.println("  verify() перевірив кількість викликів");
    }

    // ==================== ПРИКЛАД 7: РЕАЛЬНИЙ ПРИКЛАД - ЖИТТЄВИЙ ЦИКЛ ====================

    /**
     * ПРИКЛАД 8: Реальний сценарій - життєвий цикл ресурсу
     *
     * Симулюємо: ініціалізація → використання → закриття
     */
    @Test
    void приклад08_ЖиттєвийЦиклРесурсу() throws BinanceApiException {
        // ⚡ ДІЯ: симулюємо життєвий цикл
        System.out.println("Життєвий цикл:");

        // 1. Ініціалізація
        mockApiClient.getCurrentPrice("CONFIG");
        System.out.println("  1. Ініціалізація (отримали конфіг)");

        // 2. Використання
        mockApiClient.getCurrentPrice("BTCUSDT");
        System.out.println("  2. Робота (отримали ціну BTC)");

        mockApiClient.getCurrentPrice("ETHUSDT");
        System.out.println("  3. Робота (отримали ціну ETH)");

        // 3. Завершення
        mockApiClient.getCurrentPrice("LOGOUT");
        System.out.println("  4. Завершення (logout)");

        // ✅ ПЕРЕВІРКА: життєвий цикл виконаний у правильному порядку
        InOrder inOrder = inOrder(mockApiClient);

        inOrder.verify(mockApiClient).getCurrentPrice("CONFIG");    // Ініціалізація
        inOrder.verify(mockApiClient).getCurrentPrice("BTCUSDT");   // Робота
        inOrder.verify(mockApiClient).getCurrentPrice("ETHUSDT");   // Робота
        inOrder.verify(mockApiClient).getCurrentPrice("LOGOUT");    // Завершення

        System.out.println("✓ Життєвий цикл виконаний правильно!");
    }

    // ==================== ПРИКЛАД 8: РІЗНИЦЯ МІЖ verify() ТА InOrder ====================

    /**
     * ПРИКЛАД 9: Демонстрація різниці між verify() та InOrder
     *
     * verify() - НЕ перевіряє порядок
     * InOrder - ПЕРЕВІРЯЄ порядок
     */
    @Test
    void приклад09_РізницяМіжVerifyТаInOrder() {
        // ⚡ ДІЯ: викликаємо у порядку B → A
        mockCalculator.multiply(2, 3);    // Спочатку multiply
        mockCalculator.add(1, 2);         // Потім add

        // ✅ ПЕРЕВІРКА 1: Звичайний verify() НЕ перевіряє порядок
        verify(mockCalculator).add(1, 2);         // OK
        verify(mockCalculator).multiply(2, 3);    // OK
        // Обидва пройшли, хоча порядок інший!

        System.out.println("✓ Звичайний verify():");
        System.out.println("  - НЕ перевіряє порядок");
        System.out.println("  - Тільки перевіряє ЧИ викликали метод");
        System.out.println();

        // ✅ ПЕРЕВІРКА 2: InOrder ПЕРЕВІРЯЄ порядок
        InOrder inOrder = inOrder(mockCalculator);

        // Якщо ми очікуємо add → multiply, але насправді було multiply → add
        try {
            inOrder.verify(mockCalculator).add(1, 2);         // Очікуємо add першим
            inOrder.verify(mockCalculator).multiply(2, 3);    // Потім multiply
            System.out.println("❌ InOrder НЕ повинен був пройти!");
        } catch (AssertionError e) {
            System.out.println("✓ InOrder:");
            System.out.println("  - ПЕРЕВІРЯЄ порядок");
            System.out.println("  - Виявив неправильний порядок!");
        }
    }

    // ==================== ПІДСУМОК ====================

    /**
     * ПІДСУМОК: Все про InOrder
     */
    @Test
    void приклад10_ПІДСУМОК() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║           ПІДСУМОК: InOrder                ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("ЩО ТАКЕ InOrder?");
        System.out.println("  Механізм для перевірки ПОРЯДКУ викликів методів\n");

        System.out.println("НАВІЩО ПОТРІБЕН?");
        System.out.println("  Коли порядок операцій ВАЖЛИВИЙ:");
        System.out.println("  - Робота з файлами (open → write → close)");
        System.out.println("  - Транзакції (begin → query → commit)");
        System.out.println("  - Життєві цикли (init → use → cleanup)");
        System.out.println("  - Послідовні API запити\n");

        System.out.println("СИНТАКСИС:");
        System.out.println("  InOrder inOrder = inOrder(mock);");
        System.out.println("  inOrder.verify(mock).method1();");
        System.out.println("  inOrder.verify(mock).method2();\n");

        System.out.println("КЛЮЧОВІ МОМЕНТИ:");
        System.out.println("  ✓ Звичайний verify() НЕ перевіряє порядок");
        System.out.println("  ✓ InOrder ПЕРЕВІРЯЄ точний порядок");
        System.out.println("  ✓ Може працювати з кількома mock-об'єктами");
        System.out.println("  ✓ Перевіряє тільки вказані виклики");
        System.out.println("  ✓ Можна комбінувати з verify()\n");

        System.out.println("ПРИКЛАД:");
        System.out.println("  // Викликаємо методи");
        System.out.println("  mock.method1();");
        System.out.println("  mock.method2();");
        System.out.println();
        System.out.println("  // Перевіряємо порядок");
        System.out.println("  InOrder inOrder = inOrder(mock);");
        System.out.println("  inOrder.verify(mock).method1();  // Перший");
        System.out.println("  inOrder.verify(mock).method2();  // Другий\n");

        System.out.println("КОЛИ ВИКОРИСТОВУВАТИ?");
        System.out.println("  ✅ Порядок операцій критичний");
        System.out.println("  ✅ Тестуєте життєві цикли");
        System.out.println("  ✅ Тестуєте послідовності операцій");
        System.out.println("  ❌ Порядок НЕ важливий (звичайний verify)\n");

        System.out.println("═══════════════════════════════════════════");
        System.out.println("  ВИ ОСВОЇЛИ InOrder! 🎯");
        System.out.println("═══════════════════════════════════════════\n");
    }
}
