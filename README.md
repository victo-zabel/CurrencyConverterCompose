# Currency Converter (Android)

Учебное Android-приложение для конвертации валют, созданное для практики современного стека разработки под Android.

## 📱 Функциональность

- Конвертация между 4 валютами: RUB, USD, EUR, GEL
- Автоматический пересчёт при вводе суммы
- Переключение валют местами одним нажатием
- Кеширование курсов на 24 часа
- Оффлайн-работа (последние сохранённые курсы)
- Адаптивный интерфейс на Jetpack Compose

## 🛠 Технический стек

- **Язык:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Асинхронность:** Kotlin Coroutines, Flow
- **Сеть:** Retrofit 2
- **Локальное хранение:** DataStore Preferences
- **Сборка:** Gradle Kotlin DSL
- **Минимальная версия Android:** 8.0 (API 24)


## 🚀 Быстрый старт

1. **Клонирование:**
```bash
git clone https://github.com/ваш-username/currency-converter.git
```

2. **Получение API-ключа:**

- Зарегистрируйся на exchangerate-api.com

- Вставь ключ в
```Kotlin
val apiResponse = api.getLatestRate(
                apiKey = "API_KEY",
                baseCurrency = "USD"
            )
```

## 🎯 Цели проекта
Этот проект создан для демонстрации навыков в:

- Разработке под Android на современном стеке

- Работе с сетевыми запросами и кешированием

- Создании адаптивного UI на Jetpack Compose

- Обработке состояний загрузки и ошибок

