<div align="center">

# 🔎 Eureka Server

**Service discovery и реестр доступности микросервисов FitFlow.**

[FitFlow overview](https://github.com/Maru3022/project-hub) · [GitHub Actions](https://github.com/Maru3022/Eureka-server/actions)

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-6DB33F?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Eureka-6DB33F?logo=spring)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Kustomize-326CE5?logo=kubernetes)

</div>

---

## 🧭 Зачем нужен Eureka

Eureka Server — реестр сервисов FitFlow. Микросервисы регистрируют свои экземпляры и получают адреса соседей по логическому имени. Благодаря этому API Gateway и другие Eureka-клиенты не привязаны к жёстко заданным адресам и могут работать с несколькими экземплярами сервиса.

## 🗺 Режимы работы

```mermaid
flowchart TB
    subgraph Development["Development / single-node"]
        E1[Eureka Server :8761]
        C1[Service clients] --> E1
    end
    subgraph HA["Peer cluster"]
        P1[Eureka peer 1 :8761] <-->|registry replication| P2[Eureka peer 2 :8761]
        Clients[Service clients] --> P1
        Clients --> P2
    end
```

| Режим | Для чего | Топология |
|---|---|---|
| single-node | Локальная разработка и минимальное окружение | Одна реплика |
| peer-cluster | Проверка отказоустойчивой топологии | Две peer-ноды с репликацией реестра |

## 🧩 Архитектурные решения

- **Peer-to-peer discovery:** обе ноды в peer-кластере знают друг о друге и обмениваются реестром.
- **Kustomize overlays:** отдельные варианты конфигурации для single-node и peer-cluster.
- **Health probes:** readiness/liveness позволяют Kubernetes проверять состояние приложения.
- **Минимальная ответственность:** Eureka не хранит бизнес-данные FitFlow и не исполняет бизнес-логику.

## 🧰 Технологический стек

Java 21 · Spring Boot 3.5.14 · Spring Cloud Netflix Eureka · Spring Boot Actuator · Docker · Kubernetes · Kustomize · GitHub Actions.

## ⚡ Локальный запуск

### Требования

JDK 21+ и Maven Wrapper. Для запуска peer-кластера локально потребуются два процесса приложения с разными профилями и портами.

### Проверка сборки и тестов

```bash
./mvnw clean verify
```

### Одна нода

```bash
./mvnw spring-boot:run
```

Dashboard доступен на http://localhost:8761.

### Peer cluster

Запустите два процесса в отдельных терминалах:

```bash
SPRING_PROFILES_ACTIVE=peer1 ./mvnw spring-boot:run
```

```bash
SPRING_PROFILES_ACTIVE=peer2 ./mvnw spring-boot:run
```

В текущей локальной схеме peer1 использует порт 8761, peer2 — 8762. Убедитесь, что defaultZone каждого узла указывает на второй узел.

<details>
<summary><strong>Пример основных параметров peer-конфигурации</strong></summary>

```dotenv
SERVER_PORT=8761
EUREKA_INSTANCE_HOSTNAME=peer1
EUREKA_PREFER_IP_ADDRESS=false
EUREKA_REGISTER_WITH_EUREKA=true
EUREKA_FETCH_REGISTRY=true
EUREKA_DEFAULT_ZONE=http://peer2:8762/eureka/
```

Имена хостов и defaultZone должны соответствовать вашей сети/Compose/Kubernetes окружению.

</details>

## ☸️ Kubernetes

В k8s/Kustomize-конфигурации подготовлены варианты single-node и peer-cluster. Перед применением проверьте:
- выбранный overlay и namespace;
- peer hostnames и URLs;
- Services и ingress;
- readiness/liveness probes;
- NetworkPolicy и доступ сервисов к registry.

## 🔭 Проверка состояния

| Проверка | URL |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| Health | /actuator/health |
| Liveness | /actuator/health/liveness |
| Readiness | /actuator/health/readiness |

## 🔗 Экосистема FitFlow

Eureka используется как service discovery для [API Gateway](https://github.com/Maru3022/API_Gateway), [Saga Orchestrator](https://github.com/Maru3022/Saga-Orchestrator), [Training Service](https://github.com/Maru3022/Training-Servive), [Trains Service](https://github.com/Maru3022/Trains-Service), [Nutrition](https://github.com/Maru3022/Training-Nutrition), [Notification](https://github.com/Maru3022/Training_Notification) и [Recommendation Service](https://github.com/Maru3022/Recommendation-Service).

Полная архитектура — в [project-hub](https://github.com/Maru3022/project-hub), локальный интеграционный запуск — в [fitflow-local](https://github.com/Maru3022/fitflow-local).

---

<p align="center"><sub>Eureka Server · register → discover → balance across instances</sub></p>


## Текущая конфигурация сборки

| Параметр | Версия в текущем `main` |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.14 |
| Spring Cloud | 2025.0.3 |

Источник истины для этих значений — `pom.xml` текущей ветки. Интеграционный runtime FitFlow может закреплять отдельный проверенный commit сервиса в `fitflow-local/runtime-manifest.json`; такой pin не меняет версию default branch этого репозитория.
