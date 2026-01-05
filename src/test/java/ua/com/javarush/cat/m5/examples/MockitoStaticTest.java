package ua.com.javarush.cat.m5.examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * MOCKITO: mockStatic() - МОКАННЯ СТАТИЧНИХ МЕТОДІВ
 * ==================================================
 *
 * ЩО ТАКЕ mockStatic()?
 * ---------------------
 * mockStatic() дозволяє МОКАТИ СТАТИЧНІ МЕТОДИ класів.
 *
 * НАВІЩО ЦЕ ПОТРІБНО?
 * ------------------
 * Статичні методи - це методи, які викликаються БЕЗ створення об'єкта:
 *   - LocalDateTime.now()
 *   - UUID.randomUUID()
 *   - Math.random()
 *   - System.currentTimeMillis()
 *
 * У звичайних тестах ці методи повертають СПРАВЖНІ значення.
 * Це ПРОБЛЕМА, бо:
 *   ❌ Час постійно змінюється (важко тестувати)
 *   ❌ Random дає різні значення (тести нестабільні)
 *   ❌ Не можемо контролювати результат
 *
 * РІШЕННЯ: Мокаємо статичні методи!
 *
 * ⚠️ ВАЖЛИВО:
 * ----------
 * 1. mockStatic() потребує додаткової залежності (вже додана в pom.xml)
 * 2. Мок статичного методу діє тільки в межах try-with-resources блоку
 * 3. Після блоку статичний метод працює знову РЕАЛЬНО
 * 4. Це ПРОСУНУТА техніка - використовуйте обережно!
 *
 * КОЛИ ВИКОРИСТОВУВАТИ?
 * ---------------------
 * ✅ Тестуєте код, що залежить від поточного часу
 * ✅ Тестуєте код з random значеннями
 * ✅ Тестуєте код з UUID генерацією
 * ✅ Тестуєте утиліти зі статичними методами
 *
 * ❌ НЕ зловживайте! Краще переробити код, щоб не залежав від статики
 */
@ExtendWith(MockitoExtension.class)
class MockitoStaticTest {

    // ==================== ПРИКЛАД 1: БАЗОВИЙ mockStatic ====================

    /**
     * ПРИКЛАД 1: Найпростіший mockStatic - мокаємо LocalDateTime.now()
     *
     * Уявіть: ваш код перевіряє поточний час.
     * Як тестувати, якщо час постійно змінюється?
     */
    @Test
    void приклад01_БазовийMockStatic() {
        // Спочатку подивимось що повертає РЕАЛЬНИЙ метод
        LocalDateTime realNow = LocalDateTime.now();
        System.out.println("Реальний час: " + realNow);

        // Тепер МОКАЄМО статичний метод!
        try (MockedStatic<LocalDateTime> mockedDateTime = mockStatic(LocalDateTime.class)) {

            // Фіксований час для тесту
            LocalDateTime fixedTime = LocalDateTime.of(2025, 1, 5, 12, 0, 0);

            // НАВЧАЄМО mock повертати фіксований час
            mockedDateTime.when(LocalDateTime::now).thenReturn(fixedTime);

            // ⚡ ДІЯ: викликаємо статичний метод
            LocalDateTime mockedNow = LocalDateTime.now();

            // ✅ ПЕРЕВІРКА: повертає ФІКСОВАНИЙ час!
            assertEquals(fixedTime, mockedNow);
            assertNotEquals(realNow, mockedNow);

            System.out.println("Замокований час: " + mockedNow);
            System.out.println("✓ Час зафіксований! Можна тестувати!");
        }

        // Після try-блоку метод працює РЕАЛЬНО знову
        LocalDateTime afterMock = LocalDateTime.now();
        System.out.println("Після моку: " + afterMock + " (знову реальний!)");
    }

    // ==================== ПРИКЛАД 2: МОКАННЯ UUID ====================

    /**
     * ПРИКЛАД 2: Мокаємо UUID.randomUUID()
     *
     * UUID генерує випадкові ID. Як тестувати?
     */
    @Test
    void приклад02_МокаємоUUID() {
        // Створюємо фіксований UUID для тесту
        UUID fixedUUID = UUID.fromString("12345678-1234-1234-1234-123456789abc");

        // МОКАЄМО UUID.randomUUID()
        try (MockedStatic<UUID> mockedUUID = mockStatic(UUID.class)) {

            // НАВЧАЄМО повертати фіксований UUID
            mockedUUID.when(UUID::randomUUID).thenReturn(fixedUUID);

            // ⚡ ДІЯ: "генеруємо" UUID
            UUID result1 = UUID.randomUUID();
            UUID result2 = UUID.randomUUID();
            UUID result3 = UUID.randomUUID();

            // ✅ ПЕРЕВІРКА: всі повертають ОДНАКОВИЙ UUID!
            assertEquals(fixedUUID, result1);
            assertEquals(fixedUUID, result2);
            assertEquals(fixedUUID, result3);

            System.out.println("✓ UUID зафіксований:");
            System.out.println("  Всі виклики повертають: " + fixedUUID);
        }

        // Після блоку UUID працює реально
        UUID realUUID = UUID.randomUUID();
        assertNotEquals(fixedUUID, realUUID);
        System.out.println("Після моку: " + realUUID + " (випадковий!)");
    }

    // ==================== ПРИКЛАД 3: МОКАННЯ Math.random() ====================

    /**
     * ПРИКЛАД 3: Мокаємо Math.random()
     *
     * Як тестувати код, що використовує випадкові числа?
     */
    @Test
    void приклад03_МокаємоMathRandom() {
        // МОКАЄМО Math.random()
        try (MockedStatic<Math> mockedMath = mockStatic(Math.class)) {

            // НАВЧАЄМО повертати фіксоване значення
            mockedMath.when(Math::random).thenReturn(0.7);

            // ⚡ ДІЯ: викликаємо Math.random()
            double result = Math.random();

            // ✅ ПЕРЕВІРКА: завжди 0.7!
            assertEquals(0.7, result);

            System.out.println("✓ Math.random() замокований:");
            System.out.println("  Завжди повертає: " + result);
        }
    }

    // ==================== ПРИКЛАД 4: РЕАЛЬНИЙ СЦЕНАРІЙ - ТЕСТУВАННЯ ЧАСУ ====================

    /**
     * ПРИКЛАД 4: Реальний сценарій - метод, що перевіряє час доби
     *
     * У нас є метод isWorkingHours(), який повертає true, якщо зараз робочий час
     */
    @Test
    void приклад04_ТестуванняМетодуЗЧасом() {
        System.out.println("\nТестуємо метод isWorkingHours():");

        // СЦЕНАРІЙ 1: Робочий час (10:00)
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            LocalDateTime workingTime = LocalDateTime.of(2025, 1, 5, 10, 0);
            mockedTime.when(LocalDateTime::now).thenReturn(workingTime);

            boolean result = isWorkingHours();

            assertTrue(result, "10:00 - це робочий час");
            System.out.println("✓ 10:00 - робочий час: " + result);
        }

        // СЦЕНАРІЙ 2: Не робочий час (20:00)
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            LocalDateTime afterWork = LocalDateTime.of(2025, 1, 5, 20, 0);
            mockedTime.when(LocalDateTime::now).thenReturn(afterWork);

            boolean result = isWorkingHours();

            assertFalse(result, "20:00 - не робочий час");
            System.out.println("✓ 20:00 - не робочий час: " + result);
        }

        // СЦЕНАРІЙ 3: Межа (9:00 - початок роботи)
        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            LocalDateTime startWork = LocalDateTime.of(2025, 1, 5, 9, 0);
            mockedTime.when(LocalDateTime::now).thenReturn(startWork);

            boolean result = isWorkingHours();

            assertTrue(result, "9:00 - початок робочого дня");
            System.out.println("✓ 9:00 - початок роботи: " + result);
        }
    }

    /**
     * Метод для тестування - перевіряє чи зараз робочий час (9:00 - 18:00)
     */
    private boolean isWorkingHours() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        return hour >= 9 && hour < 18;
    }

    // ==================== ПРИКЛАД 5: МОКАННЯ ВЛАСНИХ СТАТИЧНИХ МЕТОДІВ ====================

    /**
     * ПРИКЛАД 5: Мокаємо статичний метод ВЛАСНОГО класу
     */
    @Test
    void приклад05_МокаємоВласнийСтатичнийМетод() {
        // Створюємо власний клас для прикладу
        class MyUtils {
            public static String getEnvironment() {
                return "production";  // У реальності читає з системи
            }

            public static int getMaxRetries() {
                return 3;  // У реальності читає з конфігу
            }
        }

        // Перевіряємо реальні значення
        System.out.println("Реальні значення:");
        System.out.println("  Environment: " + MyUtils.getEnvironment());
        System.out.println("  MaxRetries: " + MyUtils.getMaxRetries());

        // МОКАЄМО наш клас
        try (MockedStatic<MyUtils> mockedUtils = mockStatic(MyUtils.class)) {

            // НАВЧАЄМО повертати тестові значення
            mockedUtils.when(MyUtils::getEnvironment).thenReturn("test");
            mockedUtils.when(MyUtils::getMaxRetries).thenReturn(10);

            // ⚡ ДІЯ
            String env = MyUtils.getEnvironment();
            int retries = MyUtils.getMaxRetries();

            // ✅ ПЕРЕВІРКА
            assertEquals("test", env);
            assertEquals(10, retries);

            System.out.println("\nЗамоковані значення:");
            System.out.println("  Environment: " + env);
            System.out.println("  MaxRetries: " + retries);
        }
    }

    // ==================== ПРИКЛАД 6: VERIFICATION СТАТИЧНИХ МЕТОДІВ ====================

    /**
     * ПРИКЛАД 6: Можна ПЕРЕВІРЯТИ виклики статичних методів!
     */
    @Test
    void приклад06_VerificationСтатичнихМетодів() {
        try (MockedStatic<UUID> mockedUUID = mockStatic(UUID.class)) {

            UUID fixedUUID = UUID.fromString("12345678-1234-1234-1234-123456789abc");
            mockedUUID.when(UUID::randomUUID).thenReturn(fixedUUID);

            // ⚡ ДІЯ: викликаємо 3 рази
            UUID.randomUUID();
            UUID.randomUUID();
            UUID.randomUUID();

            // ✅ ПЕРЕВІРКА: verify працює зі статичними методами!
            mockedUUID.verify(UUID::randomUUID, times(3));

            System.out.println("✓ Verify працює зі статичними методами!");
            System.out.println("  UUID.randomUUID() був викликаний 3 рази");
        }
    }

    // ==================== ПРИКЛАД 7: ЧАСТКОВИЙ МОК (деякі методи реальні) ====================

    /**
     * ПРИКЛАД 7: Мокаємо ТІЛЬКИ ДЕЯКІ статичні методи класу
     *
     * Інші методи залишаються реальними!
     */
    @Test
    void приклад07_ЧастковийМокСтатичнихМетодів() {
        try (MockedStatic<Math> mockedMath = mockStatic(Math.class)) {

            // Мокаємо ТІЛЬКИ random(), інші методи реальні
            mockedMath.when(Math::random).thenReturn(0.5);

            // ⚡ ДІЯ
            double random = Math.random();       // Замокований
            double abs = Math.abs(-42);          // Реальний
            int max = Math.max(10, 20);          // Реальний

            // ✅ ПЕРЕВІРКА
            assertEquals(0.5, random, "random замокований");
            assertEquals(42.0, abs, "abs реальний");
            assertEquals(20, max, "max реальний");

            System.out.println("✓ Частковий мок:");
            System.out.println("  Math.random() = " + random + " (мок)");
            System.out.println("  Math.abs(-42) = " + abs + " (реальний)");
            System.out.println("  Math.max(10,20) = " + max + " (реальний)");
        }
    }

    // ==================== ПРИКЛАД 8: МОКАННЯ System.currentTimeMillis() ====================

    /**
     * ПРИКЛАД 8: Мокаємо System.currentTimeMillis()
     *
     * Корисно для тестування таймаутів і часових обмежень
     */
    @Test
    void приклад08_МокаємоSystemTime() {
        try (MockedStatic<System> mockedSystem = mockStatic(System.class)) {

            // Фіксуємо час
            long fixedTime = 1000000000L;
            mockedSystem.when(System::currentTimeMillis).thenReturn(fixedTime);

            // ⚡ ДІЯ
            long time1 = System.currentTimeMillis();
            long time2 = System.currentTimeMillis();

            // ✅ ПЕРЕВІРКА: час не змінюється!
            assertEquals(fixedTime, time1);
            assertEquals(fixedTime, time2);
            assertEquals(time1, time2, "Час зафіксований!");

            System.out.println("✓ System.currentTimeMillis() зафіксований:");
            System.out.println("  Завжди повертає: " + fixedTime);
        }
    }

    // ==================== ПРИКЛАД 9: РЕАЛЬНИЙ ПРИКЛАД - ГЕНЕРАТОР ID ====================

    /**
     * ПРИКЛАД 9: Реальний сценарій - тестуємо генератор унікальних ID
     */
    @Test
    void приклад09_ТестуємоГенераторID() {
        System.out.println("\nТестуємо генератор ID:");

        // Наш генератор ID (спрощений)
        class IDGenerator {
            public static String generateID() {
                return UUID.randomUUID().toString().substring(0, 8);
            }
        }

        // БЕЗ моку - ID завжди різні
        String id1 = IDGenerator.generateID();
        String id2 = IDGenerator.generateID();
        assertNotEquals(id1, id2, "Без моку ID різні");
        System.out.println("Без моку: " + id1 + " ≠ " + id2);

        // З МОКОМ - ID фіксовані!
        try (MockedStatic<UUID> mockedUUID = mockStatic(UUID.class)) {
            UUID fixedUUID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
            mockedUUID.when(UUID::randomUUID).thenReturn(fixedUUID);

            String mockedId1 = IDGenerator.generateID();
            String mockedId2 = IDGenerator.generateID();

            assertEquals(mockedId1, mockedId2, "З моком ID однакові");
            assertEquals("aaaaaaaa", mockedId1);

            System.out.println("З моком: " + mockedId1 + " = " + mockedId2);
        }
    }

    // ==================== ПІДСУМОК ====================

    /**
     * ПІДСУМОК: Все про mockStatic()
     */
    @Test
    void приклад10_ПІДСУМОК() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║       ПІДСУМОК: mockStatic()               ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("ЩО ТАКЕ mockStatic()?");
        System.out.println("  Механізм для МОКАННЯ СТАТИЧНИХ МЕТОДІВ\n");

        System.out.println("НАВІЩО ПОТРІБЕН?");
        System.out.println("  Статичні методи неможливо замокати звичайним @Mock");
        System.out.println("  Але вони часто використовуються:");
        System.out.println("  - LocalDateTime.now() - поточний час");
        System.out.println("  - UUID.randomUUID() - генерація ID");
        System.out.println("  - Math.random() - випадкові числа");
        System.out.println("  - System.currentTimeMillis() - час в мілісекундах\n");

        System.out.println("СИНТАКСИС:");
        System.out.println("  try (MockedStatic<ClassName> mocked = mockStatic(ClassName.class)) {");
        System.out.println("      mocked.when(ClassName::staticMethod).thenReturn(value);");
        System.out.println("      // Використовуємо мок");
        System.out.println("  } // Після блоку мок зникає\n");

        System.out.println("КЛЮЧОВІ МОМЕНТИ:");
        System.out.println("  ✓ Використовується try-with-resources");
        System.out.println("  ✓ Мок діє ТІЛЬКИ в межах try-блоку");
        System.out.println("  ✓ Після блоку метод працює РЕАЛЬНО");
        System.out.println("  ✓ Можна мокати тільки деякі методи класу");
        System.out.println("  ✓ Можна використовувати verify() для перевірки\n");

        System.out.println("КОЛИ ВИКОРИСТОВУВАТИ?");
        System.out.println("  ✅ Код залежить від поточного часу");
        System.out.println("  ✅ Код використовує випадкові значення");
        System.out.println("  ✅ Код генерує UUID");
        System.out.println("  ✅ Тестуєте утиліти зі статичними методами\n");

        System.out.println("⚠️ ВАЖЛИВІ ЗАСТЕРЕЖЕННЯ:");
        System.out.println("  ⚠️ Це ПРОСУНУТА техніка");
        System.out.println("  ⚠️ Потребує додаткової залежності");
        System.out.println("  ⚠️ Краще переробити код, якщо можливо");
        System.out.println("  ⚠️ Не зловживайте!\n");

        System.out.println("АЛЬТЕРНАТИВА:");
        System.out.println("  Замість мокання статичних методів:");
        System.out.println("  1. Створіть інтерфейс TimeProvider");
        System.out.println("  2. Впровадіть через конструктор");
        System.out.println("  3. Мокайте інтерфейс (звичайний @Mock)\n");

        System.out.println("═══════════════════════════════════════════");
        System.out.println("  ВИ ОСВОЇЛИ mockStatic()! 🚀");
        System.out.println("═══════════════════════════════════════════\n");
    }
}
