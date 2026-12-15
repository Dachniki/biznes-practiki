# Проектные решения — Практическая работа №10

- **Студент:** Щеглов Никита Андреевич
- **Группа:** ЭФБО-12-25
- **Номер зачётной книжки:** 25T1069
- **Вариант:** 9
- **Тема:** Интерфейсы, полиморфизм, Strategy и Factory в расчёте доставки
- **Пакет:** `ru.edu.pr07`
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

---

## 1. Индивидуальный вариант

**Часть А (изменённое правило):** Добавлен тип DeliveryType.SCHEDULED и стратегия ScheduledPolicy (supports все, cost = distance * 40)
В enum DeliveryType добавлен SCHEDULED, создан класс ScheduledPolicy (supports принимает
любой корректный вес/дистанцию, calculateCost = distanceKm * 40.0), в
DeliveryPolicyFactory добавлена ветка case SCHEDULED. Существующие политики и
DeliveryService.calculate не изменялись (OCP, R9).

**Часть Б (новый метод):** `double addScheduledCost(DeliveryService service, DeliveryRequest req)`
Вычисляет стоимость плановой доставки SCHEDULED для параметров запроса через
service.calculate(new DeliveryRequest(DeliveryType.SCHEDULED, ...)).

```java
public static double addScheduledCost(DeliveryService service, DeliveryRequest req) {
    if (service == null || req == null) throw new IllegalArgumentException("null args");
    return service.calculate(new DeliveryRequest(
            DeliveryType.SCHEDULED, req.distanceKm(), req.weightKg(), req.orderAmount()));
}
```

---

## 2. Ключевые архитектурные решения

### Решение 1. Расширение архитектуры новым типом SCHEDULED по принципу OCP (R9)
- **Формулировка:** Добавлены значение в enum, одна реализация ScheduledPolicy и одна строка в switch
фабрики; StandardCourierPolicy, ExpressPolicy, PickupPolicy и
DeliveryService.calculate не редактировались.
- **Альтернатива:** Добавлять ветку if (type == SCHEDULED) внутрь DeliveryService.calculate.
- **Обоснование:** Подтверждает корректность паттернов Strategy и Factory на практике: расширение без
риска регрессии базовых тарифов.

### Решение 2. Полиморфный вызов и изолированная фабрика (R4, R8)
- **Формулировка:** DeliveryPolicyFactory только создаёт стратегию по DeliveryType без формул, а
DeliveryService вызывает supports/calculateCost через интерфейс DeliveryPolicy.
- **Альтернатива:** Вычислять тарифы прямо внутри switch фабрики.
- **Обоснование:** Чёткое разделение ответственности (SRP): легко добавлять новые тарифы и тестировать
каждый класс изолированно.

---

## 3. Анализ антипаттерна

```java
if (type == EXPRESS) { ... }
else if (type == STANDARD) { ... }
else if (type == PICKUP) { ... }
```

Условная цепочка в сервисе жёстко привязывает его ко всем тарифам (нарушение R2, R8, R9).
Добавление SCHEDULED по варианту 9 потребовало бы правки самого сервиса. Исправление:
полиморфная стратегия DeliveryPolicy и выбор в DeliveryPolicyFactory.

---

## 4. Ответы на контрольные вопросы

**Вопрос 1.** Какой принцип ООП или паттерн обеспечивает наибольшую гибкость при добавлении нового типа доставки и где он реализован?
Гибкость обеспечивает паттерн Strategy в сочетании с принципом OCP (правила R1, R9).
Интерфейс DeliveryPolicy унифицирует все тарифы, поэтому подключение ScheduledPolicy не
меняет ни клиентский сервис, ни другие стратегии.

**Вопрос 2.** Какой класс содержит ключевую логику выбора стратегии и почему вы разместили её именно там?
Выбор стратегии сосредоточен в DeliveryPolicyFactory.get(DeliveryType). Фабрика отвечает
только за создание объекта нужной реализации (R4), освобождая DeliveryService от знания
конкретных классов политик.

**Вопрос 3.** Как Activity-диаграмма отражает один конкретный участок вашего кода?
Activity-диаграмма отображает шаги DeliveryService.calculate: получение политики через
DeliveryPolicyFactory.get(type) -> проверка supports(req) (для SCHEDULED поддерживаются
любые корректные вес/дистанция) -> вызов calculateCost(req) или выброс
IllegalArgumentException.

**Вопрос 4.** Какое изменение требования в этой работе должно затронуть минимальное количество классов и почему?
Изменение коэффициента для одного тарифа (например 40.0 в ScheduledPolicy) затрагивает
только этот единственный класс стратегии. Фабрика, сервис и соседние политики остаются
нетронутыми.

---

## 5. Проверка и верификация

- Модульные проверки SelfCheck завершены: **22 / 22 PASS**.
- Пакетная проверка `data/sample.csv` пройдена без расхождений.
