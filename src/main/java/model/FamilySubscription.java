package model;

/**
 * Семейная подписка: к основному аккаунту подключаются дополнительные участники.
 */
public class FamilySubscription extends Subscription {

    /** Доплата за каждого дополнительного участника — 30 % базовой цены тарифа. */
    private static final double EXTRA_MEMBER_RATE = 0.30;

    /** Максимальное число дополнительных участников семейной подписки. */
    private static final int MAX_EXTRA_MEMBERS = 5;

    /** Число дополнительных участников, кроме владельца подписки. */
    private int extraMembers;

    /**
     * Основной конструктор.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param planName         название тарифа
     * @param baseMonthlyPrice базовая стоимость тарифа
     * @param extraMembers     число дополнительных участников
     */
    public FamilySubscription(String ownerName, String email, String planName,
                              double baseMonthlyPrice, int extraMembers) {
        super(ownerName, email, planName, baseMonthlyPrice);
        setExtraMembers(extraMembers);
    }

    /**
     * Сокращённый конструктор: тариф FAMILY, один дополнительный участник.
     *
     * @param ownerName        имя владельца
     * @param email            адрес электронной почты
     * @param baseMonthlyPrice базовая стоимость тарифа
     */
    public FamilySubscription(String ownerName, String email, double baseMonthlyPrice) {
        this(ownerName, email, "FAMILY", baseMonthlyPrice, 1);
    }

    /**
     * Итог = базовый тариф + доплата за участников + сумма всех опций
     * − скидка по промокоду.
     *
     * @return итоговая стоимость подписки за месяц
     */
    @Override
    public double calculateBillingPrice() {
        double membersFee = getBaseMonthlyPrice() * EXTRA_MEMBER_RATE * extraMembers;
        double total = getBaseMonthlyPrice() + membersFee + calculateOptionsPrice();
        total = applyPromo(total);
        return round(total);
    }

    public int getExtraMembers() {
        return extraMembers;
    }

    /**
     * Сеттер с валидацией числа участников.
     *
     * @param extraMembers число дополнительных участников
     */
    public void setExtraMembers(int extraMembers) {
        if (extraMembers < 0 || extraMembers > MAX_EXTRA_MEMBERS) {
            throw new IllegalArgumentException(
                    "Число дополнительных участников должно быть от 0 до "
                            + MAX_EXTRA_MEMBERS + ", получено: " + extraMembers);
        }
        this.extraMembers = extraMembers;
    }

    @Override
    public String toString() {
        return "FamilySubscription: " + super.toString()
                + ", дополнительных участников: " + extraMembers;
    }
}
