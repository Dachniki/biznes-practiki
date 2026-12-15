# Практическая работа №9 — Коллекции, Map, equals/hashCode и доменная модель склада

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** R3: receive и issue с quantity == 0 (и <= 0) -> IllegalArgumentException
- **Часть Б:** `int addMovementsCount(Warehouse wh)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr06.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr06.SelfCheck --interactive
```
