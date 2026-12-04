# LEZO Barberspace

Веб-застосунок барбершопу LEZO Barberspace: каталог послуг, онлайн-запис і адмін-панель.

## Технології
- Java 21, Spring Boot 3.5 (Spring Web, Spring JDBC)
- H2 Database (in-memory), JdbcTemplate
- HTML, CSS, JavaScript (fetch API)

## Запуск
```
mvn spring-boot:run
```
- сайт: http://localhost:8080
- консоль БД: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:test`, user `sa`, без пароля)

## REST API
| Метод | URL | Опис |
|---|---|---|
| GET | /api/services | усі послуги |
| GET | /api/services/{id} | послуга за id |
| POST | /api/services | додати послугу |
| PUT | /api/services/{id} | редагувати послугу |
| DELETE | /api/services/{id} | видалити послугу |
| GET | /api/appointments | усі записи |
| POST | /api/appointments | створити запис |

Автор: Мелимук Назарій, група 42-ПЗ.

Репозиторій: https://github.com/nazarmelumuk31/lezo-barberspace
