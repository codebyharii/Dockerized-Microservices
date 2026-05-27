# Stage 1: Build environment
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Lightweight JRE runtime environment
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Create a non-privileged system user to execute the app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Extract the built artifact
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8082

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8082/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
