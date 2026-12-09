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

P-AFK регистрирует corp.prime.afk.api.AfkService в Bukkit ServicesManager с приоритетом Highest. Другие плагины могут получить сервис через Bukkit.getServicesManager().load(AfkService.class). Для compile-time интеграции используйте API-интерфейс из исходников или отдельного API-артефакта, не добавляя весь P-AFK jar в runtime.

## Сборка

Требуется Java 21 и Maven. Выполните mvn clean verify. Собранный jar находится в target/P-AFK-1.0.0.jar.
