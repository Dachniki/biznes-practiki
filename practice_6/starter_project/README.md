# Практическая работа №6 — Логические выражения, ветвления и приоритеты маршрутизации

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** Добавлен маршрут ApprovalRoute.URGENT_DIRECTOR для urgent && RiskLevel.HIGH
- **Часть Б:** `boolean addUrgentDirectorFlag(boolean urgent, RiskLevel risk)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr03.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr03.SelfCheck --interactive
```
