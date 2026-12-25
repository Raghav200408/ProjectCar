# ---- Build stage: compile the Spring Boot jar with Maven + JDK 17 ----
# $BUILDPLATFORM: the jar runs on any CPU, so an Apple Silicon Mac builds it natively
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Download dependencies first so they are cached until pom.xml changes
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
# Tests are skipped here because they need a database
RUN mvn -B package -DskipTests

# ---- Run stage: only the JRE and the jar ----
FROM eclipse-temurin:17-jre
WORKDIR /app

ENV TZ=Asia/Kolkata

# Run as a non-root user
RUN useradd --system --create-home viswascar
USER viswascar

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Required at runtime: DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET (see .env.example)
ENTRYPOINT ["java", "-jar", "app.jar"]
