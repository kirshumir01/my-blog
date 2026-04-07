# MY BLOG BACKEND APP

## Описание
___

Проектная работа спринта #3.
Бэкенд приложения блога для создания текстовых постов с возможностью загрузки изображений к постам,
комментирования постов, установки лайков и тегов к постам, поиска, редактирования и удаления постов.

## Инструменты и технологии
___
- язык разработки: **Java 21**;
- JDK: **Eclipse Temurin 21.0.7**;
- система сборки и управления зависимостями: **Apache Maven 4.0.0**;
- фреймворк для разработки приложения: **Spring Framework 6.2.1**;
- хранение данных (рабочий и тестовый режимы): **H2**;
- фреймворк для тестирования приложения: **JUnit 5.10.2**;
- контейнер сервлетов: **Apache Tomcat 10.1.52**.

## Структура проекта
___

ЗАПОЛНИТЬ!!!


## Схема базы данных приложения
___

![DB-diagram](https://github.com/kirshumir01/my-blog/blob/main/DB-diagram.png)

## Структура API

- `POST /api/posts` — создать пост
- `PUT /api/posts/{postId}` — обновить пост
- `GET /api/posts?search=&pageNumber=&pageSize=` — получить список постов по поиску (с пагинацией)
- `GET /api/posts/{postId}` — получить пост по ID
- `DELETE /api/posts/{postId}` — удалить пост
- `POST /api/posts/{postId}/likes` — поставить лайк посту
- `PUT /api/posts/{postId}/image` — загрузить или обновить изображение поста
- `GET /api/posts/{postId}/image` — получить изображение поста
- `POST /api/posts/{postId}/comments` — создать комментарий к посту
- `PUT /api/posts/{postId}/comments/{commentId}` — обновить комментарий
- `GET /api/posts/{postId}/comments` — получить все комментарии поста
- `GET /api/posts/{postId}/comments/{commentId}` — получить комментарий по ID
- `DELETE /api/posts/{postId}/comments/{commentId}` — удалить комментарий

## Спецификация API

Спецификация OpenAPI/Swagger:
- (https://github.com/kirshumir01/my-blog/blob/main/my-blog-spec.json);

<br>

<details>

<summary> Как открыть спецификацию с помощью редактора Swagger? </summary>

1. Скопируйте выбранную ссылку на файл спецификации:

   ```shell
   https://github.com/kirshumir01/my-blog/blob/main/my-blog-spec.json
   ```

3. Откройте онлайн-версию редактора [Swagger](https://editor-next.swagger.io).
4. На верхней панели выберите меню File -> Import URL.
3. Вставьте скопированную ссылку в текстовое поле появившегося диалогового окна и нажмите OK.

</details>

## Архитектура приложения
___

```
WEB-браузер ⇄ Nginx (фронтенд, порт: 80) ⇄ Apache Tomcate (бэкенд, порт: 8080) ⇄ H2 (база данных)
```

1. Фронтенд работает на веб-сервере Nginx, принимает запросы от браузера пользователя на http://localhost:80/, 
отправляет запросы на получение данных в бэкенд по REST.
2. Бэкенд работает в сервлет-контейнере Tomcat, принимает REST-запросы от фронтенда на http://localhost:8080/,
отправляет SQL-запросы на создание/получение/изменение/удаление данных в БД H2, формирует ответ и возвращает фронтенду.
3. База данных хранит данные, обрабатывает запросы от бэкенда и возвращает результат.

## Развертывание приложения
___

### 1. Запуск фронтенда

- Перейти из корневой папки проекта в директорию ```/front``` с docker-compose.yaml командой в терминале ```cd /front```;
- Выполнить в терминале команду ```docker compose up -d```;
- Запустить в терминале docker ps и убедиться, что контейнер с фронтендом запущен.
Пример успешного вывода в терминале:

```
$ docker ps
CONTAINER ID   IMAGE                      COMMAND                  CREATED       STATUS       PORTS        NAMES
f09570d2cc25   docker-my-blog-front-app   "/docker-entrypoint.…"   5 hours ago   Up 5 hours                docker-my-blog-front-app-1
```
- Открыть браузер и перейти по адресу http://localhost.

## 2. Запуск бэкенда

- Находясь в корневой папке проекта выполнить команду в терминале `mvn clean package`;
- Перейти в папку `/target` командой в терминале `cd /target`;
- Скопировать файл `my-blog-backend-app.war` в директорию `/webapps` Apache Tomcat;
- Перейти в директорию Apache Tomcat и выполнить в команду в терминале `./bin/startup.sh` (для macOS и Linux),
`./bin/startup.bat` (для Windows);
- Открыть браузер и перейти по адресу http://localhost:8080/my-blog-backend-app/;
- Для перезапуска Apache Tomcat перейти в директорию Apache Tomcat и выполнить в команду в терминале `/bin/shutdown.sh` 
и `bin/startup.sh`.

## 3. Запуск тестов

- Перейти в корневую папку проекта `my-blog`;
- Выполнить команду в терминале `mvn clean test`.