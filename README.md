# DuoChat

Мобильное приложение для обмена сообщениями между двумя пользователями.

## 📱 Описание

DuoChat - это приложение, разработанное для ОС Android в рамках курсового проекта по дисциплине
МДК 01.03 "Разработка мобильных приложений". Приложение позволяет пользователям регистрироваться,
авторизовываться, изменять данные о себе, находить друг друга и обмениваться сообщениями в реальном
времени.

## 🚀 Возможности

### Обязательно к реализации
- [x] Регистрация пользователей
- [x] Авторизация пользователей
- [x] Изменение данных пользователем
- [x] Поиск других пользователей
- [x] Создание чатов с другими пользователями
- [x] Отправка и получение текстовых сообщений
- [x] Локальное кеширование данных

### Возможна реализация
- [ ] Отправка аудио- и видео-контента другим пользователям
- [ ] Индикация "онлайн"
- [x] Статус "прочитано"/"не прочитано"
- [ ] Получение push-уведомлений

## Технологии и стек

- **Язык программирования**: Kotlin
- **UI-составляющая**: Jetpack Compose
- **Локальная БД**: SQLite + Room
- **Удаленная БД**: Firebase Cloud Firestore
- **Авторизация**: Firebase Authentication
- **Навигация**: Jetpack Navigation Compose
- **Архитектура**: MVVM

## 📦 Установка

### Требования

- Android Studio Quail 4 или новее
- Android SDK 34
- Kotlin 1.9+
- Устройство или эмулятор с Android 8.0+ (API 26+)

## Шаги установки

### Шаг 1: Клонирование репозитория

```bash
git clone https://github.com/AleksITWork/DuoChat.git
cd DuoChat
```

### Шаг 2. Настройка Firebase

1. Перейдите в [Firebase Console](https://console.firebase.google.com)
2. Создайте новый проект или выберите существующий
3. Скачайте файл google-services.json
4. Поместите google-services.json в папку app/ вашего проекта:

```
DuoChat/
├── app/
│   ├── google-services.json  ← сюда
│   ├── build.gradle.kts
│   └── src/
```

5. Включите следующие сервисы в Firebase Console:
- **Authentication** → Sign-in method → Email/Password (включить)
- **Firestore Database** → Create database (выберите регион и режим)

### Шаг 3: Настройка локальных переменных

Создайте файл local.properties в корне проекта:

```
# Android SDK (обычно добавляется автоматически Android Studio)
sdk.dir=/path/to/Android/sdk

# Supabase Storage (для загрузки аватарок)
SUPABASE_PROJECT_REF="your_project_ref.storage"
SUPABASE_REGION=your_region
SUPABASE_AVATARS_BUCKET=your_bucket
SUPABASE_ACCESS_KEY=your_access_key
SUPABASE_SECRET_KEY=your_secret_key
```

### Шаг 4: Синхронизация проекта

1. Откройте проект в Android Studio
2. Дождитесь завершения индексации и синхронизации Gradle
3. Если появится ошибка "SDK location not found", проверьте путь в `local.properties`

## 📝 Документация

[Спецификация](docs/SPECIFICATION_MVP.md)

## 👨‍💻 Автор

Ларин Александр - студент ФСПО ГУАП, 4 курс

## 📄 Лицензия

Этот проект создан в учебных целях.