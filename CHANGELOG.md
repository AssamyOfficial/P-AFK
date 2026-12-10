# Changelog

## 1.1.3 — PrimeDev contacts

### Added
- Команда `/pafk version` теперь показывает кликабельные контакты PrimeDev: VK, Telegram и Discord.
- Добавлен Discord username `assamy_`.

## 1.1.2 — PrimeAPI compatibility

### Added
- Добавлена необязательная интеграция с PrimeAPI 1.0 через публичный `corp.prime.api.afk.AfkService`.
- Новый AFK-контракт регистрируется отдельным адаптером, который загружается только при наличии PrimeAPI.

### Compatibility
- Сохранён исторический `corp.prime.afk.api.AfkService` и его регистрация в Bukkit ServicesManager.
- P-AFK продолжает запускаться без PrimeAPI; основная AFK-система не зависит от библиотеки.
- PrimeAPI и PlaceholderAPI объявлены необязательными soft-зависимостями.

## 1.1.1 — Tab completion

### Added
- Добавлено автодополнение аргументов `/pafk` по клавише Tab.
- Подсказки фильтруются по введённому префиксу и доступны только игрокам с `pafk.admin`.

## 1.1.0 — Player Experience & Administration

### Player Experience
- Добавлен автоматический переход в AFK после настраиваемого периода бездействия.
- Добавлен AFK-таймер через API и PlaceholderAPI.
- Добавлены отдельные переключатели автоматического выхода при движении, чате, взаимодействии, командах, PvP и смерти.
- Добавлены настраиваемые лимиты продолжительности AFK.

### Administration
- Добавлен настраиваемый AFK auto-kick с permission-исключением.
- Добавлена команда /pafk list со временем нахождения игроков в AFK.
- Добавлена история входов и выходов с сохранением в data.yml.
- Добавлены опциональные уведомления администрации.
- Добавлены отдельные permissions для обхода auto-kick и получения уведомлений.

### Configuration & Compatibility
- Все новые модули и сообщения настраиваются в config.yml.
- Оформление P-AFK приведено к палитре PrimeX.
- Сохранены Paper/Folia scheduler compatibility, API и PlaceholderAPI.
- AFK GOD и PvP-защита остались независимыми настройками; AFK GOD выключен по умолчанию.
- P-AFK не изменяет стандартный godmode игрока.
