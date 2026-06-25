# Этап сборки
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

# Копируем локальные артефакты
COPY libs/finflow-schemas-1.0.0.pom /tmp/
COPY libs/user-events-1.0.0.pom /tmp/
COPY libs/user-events-1.0.0.jar /tmp/

# Устанавливаем parent POM
RUN mvn install:install-file \
    -Dfile=/tmp/finflow-schemas-1.0.0.pom \
    -DgroupId=com.finflow.schemas \
    -DartifactId=finflow-schemas \
    -Dversion=1.0.0 \
    -Dpackaging=pom

# Устанавливаем user-events вместе с его POM
RUN mvn install:install-file \
    -Dfile=/tmp/user-events-1.0.0.jar \
    -DpomFile=/tmp/user-events-1.0.0.pom

# Собираем приложение
RUN mvn clean package -DskipTests

# Runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 4041

ENTRYPOINT ["java", "-jar", "app.jar"]