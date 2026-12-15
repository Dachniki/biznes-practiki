# Проектные решения — Практическая работа №16

- **Студент:** Щеглов Никита Андреевич
- **Группа:** ЭФБО-12-25
- **Номер зачётной книжки:** 25T1069
- **Вариант:** 9
- **Тема:** Параллельная пакетная обработка документов (ExecutorService, Future, ConcurrentMap)
- **Пакет:** `ru.edu.pr13`
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

---

## 1. Индивидуальный вариант

**Часть А (изменённое правило):** Дополнительный агрегат в BatchResult: подсчёт обработанных документов по типам
В BatchResult добавлена потокобезопасная карта ConcurrentMap<String, AtomicInteger>
typeCounts и метод registerSuccess(String docType). Обновление карты выполняется
исключительно в основном потоке при разборе Future.get(), не внутри Callable (R3, R4).

**Часть Б (новый метод):** `ConcurrentMap<String, Integer> addTypeCount(BatchResult r)`
Возвращает карту количества успешно обработанных документов по типам (например PDF -> 2,
TXT -> 1) из агрегата r, согласованную с successCount().

```java
public static ConcurrentMap<String, Integer> addTypeCount(BatchResult r) {
    ConcurrentMap<String, Integer> snapshot = new ConcurrentHashMap<>();
    if (r == null) return snapshot;
    for (Map.Entry<String, AtomicInteger> e : r.typeCounts().entrySet()) {
        snapshot.put(e.getKey(), e.getValue().get());
    }
    return snapshot;
}
```

---

## 2. Ключевые архитектурные решения

### Решение 1. Разделение вычисления Callable и агрегации по типам в основном потоке (R3, R4)
- **Формулировка:** Задачи Callable вызывают только processor.process(doc), а регистрация успешных
документов и обновление typeCounts идут в цикле разбора Future.get() в основном
потоке; ошибочные документы попадают только в errors.
- **Альтернатива:** Обновлять typeCounts напрямую из рабочих потоков внутри Callable.call().
- **Обоснование:** Строго соблюдается правило R3 и гарантируется равенство суммы значений
addTypeCount(r) и successCount() даже при частичных сбоях.

### Решение 2. Ограничение пула 1..8 (R1) и гарантированный shutdown в finally (R5)
- **Формулировка:** poolSize нормализуется к [1..8], каждая ошибка оборачивается в ExecutionException
(R2), а блок finally всегда выполняет shutdown, awaitTermination(5s) и shutdownNow
при таймауте.
- **Альтернатива:** Запускать new Thread(...) на каждый документ.
- **Обоснование:** Исключает исчерпание потоков ОС и утечки пула после завершения или прерывания.

---

## 3. Анализ антипаттерна

```java
for (Document d : docs) {
    new Thread(() -> process(d)).start();
}
```

Неуправляемый спавн потоков нарушает все правила R1–R5: нет ограничения пула, нет Future
для перехвата исключений, невозможна безопасная агрегация по типам и нет ожидания
завершения. Исправление: фиксированный ExecutorService и Callable/Future.

---

## 4. Ответы на контрольные вопросы

**Вопрос 1.** Какая проверка в этой работе защищает программу от наиболее вероятной ошибки входных данных и где она расположена?
Наиболее вероятные ошибки — отрицательный sizeKb, пустой/null id документа или
недопустимый poolSize. Параметры документа проверяет DocumentProcessor.process, а poolSize
приводится к [1..8] в начале BatchProcessor.processAll.

**Вопрос 2.** Какой метод или класс содержит ключевое бизнес-правило и почему вы разместили его именно там?
Расчёт контрольной суммы документа сосредоточен в DocumentProcessor, управление пулом и
сбор Future — в BatchProcessor, а потокобезопасное накопление счётчиков success, errors и
typeCounts (вариант 9) — в BatchResult.

**Вопрос 3.** Как Activity-диаграмма отражает один конкретный участок вашего кода?
Диаграмма активностей отображает поток BatchProcessor.processAll: ограничение poolSize ->
submit задач Callable -> ветвление Future.get() (при успехе registerSuccess(docType) в
typeCounts, при ExecutionException — registerError) -> блок finally.

**Вопрос 4.** Какое изменение требования в этой работе должно затронуть минимальное количество классов и почему?
Добавление новой агрегирующей метрики по результатам пакета (как карта typeCounts в
варианте 9) затрагивает только агрегат BatchResult и шаг записи после Future.get(), не
изменяя Document, DocumentProcessor и ProcessingResult.

---

## 5. Проверка и верификация

- Модульные проверки SelfCheck завершены: **22 / 22 PASS**.
- Пакетная проверка `data/sample.csv` пройдена без расхождений.
