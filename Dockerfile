# Build the Spring Boot application with Java 17.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Run on a small Java 17 runtime image.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN mkdir -p /app/uploads && chown -R 10001:10001 /app
COPY --from=build /app/target/home-design-platform-1.0.0.jar app.jar
USER 10001:10001
EXPOSE 8080
ENV PORT=8080 H2_CONSOLE_ENABLED=false DDL_AUTO=update UPLOAD_DIR=/app/uploads
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
