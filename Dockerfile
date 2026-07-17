FROM m.daocloud.io/docker.io/library/eclipse-temurin:21-jre

ARG APP_JAR

WORKDIR /app
COPY ${APP_JAR} app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
