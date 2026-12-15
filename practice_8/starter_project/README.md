# Практическая работа №8 — Инкапсуляция, enum и машина состояний заявки на командировку

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** R5: approve() требует минимум 1 день в SUBMITTED (нельзя approve в день submit)
- **Часть Б:** `LocalDate addSubmittedDate(BusinessTrip trip)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr05.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr05.SelfCheck --interactive
```
