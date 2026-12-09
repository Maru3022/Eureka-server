# syntax=docker/dockerfile:1
FROM eclipse-temurin:21-jre-alpine AS builder

WORKDIR /build

COPY target/*-exec.jar app.jar

RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# --- Runtime stage ---
FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache

LABEL org.opencontainers.image.title="eureka-server" \
      org.opencontainers.image.description="Kubernetes-ready Eureka service discovery server" \
      org.opencontainers.image.vendor="Fitness Platform" \
      org.opencontainers.image.source="https://github.com/Maru3022/Eureka-server" \
      org.opencontainers.image.version="0.0.1"

WORKDIR /app

RUN addgroup -S -g 10001 spring && adduser -S -D -H -u 10001 -G spring spring

COPY --from=builder /build/extracted/ ./

RUN chown -R spring:spring /app

USER 10001:10001

ENV JAVA_OPTS=""
ENV JAVA_TOOL_OPTIONS=""

EXPOSE 8761

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8761/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS $JAVA_TOOL_OPTIONS -jar app.jar"]
