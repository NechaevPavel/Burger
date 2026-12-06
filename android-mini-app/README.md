# Карманный счётчик — Android

Небольшое офлайн-приложение для Android, разработанное в рамках PAVEL & MARK.

## Текущая проверенная версия

- Версия продукта: **1.7**
- Android package / applicationId: `com.mark.pocketcounter`
- versionCode: `8`
- minSdk: `23` (Android 6.0)
- compileSdk / targetSdk: `35`
- Kotlin: `2.0.21`
- Android Gradle Plugin: `8.7.3`
- Java / JVM target: `17`

## Функции

- увеличение и уменьшение значения;
- автоматическое сохранение значения между запусками;
- сброс без дополнительного подтверждения;
- лёгкая тактильная отдача;
- светлая и тёмная темы в соответствии с системной настройкой;
- портретная и альбомная ориентация.

## Структура

- `app/src/main/` — Kotlin-код, манифест и ресурсы приложения;
- `app/build.gradle.kts` — Android-конфигурация, версия и подпись;
- `build.gradle.kts` — версии Android Gradle Plugin и Kotlin;
- `settings.gradle.kts` — настройки Gradle-проекта;
- `gradle.properties` — параметры Gradle.

## Автоматическая сборка

Сборка выполняется workflow:

`.github/workflows/build-android-apk.yml`

Workflow запускается при push в ветку `android-mini-app-test`, если изменились файлы `android-mini-app/**` или сам workflow. Также доступен ручной запуск через GitHub Actions.

Результат — артефакт `pocket-counter-debug-apk` в успешном запуске workflow. GitHub хранит его 14 дней.

## Подпись и безопасность

Для установки обновлений поверх уже установленного приложения необходимо сохранять прежнюю подпись.

Workflow получает данные подписи из GitHub Secrets:
- `ANDROID_SIGNING_KEYSTORE_BASE64`
- `ANDROID_SIGNING_STORE_PASSWORD`

Alias: `pocketcounter`; тип хранилища: JKS.

**Не менять и не пересоздавать signing keystore для обычных обновлений.** Хранить резервную копию JKS и пароль отдельно от репозитория. Не коммитить keystore, пароль, Base64 ключа или иные секреты.

## Правила выпуска новой версии

1. Сохранить `applicationId = com.mark.pocketcounter`.
2. Увеличить `versionCode` на единицу или более.
3. Обновить `versionName`.
4. Проверить успешную сборку GitHub Actions.
5. Установить APK поверх предыдущей версии.
6. Проверить сохранение данных, кнопки, сброс, темы и ориентации.

## Эталонный выпуск

Версия **1.7 (versionCode 8)** — первый завершённый и проверенный на устройстве выпуск. APK служит контрольным образцом; для дальнейшей разработки использовать исходники этого проекта.
