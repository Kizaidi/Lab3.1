package model;

/**
 * Пользовательская (индивидуальная) подписка одного человека.
 * <p>
 * Переопределённый метод расчёта обходит весь список подключённых услуг,
 * а не одну опцию, как в лабораторной работе № 2.
 */
public class UserSubscription extends Subscription {

    /** Скидка за оплату сразу за год — 10 %. */
    private static final double ANNUAL_DISCOUNT = 0.10;

    /** Признак оплаты подписки сразу за год. */
    private boolean annualPayment;

    /**
     * Основной конструктор.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param planName         название тарифа
     * @param baseMonthlyPrice базовая стоимость тарифа
     * @param annualPayment    признак годовой оплаты
     */
    public UserSubscription(String ownerName, String email, String planName,
                            double baseMonthlyPrice, boolean annualPayment) {
        super(ownerName, email, planName, baseMonthlyPrice);
        this.annualPayment = annualPayment;
    }

    /**
     * Сокращённый конструктор: тариф BASIC, помесячная оплата.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param baseMonthlyPrice базовая стоимость тарифа
     */
    public UserSubscription(String ownerName, String email, double baseMonthlyPrice) {
        this(ownerName, email, DEFAULT_PLAN, baseMonthlyPrice, false);
    }

    /**
     * Итог = (базовый тариф + сумма всех опций) − скидка по промокоду
     * − 10 % при годовой оплате.
     *
     * @return итоговая стоимость подписки за месяц
     */
    @Override
    public double calculateBillingPrice() {
        double total = getBaseMonthlyPrice() + calculateOptionsPrice();
        total = applyPromo(total);
        if (annualPayment) {
            total = total * (1 - ANNUAL_DISCOUNT);
        }
        return round(total);
    }

    public boolean isAnnualPayment() {
        return annualPayment;
    }

    public void setAnnualPayment(boolean annualPayment) {
        this.annualPayment = annualPayment;
    }

    @Override
    public String toString() {
        return "UserSubscription: " + super.toString()
                + ", годовая оплата: " + (annualPayment ? "да" : "нет");
    }
}
