# StreamBox — лабораторная работа № 3, часть 1

Сервис подписок StreamBox: промышленная сборка Maven, динамические коллекции
Java Collections Framework и надёжная обработка исключений.

**Дисциплина:** Программирование на языке Java
**Выполнил:** Кизаиди Антониу, гр. 5130901/50002

## Что реализовано

| Требование задания | Реализация |
|---|---|
| Миграция на Maven | `pom.xml` (`ru.streambox:streambox:1.0`), стандартная структура `src/main/java` |
| Таргет-версия компиляции | Java 17 (`maven.compiler.release`) |
| Список `ArrayList` | `Subscription.options` — неограниченное число подключённых услуг |
| Реестр `HashMap` | `Billing.database` — ключ `e-mail`, значение `Subscription` |
| Проверяемые исключения | `SubscriptionNotFoundException`, `DuplicateSubscriptionException`, `PromoCodeExpiredException`, `InsufficientFundsException` |
| Непроверяемые исключения | `InvalidSubscriptionException`, `InvalidPromoCodeException`, `InvalidEmailException` |
| Регулярные выражения | проверка e-mail и формата промокода |
| `try-catch-finally` | класс `app.Main`, сценарии 1–3 и дополнительные проверки |

## Структура проекта

```
StreamBox/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/java/
    ├── app/Main.java
    ├── billing/Billing.java
    ├── exceptions/
    │   ├── DuplicateSubscriptionException.java
    │   ├── InsufficientFundsException.java
    │   ├── InvalidEmailException.java
    │   ├── InvalidPromoCodeException.java
    │   ├── InvalidSubscriptionException.java
    │   ├── PromoCodeExpiredException.java
    │   └── SubscriptionNotFoundException.java
    ├── model/
    │   ├── FamilySubscription.java
    │   ├── Option.java
    │   ├── PromoCode.java
    │   ├── Subscription.java
    │   └── UserSubscription.java
    └── service/
        ├── EmailNotification.java
        └── Notification.java
```

## Сборка и запуск

```bash
mvn clean package
java -jar target/streambox-1.0.jar
```

Без Maven:

```bash
javac -encoding UTF-8 -d target/classes $(find src/main/java -name "*.java")
java -cp target/classes app.Main
```
