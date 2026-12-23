# Freelance Platform — платформа фриланс-услуг

Экзаменационный проект по дисциплине «Объектно-ориентированное программирование на языке Java», тема №4.

Десктопное приложение на **Java 17 + Swing + JDBC**. Заказчики публикуют заказы и выбирают исполнителей, фрилансеры ведут профиль и откликаются на заказы. Данные хранятся в **MySQL на FreeDB**. Если FreeDB недоступна, приложение предлагает **запасную локальную базу SQLite** и продолжает работать.

## Возможности

| Роль | Что может |
|---|---|
| Все | регистрация с выбором роли, вход, каталог фрилансеров с фильтром по навыку, строка состояния с живой статистикой |
| Заказчик | создать, изменить, закрыть, снова открыть и удалить свой заказ; принять или отклонить отклик (при принятии заказ уходит «В работу», остальные отклики отклоняются) |
| Фрилансер | поиск заказов по тексту и статусу, отклик с сообщением, отзыв отклика на рассмотрении, редактирование профиля (навыки, описание, ставка) |

Пароли хранятся в виде хеша SHA-256.

## Запуск

1. **File → Open** в IntelliJ IDEA → папка `freelance-platform` (с `pom.xml`). Если IDEA спросит, нажмите **Load Maven Project**: она скачает драйверы MySQL и SQLite.
2. JDK 17 или новее: **File → Project Structure → Project SDK**.
3. Запустите `src/main/java/kz/freelance/Main.java` (зелёный ▶).

Или через Maven: `mvn clean compile exec:java`.

### Демо-аккаунты (создаются автоматически в пустой базе)

| Email | Пароль | Роль |
|---|---|---|
| `client@demo.kz` | `demo123` | Заказчик |
| `freelancer@demo.kz` | `demo123` | Фрилансер (Java) |
| `designer@demo.kz` | `demo123` | Фрилансер (дизайн) |

## База данных

Настройки лежат в `src/main/resources/db.properties`.

- `db.mode=auto` — сначала FreeDB. Если подключиться не удалось (нет интернета, неверный пароль, база удалена), появится окно «Запустить с локальной базой SQLite?».
- `db.mode=local` — сразу локальная база `freelance-local.db`, интернет не нужен.

**Ничего не нужно создавать в phpMyAdmin вручную.** При первом запуске приложение само создаёт таблицы `fl_users`, `fl_profiles`, `fl_orders`, `fl_applications` и заполняет пустую базу демо-данными. Префикс `fl_` выбран, чтобы таблицы не пересекались со старыми таблицами в той же базе FreeDB. Структура для справки — `database/schema-mysql.sql`.

Если база FreeDB пересоздана, впишите новые `db.url`, `db.user` и `db.password`.

> `db.properties` с паролем исключён из Git (`.gitignore`). В репозитории лежит шаблон `db.properties.example`. После клонирования скопируйте его в `db.properties` и впишите свои данные. Без этого файла приложение запустится на локальной SQLite.

## Архитектура

```
ui  (Swing: окна и вкладки)
 │  вызывает
service  (бизнес-правила, проверки, коллекции)
 │  через интерфейсы
repository  (JDBC + SQL, PreparedStatement)
 │
config  (DatabaseManager: одно подключение, выбор FreeDB/SQLite)
```

| Пакет | Содержимое |
|---|---|
| `model` | `Account` (абстрактный) → `Client`, `Freelancer`; `FreelancerProfile`, `Order`, `Application`; перечисления `Role`, `OrderStatus`, `ApplicationStatus` |
| `exception` | `PlatformException` → `ValidationException`, `AccessDeniedException`, `DataAccessException` |
| `factory` | `AccountFactory` — создаёт `Client` или `Freelancer` по роли |
| `config` | `DatabaseConfig`, `DatabaseManager` (Singleton), `SqlDialect` + `MySqlDialect`/`SqliteDialect` (Strategy), `SchemaInitializer` |
| `repository` | интерфейсы `AccountRepository`, `OrderRepository`, `ApplicationRepository` и их JDBC-реализации |
| `service` | `AuthService`, `OrderService`, `ApplicationService`, `FreelancerService` |
| `thread` | `BackgroundTask` (запросы в фоне), `StatusMonitor` (фоновая статистика) |
| `app` | `AppContext` (сборка зависимостей), `AppLauncher` (запуск и выбор базы) |
| `ui` | `LoginFrame`, `MainFrame`, вкладки `OrdersPanel`, `ApplicationsPanel`, `FreelancersPanel`, `ProfilePanel`, общий `BasePanel`, `UiTheme` |

## Где в коде требования задания

| Требование | Где |
|---|---|
| Наследование, абстракция, полиморфизм | `Account` → `Client`/`Freelancer`; методы `getRole()`, `canPublishOrders()`, `canApplyToOrders()` |
| Инкапсуляция | `private`-поля моделей, доступ через методы; `FreelancerProfile.getSkills()` возвращает копию |
| Ассоциация / агрегация / композиция / зависимость | `Application` ↔ `Order`, `Freelancer` / `Order` хранит готового `Client` / `Freelancer` создаёт свой `FreelancerProfile` / сервисы получают `Account` параметром |
| Интерфейсы и абстрактные классы | `SqlDialect`, `*Repository`, `Refreshable`; `Account`, `BasePanel` |
| Паттерны | Singleton `DatabaseManager`, Factory `AccountFactory`, Strategy `SqlDialect` |
| SOLID | слои ui/service/repository (S), новая база = новый `SqlDialect` (O), `Client`/`Freelancer` вместо `Account` (L), три маленьких репозитория (I), сервисы зависят от интерфейсов, сборка в `AppContext` (D) |
| Коллекции | `List` — результаты запросов; `Map` (`EnumMap`) — `OrderService.countByStatus`; `Set` (`TreeSet`) — навыки и фильтр навыков; `Iterator` — `OrderService.findOrders` |
| Многопоточность | `BackgroundTask implements Runnable` — запросы не блокируют окно; `StatusMonitor` — фоновый поток статистики (`volatile`, `interrupt`) |
| Исключения | своя иерархия; `throw`/`throws` в сервисах; `try-catch` в репозиториях (`SQLException` → `DataAccessException`) и в окнах |
| JDBC и CRUD | `Jdbc*Repository`: `INSERT`, `SELECT` (с `JOIN`), `UPDATE`, `DELETE` через `PreparedStatement` |
