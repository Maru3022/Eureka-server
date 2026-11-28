FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S -g 10001 spring && adduser -S -D -H -u 10001 -G spring spring

COPY target/*-exec.jar app.jar

RUN chown spring:spring /app/app.jar

USER spring

ENV JAVA_OPTS=""

EXPOSE 8761 8762

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
