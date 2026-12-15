# Практическая работа №3-4 — Типы данных, арифметика и расчёт параметров заказа

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9 (таблица 1–8 по зачётной книжке 25T1069: 69 mod 8 + 1 = 6)
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** Порог бесплатной обработки заказа = 35 000.00 руб.
- **Часть Б:** `double calcProcessingFee(double discountedSum)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr01.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr01.SelfCheck --interactive
```
