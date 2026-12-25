# WriskNuk TV

Лёгкий домашний экран (лаунчер) для проектора Wanbo X1: Android 9 (API 28),
1080p, 1 ГБ ОЗУ. Цель — минимум ОЗУ (25–35 МБ), чтобы фоновые процессы,
включая VPN, не выгружались системой.

## Что реализовано

- **Splash-экран** — аватарка-заглушка и логотип, плавное появление 300 мс,
  без искусственной задержки; список приложений прогревается в фоне.
- **Главный экран** — шапка 12% (аватар, Wi-Fi, щит VPN, часы и дата,
  кнопка системных настроек), док «Избранное» 45%, сетка всех приложений 43%
  (7 колонок).
- **Пульт**: крестовина — навигация, ОК — запуск, долгое ОК — меню
  (избранное / о приложении / скрыть), Home — фокус на первую плитку дока,
  Back на главном экране ничего не закрывает.
- **VPN-индикатор** — ConnectivityManager.NetworkCallback с TRANSPORT_VPN.
- **Кэш иконок** 96x96 px в LruCache на 120 ячеек (~4 МБ), без Glide/Coil.
- **Настройки** — избранное и скрытые приложения в SharedPreferences.
- **R8** — минификация и сжатие ресурсов в release-сборке.
- Единственная иконка приложения — векторная заглушка
  `app/src/main/res/drawable/ic_launcher.xml`.

## Зависимости

Только `androidx.recyclerview:recyclerview` (1.3.2). AppCompat, Compose и
Leanback не используются.

## Сборка

1. Откройте папку проекта в Android Studio (Hedgehog или новее). При первой
   синхронизации скачаются Gradle 8.2 и Android Gradle Plugin 8.2.2 — нужен
   интернет.
2. Быстрая проверка: **Build → Build APK(s)** — получится debug-APK в
   `app/build/outputs/apk/debug/`.
3. Миниатюрный релиз: **Build → Generate Signed App Bundle / APK**, выпускной
   ключ (создайте новый, если нет) + вариант release. С R8 размер выйдет
   1,5–2,5 МБ.

## Установка на Wanbo X1

1. В настройках проектора включите «Установка из неизвестных источников» и
   «Отладка по сети / USB».
2. `adb connect <IP-проектора>` (IP видно в настройках Wi-Fi), затем
   `adb install -r app-debug.apk`.
3. Нажмите Home на пульте — Android предложит выбор оболочки. Выберите
   **WriskNuk TV** и нажмите **«Всегда»**.

## Заморозка штатного лаунчера — только после недели проверки

Сначала неделю живите с двумя лаунчерами. Если WriskNuk TV ведёт себя
стабильно:

```
adb shell pm list packages | grep -i launcher   # найти пакет Wanbo
adb shell pm disable-user --user 0 <пакет_штатного_лаунчера>
```

Вернуть обратно: `adb shell pm enable <пакет>`.

Важно: если при замороженном штатном лаунчере WriskNuk TV упадёт, экран
останется чёрным — держите под рукой adb. И проверьте заранее, где у Wanbo
настройка трапеции (keystone): если она встроена в фирменную оболочку,
штатный лучше не замораживать.

## Проверка памяти

После минуты простоя:

```
adb shell dumpsys meminfo com.wrisknuk.tv
```

Смотрите строку TOTAL PSS. Если кэш иконок растёт — уменьшите лимит
LruCache в `AppStore.kt`.

## Как заменить иконку-заглушку

Удалите `res/drawable/ic_launcher.xml` и положите свою картинку, например
`res/mipmap-xxxhdpi/ic_launcher.png` (один файл, 192x192 px), а в
`AndroidManifest.xml` поменяйте `android:icon="@drawable/ic_launcher"` на
`android:icon="@mipmap/ic_launcher"`. Аватарку на заставке замените так же —
это `android:src` у ImageView в `activity_splash.xml` и `activity_home.xml`.

## Публикация в GitHub и автосборка (CI)

1. Создайте пустой репозиторий на GitHub (например, `wrisknuk-tv`) и загрузите
   в него содержимое папки `WriskNukTV`:

   ```
   git init
   git add .
   git commit -m "WriskNuk TV: initial commit"
   git branch -M main
   git remote add origin https://github.com/ВАШ_ЛОГИН/wrisknuk-tv.git
   git push -u origin main
   ```

2. В репозитории уже лежит workflow `.github/workflows/build.yml`: при каждом
   push в `main` GitHub сам собирает debug-APK на серверах GitHub (JDK 17,
   Gradle 8.2, AGP 8.2.2 — ничего ставить не нужно).

3. Готовый APK забирайте так: вкладка **Actions** -> последний запуск
   **Build APK** -> внизу **Artifacts** -> `WriskNukTV-debug`. Скачанный zip
   распакуйте — внутри APK для установки на проектор.

4. Файл `local.properties` (пути к SDK) в репозиторий не попадает — он в
   `.gitignore`, GitHub соберёт APK и без него.

5. Release-сборка с подписью требует ключа. Проще всего подписывать APK
   локально в Android Studio (Build -> Generate Signed APK), а в GitHub
   держать только исходники и debug-сборку.
