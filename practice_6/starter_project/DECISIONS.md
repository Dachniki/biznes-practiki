# Проектные решения — Практическая работа №6

- **Студент:** Щеглов Никита Андреевич
- **Группа:** ЭФБО-12-25
- **Номер зачётной книжки:** 25T1069
- **Вариант:** 9
- **Тема:** Логические выражения, ветвления и приоритеты маршрутизации
- **Пакет:** `ru.edu.pr03`
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

---

## 1. Индивидуальный вариант

**Часть А (изменённое правило):** Добавлен маршрут ApprovalRoute.URGENT_DIRECTOR для urgent && RiskLevel.HIGH
В перечисление ApprovalRoute добавлено значение URGENT_DIRECTOR. В ApprovalRouter.route
после проверки персональных данных (R1) и до обычного R2 (DIRECTOR_REVIEW) проверяется
urgent && risk == HIGH -> URGENT_DIRECTOR, иначе правило R2 скрыло бы новый маршрут.

**Часть Б (новый метод):** `boolean addUrgentDirectorFlag(boolean urgent, RiskLevel risk)`
Возвращает true, если urgent == true и risk == RiskLevel.HIGH, иначе false; используется
методом route для выбора URGENT_DIRECTOR.

```java
public boolean addUrgentDirectorFlag(boolean urgent, RiskLevel risk) {
    return urgent && risk == RiskLevel.HIGH;
}
```

---

## 2. Ключевые архитектурные решения

### Решение 1. Корректное встраивание URGENT_DIRECTOR в таблицу приоритетов
- **Формулировка:** После containsPersonalData -> SECURITY_REVIEW проверяется
addUrgentDirectorFlag(urgent, risk) -> URGENT_DIRECTOR, затем R2 (risk == HIGH ->
DIRECTOR_REVIEW), R3 (FINANCE_LIMIT), R4 (FAST_TRACK), R5 (STANDARD).
- **Альтернатива:** Проверять URGENT_DIRECTOR после risk == HIGH.
- **Обоснование:** Если поставить проверку после risk == HIGH, то любое high-risk условие перехватит
ветвь R2 и URGENT_DIRECTOR окажется недостижимым мёртвым кодом.

### Решение 2. Fail-fast проверка аргументов и отказ от магических чисел
- **Формулировка:** В начале route отрицательная сумма и null-риск сразу отклоняются
IllegalArgumentException, а порог 500 000 вынесен в константу FINANCE_LIMIT.
- **Альтернатива:** Сравнивать с литералом 500000 и возвращать STANDARD при null.
- **Обоснование:** Исключаются тихие ошибки маршрутизации и дублирование константы.

---

## 3. Анализ антипаттерна

```java
if (urgent) return FAST_TRACK;
if (containsPersonalData) return SECURITY_REVIEW;
if (risk == HIGH) return DIRECTOR_REVIEW;
```

Нарушен порядок приоритетов R1 > R2 > R3 > R4 > R5: срочность проверяется первой, хотя
должна идти после безопасности и высокого риска. Срочная заявка с ПД или высоким риском
ошибочно уйдёт в FAST_TRACK вместо SECURITY_REVIEW или URGENT_DIRECTOR. Исправление:
строго соблюдать приоритеты правил.

---

## 4. Ответы на контрольные вопросы

**Вопрос 1.** Какая проверка в этой работе защищает программу от наиболее вероятной ошибки входных данных и где она расположена?
Наиболее вероятны отрицательная сумма заявки или передача risk = null. Защитные контракты
расположены в первых строках ApprovalRouter.route и немедленно выбрасывают
IllegalArgumentException (fail-fast).

**Вопрос 2.** Какой метод или класс содержит ключевое бизнес-правило и почему вы разместили его именно там?
Ключевые правила приоритетов и метод addUrgentDirectorFlag размещены в ApprovalRouter.
Перечисления ApprovalRoute и RiskLevel хранят только константы вариантов, а вся
бизнес-логика маршрутизации собрана в одном сервисном классе.

**Вопрос 3.** Как Activity-диаграмма отражает один конкретный участок вашего кода?
Цепочка ромбов на Activity-диаграмме полностью повторяет порядок ранних возвратов в
ApprovalRouter.route: ПД -> addUrgentDirectorFlag (URGENT_DIRECTOR) -> HIGH ->
FINANCE_LIMIT -> urgent -> STANDARD.

**Вопрос 4.** Какое изменение требования в этой работе должно затронуть минимальное количество классов и почему?
Изменение порога FINANCE_LIMIT затрагивает единственную константу в ApprovalRouter. При
этом ни enum-типы, ни addUrgentDirectorFlag, ни SelfCheck-проверки остальных веток не
нуждаются в переписывании логики.

---

## 5. Проверка и верификация

- Модульные проверки SelfCheck завершены: **18 / 18 PASS**.
- Пакетная проверка `data/sample.csv` пройдена без расхождений.
