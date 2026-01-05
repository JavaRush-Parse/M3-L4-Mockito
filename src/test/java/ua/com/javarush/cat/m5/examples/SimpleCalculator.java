package ua.com.javarush.cat.m5.examples;

/**
 * ПРОСТИЙ КАЛЬКУЛЯТОР
 * ===================
 *
 * Це дуже простий клас для демонстрації Mockito.
 * Він НЕ має зовнішніх залежностей - це просто приклад для навчання.
 *
 * В реальних проектах ви будете мокати більш складні речі (API, БД тощо).
 */
public class SimpleCalculator {

    /**
     * Додає два числа
     */
    public int add(int a, int b) {
        return a + b;
    }

    /**
     * Віднімає друге число від першого
     */
    public int subtract(int a, int b) {
        return a - b;
    }

    /**
     * Множить два числа
     */
    public int multiply(int a, int b) {
        return a * b;
    }

    /**
     * Ділить перше число на друге
     *
     * @throws ArithmeticException якщо ділимо на нуль
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Не можна ділити на нуль!");
        }
        return a / b;
    }

    /**
     * Перевіряє, чи число є парним
     */
    public boolean isEven(int number) {
        return number % 2 == 0;
    }
}
