package model;

/**
 * Дополнительная опция подписки (например, «Отключение рекламы» или «Качество 4К»).
 * <p>
 * Класс демонстрирует инкапсуляцию: оба поля закрыты, название неизменяемо
 * ({@code final}), а стоимость меняется только через сеттер с валидацией.
 */
public class Option {

    /** Максимально допустимая стоимость опции (защита от опечаток при вводе). */
    private static final double MAX_PRICE = 1_000_000.0;

    /** Название опции (после создания объекта не изменяется). */
    private final String name;

    /** Ежемесячная стоимость опции, руб. */
    private double monthlyPrice;

    /**
     * Полный конструктор.
     *
     * @param name         название опции
     * @param monthlyPrice стоимость опции в месяц
     */
    public Option(String name, double monthlyPrice) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название опции не может быть пустым");
        }
        this.name = name;
        setMonthlyPrice(monthlyPrice);
    }

    public String getName() {
        return name;
    }

    public double getMonthlyPrice() {
        return monthlyPrice;
    }

    /**
     * Сеттер с обязательной валидацией: стоимость не может быть отрицательной,
     * бесконечной, NaN или превышать {@link #MAX_PRICE}.
     *
     * @param monthlyPrice новая стоимость опции
     */
    public void setMonthlyPrice(double monthlyPrice) {
        if (Double.isNaN(monthlyPrice) || Double.isInfinite(monthlyPrice)) {
            throw new IllegalArgumentException("Стоимость опции должна быть конечным числом");
        }
        if (monthlyPrice < 0) {
            throw new IllegalArgumentException("Стоимость опции не может быть отрицательной: " + monthlyPrice);
        }
        if (monthlyPrice > MAX_PRICE) {
            throw new IllegalArgumentException("Стоимость опции превышает допустимый предел: " + monthlyPrice);
        }
        this.monthlyPrice = monthlyPrice;
    }

    @Override
    public String toString() {
        return "%s (%.2f руб./мес.)".formatted(name, monthlyPrice);
    }
}
