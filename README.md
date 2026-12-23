<div align="center">

# 🧭 Eureka Server

**Service discovery registry для микросервисов FitFlow**

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.5-6DB33F?logo=spring)](https://spring.io/projects/spring-cloud)
[![Netflix Eureka](https://img.shields.io/badge/Discovery-Netflix%20Eureka-blue)](https://github.com/Netflix/eureka)
[![CI](https://github.com/Maru3022/Eureka-server/actions/workflows/ci-cd.yml/badge.svg?branch=security%2Ffix-transitive-vulnerabilities)](https://github.com/Maru3022/Eureka-server/actions/workflows/ci-cd.yml)
[![Security](https://github.com/Maru3022/Eureka-server/actions/workflows/security.yml/badge.svg?branch=security%2Ffix-transitive-vulnerabilities)](https://github.com/Maru3022/Eureka-server/actions/workflows/security.yml)
[![CodeQL](https://github.com/Maru3022/Eureka-server/actions/workflows/codeql.yml/badge.svg?branch=security%2Ffix-transitive-vulnerabilities)](https://github.com/Maru3022/Eureka-server/actions/workflows/codeql.yml)

[FitFlow architecture](https://github.com/Maru3022/project-hub) · [Actions](https://github.com/Maru3022/Eureka-server/actions) · [Открытый PR](https://github.com/Maru3022/Eureka-server/pull/4)

</div>

---

## Навигация

- [Зачем нужен Eureka](#-зачем-нужен-eureka)
- [Режимы развёртывания](#-режимы-развёртывания)
- [Регистрация сервисов](#-регистрация-сервисов)
- [Локальный запуск](#-локальный-запуск)
- [Kubernetes](#-kubernetes-и-эксплуатация)

## 🎯 Зачем нужен Eureka

Eureka Server — реестр доступных экземпляров сервисов. Spring Cloud clients регистрируются в registry и получают актуальный список инстансов, благодаря чему API Gateway может маршрутизировать запросы через service ID и LoadBalancer вместо фиксированных адресов.

Сервис не содержит бизнес-домена FitFlow и не требует отдельной бизнес-БД. Его задача — discovery, health и эксплуатационная доступность реестра.

## 🏗️ Режимы развёртывания

В репозитории поддерживаются два варианта конфигурации через Kustomize overlays:

| Режим | Применение | Особенности |
|---|---|---|
| **single-node** | Локальная среда и компактные стенды | Один Eureka Server |
| **peer-cluster** | HA-сценарий | Две peer-ноды с репликацией registry |

~~~mermaid
flowchart TB
    subgraph Single["Single node"]
        S[Eureka Server :8761]
    end
    subgraph HA["Peer cluster"]
        P1[Eureka peer 1] <--> P2[Eureka peer 2]
        P1 --> Registry[Stable registry service]
        P2 --> Registry
    end
    Gateway[API Gateway] --> Registry
    Training[Training Service] --> Registry
    Trains[Trains Service] --> Registry
    Nutrition[Nutrition Service] --> Registry
    Notification[Notification Service] --> Registry
    Saga[Saga Orchestrator] --> Registry
~~~

Peer cluster повышает доступность самого registry, но не заменяет HA для приложений, брокера сообщений, БД и других зависимостей.

## 🔌 Регистрация сервисов

Клиентским приложениям необходимы:
- Eureka Client dependency;
- service name, по которому Gateway выполняет discovery;
- корректный defaultZone;
- доступность registry по адресу, соответствующему среде запуска.

В Kubernetes адреса registry строятся на внутреннем DNS имени. Не используйте локальные hostnames в production-манифестах.

## 🚀 Локальный запуск

**Требования:** JDK 21 и Maven Wrapper.

~~~bash
git clone https://github.com/Maru3022/Eureka-server.git
cd Eureka-server

# Сборка и тестирование
./mvnw clean verify

# Запуск single-node
./mvnw spring-boot:run
~~~

После старта dashboard обычно доступен на **http://localhost:8761**.

<details>
<summary><strong>Локальная конфигурация peer-режима</strong></summary>

Для peer profiles используются отдельные application-конфигурации **peer1** и **peer2**. Каждая нода должна знать адрес второй ноды, регистрироваться в registry и получать его состояние. Перед запуском сверяйте server ports и defaultZone в application-peer1.yml и application-peer2.yml.

</details>

## ☸️ Kubernetes и эксплуатация

Kustomize overlays расположены в каталоге **k8s/**:

- **single-node/** — компактный вариант;
- **peer-cluster/** — peer deployment.

CI проверяет сборку приложения, тесты и рендеринг Kubernetes manifests. Включённые probes и NetworkPolicy/PDB задаются манифестами соответствующего overlay. Условия реального deployment зависят от доступных GitHub secrets и целевого кластера.

## 🔐 Безопасность и эксплуатация

- Ограничивайте dashboard и registry внутренней сетью.
- Не используйте публичный доступ к Eureka dashboard без дополнительной защиты.
- Настройки self-preservation должны соответствовать профилю и условиям сети.
- Различайте liveness и readiness: процесс может быть жив, но ещё не готов обслуживать клиентов.

## 🔗 Связанные компоненты

- [API Gateway](https://github.com/Maru3022/API_Gateway) — основной consumer registry.
- [Training Service](https://github.com/Maru3022/Training-Servive)
- [Trains Service](https://github.com/Maru3022/Trains-Service)
- [Nutrition Service](https://github.com/Maru3022/Training-Nutrition)
- [Notification Service](https://github.com/Maru3022/Training_Notification)
- [Recommendation Service](https://github.com/Maru3022/Recommendation-Service)
- [Saga Orchestrator](https://github.com/Maru3022/Saga-Orchestrator)

---

<sub>FitFlow infrastructure · Netflix Eureka · Spring Cloud · Kubernetes · Kustomize</sub>
