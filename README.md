# ORM Academy

Учебная платформа для курса по ORM и Hibernate. В ней можно вести курсы и расписание, записывать студентов, собирать и оценивать домашние работы, проводить тесты и хранить результаты.

Проект использует Java 17+, Spring Boot 3.5, Spring Data JPA, Hibernate, PostgreSQL 17 и Maven 3.9. Основные сценарии доступны через REST API.

## Запуск через Docker Compose

Нужны Docker и Docker Compose v2. Скопируйте `.env.example` в `.env` и задайте свой локальный `POSTGRES_PASSWORD`.

```powershell
Copy-Item .env.example .env
```

```powershell
docker compose up --build -d
```

Когда в `docker compose logs app` появится сообщение о подготовке демонстрационного курса или о запуске `AcademyApplication`, проверьте API.

```powershell
Invoke-RestMethod http://localhost:8080/api/courses
```

Compose запустит PostgreSQL и приложение. API слушает `http://localhost:8080/api`. Профиль `dev` автоматически подготовит демонстрационный курс при первом запуске. Данные PostgreSQL хранятся в томе `postgres-data`. Команда `docker compose down` останавливает проект и сохраняет том.

Параметры `APP_PORT` и `DB_PORT` в `.env` меняют порты на хосте. Например, при занятом 5432 задайте `DB_PORT=55432`.

## Запуск через Maven

Нужны JDK 17 или новее, Maven 3.9 и PostgreSQL. Создайте пустую БД `orm_academy` и пользователя с правами владельца или поднимите только БД командой `docker compose up -d db`. Если БД запущена через Compose, используйте пароль и порт из `.env`.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/orm_academy'
$env:DB_USER = 'orm_academy'
$env:DB_PASSWORD = '<пароль вашей локальной БД>'
mvn spring-boot:run
```

| Переменная | Значение по умолчанию | Назначение |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/orm_academy` | JDBC-адрес |
| `DB_USER` | `orm_academy` | Пользователь БД |
| `DB_PASSWORD` | Пустое | Пароль БД |
| `DB_DDL_AUTO` | `update` | Создание и обновление схемы Hibernate |
| `DEMO_DATA` | `true` в `dev` | Заполнение демонстрационными данными |
| `SERVER_PORT` | `8080` | Порт HTTP |

Сборка исполняемого JAR выполняется командой `mvn verify`. Для запуска используйте `java -jar target/orm-academy-1.0.0.jar` с теми же переменными подключения.

## Демонстрационные данные

Курс «Основы ORM и Hibernate» содержит два модуля, три урока, ссылку на материал, занятие в расписании, два задания и тест. Елена Соколова (`teacher@example.test`) ведёт курс. Анна Волкова (`anna@example.test`) записана на него, сдала работу на 9 из 10 баллов и прошла тест на 2 из 2. Михаил Орлов (`mikhail@example.test`) доступен для проверки записи на курс.

Посмотреть курс и пройти тест от нового студента можно в PowerShell. Пример получает идентификаторы из ответов сервера и его можно запускать повторно.

```powershell
$api = 'http://localhost:8080/api'
$course = (Invoke-RestMethod "$api/courses") |
    Where-Object { $_.title -eq 'Основы ORM и Hibernate' } |
    Select-Object -First 1
$studentBody = @{
    name = 'Тестовый студент'
    email = "demo-$([guid]::NewGuid())@example.test"
    role = 'STUDENT'
} | ConvertTo-Json
$student = Invoke-RestMethod "$api/users" -Method Post -ContentType 'application/json; charset=utf-8' -Body $studentBody
Invoke-RestMethod "$api/courses/$($course.id)/enrollments?studentId=$($student.id)" -Method Post

$details = Invoke-RestMethod "$api/courses/$($course.id)"
$module = $details.modules[0].module
$quizSummary = (Invoke-RestMethod "$api/modules/$($module.id)/quizzes") | Select-Object -First 1
$quiz = Invoke-RestMethod "$api/quizzes/$($quizSummary.id)"
$answers = @{}
$answers["$($quiz.questions[0].id)"] = @($quiz.questions[0].options[0].id)
$answers["$($quiz.questions[1].id)"] = @($quiz.questions[1].options[0].id, $quiz.questions[1].options[1].id)
$attemptBody = @{ studentId = $student.id; answers = $answers } | ConvertTo-Json -Depth 5
Invoke-RestMethod "$api/quizzes/$($quiz.id)/attempts" -Method Post -ContentType 'application/json' -Body $attemptBody
```

У студента из примера появится результат `score: 2, questionCount: 2`. Доступные ему задания возвращает `GET /api/users/{studentId}/assignments`.

## REST API

Все маршруты ниже имеют префикс `/api`. Тела запросов передаются в JSON. Даты и время передаются в ISO 8601 с часовым поясом, например `2030-09-24T15:00:00Z`. Скобки в путях обозначают идентификаторы записей.

| Объект | Маршруты | Поля для POST/PUT |
| --- | --- | --- |
| Пользователи | `GET/POST /users`, `GET/PUT/DELETE /users/{id}` | `name`, `email`, `role` при создании |
| Профиль | `GET/PUT/DELETE /users/{id}/profile` | `bio`, `avatarUrl` (опционально) |
| Категории | `GET/POST /categories`, `GET/PUT/DELETE /categories/{id}` | `name` |
| Теги | `GET/POST /tags`, `GET/PUT/DELETE /tags/{id}` | `name` |
| Курсы | `GET/POST /courses`, `GET/PUT/DELETE /courses/{id}` | `title`, `description`, `categoryId`, `teacherId`, `tagIds` (опционально) |
| Модули | `GET/POST /courses/{id}/modules`, `GET/PUT/DELETE /modules/{id}` | `title`, `description`, `position` |
| Уроки | `GET/POST /modules/{id}/lessons`, `GET/PUT/DELETE /lessons/{id}` | `title`, `content`, `position` |
| Материалы | `GET/POST /lessons/{id}/materials`, `GET/PUT/DELETE /materials/{id}` | `title`, `url` |
| Занятия | `GET/POST /courses/{id}/sessions`, `GET/PUT/DELETE /sessions/{id}` | `title`, `startsAt`, `endsAt`, `meetingUrl` (опционально) |
| Запись на курс | `GET /courses/{id}/enrollments`, `POST /courses/{id}/enrollments?studentId={studentId}`, `GET/PUT/DELETE /courses/{id}/enrollments/{studentId}`, `GET /users/{studentId}/enrollments` | Для PUT `status` со значением `ACTIVE` или `COMPLETED` |
| Отзывы | `GET /courses/{id}/reviews`, `POST /courses/{id}/reviews?studentId={studentId}`, `GET/PUT/DELETE /courses/{id}/reviews/{studentId}` | `rating` (1–5), `comment` |
| Задания | `GET/POST /lessons/{id}/assignments`, `GET/PUT /assignments/{id}`, `DELETE /assignments/{id}?teacherId={teacherId}`, `GET /users/{studentId}/assignments` | `teacherId`, `title`, `description`, `dueAt`, `maxScore` |
| Решения | `GET/POST /assignments/{id}/submissions`, `GET /submissions/{id}`, `GET /users/{studentId}/submissions` | Для POST `studentId`, `content` |
| Оценивание | `PUT /submissions/{id}/grade` | `teacherId`, `score`, `feedback` (опционально) |
| Тесты | `GET/POST /modules/{id}/quizzes`, `GET/PUT /quizzes/{id}`, `DELETE /quizzes/{id}?teacherId={teacherId}` | `teacherId`, `title`, `questions` |
| Попытки | `GET/POST /quizzes/{id}/attempts`, `GET /quiz-attempts/{id}`, `GET /users/{studentId}/quiz-attempts` | `studentId`, `answers` |

`GET /courses/{id}` возвращает `course` и массив `modules` с уроками в порядке `position`. Создание возвращает HTTP 201 с `Location`, обычное чтение и обновление возвращают 200, удаление возвращает 204. Ошибки имеют формат `application/problem+json`. Основные статусы ошибок — 400 для неверного ввода, 403 для неподходящей роли или отсутствия записи на курс, 404 для отсутствующей записи и 409 для конфликтов данных или состояния.

В тесте каждый вопрос содержит `prompt`, `type` (`SINGLE_CHOICE` или `MULTIPLE_CHOICE`) и массив `options` с полями `label` и `correct`. Студенческий ответ передаётся как объект с ID вопроса и массивом выбранных ID вариантов, например `{"studentId":5,"answers":{"12":[40],"13":[45,46]}}`. Балл начисляется за точное совпадение с полным набором правильных вариантов. Пропуск даёт ноль баллов. Признаки правильности ответов исключены из DTO чтения.

Создание и оценивание заданий доступны преподавателю курса. На одну домашнюю работу принимается одно решение студента до дедлайна. После первой попытки редакция вопросов блокируется для сопоставимости результатов. Повторное прохождение теста создаёт отдельную попытку.

В учебном REST API роли проверяются по переданным идентификаторам пользователей. API рассчитан на локальный запуск с доверенными клиентами.

## Архитектура и модель данных

| Пакет | Ответственность |
| --- | --- |
| `entity` | 17 сущностей JPA, перечисления, внешние ключи и каскады |
| `repository` | 17 Spring Data репозиториев, выборки, графы загрузки и блокировки |
| `service` | Транзакции, бизнес-правила и преобразование сущностей в DTO |
| `dto` | Модели запросов с Bean Validation и модели ответов |
| `web` | Контроллеры и централизованная обработка ошибок |
| `config` | Наполнение демонстрационного курса |

Модель данных включает 17 сущностей JPA и 18 таблиц PostgreSQL. У пользователя может быть один профиль. У каждого курса есть категория и преподаватель. Курс содержит модули и занятия по расписанию, а каждый модуль объединяет уроки и тесты.

К уроку можно прикрепить материалы и задания. Решение связывает задание со студентом и хранит его ответ и оценку. Тест состоит из вопросов с вариантами ответа. Для каждой попытки сохраняются студент, тест и набранный балл.

`Enrollment` реализует связь многие-ко-многим между студентами и курсами с датой и статусом. Уникальность пар курс–студент, задание–студент и отзыв–студент обеспечивает БД. Теги связаны с курсами непосредственно через `@ManyToMany` и таблицу `course_tags`.

Удаление курса каскадно удаляет его расписание, записи на курс, отзывы, модули, уроки, задания и их решения, тесты и результаты. Категории, теги и пользователи — общие данные. Категория или тег могут быть удалены после удаления связей с курсами. Удаление пользователя с историей, на которую ссылаются другие сущности, блокируют внешние ключи. Отписка от курса удаляет запись студента и сохраняет его работы и результаты.

Коллекции помечены `LAZY`, а `spring.jpa.open-in-view` выключен. Тест `lazyCollectionFailsOutsideSessionWhileDtoRemainsUsable` показывает `LazyInitializationException` при чтении модулей отсоединённого курса. В рабочем сценарии `CourseService.details` формирует DTO внутри транзакции. Граф загрузки заранее выбирает категорию, преподавателя и теги. Hibernate загружает уроки модулей пакетами по мере обращения.

## Тестирование

```powershell
mvn clean verify
```

Профиль `test` использует H2 в режиме совместимости с PostgreSQL и пересоздаёт тестовую схему. В интеграционных тестах запускается Spring и проверяются схема, предзаполнение, CRUD, каскады, ограничения, ленивая загрузка, оценивание, прохождение тестов, статусы и валидация REST. Юнит-тесты покрывают подсчёт баллов, проверку вариантов и правила одиночного выбора.

Те же интеграционные тесты можно прогнать на отдельной пустой PostgreSQL. Тесты удаляют таблицы, определённые сущностями, при запуске и завершении. Укажите БД, выделенную для тестирования.

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://localhost:5432/orm_test'
$env:TEST_DB_USER = 'orm_test'
$env:TEST_DB_PASSWORD = '<пароль тестовой БД>'
mvn test
```

GitHub Actions собирает проект, гоняет тесты на H2 и PostgreSQL 17 и проверяет конфигурацию Compose. Отчёты Maven Surefire сохраняются в `target/surefire-reports`.

Контрольный прогон завершился без ошибок на H2 и PostgreSQL 17. В каждом прогоне прошло 15 интеграционных и 6 юнит-тестов. После запуска через Docker Compose выполнен сквозной сценарий через HTTP: создание студента, запись на курс, сдача и оценивание работы, прохождение теста.
