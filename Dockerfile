# syntax=docker/dockerfile:1

# ---- Stage 1: build the jar (big image with JDK + Maven) ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests

# ---- Stage 2: small runtime image (JRE only, non-root user) ----
FROM eclipse-temurin:21-jre-alpine
# Pull in the latest security fixes for OS packages
RUN apk upgrade --no-cache
RUN addgroup -S app && adduser -S -G app app
RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
