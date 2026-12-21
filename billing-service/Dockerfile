# Этап 1: сборка JAR через Maven Wrapper и JDK 25
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Сначала копируем обёртку Maven и pom.xml для кэширования слоя зависимостей
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Копируем исходный код и собираем приложение
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Этап 2: лёгкий runtime-образ только с JRE 25
FROM eclipse-temurin:25-jre
WORKDIR /app

# Запускаем приложение не от root-пользователя в целях безопасности
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

# Копируем собранный исполняемый JAR (исключая *.jar.original)
COPY --from=builder /app/target/*-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]