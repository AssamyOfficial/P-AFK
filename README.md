# P-AFK

P-AFK — единая система AFK для экосистемы PRIME. Плагин рассчитан на Paper 1.20.6+ и Folia, Java 21.

## Возможности

- Единое AFK-состояние через публичный Bukkit-сервис AfkService.
- Команда /afk для переключения статуса.
- Автоматический выход из AFK при движении, сообщении в чат или PvP-взаимодействии.
- Опциональная защита AFK от урона, выключенная по умолчанию.
- Combat tag с настраиваемой длительностью и permission bypass.
- Не использует Player#setInvulnerable и не перезаписывает состояние обычного god mode.
- Необязательная интеграция с PlaceholderAPI.
- Необязательная интеграция с PrimeAPI 1.0.
- Поддержка Paper и Folia.

## Команды

| Команда | Описание |
|---|---|
| /afk | Включить или выключить AFK |
| /pafk | Справка |
| /pafk reload | Перезагрузить конфигурацию |
| /pafk version | Версия плагина |

## Permissions

- pafk.use — использование /afk (по умолчанию всем).
- pafk.admin — управление плагином (по умолчанию OP).
- pafk.bypass.combat — обход встроенного combat tag (по умолчанию OP).

## Настройки

В config.yml параметр settings.god-mode.enabled по умолчанию равен false. Включать AFK-защиту можно только через серверный конфиг. Она отменяет входящий урон, пока игрок находится в AFK, и не изменяет Player#setInvulnerable.

Встроенный combat tag отслеживает стандартный PvP-урон от игроков и снарядов игроков. Для сторонних combat-плагинов потребуется отдельный адаптер к их API.

## PlaceholderAPI

- %pafk_is_afk% — true или false.
- %pafk_status% — AFK или ACTIVE.
- %pafk_afk_time% — время в AFK в секундах.
- %pafk_combat_time% — оставшееся время combat tag в секундах.

## Интеграция для разработчиков

P-AFK всегда регистрирует исторический `corp.prime.afk.api.AfkService` в Bukkit ServicesManager.

Если PrimeAPI 1.0 установлен, P-AFK дополнительно регистрирует `corp.prime.api.afk.AfkService`. Оба интерфейса обслуживаются одной AFK-системой: отдельные состояния не создаются.

PrimeAPI является необязательной зависимостью. Если библиотека отсутствует, P-AFK продолжает работать и предоставляет старый API.

Для нового API подключите PrimeAPI как Maven dependency со scope `provided`, добавьте `PrimeAPI` в `softdepend` и проверяйте наличие сервиса через Bukkit ServicesManager.

## Сборка

Требуется Java 21 и Maven. Выполните `mvn clean verify`. Собранный JAR находится в `target/P-AFK-1.1.2.jar`.
