package service;

import model.Subscription;

/**
 * Интерфейс сервиса оповещения клиента.
 * <p>
 * Интерфейс задаёт контракт — что система обязана уметь оповещать клиента, —
 * но ничего не говорит о способе доставки сообщения. Благодаря этому класс
 * {@code Billing} зависит только от интерфейса, а конкретная реализация
 * ({@link EmailNotification} или {@link SmsNotification}) подставляется
 * снаружи через конструктор (внедрение зависимости). Добавление нового канала
 * доставки не потребует правки класса {@code Billing} — в этом и состоит
 * гибкость архитектуры.
 */
public interface Notification {

    /**
     * Отправляет клиенту сообщение о событии по его подписке.
     *
     * @param subscription подписка клиента
     * @param message      текст сообщения
     */
    void notifyClient(Subscription subscription, String message);
}
