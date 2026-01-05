package ua.com.javarush.cat.m5.examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * MOCKITO ДЛЯ ПОЧАТКІВЦІВ: ПРИКЛАД З КАЛЬКУЛЯТОРОМ
 * =================================================
 *
 * Цей клас показує НАЙПРОСТІШІ приклади Mockito на класі калькулятора.
 * Хоча калькулятор - це простий клас, концепції Mockito тут такі самі,
 * як і для складних класів з API, базами даних тощо.
 *
 * СТРУКТУРА КОЖНОГО ТЕСТУ:
 * 1. 🔧 НАЛАШТУВАННЯ (Arrange) - готуємо дані і моки
 * 2. ⚡ ДІЯ (Act) - викликаємо метод, який тестуємо
 * 3. ✅ ПЕРЕВІРКА (Assert) - перевіряємо результат
 *
 * ЧИТАЙТЕ ТЕСТИ ПО ПОРЯДКУ! Кожен наступний трохи складніший.
 */
@ExtendWith(MockitoExtension.class)  // Вмикаємо Mockito
class SimpleCalculatorMockitoTest {

    // ==================== ЧАСТИНА 1: @Mock - ПОВНА ПІДРОБКА ====================

    /**
     * @Mock створює ПОВНІСТЮ підроблений об'єкт.
     *
     * ЩО ЦЕ ОЗНАЧАЄ?
     * - Всі методи за замовчуванням повертають "порожні" значення (0, null, false)
     * - Ви ПОВНІСТЮ контролюєте, що він робить
     * - Реальні методи НЕ виконуються!
     *
     * КОЛИ ВИКОРИСТОВУВАТИ @Mock?
     * - Коли хочете ПОВНІСТЮ контролювати поведінку об'єкта
     * - Коли реальний об'єкт робить щось складне (API, БД, файли)
     * - Найчастіший варіант у тестах!
     */
    @Mock
    private SimpleCalculator mockCalculator;

    /**
     * ПРИКЛАД 1: Mock за замовчуванням повертає 0
     *
     * Якщо ми НЕ навчили mock що повертати (stubbing),
     * він поверне значення за замовчуванням:
     * - для int це 0
     * - для boolean це false
     * - для об'єктів це null
     */
    @Test
    void приклад01_MockБезStubbingПовертає0() {
        // ⚡ ДІЯ: викликаємо метод на mock-об'єкті
        // Ми НЕ робили stubbing, тому mock не знає, що повертати
        int result = mockCalculator.add(5, 3);

        // ✅ ПЕРЕВІРКА: mock поверне 0 (значення за замовчуванням для int)
        assertEquals(0, result, "Mock без stubbing повертає 0");

        System.out.println("Mock.add(5, 3) = " + result + " (повернув 0, бо не було stubbing)");
    }

    /**
     * ПРИКЛАД 2: Навчаємо mock повертати конкретне значення
     *
     * when().thenReturn() - це "навчання" mock:
     * "Коли викличуть метод add(5, 3), поверни 100"
     */
    @Test
    void приклад02_НавчаємоMockЩоПовертати() {
        // 🔧 НАЛАШТУВАННЯ: навчаємо mock
        // "Коли викличуть add(5, 3), поверни 100"
        when(mockCalculator.add(5, 3)).thenReturn(100);

        // ⚡ ДІЯ: викликаємо метод
        int result = mockCalculator.add(5, 3);

        // ✅ ПЕРЕВІРКА: отримали 100, яке ми вказали
        assertEquals(100, result, "Mock має повернути те, що ми вказали");

        System.out.println("Mock.add(5, 3) = " + result + " (ми навчили повертати 100)");
    }

    /**
     * ПРИКЛАД 3: Різні stubbing для різних аргументів
     *
     * Можна навчити mock повертати різні значення залежно від аргументів.
     */
    @Test
    void приклад03_РізніВідповідіДляРізнихАргументів() {
        // 🔧 НАЛАШТУВАННЯ: різні stubbing
        when(mockCalculator.add(2, 2)).thenReturn(4);    // 2 + 2 = 4
        when(mockCalculator.add(5, 5)).thenReturn(10);   // 5 + 5 = 10
        when(mockCalculator.add(1, 1)).thenReturn(999);  // 1 + 1 = 999 (магія!)

        // ⚡ ДІЯ: викликаємо з різними аргументами
        int result1 = mockCalculator.add(2, 2);
        int result2 = mockCalculator.add(5, 5);
        int result3 = mockCalculator.add(1, 1);

        // ✅ ПЕРЕВІРКА
        assertEquals(4, result1);
        assertEquals(10, result2);
        assertEquals(999, result3, "Може повертати будь-яке значення!");

        System.out.println("add(2, 2) = " + result1);
        System.out.println("add(5, 5) = " + result2);
        System.out.println("add(1, 1) = " + result3 + " (магічне значення!)");
    }

    /**
     * ПРИКЛАД 4: Stubbing для boolean методів
     *
     * Можна навчати mock повертати true/false
     */
    @Test
    void приклад04_StubbingДляBoolean() {
        // 🔧 НАЛАШТУВАННЯ
        when(mockCalculator.isEven(2)).thenReturn(true);   // 2 - парне
        when(mockCalculator.isEven(3)).thenReturn(false);  // 3 - непарне
        when(mockCalculator.isEven(999)).thenReturn(true); // 999 - "парне" (бо ми так сказали!)

        // ⚡ ДІЯ
        boolean is2Even = mockCalculator.isEven(2);
        boolean is3Even = mockCalculator.isEven(3);
        boolean is999Even = mockCalculator.isEven(999);

        // ✅ ПЕРЕВІРКА
        assertTrue(is2Even);
        assertFalse(is3Even);
        assertTrue(is999Even, "Mock повертає що завгодно, навіть неправду!");

        System.out.println("isEven(2) = " + is2Even);
        System.out.println("isEven(3) = " + is3Even);
        System.out.println("isEven(999) = " + is999Even + " (не відповідає реальності, але mock так навчили)");
    }

    /**
     * ПРИКЛАД 5: Stubbing виключень (помилок)
     *
     * when().thenThrow() - навчаємо mock кидати помилку
     *
     * НАВІЩО?
     * Щоб тестувати, як наш код обробляє помилки!
     */
    @Test
    void приклад05_StubbingВиключення() {
        // 🔧 НАЛАШТУВАННЯ: навчаємо mock кидати помилку
        when(mockCalculator.divide(10, 0))
            .thenThrow(new ArithmeticException("Ділення на нуль!"));

        // ⚡ ДІЯ і ✅ ПЕРЕВІРКА разом:
        // Перевіряємо, що помилка дійсно кидається
        ArithmeticException exception = assertThrows(
            ArithmeticException.class,
            () -> mockCalculator.divide(10, 0),
            "Mock має кинути виключення"
        );

        // Перевіряємо текст помилки
        assertEquals("Ділення на нуль!", exception.getMessage());

        System.out.println("✓ Mock правильно кинув помилку: " + exception.getMessage());
    }

    /**
     * ПРИКЛАД 6: verify() - перевірка, що метод викликали
     *
     * verify() дозволяє перевірити, ЧИ викликали метод і З ЯКИМИ аргументами
     *
     * НАВІЩО?
     * Іноді важливо не тільки ЩО повернув метод, але й ЧИ його взагалі викликали.
     */
    @Test
    void приклад06_VerifyПеревіряєВиклик() {
        // 🔧 НАЛАШТУВАННЯ
        when(mockCalculator.add(2, 3)).thenReturn(5);

        // ⚡ ДІЯ: викликаємо метод
        mockCalculator.add(2, 3);

        // ✅ ПЕРЕВІРКА: перевіряємо, що метод був викликаний
        verify(mockCalculator).add(2, 3);

        System.out.println("✓ Метод add(2, 3) був викликаний");
    }

    /**
     * ПРИКЛАД 7: verify() з times() - скільки разів викликали
     *
     * times(n) перевіряє, що метод викликали РІВНО n разів
     */
    @Test
    void приклад07_VerifyСкількиРазів() {
        // 🔧 НАЛАШТУВАННЯ
        when(mockCalculator.add(anyInt(), anyInt())).thenReturn(10);

        // ⚡ ДІЯ: викликаємо 3 рази
        mockCalculator.add(1, 2);
        mockCalculator.add(3, 4);
        mockCalculator.add(5, 6);

        // ✅ ПЕРЕВІРКА: перевіряємо, що викликали рівно 3 рази
        verify(mockCalculator, times(3)).add(anyInt(), anyInt());

        System.out.println("✓ Метод add() був викликаний рівно 3 рази");
    }

    /**
     * ПРИКЛАД 8: verify() з never() - метод НЕ викликали
     *
     * never() перевіряє, що метод НЕ викликали жодного разу
     */
    @Test
    void приклад08_VerifyNever_МетодНеВикликали() {
        // ⚡ ДІЯ: НЕ викликаємо жодного методу
        // (нічого не робимо)

        // ✅ ПЕРЕВІРКА: перевіряємо, що divide НЕ викликали
        verify(mockCalculator, never()).divide(anyInt(), anyInt());

        System.out.println("✓ Метод divide() НЕ був викликаний (що правильно)");
    }

    /**
     * ПРИКЛАД 9: anyInt() - матчер "будь-яке число"
     *
     * anyInt() означає "будь-яке ціле число"
     * Це корисно, коли не важливо конкретне значення аргументу
     */
    @Test
    void приклад09_АргументМатчерAnyInt() {
        // 🔧 НАЛАШТУВАННЯ: для БУДЬ-ЯКИХ двох чисел повертай 42
        when(mockCalculator.add(anyInt(), anyInt())).thenReturn(42);

        // ⚡ ДІЯ: викликаємо з різними числами
        int result1 = mockCalculator.add(1, 2);
        int result2 = mockCalculator.add(100, 200);
        int result3 = mockCalculator.add(-5, 999);

        // ✅ ПЕРЕВІРКА: всі повертають 42
        assertEquals(42, result1);
        assertEquals(42, result2);
        assertEquals(42, result3);

        System.out.println("add(1, 2) = " + result1);
        System.out.println("add(100, 200) = " + result2);
        System.out.println("add(-5, 999) = " + result3);
        System.out.println("Всі повертають 42, бо ми використали anyInt()");
    }

    // ==================== ЧАСТИНА 2: @Spy - ЧАСТКОВА ПІДРОБКА ====================

    /**
     * @Spy створює "шпигуна" - об'єкт, який:
     * - За замовчуванням виконує РЕАЛЬНІ методи
     * - Але ви можете "підмінити" окремі методи (stubbing)
     * - І можете відстежувати виклики (verify)
     *
     * РІЗНИЦЯ МІЖ @Mock та @Spy:
     * - @Mock: ВСІ методи підроблені, нічого не працює реально
     * - @Spy: Методи працюють РЕАЛЬНО, якщо ви не зробили stubbing
     *
     * КОЛИ ВИКОРИСТОВУВАТИ @Spy?
     * - Коли хочете тестувати РЕАЛЬНУ логіку
     * - Але підмінити лише деякі методи
     * - Менш поширено, ніж @Mock
     */
    @Spy
    private SimpleCalculator spyCalculator;

    /**
     * ПРИКЛАД 10: @Spy виконує реальні методи
     *
     * Без stubbing @Spy викликає РЕАЛЬНИЙ метод
     */
    @Test
    void приклад10_SpyВиконуєРеальніМетоди() {
        // ⚡ ДІЯ: викликаємо метод (БЕЗ stubbing)
        // Spy викличе РЕАЛЬНИЙ метод add()
        int result = spyCalculator.add(5, 3);

        // ✅ ПЕРЕВІРКА: результат РЕАЛЬНИЙ (5 + 3 = 8)
        assertEquals(8, result, "Spy виконує реальний код");

        System.out.println("spy.add(5, 3) = " + result + " (реальний результат!)");
    }

    /**
     * ПРИКЛАД 11: @Spy з stubbing - підміняємо окремі методи
     *
     * Можна "підмінити" окремі методи, інші залишаться реальними
     */
    @Test
    void приклад11_SpyЗStubbingПідміняєМетод() {
        // 🔧 НАЛАШТУВАННЯ: підміняємо ТІЛЬКИ метод multiply
        when(spyCalculator.multiply(2, 3)).thenReturn(999);

        // ⚡ ДІЯ
        int realAdd = spyCalculator.add(2, 3);        // Реальний метод
        int stubbedMultiply = spyCalculator.multiply(2, 3);  // Підмінений метод

        // ✅ ПЕРЕВІРКА
        assertEquals(5, realAdd, "add працює реально: 2 + 3 = 5");
        assertEquals(999, stubbedMultiply, "multiply підмінений: повертає 999");

        System.out.println("spy.add(2, 3) = " + realAdd + " (реальний)");
        System.out.println("spy.multiply(2, 3) = " + stubbedMultiply + " (підмінений)");
    }

    /**
     * ПРИКЛАД 12: verify() працює і з @Spy
     *
     * Можна відстежувати виклики методів на spy
     */
    @Test
    void приклад12_VerifyПрацюєЗSpy() {
        // ⚡ ДІЯ: викликаємо реальні методи
        spyCalculator.add(1, 2);
        spyCalculator.multiply(3, 4);

        // ✅ ПЕРЕВІРКА: перевіряємо, що методи викликали
        verify(spyCalculator).add(1, 2);
        verify(spyCalculator).multiply(3, 4);
        verify(spyCalculator, never()).divide(anyInt(), anyInt());

        System.out.println("✓ Spy дозволяє відстежувати виклики реальних методів");
    }

    // ==================== ПІДСУМОК ====================

    /**
     * ПІДСУМОК: Що ми вивчили про @Mock та @Spy
     */
    @Test
    void приклад13_ПІДСУМОК() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   ПІДСУМОК: @Mock vs @Spy                  ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        System.out.println("@Mock (повна підробка):");
        System.out.println("  ✓ ВСІ методи підроблені");
        System.out.println("  ✓ За замовчуванням повертають 0/null/false");
        System.out.println("  ✓ Ви повністю контролюєте поведінку");
        System.out.println("  ✓ Використовується у 90% тестів");
        System.out.println();

        System.out.println("@Spy (часткова підробка):");
        System.out.println("  ✓ Методи працюють РЕАЛЬНО");
        System.out.println("  ✓ Можна підмінити окремі методи");
        System.out.println("  ✓ Можна відстежувати виклики");
        System.out.println("  ✓ Використовується рідше");
        System.out.println();

        System.out.println("Основні концепції Mockito:");
        System.out.println("  1. when().thenReturn() - навчаємо що повертати");
        System.out.println("  2. when().thenThrow() - навчаємо кидати помилку");
        System.out.println("  3. verify() - перевіряємо, що метод викликали");
        System.out.println("  4. times(n) - перевіряємо кількість викликів");
        System.out.println("  5. never() - перевіряємо, що НЕ викликали");
        System.out.println("  6. anyInt()/anyString() - матчери аргументів");
        System.out.println();

        System.out.println("═══════════════════════════════════════════");
        System.out.println("     ВИ ГОТОВІ ВИКОРИСТОВУВАТИ MOCKITO! 🚀    ");
        System.out.println("═══════════════════════════════════════════\n");
    }
}
