FROM openjdk:21-jdk-slim

WORKDIR /app

COPY target/edu-admin-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV DB_HOST=localhost
ENV DB_PORT=3306
ENV DB_NAME=edu_system
ENV DB_USERNAME=root
ENV DB_PASSWORD=123456

ENTRYPOINT ["java", "-jar", "app.jar", \
    "--spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowMultiQueries=true", \
    "--spring.datasource.username=${DB_USERNAME}", \
    "--spring.datasource.password=${DB_PASSWORD}"]