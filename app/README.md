# OnlySex

**You don't have to ask. Just shake.**

Приватная офлайн-секс-игра для 2–3 взрослых партнёров (Kotlin Multiplatform / Compose Multiplatform).

## База контента (`database/`)
- `tasks.csv` — 300 заданий (5 уровней, режимы 2P и 3P)
- `penalties.csv` — 59 вариантов Penalty
- `totems.csv`, `toys.csv`, `categories.csv` — справочники
- Сборка JSON для приложения:
```bash
/c/msys64/ucrt64/bin/python.exe database/build_db.py
```

## Сборка Android-релиза
```bash
cd app && ./gradlew :androidApp:bundleRelease
```
