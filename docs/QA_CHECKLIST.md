# Контроль качества и проверка сборки

## Последняя подтверждённая сборка

- Репозиторий: `autolinekazahstan-debug/WATERCOLOR-ART-ACADEMY`
- Ветка: `feature/android-foundation`
- Коммит исходного кода: `6b83185126ee7061f91c32e1632c45b3ce3b85e3`
- Pull Request: [#1](https://github.com/autolinekazahstan-debug/WATERCOLOR-ART-ACADEMY/pull/1) (открыт, Draft)
- GitHub Actions run: [47168279296](https://github.com/autolinekazahstan-debug/WATERCOLOR-ART-ACADEMY/actions/runs/47168279296)
- Результат: успешно.

## Подтверждённые шаги CI

- [x] Checkout исходного кода
- [x] Настройка JDK 17
- [x] Настройка Gradle 8.9
- [x] Настройка Android SDK и платформы Android 35
- [x] `:app:testDebugUnitTest`
- [x] `:app:assembleDebug`
- [x] Загрузка APK как GitHub Actions artifact

## Артефакт

- Имя: `watercolor-art-academy-debug`
- Artifact ID: `15755344523`
- Размер: 863507 байт
- Срок действия: на момент проверки не истёк.

## Что пока НЕ подтверждено

- [ ] APK установлен на физическое Android-устройство.
- [ ] Первый запуск и отсутствие падения на устройстве.
- [ ] Проверка интерфейса на разных плотностях и размерах экрана.
- [ ] Проверка сохранения рецептов, отметок занятий, проектов, заметок и фотографий после перезапуска.
- [ ] Проверка полного офлайн-сценария на устройстве.

Успешная сборка и unit-тесты не заменяют ручную проверку APK на реальном устройстве. Не объявлять приложение готовым к выпуску до выполнения этих пунктов.
