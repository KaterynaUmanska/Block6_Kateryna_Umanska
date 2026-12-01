# Block6 - API Gateway, Security and Cloud Deployment

## Опис проєкту

Block6 - сервіс API Gateway, розроблений на Java з використанням Spring Boot та Spring Cloud Gateway, який забезпечує єдину точку входу до системи управління закупівлями, централізовану автентифікацію користувачів та маршрутизацію запитів між мікросервісами.

У межах завдання виконано інтеграцію проєктів попередніх блоків, реалізовано автентифікацію через Google OAuth 2.0, контейнеризацію застосунків, розгортання системи в Google Cloud Platform та налаштовано CI/CD за допомогою GitHub Actions.

## Посилання на розгорнутий застосунок

https://premises-lunchbox-overture.ngrok-free.dev/purchase-records

Для роботи із застосунком необхідно виконати вхід за допомогою Google-акаунта.

Під час першого відкриття застосунку може відображатися інформаційна сторінка ngrok. Для переходу до застосунку необхідно натиснути Visit Site.

## Посилання на репозиторії

- [Block2 - Java Backend](https://github.com/KaterynaUmanska/Block2_Kateryna_Umanska)
- [Block3 - Frontend](https://github.com/KaterynaUmanska/Block3_Kateryna_Umanska/tree/feature/my-work)
- [Block4 - Changes History Service](https://github.com/KaterynaUmanska/Block4_Kateryna_Umanska)
- [Block5 - Email Service](https://github.com/KaterynaUmanska/Block5_Kateryna_Umanska)
- [Block6 - API Gateway](https://github.com/KaterynaUmanska/Block6_Kateryna_Umanska)

## Використані технології

- Java 21
- Spring Boot 3.3.13
- Spring Cloud Gateway
- Spring Security
- Spring WebFlux
- OAuth 2.0
- OpenID Connect
- Maven
- JUnit 5
- Spring Boot Test
- Spring Security Test
- WebTestClient
- Docker
- Docker Compose
- Kubernetes
- Google Kubernetes Engine
- Google Artifact Registry
- NGINX Ingress Controller
- Helm
- ngrok
- GitHub Actions
- Workload Identity Federation

## Основна функціональність

- Інтеграція мікросервісів попередніх блоків
- Централізована маршрутизація HTTP-запитів
- Автентифікація користувачів через Google OAuth 2.0
- Отримання інформації про поточного користувача
- Захист REST API від неавтентифікованих запитів
- Захист від CSRF-атак
- Управління сесіями користувачів
- Автоматичне збереження історії змін під час редагування записів через frontend
- Асинхронне надсилання email-повідомлень після створення записів закупівель
- Локальний запуск системи через Docker Compose
- Розгортання мікросервісів у Google Kubernetes Engine
- Забезпечення публічного HTTPS-доступу
- Автоматична збірка, тестування та розгортання застосунків за допомогою CI/CD

## Архітектура системи

Система побудована на основі мікросервісної архітектури. Кожен мікросервіс відповідає за окрему частину функціональності та може розгортатися й оновлюватися незалежно від інших компонентів.

### Block2 - Java Backend

Основний backend-сервіс системи, розроблений на Java з використанням Spring Boot.

Відповідає за:

- роботу із сутностями PurchaseRecord та Material
- збереження даних у PostgreSQL
- валідацію вхідних даних
- створення, редагування та видалення записів
- фільтрацію та пагінацію
- імпорт записів закупівель
- формування CSV-звітів
- публікацію повідомлень у RabbitMQ після створення нового PurchaseRecord

Внутрішній порт сервісу: 8080.

### Block3 - Frontend

Клієнтський застосунок, розроблений з використанням React, Redux, Material UI та React Intl.

Забезпечує:

- відображення списку записів закупівель
- створення, редагування та видалення записів
- фільтрацію та пагінацію
- перегляд детальної інформації
- збереження та перегляд історії змін
- автентифікацію через Google
- відображення інформації про поточного користувача
- вихід з облікового запису
- підтримку української та англійської мов інтерфейсу

Для взаємодії з backend-сервісами використовуються відносні URL-адреси. Усі зовнішні API-запити проходять через API Gateway.

Зібраний frontend-застосунок розміщується в Docker-контейнері з Nginx.

Внутрішній порт контейнера: 80.

### Block4 - Changes History Service

Мікросервіс, розроблений з використанням Node.js, TypeScript, Express та MongoDB.

Відповідає за збереження та отримання історії змін записів закупівель.

Під час створення запису історії сервіс перевіряє існування відповідного PurchaseRecord через REST API Block2.

Після успішного редагування PurchaseRecord через frontend для кожного зміненого поля формується окремий запис історії.

Запис історії містить ідентифікатор PurchaseRecord, назву зміненого поля, попереднє та нове значення, дату й час зміни.

Внутрішній порт сервісу: 7777.

### Block5 - Email Service

Мікросервіс, розроблений на Java з використанням Spring Boot, RabbitMQ та Elasticsearch.

Відповідає за:

- асинхронне отримання повідомлень з RabbitMQ
- збереження інформації про електронні листи в Elasticsearch
- надсилання електронних листів через SMTP
- відстеження статусів PENDING, SENT та FAILED
- повторне надсилання повідомлень у разі помилки
- відновлення повідомлень, які залишилися зі статусом PENDING
- отримання інформації про електронні листи через REST API

Для перегляду даних Elasticsearch використовується Kibana.

Внутрішній порт сервісу: 8085.

### Block6 - API Gateway

Забезпечує єдину точку входу до системи, маршрутизацію HTTP-запитів між мікросервісами, автентифікацію користувачів через Google та централізований захист REST API.

Gateway не використовує власну базу даних. Дані предметної області зберігаються у відповідних мікросервісах.

Внутрішній порт сервісу: 8081.

### Взаємодія компонентів системи

У хмарному середовищі користувач взаємодіє із системою через публічну HTTPS-адресу ngrok.

ngrok Agent передає запити до NGINX Ingress Controller, який перенаправляє їх до API Gateway.

Gateway перевіряє автентифікацію користувача та маршрутизує запити до відповідних мікросервісів.

Взаємодія між мікросервісами здійснюється через REST API та RabbitMQ.

Для збереження даних використовуються PostgreSQL, MongoDB та Elasticsearch. Кожен backend-сервіс працює з відповідним сховищем даних.

Усі компоненти системи розгорнуті в одному Kubernetes namespace та взаємодіють через внутрішню мережу Kubernetes.

## Маршрутизація запитів

Для маршрутизації використовується Spring Cloud Gateway.

Запити перенаправляються до відповідних сервісів:

- /api/purchases та /api/purchases/** - Block2
- /api/materials та /api/materials/** - Block2
- /api/changes-history та /api/changes-history/** - Block4
- /api/emails та /api/emails/** - Block5
- /** - Block3

Маршрут frontend має нижчий пріоритет, ніж маршрути REST API.

Запити до /profile, /csrf, /logout та endpoint-ів автентифікації обробляються безпосередньо Gateway.

Конфігурація маршрутів зберігається у файлі application.properties.

## Автентифікація та авторизація

Для автентифікації користувачів використовується Google OAuth 2.0 та OpenID Connect.

Реалізація здійснюється за допомогою Spring Security OAuth2 Client

Для отримання інформації про користувача використовуються такі scopes:

- openid
- profile
- email

### Процес автентифікації

1. Користувач відкриває frontend-застосунок
2. Frontend надсилає запит GET /profile
3. Якщо користувач не автентифікований, Gateway повертає HTTP 401 Unauthorized
4. Frontend відображає кнопку входу через Google
5. Після натискання кнопки користувач перенаправляється на /oauth2/authorization/google
6. Gateway перенаправляє користувача на сторінку автентифікації Google
7. Після успішного входу Google перенаправляє користувача на callback endpoint Gateway
8. Spring Security перевіряє отримані дані та створює сесію користувача
9. Користувач перенаправляється на сторінку /purchase-records
10. Frontend повторно виконує запит GET /profile та отримує інформацію про користувача

Ім'я та email-адреса користувача отримуються з Google ID Token.

### Захист REST API

Для доступу до REST API користувач повинен бути автентифікований.

Захищені маршрути:

- /api/**
- /profile
- /csrf

У разі звернення до захищених ресурсів без автентифікації повертається HTTP 401 Unauthorized. 

Запити, що змінюють стан системи та не містять дійсного CSRF Token, можуть повертати HTTP 403 Forbidden.

Перевірка автентифікації виконується централізовано на рівні API Gateway.

Backend-сервіси в Kubernetes використовують внутрішні ClusterIP Services та не мають окремих публічних адрес.

Усі автентифіковані користувачі мають однаковий рівень доступу до функціональності системи.

### Захист від CSRF

Для захисту запитів, які змінюють стан системи, використовується CSRF Token.

Після успішної автентифікації frontend отримує CSRF Token через endpoint GET /csrf.

Токен зберігається в cookie XSRF-TOKEN та передається Axios у заголовку X-XSRF-TOKEN під час виконання відповідних запитів.

Для зберігання ідентифікатора сесії використовується HTTP-only cookie.

У хмарному середовищі для cookie сесії додатково використовується атрибут Secure.

## REST API

### Отримання інформації про поточного користувача

`GET /profile`

Повертає інформацію про автентифікованого користувача.

Приклад відповіді (HTTP 200 OK):

```json
{
  "name": "Example User",
  "email": "user@example.com"
}
```

Якщо користувач не автентифікований, повертається HTTP 401 Unauthorized.

### Отримання CSRF Token

`GET /csrf`

Повертає CSRF Token, який використовується для захисту запитів, що змінюють стан системи.

Endpoint доступний лише автентифікованим користувачам.

### Автентифікація через Google

`GET /oauth2/authorization/google`

Ініціює процедуру автентифікації через Google OAuth 2.0.

Callback endpoint:

`GET /login/oauth2/code/google`

Обробляється Spring Security автоматично.

### Вихід з облікового запису

`POST /logout`

Завершує поточну сесію користувача.

Запит повинен містити дійсний CSRF Token.

Після виходу повторний запит до `/profile` без нової автентифікації повертає HTTP 401 Unauthorized.

### Перевірка стану Gateway

`GET /actuator/health`

Використовується для перевірки доступності сервісу.

Приклад відповіді:

```json
{
  "status": "UP"
}
```

Endpoint також використовується Kubernetes для перевірки стану контейнера.

## Вимоги до середовища

Для локального запуску системи необхідно встановити:

- Java 21
- Maven
- Node.js 22
- npm
- Docker
- Docker Compose

Для роботи з хмарним середовищем додатково використовуються:

- Google Cloud CLI
- kubectl
- Helm
- Google Cloud Platform
- ngrok

## Налаштування Google OAuth 2.0

Для автентифікації необхідно створити OAuth 2.0 Client у Google Cloud Console.

Тип застосунку - Web application.

Для локального запуску необхідно додати Authorized redirect URI:

```text
http://localhost:8081/login/oauth2/code/google
```

Для хмарного середовища:

```text
https://premises-lunchbox-overture.ngrok-free.dev/login/oauth2/code/google
```

Отримані Client ID та Client Secret використовуються як змінні середовища.

Для забезпечення доступу користувачам із різними Google-акаунтами OAuth-застосунок повинен бути налаштований з типом аудиторії External та відповідним статусом публікації.

## Змінні середовища

У кореневій директорії проєкту міститься файл .env.example із прикладом конфігурації.

Перед запуском необхідно створити файл .env та вказати відповідні значення змінних середовища.

### Налаштування Gateway

- PORT - порт Gateway
- GOOGLE_CLIENT_ID - ідентифікатор Google OAuth 2.0 Client
- GOOGLE_CLIENT_SECRET - секрет Google OAuth 2.0 Client
- JAVA_BACKEND_URL - URL сервісу Block2
- FRONTEND_URL - URL сервісу Block3
- NODE_BACKEND_URL - URL сервісу Block4
- NOTIFICATION_SERVICE_URL - URL сервісу Block5
- SESSION_COOKIE_SECURE - використання Secure cookie для сесії

### Налаштування PostgreSQL

- POSTGRES_USER - ім'я користувача PostgreSQL
- POSTGRES_PASSWORD - пароль PostgreSQL

### Налаштування RabbitMQ

- RABBITMQ_USERNAME - ім'я користувача RabbitMQ
- RABBITMQ_PASSWORD - пароль RabbitMQ

### Налаштування Email Service

- SMTP_HOST - адреса SMTP-сервера
- SMTP_PORT - порт SMTP-сервера
- SMTP_USERNAME - ім'я користувача SMTP
- SMTP_PASSWORD - пароль SMTP або App Password
- EMAIL_NOTIFICATION_RECIPIENT - email-адреса отримувача повідомлень

Файл .env містить конфіденційні дані та не додається до Git-репозиторію.

## Локальний запуск Gateway

Перед запуском Gateway необхідно переконатися, що сервіси Block2, Block3, Block4 та Block5 запущені й доступні за відповідними адресами.

Приклад локальної конфігурації:

```text
PORT=8081

JAVA_BACKEND_URL=http://127.0.0.1:8080
FRONTEND_URL=http://127.0.0.1:3050
NODE_BACKEND_URL=http://[::1]:7777
NOTIFICATION_SERVICE_URL=http://127.0.0.1:8085

GOOGLE_CLIENT_ID=your-client-id
GOOGLE_CLIENT_SECRET=your-client-secret

SESSION_COOKIE_SECURE=false
```

Адреси сервісів необхідно вказати відповідно до локального середовища.

Збірка застосунку:

```bash
mvn clean package
```

Запуск застосунку:

```bash
mvn spring-boot:run
```

Після запуску застосунок доступний за адресою:

http://localhost:8081/purchase-records

## Запуск через Docker Compose

Для локального запуску всієї системи використовується Docker Compose.

Файл docker-compose.yml містить конфігурацію таких сервісів:

- block2
- block3
- block4
- block5
- block6
- postgres
- mongo
- rabbitmq
- elasticsearch
- kibana

Для кожного застосунку створено окремий Dockerfile.

### Збірка Docker-образів

У кореневій директорії Block2:

```bash
docker build -t block2:local .
```

У кореневій директорії Block3:

```bash
docker build -t block3:local .
```

У кореневій директорії Block4:

```bash
docker build -t block4:local .
```

У кореневій директорії Block5:

```bash
docker build -t block5:local .
```

У кореневій директорії Block6:

```bash
docker build -t block6:local .
```

### Запуск системи

У кореневій директорії Block6 необхідно налаштувати файл .env та виконати:

```bash
docker compose up -d
```

Перевірка стану контейнерів:

```bash
docker compose ps
```

Перегляд логів Gateway:

```bash
docker compose logs -f block6
```

Перегляд логів усіх сервісів:

```bash
docker compose logs -f
```

Після успішного запуску frontend та REST API доступні через Gateway:

http://localhost:8081/purchase-records

Kibana доступна за адресою:

http://localhost:5601

Зупинка системи:

```bash
docker compose down
```

Для збереження даних PostgreSQL, MongoDB, RabbitMQ та Elasticsearch використовуються Docker volumes.

Взаємодія між контейнерами здійснюється через внутрішню мережу Docker Compose із використанням назв сервісів.

### Оновлення окремого сервісу

Після внесення змін до застосунку необхідно повторно зібрати його Docker-образ.

Наприклад, для Block3:

```bash
docker build -t block3:local .
```

Після цього в директорії Block6 виконати:

```bash
docker compose up -d --no-deps --force-recreate --pull never block3
```

Інші контейнери не потребують повторного запуску.

## Розгортання в Google Cloud Platform

Для розгортання системи використовується Google Kubernetes Engine.

Параметри хмарного середовища:

- Google Cloud Project: project-13700bc0-0a50-4a6b-be9
- GKE Cluster: purchase-1
- Cluster Zone: europe-central2-c
- Kubernetes Namespace: umka
- Artifact Registry: umka
- Artifact Registry Location: europe-west1

Docker-образи застосунків зберігаються в Google Artifact Registry.

Адреса репозиторію Docker-образів:

```text
europe-west1-docker.pkg.dev/project-13700bc0-0a50-4a6b-be9/umka
```

### Kubernetes

Для розгортання компонентів системи використовуються:

- Namespace - логічне розділення ресурсів Kubernetes
- Deployment - запуск та оновлення мікросервісів
- StatefulSet - запуск компонентів інфраструктури зі збереженням стану
- Service - внутрішня мережева взаємодія
- ConfigMap - збереження конфігурації
- Secret - передача конфіденційних змінних середовища
- PersistentVolumeClaim - постійне збереження даних
- Ingress - маршрутизація зовнішніх HTTP-запитів

Конфігурація Kubernetes зберігається в директорії k8s.

Директорія k8s/applications містить конфігурації Deployment та Service для Block2–Block6.

Директорія k8s/infrastructure містить конфігурації PostgreSQL, MongoDB, RabbitMQ, Elasticsearch, Kibana, ngrok та налаштування NGINX Ingress Controller.

Основні конфігураційні файли:

- namespace.yaml - створення namespace
- configmap.yaml - конфігурація змінних середовища
- secret.example.yaml - приклад конфігурації секретних даних
- ingress.yaml - маршрутизація зовнішніх запитів
- cicd-rbac.yaml - налаштування прав доступу для CI/CD

Файли secret.yaml та ngrok-secret.yaml містять конфіденційні дані та не додаються до Git-репозиторію.

### Підключення до Kubernetes-кластера

```bash
gcloud container clusters get-credentials purchase-1 --zone=europe-central2-c --project=project-13700bc0-0a50-4a6b-be9
```

Перевірка стану компонентів:

```bash
kubectl get pods -n umka
```

Перегляд сервісів:

```bash
kubectl get services -n umka
```

Перегляд Deployment:

```bash
kubectl get deployments -n umka
```

Перегляд StatefulSet:

```bash
kubectl get statefulsets -n umka
```

Перевірка постійних сховищ:

```bash
kubectl get pvc -n umka
```

### Початкове розгортання системи

Перед розгортанням необхідно створити GKE-кластер, налаштувати Google Artifact Registry та забезпечити доступ Kubernetes до Docker-образів.

Створення namespace:

```bash
kubectl apply -f k8s/namespace.yaml
```

Застосування конфігурації:

```bash
kubectl apply -f k8s/configmap.yaml
```

Створення Kubernetes Secret:

```bash
kubectl apply -f k8s/secret.yaml
```

Перед виконанням команди необхідно створити файл secret.yaml із відповідними конфіденційними значеннями.

Розгортання компонентів інфраструктури:

```bash
kubectl apply -f k8s/infrastructure/postgres.yaml
kubectl apply -f k8s/infrastructure/mongo.yaml
kubectl apply -f k8s/infrastructure/rabbitmq.yaml
kubectl apply -f k8s/infrastructure/elasticsearch.yaml
kubectl apply -f k8s/infrastructure/kibana.yaml
```

Після запуску компонентів інфраструктури та публікації Docker-образів у Google Artifact Registry необхідно виконати:

```bash
kubectl apply -f k8s/applications/
```

Файли Deployment повинні містити актуальні адреси та теги доступних Docker-образів.

Перевірка стану компонентів:

```bash
kubectl get pods -n umka
```

### NGINX Ingress Controller

Для маршрутизації зовнішніх запитів використовується NGINX Ingress Controller, встановлений за допомогою Helm.

Встановлення:

```bash
helm upgrade --install nginx oci://ghcr.io/nginx/charts/nginx-ingress --version 2.9.1 --namespace umka --skip-crds -f k8s/infrastructure/nginx-values.yaml --wait --timeout 5m
```

Застосування Ingress:

```bash
kubectl apply -f k8s/ingress.yaml
```

Ingress Controller використовує внутрішній ClusterIP Service.

Усі зовнішні запити передаються до Block6, який здійснює подальшу маршрутизацію та перевірку автентифікації.

### HTTPS та публічний доступ

Для забезпечення публічного HTTPS-доступу використовується ngrok із постійним development domain.

ngrok Agent розгорнутий у Kubernetes у вигляді окремого Deployment.

Перед запуском необхідно створити Kubernetes Secret ngrok-secret зі змінною NGROK_AUTHTOKEN.

Розгортання:

```bash
kubectl apply -f k8s/ngrok-secret.yaml
kubectl apply -f k8s/infrastructure/ngrok.yaml
```

Перегляд логів:

```bash
kubectl logs deployment/ngrok -n umka
```

ngrok забезпечує TLS-термінацію та передає запити до внутрішнього сервісу NGINX Ingress Controller.

Для коректної роботи OAuth 2.0 у хмарному середовищі Gateway обробляє forwarded headers.

Для цього використовується налаштування:

```properties
SERVER_FORWARD_HEADERS_STRATEGY=framework
SESSION_COOKIE_SECURE=true
```

Використання ngrok дозволяє забезпечити публічний HTTPS-доступ без створення окремого публічного Google Cloud LoadBalancer та придбання доменного імені.

## CI/CD

Для автоматизації збірки, тестування та розгортання застосунків використовується GitHub Actions.

У кожному репозиторії Block2–Block6 створено окремий workflow:

```text
.github/workflows/ci-cd.yml
```

Workflow запускається автоматично після push до відповідної гілки репозиторію:

- Block2 - master
- Block3 - feature/my-work
- Block4 - main
- Block5 - master
- Block6 - master

Також підтримується ручний запуск workflow через workflow_dispatch.

### Continuous Integration

На етапі CI виконуються:

1. Отримання вихідного коду з GitHub
2. Налаштування необхідного середовища
3. Встановлення залежностей
4. Збірка застосунку
5. Запуск автоматизованих тестів

Для Java-проєктів використовується Java 21 та Maven.

Команда збірки й тестування:

```bash
mvn -B clean verify
```

Для frontend та Node.js-проєктів використовується Node.js 22 та npm.

Встановлення залежностей:

```bash
npm ci
```

Збірка застосунку:

```bash
npm run build
```

Для Block3 виконується команда:

```bash
npm test -- --watchAll=false --passWithNoTests
```

Для Block4 виконується перевірка покриття тестами:

```bash
npm run coverage -- --runInBand
```

Для інтеграційного тестування backend-сервісів використовуються Testcontainers.

У Block2 та Block5 використовується Testcontainers версії 1.21.4.

Для тестування Elasticsearch у Block5 додатково налаштовується системний параметр:

```bash
sudo sysctl -w vm.max_map_count=262144
```

У разі помилки на етапі CI розгортання нової версії застосунку не виконується.

### Continuous Deployment

Після успішного завершення CI виконується етап CD.

На етапі CD виконуються:

1. Автентифікація в Google Cloud через Workload Identity Federation
2. Налаштування доступу до Google Artifact Registry
3. Збірка Docker-образу відповідного застосунку
4. Присвоєння Docker-образу тегу на основі Git commit SHA
5. Публікація Docker-образу в Google Artifact Registry
6. Отримання доступу до Kubernetes-кластера
7. Оновлення Docker-образу відповідного Deployment
8. Перевірка успішного завершення розгортання

Для оновлення застосунку використовується команда:

```bash
kubectl set image deployment/block6 block6=IMAGE_URL -n umka
```

Для перевірки завершення розгортання:

```bash
kubectl rollout status deployment/block6 -n umka --timeout=300s
```

Значення IMAGE_URL формується автоматично у workflow на основі адреси Artifact Registry та Git commit SHA.

Кожен workflow оновлює лише відповідний мікросервіс. Інші компоненти системи продовжують працювати без необхідності повторного розгортання.

### Налаштування GitHub Actions

Для роботи CI/CD у кожному репозиторії налаштовані такі Repository Variables:

- GCP_PROJECT_ID - ідентифікатор Google Cloud Project;
- GCP_SERVICE_ACCOUNT - Service Account для CI/CD;
- GCP_WORKLOAD_IDENTITY_PROVIDER - Workload Identity Provider;
- GKE_CLUSTER - назва Kubernetes-кластера;
- GKE_ZONE - зона Kubernetes-кластера;
- ARTIFACT_REGISTRY - адреса Artifact Registry;
- K8S_NAMESPACE - namespace Kubernetes.

Змінні налаштовуються в:

Settings далі Secrets and variables далі Actions далі Variables.

### Workload Identity Federation

Для автентифікації GitHub Actions у Google Cloud використовується Workload Identity Federation.

Це дозволяє отримувати тимчасові облікові дані без збереження довготривалих JSON-ключів Service Account у GitHub.

Доступ до Google Cloud обмежується відповідними GitHub-репозиторіями та гілками.

Для доступу до Kubernetes використовується Role-Based Access Control (RBAC).

Конфігурація необхідних прав зберігається у файлі k8s/cicd-rbac.yaml.

Застосування конфігурації:

```bash
kubectl apply -f k8s/cicd-rbac.yaml
```

### Оновлення застосунку

Після внесення змін до проєкту необхідно виконати commit та push до відповідної гілки.

Наприклад, для Block6:

```bash
git add .
git commit -m "Update application"
git push origin master
```

Після push автоматично запускається CI/CD workflow.

Стан виконання можна переглянути у вкладці Actions відповідного GitHub-репозиторію.

Успішний запуск містить два завершені етапи Build and test та Build image and deploy.

Перевірка версії розгорнутого Docker-образу:

```bash
kubectl get deployment block6 -n umka -o jsonpath="{.spec.template.spec.containers[0].image}"
```

Тег Docker-образу після автоматичного розгортання відповідає Git commit SHA.

Ручне оновлення Docker-образів у хмарному середовищі після кожної зміни вихідного коду не потрібне.

## Тестування

Для тестування API Gateway використовуються:

- JUnit 5
- Spring Boot Test
- Spring Security Test
- WebTestClient

Реалізовано такі автоматизовані тести:

- перевірка успішного завантаження ApplicationContext
- перевірка повернення HTTP 401 для неавтентифікованого запиту до /profile
- перевірка отримання інформації про автентифікованого користувача
- перевірка захисту REST API від неавтентифікованих запитів

Для запуску тестів необхідно виконати:

```bash
mvn clean test
```

Для повної збірки та перевірки:

```bash
mvn clean verify
```

### Результати тестування та CI/CD

Для всіх п'яти проєктів успішно виконано етапи збірки, тестування та автоматичного розгортання в Google Kubernetes Engine.

- Block2 - CI/CD SUCCESS.
- Block3 - CI/CD SUCCESS.
- Block4 - CI/CD SUCCESS.
- Block5 - CI/CD SUCCESS.
- Block6 - CI/CD SUCCESS.

## Перевірка роботи системи

Для ручної перевірки реалізованої функціональності необхідно виконати такі дії:

1. Відкрити публічну HTTPS-адресу застосунку.
2. Переконатися, що неавтентифікованому користувачу відображається кнопка входу.
3. Виконати вхід через Google.
4. Переконатися, що після автентифікації відображається ім'я користувача.
5. Відкрити список записів закупівель.
6. Перевірити фільтрацію та пагінацію.
7. Створити новий запис PurchaseRecord.
8. Перевірити надсилання email-повідомлення.
9. Відкрити створений запис та змінити його дані.
10. Переконатися, що відповідні зміни відображаються в історії.
11. Видалити запис закупівлі.
12. Виконати вихід з облікового запису.
13. Переконатися, що після виходу захищені API повертають HTTP 401 Unauthorized.

### Посилання для перевірки роботи сервісів

Основний інтерфейс застосунку:

https://premises-lunchbox-overture.ngrok-free.dev/purchase-records

Автентифікація через Google:

https://premises-lunchbox-overture.ngrok-free.dev/oauth2/authorization/google

Отримання інформації про поточного користувача:

https://premises-lunchbox-overture.ngrok-free.dev/profile

Отримання списку матеріалів (Block2):

https://premises-lunchbox-overture.ngrok-free.dev/api/materials

Отримання інформації про окремий матеріал (Block2):

https://premises-lunchbox-overture.ngrok-free.dev/api/materials/1

Отримання інформації про окремий запис закупівлі (Block2):

https://premises-lunchbox-overture.ngrok-free.dev/api/purchases/1

Отримання історії змін запису закупівлі (Block4):

https://premises-lunchbox-overture.ngrok-free.dev/api/changes-history?recordId=1&size=10&from=0

Отримання списку електронних листів та їхніх статусів (Block5):

https://premises-lunchbox-overture.ngrok-free.dev/api/emails

Для отримання інформації про окремий електронний лист використовується endpoint `GET /api/emails/{id}`.

Отримання CSRF Token (Block6):

https://premises-lunchbox-overture.ngrok-free.dev/csrf

Перевірка стану Gateway (Block6):

https://premises-lunchbox-overture.ngrok-free.dev/actuator/health

Усі захищені API доступні лише після успішної автентифікації через Google.

Ідентифікатор 1 використовується як приклад. Для перевірки необхідно вказати ідентифікатор наявного матеріалу або запису закупівлі.

Для перевірки endpoint-ів, які використовують методи POST, PUT та DELETE, необхідно використовувати frontend або HTTP-клієнт із дійсною сесією та CSRF Token.


## Безпека конфігурації

Конфіденційні дані не повинні зберігатися у вихідному коді або відкритому Git-репозиторії.

До таких даних належать:

- Google OAuth Client Secret
- SMTP Password
- паролі баз даних
- облікові дані RabbitMQ
- ngrok Auth Token
- приватні ключі Google Cloud

Для локального запуску використовуються змінні середовища та файл .env.

У Kubernetes конфіденційні значення передаються через Kubernetes Secrets.

Для CI/CD використовується Workload Identity Federation без довготривалих ключів Service Account.

Файли з конфіденційними даними виключені з Git за допомогою .gitignore.

## Особливості поточної реалізації

- Система розгорнута в середовищі з одним екземпляром кожного мікросервісу.
- Сесії користувачів зберігаються на рівні Gateway та можуть завершуватися після його перезапуску.
- Історія змін формується під час редагування записів через frontend.
- Оновлення PurchaseRecord та створення історії змін не об'єднані в одну розподілену транзакцію.
- Локалізація застосунку поширюється на елементи інтерфейсу. Дані матеріалів відображаються відповідно до отриманих з бд.
- CI/CD оновлює Docker-образи безпосередньо в Kubernetes Deployment. Початкові YAML-конфігурації не оновлюються автоматично після кожного розгортання.
- Публічний доступ через ngrok залежить від доступності GKE-кластера та обмежень безкоштовного тарифного плану ngrok.
