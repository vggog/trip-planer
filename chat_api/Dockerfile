# Этап сборки
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Копируем POM и скачиваем зависимости (кэширование)
COPY pom.xml .
RUN mvn dependency:go-offline

# Копируем исходный код
COPY src ./src

# Собираем приложение (игнорируем тесты для ускорения)
RUN mvn clean package -DskipTests

# Этап запуска
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Создаём непривилегированного пользователя
RUN addgroup -S spring && adduser -S spring -G spring

# Копируем собранный JAR из первого этапа
COPY --from=builder /build/target/*.jar app.jar

# Опционально: копируем конфигурацию отдельно (удобно для переопределения)
COPY --from=builder /build/src/main/resources/application.yaml /app/config/application.yaml

EXPOSE 6060

# Переключаемся на непривилегированного пользователя
USER spring:spring

# Запускаем JAR с возможностью передать аргументы JVM и приложения
ENTRYPOINT ["java", "-jar", "app.jar"]