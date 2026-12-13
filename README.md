# ArhipLab // Diary

Минималистичный Android-клиент для электронного дневника **«Моя школа» / Мособласть** (`authedu.mosreg.ru`) в эстетике **Nothing OS** (Jetpack Compose, Material 3, Offline-First Room).

> **Важно:** на данный момент поддерживается **только Московская область** (`authedu.mosreg.ru`, регион `/50/`). Другие регионы и московский МЭШ (`school.mos.ru`) не поддерживаются.

## Основные возможности

- **Вход через Госуслуги (ЕСИА):** авторизация через защищённый HTTPS `WebView` с автоматическим захватом сессии и шифрованным хранением токенов (`EncryptedSharedPreferences` + Android Keystore).
- **Offline-First архитектура (Room):** расписание, домашние задания, лента оценок и итоги по триместрам кэшируются локально и доступны без интернета.
- **Стена, ДЗ, Уроки, Оценки:**
  - **Стена:** локальные заметки, закрепление (`Pin`) и быстрое добавление.
  - **ДЗ:** перелистывание по дням и неделям, отметка выполнения, просмотр прикреплённых материалов и тестов.
  - **Уроки:** расписание по неделям, карточка урока с учителем, темой и оценками, **живой таймер до звонка**.
  - **Оценки:** лента по дням/неделям, 1–3 триместры, dot-matrix аналитика и **интерактивный калькулятор среднего балла** (с порогом `4.51+`).
- **Виджет и фон:** виджет на рабочий стол (`NothingDiaryWidgetProvider`) и фоновая синхронизация каждые 30 минут (`DiarySyncWorker`) с приватными уведомлениями о новых оценках и ДЗ.
- **Темы оформления:** плавное переключение **Тёмная (AMOLED)** / **Светлая (Nothing)** / **Системная** в настройках (`⚙`).

## Безопасность

- Только **HTTPS** (`usesCleartextTraffic="false"`, `cleartextTrafficPermitted="false"`, `MIXED_CONTENT_NEVER_ALLOW`).
- Токены, `Cookie` и `Profile-Id` передаются строго на доверенные HTTPS-хосты `*.mosreg.ru`.
- `allowBackup="false"`, `PendingIntent.FLAG_IMMUTABLE`, отключение HTTP-логирования в `release`-сборках.
- Полный выход из аккаунта очищает Room, `EncryptedSharedPreferences`, системный `WebView` (`CookieManager` + `WebStorage`), уведомления и виджет.

## Сборка из исходников

Требуется Android SDK (API 35) и JDK 17 или JDK 21:

```bash
git clone https://github.com/Arhip4ik/arhiplab-diary.git
cd arhiplab-diary
./gradlew assembleDebug
```

Для подписанной `release`-сборки с R8-минификацией создайте файл `keystore.properties` в корне проекта (он исключён в `.gitignore`):

```properties
storeFile=/path/to/your-release-key.jks
storePassword=...
keyAlias=...
keyPassword=...
```

```bash
./gradlew assembleRelease
```

## Лицензия

MIT License — см. [LICENSE](LICENSE).
