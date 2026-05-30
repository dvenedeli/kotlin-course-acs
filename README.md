# Система учёта клиентов автомойки

Консольное Kotlin JVM-приложение (тема 17 курсовой работы).

## Структура папки `carwash/`

| Путь | Назначение |
|------|------------|
| `build.gradle.kts`, `settings.gradle.kts` | Сборка (Kotlin 1.9, JVM 11, serialization, application) |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Gradle Wrapper |
| `src/main/kotlin/org/example/` | Точка входа `Main.kt` |
| `src/main/kotlin/org/example/domain/` | Домен: хранение в памяти, CRUD, поиск, сортировка |
| `src/main/kotlin/org/example/data/` | Репозитории JSON/CSV, кодеки |
| `src/main/kotlin/org/example/app/` | Use-cases |
| `src/main/kotlin/org/example/ui/` | Консольный ввод и форматирование |
| `src/main/kotlin/org/example/models/` | Модель `CarWashClient` |
| `src/test/kotlin/` | Unit- и интеграционные тесты |
| `carwash_clients.json` | Пример данных |
| `report/` | Шаблон пояснительной записки и сценарии |

## Запуск

```bash
cd carwash
gradlew.bat run    # Windows
./gradlew run      # Linux/macOS
gradlew.bat test
```
