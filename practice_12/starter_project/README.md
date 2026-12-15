# Практическая работа №12 — Stream API, Comparator, Optional и агрегирование продаж

- **Студент:** Щеглов Никита Андреевич (ЭФБО-12-25, 25T1069)
- **Вариант:** 9
- **Дата сдачи:** 12.12.2026
- **Репозиторий:** https://github.com/Dachniki/biznes-practiki

## Особенности варианта
- **Часть А:** maxSaleByRegion: максимальная продажа по каждому региону (Map<String, Optional<Sale>>)
- **Часть Б:** `Map<String, Optional<Sale>> maxSaleByRegion(List<Sale> sales) и Map<String, Long> countSalesByRegion(List<Sale> sales)`

## Сборка и запуск (JDK 21 / 25)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr09.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr09.SelfCheck --interactive
```
