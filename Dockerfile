# ── Stage 1: Build ────────────────────────────────────────────────────────
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Cache Maven dependencies before copying source (layer-cache optimisation)
COPY mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -q

# Build the JAR (skip tests — run them in CI before building the image)
COPY src src
RUN ./mvnw package -DskipTests -q

# ── Stage 2: Runtime ──────────────────────────────────────────────────────
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app

# Directory for uploaded media (mounted as a volume in production)
RUN mkdir -p uploads

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080

# Container-aware JVM: respects Docker memory limits automatically (Java 11+)
ENTRYPOINT ["java", "-jar", "app.jar"]
