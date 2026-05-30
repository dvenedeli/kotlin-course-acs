## Раздел отчёта: Автоматическое тестирование

### Инструменты и окружение
- **Система сборки:** Gradle (Wrapper).
- **Язык:** Kotlin (JVM).
- **JDK:** 11 (toolchain).
- **Фреймворк тестирования:** `kotlin("test")` с запуском на JUnit Platform.

Файл сборки: `carwash/build.gradle.kts`.

### Как запускать тесты

Из каталога `carwash/`:

**Windows:**
```text
gradlew.bat test
```

**Linux/macOS:**
```text
./gradlew test
```

Ожидаемый результат: `BUILD SUCCESSFUL`.

### Где лежат тесты

Каталог: `carwash/src/test/kotlin/`.

### Перечень тестов

#### 1) Unit-тесты доменной логики

Файл: `carwash/src/test/kotlin/org/example/domain/CarWashClientStoreTest.kt`

Покрытие:
- присвоение ID при добавлении;
- обновление/удаление по ID;
- поиск без учёта регистра;
- сортировка по стоимости;
- фильтрация по типу услуги;
- агрегаты по `price`.

#### 2) Интеграционные тесты JSON

Файл: `carwash/src/test/kotlin/org/example/data/JsonCarWashClientRepositoryTest.kt`

#### 3) Интеграционные тесты CSV

Файл: `carwash/src/test/kotlin/org/example/data/CsvCarWashClientRepositoryTest.kt`

#### 4) Тесты кодека CSV

Файл: `carwash/src/test/kotlin/org/example/data/CsvCarWashClientCodecTest.kt`

#### 5) Интеграция через слой приложения

Файл: `carwash/src/test/kotlin/org/example/app/CarWashClientAppTest.kt`

### Вывод

Автоматические тесты подтверждают корректность CRUD/поиска/сортировки/агрегатов и операций JSON/CSV.
