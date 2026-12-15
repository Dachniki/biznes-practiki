# Проектные решения — Практическая работа №12

- **Студент:** Щеглов Никита Андреевич
- **Группа:** ЭФБО-12-25
- **Номер зачётной книжки:** 25T1069
- **Вариант:** 9
- **Тема:** Stream API, Comparator, Optional и агрегирование продаж
- **Пакет:** `ru.edu.pr09`
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

---

## 1. Индивидуальный вариант

**Часть А (изменённое правило):** maxSaleByRegion: максимальная продажа по каждому региону (Map<String, Optional<Sale>>)
Сервис дополнен методом maxSaleByRegion(List<Sale> sales), группирующим продажи по региону
(Collectors.groupingBy) с поиском максимальной сделки (Collectors.maxBy) без изменения
исходного списка.

**Часть Б (новый метод):** `Map<String, Optional<Sale>> maxSaleByRegion(List<Sale> sales) и Map<String, Long> countSalesByRegion(List<Sale> sales)`
Реализованы оба метода агрегирования по регионам: maxSaleByRegion согласно заданной
сигнатуре и countSalesByRegion (число сделок на регион); для пустого списка возвращается
пустое отображение Map.of(), не null.

```java
public Map<String, Optional<Sale>> maxSaleByRegion(List<Sale> sales) {
    if (sales == null || sales.isEmpty()) return Map.of();
    return sales.stream().filter(s -> s != null)
            .collect(Collectors.groupingBy(Sale::region,
                    Collectors.maxBy(Comparator.comparingDouble(Sale::amount))));
}
```

---

## 2. Ключевые архитектурные решения

### Решение 1. Агрегация по регионам через Collectors.groupingBy и maxBy/counting (R4)
- **Формулировка:** В методах maxSaleByRegion и countSalesByRegion используются стандартные нисходящие
коллекторы Collectors.groupingBy + maxBy / counting без ручного заполнения Map в
циклах.
- **Альтернатива:** Наполнять внешнюю HashMap с помощью stream().forEach(...).
- **Обоснование:** Коллекторы соответствуют требованиям R1, R4 и R5 (отсутствие побочных эффектов в
stream и возврат новой карты).

### Решение 2. Безопасная обработка пустых выборок через Optional и Map.of() (R2)
- **Формулировка:** Пустой или null список во всех методах возвращает Optional.empty(), List.of() или
Map.of(), а averageByRegion — orElse(0.0).
- **Альтернатива:** Возвращать null при отсутствии сделок.
- **Обоснование:** Исключаются NullPointerException при дальнейшей обработке отчёта.

---

## 3. Анализ антипаттерна

```java
List<Sale> result = new ArrayList<>();
sales.stream().filter(this::isLarge).forEach(result::add);
```

Использование forEach для изменения внешней коллекции result является побочным эффектом и
нарушает правило R5. Это препятствует безопасному распараллеливанию и усложняет чтение
конвейера. Исправление: завершать stream коллектором .collect(Collectors.toList()).

---

## 4. Ответы на контрольные вопросы

**Вопрос 1.** Какая проверка в этой работе защищает программу от наиболее вероятной ошибки входных данных и где она расположена?
Наиболее вероятная ошибка — передача пустого или null списка sales, null-региона или
нулевого limit. На входе каждого метода SalesAnalyticsService выполняется защитная
проверка (возврат List.of(), Map.of() или Optional.empty()), а averageByRegion защищён
.orElse(0.0).

**Вопрос 2.** Какой метод или класс содержит ключевое бизнес-правило и почему вы разместили его именно там?
Все правила аналитики (отбор и сортировка topSales, maxSale, totalsByManager,
averageByRegion, maxSaleByRegion и countSalesByRegion) сосредоточены в
SalesAnalyticsService поверх иммутабельной модели record Sale.

**Вопрос 3.** Как Activity-диаграмма отражает один конкретный участок вашего кода?
Поток блоков на Activity-диаграмме воспроизводит конвейер Stream API: защита от null ->
filter -> sorted/groupingBy -> collect, а также параллельную ветвь регионального
агрегирования maxSaleByRegion / countSalesByRegion.

**Вопрос 4.** Какое изменение требования в этой работе должно затронуть минимальное количество классов и почему?
Добавление нового агрегата (например, минимальной сделки по региону по аналогии с
maxSaleByRegion) затрагивает только один новый метод в SalesAnalyticsService, не меняя
record Sale и остальные методы сервиса.

---

## 5. Проверка и верификация

- Модульные проверки SelfCheck завершены: **22 / 22 PASS**.
- Пакетная проверка `data/sample.csv` пройдена без расхождений.
