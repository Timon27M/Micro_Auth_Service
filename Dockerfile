# Этап сборки
FROM maven:3.9.9-eclipse-temurin-17 AS build

#WORKDIR /app
#
#COPY pom.xml .
#
#COPY src ./src
#
## Копируем локальные артефакты
#COPY libs/finflow-schemas-1.0.0.pom /tmp/
#COPY libs/user-events-1.0.0.pom /tmp/
#COPY libs/user-events-1.0.0.jar /tmp/
#
## Устанавливаем parent POM
#RUN mvn install:install-file \
#    -Dfile=/tmp/finflow-schemas-1.0.0.pom \
#    -DgroupId=com.finflow.schemas \
#    -DartifactId=finflow-schemas \
#    -Dversion=1.0.0 \
#    -Dpackaging=pom
#
## Устанавливаем user-events вместе с его POM
#RUN mvn install:install-file \
#    -Dfile=/tmp/user-events-1.0.0.jar \
#    -DpomFile=/tmp/user-events-1.0.0.pom
#
## Собираем приложение
#RUN mvn clean package -DskipTests
#
## Runtime
#FROM eclipse-temurin:17-jre
#
#WORKDIR /app
#
#COPY --from=build /app/target/*.jar app.jar
#
#EXPOSE 4041
#
#ENTRYPOINT ["java", "-jar", "app.jar"]

## Этап сборки
#FROM maven:3.9.9-eclipse-temurin-17 AS build
#
#WORKDIR /app
#
## ============================================
## Слой 1: POM и локальные артефакты (меняется редко)
## ============================================
#COPY pom.xml .
#COPY libs/ ./libs/
#
## Устанавливаем parent POM (закэшируется, пока не меняется pom.xml или libs)
#RUN mvn install:install-file \
#    -Dfile=./libs/finflow-schemas-1.0.0.pom \
#    -DgroupId=com.finflow.schemas \
#    -DartifactId=finflow-schemas \
#    -Dversion=1.0.0 \
#    -Dpackaging=pom
#
## Устанавливаем user-events вместе с его POM
#RUN mvn install:install-file \
#    -Dfile=./libs/user-events-1.0.0.jar \
#    -DpomFile=./libs/user-events-1.0.0.pom
#
## ============================================
## Слой 2: Загружаем ВСЕ зависимости (кэшируется надолго!)
## ============================================
## go-offline скачивает все зависимости и плагины заранее
#RUN mvn dependency:go-offline -B
#
## ============================================
## Слой 3: Исходники (меняются часто)
## ============================================
#COPY src ./src
#
## ============================================
## Слой 4: Сборка (быстрая - зависимости уже в кэше)
## ============================================
#RUN mvn clean package -DskipTests -B
#
## ============================================
## Runtime
## ============================================
#FROM eclipse-temurin:17-jre
#
#WORKDIR /app
#
## Создаём непривилегированного пользователя
#RUN addgroup --system --gid 1001 appgroup && \
#    adduser --system --uid 1001 --gid 1001 appuser
#
#COPY --from=build /app/target/*.jar app.jar
#
## Продакшен настройки JVM
#ENV JAVA_OPTS="-XX:+UseG1GC \
#    -XX:MaxRAMPercentage=75.0 \
#    -XX:InitialRAMPercentage=50.0 \
#    -XX:+ExitOnOutOfMemoryError \
#    -XX:+HeapDumpOnOutOfMemoryError"
#
#EXPOSE 4041
#
#USER appuser
#
#HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
#    CMD java -jar /app/app.jar --health-check || exit 1
#
#ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# syntax=docker/dockerfile:1.7

# ============================================
# Build stage
# ============================================
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Копируем только то, что редко меняется
COPY pom.xml .
COPY libs/ ./libs/

# Устанавливаем локальные артефакты
RUN --mount=type=cache,target=/root/.m2 \
    mvn install:install-file \
    -Dfile=./libs/finflow-schemas-1.0.0.pom \
    -DgroupId=com.finflow.schemas \
    -DartifactId=finflow-schemas \
    -Dversion=1.0.0 \
    -Dpackaging=pom

RUN --mount=type=cache,target=/root/.m2 \
    mvn install:install-file \
    -Dfile=./libs/user-events-1.0.0.jar \
    -DpomFile=./libs/user-events-1.0.0.pom

# Скачиваем все зависимости один раз
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -B

# Копируем исходники только после кэширования зависимостей
COPY src ./src

# Собираем приложение
RUN --mount=type=cache,target=/root/.m2 \
    mvn package -DskipTests -B

# ============================================
# Runtime stage
# ============================================
FROM eclipse-temurin:17-jre

WORKDIR /app

RUN addgroup --system --gid 1001 appgroup && \
    adduser --system --uid 1001 --gid 1001 appuser

COPY --from=build /app/target/*.jar app.jar

ENV JAVA_OPTS="-XX:+UseG1GC \
-XX:MaxRAMPercentage=75.0 \
-XX:InitialRAMPercentage=50.0 \
-XX:+ExitOnOutOfMemoryError"

EXPOSE 4041

USER appuser

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]