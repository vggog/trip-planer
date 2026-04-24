# server/Dockerfile
# Этап 1: Сборка приложения
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Копируем pom.xml для кэширования зависимостей
COPY pom.xml .
RUN mvn dependency:go-offline

# Копируем все исходники
COPY src ./src

# Собираем приложение
RUN mvn clean package -DskipTests

# Этап 2: Запуск приложения
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Копируем собранный jar из первого этапа
COPY --from=builder /build/target/*.jar app.jar

# Копируем application.yml отдельно (на всякий случай)
COPY --from=builder /build/src/main/resources/application.yml /app/config/application.yml


RUN addgroup -S spring && adduser -S spring -G spring && \
    mkdir -p /app/uploads/avatars && \
    mkdir -p /app/uploads/trips && \
    chown -R spring:spring /app/uploads


USER spring:spring

EXPOSE 8080

# Запускаем с правильными параметрами
ENTRYPOINT ["java", "-jar", "app.jar"]