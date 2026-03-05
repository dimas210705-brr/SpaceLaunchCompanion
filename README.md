# Space Launch Companion

Мобильное Android-приложение для отслеживания предстоящих космических запусков и изучения ракет/площадок.

## Функциональность

- **Лента запусков** — список ближайших космических запусков с пагинацией, pull-to-refresh, поиском и фильтрами (агентство, страна)
- **Экран деталей** — подробная информация о запуске: ракета, оператор, площадка, окно запуска, миссия
- **Избранное** — добавление запусков в избранное с сохранением в БД (переживает рестарт)
- **Оффлайн-режим** — последние загруженные данные доступны без сети из Room БД
- **Темы** — переключение между светлой и тёмной темой

## Стэк технологий

| Категория | Технология |
|---|---|
| Язык | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Навигация | Navigation Compose |
| Архитектура | MVVM + Repository (data / domain / presentation) |
| Сеть | Retrofit 2 + OkHttp + Moshi |
| БД | Room (сущности: Launch, Agency, Rocket, Pad, Favorite) |
| DI | Hilt (Dagger) |
| Изображения | Coil |
| Асинхронность | Kotlin Coroutines + Flow |
| Тестирование | JUnit 4, MockK, Turbine, Room Testing |

## API

Используется открытое API **Launch Library 2** (The Space Devs):
- Список запусков: `GET https://ll.thespacedevs.com/2.0.0/launch/upcoming/`
- Детали запуска: `GET https://ll.thespacedevs.com/2.0.0/launch/{id}/`

## Архитектура

```
app/src/main/java/com/spacelaunch/companion/
├── data/
│   ├── local/          # Room DB, DAO, Entity
│   ├── remote/         # Retrofit API, DTO
│   ├── mapper/         # DTO ↔ Entity ↔ Domain маппинг
│   └── repository/     # Реализация репозитория
├── domain/
│   ├── model/          # Доменные модели (Launch, Agency, Rocket, Pad, Resource)
│   └── repository/     # Интерфейс репозитория
├── presentation/
│   ├── theme/          # Material 3 тема (светлая/тёмная)
│   ├── navigation/     # NavGraph, Screen routes
│   ├── launches/       # Экран ленты запусков + ViewModel
│   ├── detail/         # Экран деталей запуска + ViewModel
│   ├── favorites/      # Экран избранного + ViewModel
│   └── components/     # Переиспользуемые Compose-компоненты
├── di/                 # Hilt модули (Network, Database, App)
├── MainActivity.kt
└── SpaceLaunchApp.kt
```

## Сборка и запуск

1. Откройте проект в Android Studio (Hedgehog или новее)
2. Синхронизируйте Gradle
3. Запустите на эмуляторе или устройстве (minSdk = 26)

## Тесты

```bash
# Unit тесты
./gradlew test

# Инструментальные тесты (требуется эмулятор/устройство)
./gradlew connectedAndroidTest
```

## Обработка ошибок

- Типизированные состояния: `Resource.Success` / `Resource.Loading` / `Resource.Error`
- При ошибке сети — показ кешированных данных из Room
- Пустые состояния для пустых результатов и пустого избранного
- Кнопка «Retry» при ошибках загрузки
