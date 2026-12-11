# syntax=docker/dockerfile:1

# --- Build stage: compile and package the Spring Boot jar ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q clean package -DskipTests

# --- Runtime stage: small JRE image, non-root user ---
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 mealmind
COPY --from=build /app/target/*.jar app.jar
USER mealmind

# Fit the heap to the container (e.g. 512 MB instances).
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080

# Configuration comes from environment variables:
# DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET, CORS_ALLOWED_ORIGINS, PORT (optional)
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
