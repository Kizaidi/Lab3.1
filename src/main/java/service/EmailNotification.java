package service;

import model.Subscription;

/**
 * Реализация оповещения клиента по электронной почте.
 * <p>
 * Класс {@code Billing} зависит только от интерфейса {@link Notification},
 * поэтому добавление ещё одного канала доставки (SMS, push-уведомление)
 * не потребует правки биллинга.
 */
public class EmailNotification implements Notification {

    @Override
    public void notifyClient(Subscription subscription, String message) {
        System.out.printf("  [E-MAIL] %s -> %s: %s%n",
                subscription.getOwnerName(), subscription.getEmail(), message);
    }
}
