# Планувальник подорожей

Курсова робота з дисципліни «Сучасні фреймворки програмування».

Вебзастосунок на Spring Boot для роботи з базою даних з лабораторної роботи «Подорожі»
(курс «Розподілені сховища даних»): плани подорожей (`travel_plans`) і місця маршруту (`locations`)
з оптимістичним блокуванням через поле `version`.

## Що вміє

| Роль | Можливості |
|---|---|
| Гість | перегляд публічних планів, пошук і фільтр (текст, дати, бюджет, валюта), реєстрація |
| Користувач | свої плани: створення, редагування, видалення, місця маршруту, зміна порядку, публікація, копіювання чужого публічного плану, підсумок бюджету і попередження про дати |
| Адміністратор | усі плани, керування ролями і блокування користувачів, Actuator |

Тестові акаунти (міграція `V3__sample_data.sql`):

| Логін | Пароль | Роль |
|---|---|---|
| admin | admin123 | ADMIN |
| olena | olena123 | USER |
| petro | petro123 | USER |

## Технології

Java 21, Spring Boot 3.3 (Web MVC, Data JPA, Security, Validation, Actuator), Thymeleaf,
Flyway, PostgreSQL 16, JUnit 5, Mockito, MockMvc.

## Структура

```
src/main/java/sumdu/edu/ua/travel
├── domain       сутності TravelPlan, Location, AppUser, Role
├── repository   Spring Data репозиторії, PlanSpecifications для пошуку
├── service      PlanService, LocationService, UserService, правила і винятки
├── security     SecurityConfig, AppUserDetailsService, SecurityAudit
├── web          контролери, форми, ErrorHandling
└── config       PlannerInfo для /actuator/info
src/main/resources
├── db/migration V1 схема з лабораторної «Подорожі», V2 користувачі, V3 тестові дані
└── templates    сторінки Thymeleaf
docs             діаграми (PlantUML)
```

## Запуск

Потрібні JDK 21, Maven і PostgreSQL.

### Варіант 1: Docker

```
docker compose up --build
```

Відкрити http://localhost:8080

### Варіант 2: своя PostgreSQL

Створити базу `travel` і запустити:

```
mvn spring-boot:run
```

Параметри підключення беруться зі змінних середовища:

| Змінна | За замовчуванням |
|---|---|
| `DB_HOST` | localhost |
| `DB_PORT` | 5432 |
| `DB_NAME` | travel |
| `DB_USER` | postgres |
| `DB_PASSWORD` | postgres |

Або одним рядком через `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

У PowerShell:

```
$env:DB_USER="postgres"; $env:DB_PASSWORD="ваш пароль"; mvn spring-boot:run
```

Якщо база з лабораторної «Подорожі» вже має таблиці `travel_plans` і `locations`, Flyway позначить її як версію 1
(`baseline-on-migrate`) і докатить тільки міграції V2 і V3. Старі плани без автора бачить адміністратор у розділі «Усі плани».

## Тести

```
mvn test
```

## Actuator

`/actuator/health` і `/actuator/info` відкриті всім, інші (`metrics`, `flyway`, `loggers`, `mappings`, `beans`, `env`)
тільки для ADMIN. Своя метрика `planner.plans.created` рахує створені плани.
