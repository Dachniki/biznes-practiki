# Практическая работа №14 — Модульное тестирование JUnit 5 и ограничение максимальной премии

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** Ограничение максимальной премии: итоговая премия <= 20 000.0
- **Часть Б:** `void addParameterizedBoundaryTest(double salary, double kpi, int rating, int years, double expected)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr11.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr11.SelfCheck --interactive
```
