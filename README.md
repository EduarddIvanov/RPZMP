# Моніторинг ТЕС на природному газі (ПР6)

Практична робота №6 з дисципліни «Розробка програмного забезпечення мобільних пристроїв».
Варіант 5 «Теплова електростанція на природному газі». Рівень складності: просунутий.
Проєкт розвиває застосунок з ПР5 (датчики, сповіщення, графіки, компоненти на Canvas).

## Можливості
- анімації: пульсуючий індикатор аварії, зміна кольору картки, плавні індикатори, смуга статусу з появою/зникненням, перехід між вкладками
- вкладка «Дані»: експорт журналу вимірювань у CSV і JSON, імпорт файлу, статистика і графіки по імпортованих даних
- вкладка «Файли»: фото (камера) і документи, прив'язані до об'єктів станції (турбіна, генератор, котел-утилізатор, ГРС)
- вкладка «PDF»: звіт з таблицею показників, графіками, журналом перевищень і кількістю файлів
- вкладка «Ресурси»: CPU, пам'ять, батарея, мережа в реальному часі, налаштування періоду і економний режим
- unit-тести (`app/src/test`) і UI-тести (`app/src/androidTest`)
- release-збірка з обфускацією і підписом

## Структура
- `data` - моделі, датчики, сповіщення, CSV/JSON (`DataExchange`), файли (`AttachmentStore`), PDF (`ReportBuilder`), ресурси (`ResourceMonitor`)
- `ui` - `MonitorViewModel`, `GasApp` з вкладками, екрани `MonitorScreen`, `DataScreen`, `FilesScreen`, `ReportScreen`, `ResourcesScreen`, компоненти `Components.kt`

## Запуск
Відкрити теку `GasPlant6` в Android Studio і запустити на емуляторі або пристрої.
На Android 13+ надати дозвіл на сповіщення.

Тести:
- unit: `./gradlew testDebugUnitTest`
- UI (потрібен пристрій або емулятор): `./gradlew connectedDebugAndroidTest`

## Збірка для публікації
1. Створити ключ підпису (один раз, файл у репозиторій не додавати):
   `keytool -genkeypair -v -keystore gasplant.jks -keyalg RSA -keysize 2048 -validity 10000 -alias gasplant`
2. Створити `keystore.properties` у корені проєкту:
   ```
   storeFile=gasplant.jks
   storePassword=...
   keyAlias=gasplant
   keyPassword=...
   ```
3. Зібрати: `./gradlew assembleRelease` (APK) або `./gradlew bundleRelease` (AAB для Google Play).
   Результат: `app/build/outputs/apk/release` і `app/build/outputs/bundle/release`.
4. У Google Play Console створити застосунок, завантажити `.aab`, заповнити картку (опис, скріншоти, іконка 512x512, політика конфіденційності, анкета Data safety) і надіслати на перевірку.

Перед кожним релізом збільшувати `versionCode` в `app/build.gradle.kts`.
